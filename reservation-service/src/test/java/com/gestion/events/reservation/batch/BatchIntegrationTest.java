package com.gestion.events.reservation.batch;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests d'intégration pour le job batch d'expiration des réservations.
 */
@SpringBootTest
@SpringBatchTest
@ActiveProfiles("test")
class BatchIntegrationTest {

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private JobRepositoryTestUtils jobRepositoryTestUtils;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ExpiredReservationsReader reader;

    @MockBean
    private EventServiceClient eventServiceClient;

    @MockBean
    private ReservationEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        jobRepositoryTestUtils.removeJobExecutions();
        reservationRepository.deleteAll();
        reader.reset();
        when(eventServiceClient.releaseSeats(anyLong(), anyInt())).thenReturn(true);
    }

    @Test
    @DisplayName("Job traite les réservations expirées avec succès")
    void jobProcessesExpiredReservationsSuccessfully() throws Exception {
        // Given - Créer des réservations expirées (> 24h)
        Reservation expired1 = createReservation(
                ReservationStatus.PENDING,
                LocalDateTime.now().minusHours(25));
        Reservation expired2 = createReservation(
                ReservationStatus.PENDING,
                LocalDateTime.now().minusHours(30));

        reservationRepository.save(expired1);
        reservationRepository.save(expired2);

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(
                new JobParametersBuilder()
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        // Then
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

        // Vérifier que les réservations sont expirées
        Reservation updated1 = reservationRepository.findById(expired1.getId()).orElseThrow();
        Reservation updated2 = reservationRepository.findById(expired2.getId()).orElseThrow();

        assertEquals(ReservationStatus.EXPIRED, updated1.getStatus());
        assertEquals(ReservationStatus.EXPIRED, updated2.getStatus());
    }

    @Test
    @DisplayName("Job ignore les réservations non expirées")
    void jobIgnoresNonExpiredReservations() throws Exception {
        // Given - Créer une réservation récente (< 24h)
        Reservation recent = createReservation(
                ReservationStatus.PENDING,
                LocalDateTime.now().minusHours(12));

        reservationRepository.save(recent);

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(
                new JobParametersBuilder()
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        // Then
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

        // La réservation devrait toujours être PENDING
        Reservation unchanged = reservationRepository.findById(recent.getId()).orElseThrow();
        assertEquals(ReservationStatus.PENDING, unchanged.getStatus());
    }

    @Test
    @DisplayName("Job ignore les réservations déjà confirmées")
    void jobIgnoresConfirmedReservations() throws Exception {
        // Given - Créer une réservation confirmée ancienne
        Reservation confirmed = createReservation(
                ReservationStatus.CONFIRMED,
                LocalDateTime.now().minusHours(48));

        reservationRepository.save(confirmed);

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(
                new JobParametersBuilder()
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        // Then
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

        // La réservation devrait toujours être CONFIRMED
        Reservation unchanged = reservationRepository.findById(confirmed.getId()).orElseThrow();
        assertEquals(ReservationStatus.CONFIRMED, unchanged.getStatus());
    }

    @Test
    @DisplayName("Job libère les places dans le service événement")
    void jobReleasesSeatsInEventService() throws Exception {
        // Given
        Reservation expired = createReservation(
                ReservationStatus.PENDING,
                LocalDateTime.now().minusHours(25));
        expired.setNombrePlaces(5);
        expired.setEventId(123L);

        reservationRepository.save(expired);

        // When
        jobLauncherTestUtils.launchJob(
                new JobParametersBuilder()
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        // Then
        verify(eventServiceClient).releaseSeats(123L, 5);
    }

    @Test
    @DisplayName("Job publie les événements Kafka")
    void jobPublishesKafkaEvents() throws Exception {
        // Given
        Reservation expired = createReservation(
                ReservationStatus.PENDING,
                LocalDateTime.now().minusHours(25));

        reservationRepository.save(expired);

        // When
        jobLauncherTestUtils.launchJob(
                new JobParametersBuilder()
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        // Then
        verify(eventPublisher).publishReservationExpired(
                eq(expired.getId()),
                eq(expired.getUserId()),
                eq(expired.getEventId()),
                eq(expired.getNombrePlaces()));
    }

    @Test
    @DisplayName("Job continue même si la libération des places échoue")
    void jobContinuesOnReleaseFailure() throws Exception {
        // Given
        when(eventServiceClient.releaseSeats(anyLong(), anyInt()))
                .thenThrow(new RuntimeException("Event service down"));

        Reservation expired = createReservation(
                ReservationStatus.PENDING,
                LocalDateTime.now().minusHours(25));

        reservationRepository.save(expired);

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(
                new JobParametersBuilder()
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        // Then - Le job devrait quand même compléter
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

        // La réservation devrait être expirée
        Reservation updated = reservationRepository.findById(expired.getId()).orElseThrow();
        assertEquals(ReservationStatus.EXPIRED, updated.getStatus());
    }

    @Test
    @DisplayName("Job traite un grand nombre de réservations par chunks")
    void jobProcessesLargeNumberOfReservationsInChunks() throws Exception {
        // Given - Créer 25 réservations expirées (plus que la taille du chunk = 10)
        for (int i = 0; i < 25; i++) {
            Reservation expired = createReservation(
                    ReservationStatus.PENDING,
                    LocalDateTime.now().minusHours(25 + i));
            reservationRepository.save(expired);
        }

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(
                new JobParametersBuilder()
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        // Then
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

        // Toutes les réservations devraient être expirées
        long expiredCount = reservationRepository.findAll().stream()
                .filter(r -> r.getStatus() == ReservationStatus.EXPIRED)
                .count();
        assertEquals(25, expiredCount);
    }

    @Test
    @DisplayName("Step retourne les bonnes statistiques")
    void stepReturnsCorrectStatistics() throws Exception {
        // Given - Créer 3 réservations expirées
        for (int i = 0; i < 3; i++) {
            Reservation expired = createReservation(
                    ReservationStatus.PENDING,
                    LocalDateTime.now().minusHours(25));
            reservationRepository.save(expired);
        }

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(
                new JobParametersBuilder()
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        // Then
        StepExecution stepExecution = jobExecution.getStepExecutions().iterator().next();
        assertEquals(3, stepExecution.getReadCount());
        assertEquals(3, stepExecution.getWriteCount());
        assertEquals(0, stepExecution.getSkipCount());
    }

    private Reservation createReservation(ReservationStatus status, LocalDateTime createdAt) {
        return Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId((long) (Math.random() * 1000))
                .nombrePlaces(2)
                .status(status)
                .prixTotal(new BigDecimal("100.00"))
                .createdAt(createdAt)
                .build();
    }
}
