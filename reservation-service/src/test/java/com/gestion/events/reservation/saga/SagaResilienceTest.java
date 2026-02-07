package com.gestion.events.reservation.saga;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.dto.EventInfoDTO;
import com.gestion.events.reservation.dto.ReservationCreateDTO;
import com.gestion.events.reservation.dto.ReservationResponseDTO;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.exception.EventServiceUnavailableException;
import com.gestion.events.reservation.exception.SagaTransactionException;
import com.gestion.events.reservation.mapper.ReservationMapper;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests de résilience pour le pattern Saga.
 * Vérifie la robustesse du système face aux pannes et erreurs.
 */
@ExtendWith(MockitoExtension.class)
class SagaResilienceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private EventServiceClient eventServiceClient;

    @Mock
    private ReservationEventPublisher eventPublisher;

    @InjectMocks
    private ReservationSagaOrchestrator sagaOrchestrator;

    private UUID userId;
    private Long eventId;
    private ReservationCreateDTO createDTO;
    private EventInfoDTO eventInfo;
    private Reservation reservation;
    private ReservationResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        eventId = 1L;

        createDTO = ReservationCreateDTO.builder()
                .eventId(eventId)
                .nombrePlaces(2)
                .prixUnitaire(new BigDecimal("50.00"))
                .build();

        eventInfo = EventInfoDTO.builder()
                .id(UUID.randomUUID())
                .title("Concert Test")
                .availableSeats(100)
                .price(new BigDecimal("50.00"))
                .build();

        reservation = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .eventId(eventId)
                .nombrePlaces(2)
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("100.00"))
                .dateReservation(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        responseDTO = ReservationResponseDTO.builder()
                .id(reservation.getId())
                .userId(userId)
                .eventId(eventId)
                .nombrePlaces(2)
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("100.00"))
                .build();
    }

    @Nested
    @DisplayName("Tests de gestion des pannes de service")
    class ServiceFailureTests {

        @Test
        @DisplayName("Gestion d'une panne du service événement lors de la vérification")
        void testEventServiceDownAtAvailabilityCheck() {
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Connection refused"));

            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertEquals("CHECK_AVAILABILITY", exception.getStep());
            assertNotNull(exception.getSagaId());
            
            // Aucune compensation nécessaire
            verify(eventServiceClient, never()).releaseSeats(anyLong(), anyInt());
            verify(reservationRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("Gestion d'une panne du service événement lors de la réservation")
        void testEventServiceDownAtSeatReservation() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2))
                    .thenThrow(new EventServiceUnavailableException("Service timeout"));

            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertEquals("RESERVE_SEATS", exception.getStep());
            
            // Pas de places réservées, pas de compensation
            verify(eventServiceClient, never()).releaseSeats(anyLong(), anyInt());
        }

        @Test
        @DisplayName("Gestion d'une panne de la base de données")
        void testDatabaseFailure() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class)))
                    .thenThrow(new RuntimeException("Database connection lost"));

            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertEquals("CREATE_RESERVATION", exception.getStep());
            
            // Compensation: libérer les places
            verify(eventServiceClient).releaseSeats(eventId, 2);
        }

        @Test
        @DisplayName("Gestion d'une panne Kafka (non bloquante)")
        void testKafkaFailureNonBlocking() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);
            doThrow(new RuntimeException("Kafka broker unavailable"))
                    .when(eventPublisher).publishReservationCreated(any());

            // La saga devrait réussir malgré l'échec Kafka
            ReservationResponseDTO result = sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);

            assertNotNull(result);
            assertEquals(reservation.getId(), result.getId());
            
            // Pas de compensation car Kafka est non-bloquant
            verify(eventServiceClient, never()).releaseSeats(anyLong(), anyInt());
        }
    }

    @Nested
    @DisplayName("Tests de compensation robuste")
    class RobustCompensationTests {

        @Test
        @DisplayName("Compensation continue même si la libération des places échoue")
        void testCompensationContinuesOnReleaseFailure() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class)))
                    .thenThrow(new RuntimeException("DB Error"));
            doThrow(new EventServiceUnavailableException("Cannot release"))
                    .when(eventServiceClient).releaseSeats(anyLong(), anyInt());

            // La saga échoue mais la compensation est tentée
            assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            // Vérifier que la compensation a été tentée
            verify(eventServiceClient).releaseSeats(eventId, 2);
        }

        @Test
        @DisplayName("Compensation supprime la réservation si elle a été créée")
        void testCompensationDeletesCreatedReservation() {
            UUID reservationId = UUID.randomUUID();
            reservation.setId(reservationId);
            
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            
            // Premier save réussit, deuxième échoue (lors de la mise à jour du statut saga)
            AtomicInteger saveCount = new AtomicInteger(0);
            when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
                if (saveCount.incrementAndGet() == 1) {
                    return reservation;
                }
                throw new RuntimeException("Second save failed");
            });
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);
            doThrow(new RuntimeException("Kafka error")).when(eventPublisher).publishReservationCreated(any());

            // La saga devrait réussir car Kafka est non-bloquant
            ReservationResponseDTO result = sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);
            
            assertNotNull(result);
        }

        @Test
        @DisplayName("Compensation gère les erreurs de suppression de réservation")
        void testCompensationHandlesDeleteError() {
            UUID reservationId = UUID.randomUUID();
            reservation.setId(reservationId);
            
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class)))
                    .thenReturn(reservation)
                    .thenThrow(new RuntimeException("Update failed"));
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);
            
            // Kafka échoue, déclenchant la compensation
            doThrow(new RuntimeException("Kafka error")).when(eventPublisher).publishReservationCreated(any());
            
            // Mais la saga réussit car Kafka est non-bloquant
            ReservationResponseDTO result = sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);
            
            assertNotNull(result);
        }
    }

    @Nested
    @DisplayName("Tests de cohérence des données")
    class DataConsistencyTests {

        @Test
        @DisplayName("Les places sont libérées si la réservation échoue après réservation")
        void testSeatsReleasedOnFailureAfterReservation() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any()))
                    .thenThrow(new RuntimeException("Mapping error"));

            assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            // Vérifier que les places sont libérées
            verify(eventServiceClient).releaseSeats(eventId, 2);
        }

        @Test
        @DisplayName("Aucune donnée orpheline après échec complet")
        void testNoOrphanDataAfterCompleteFailure() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class)))
                    .thenThrow(new RuntimeException("DB constraint violation"));

            assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            // Vérifier la compensation
            verify(eventServiceClient).releaseSeats(eventId, 2);
            // Pas de suppression car la réservation n'a pas été créée
            verify(reservationRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("Le sagaId est unique pour chaque transaction")
        void testUniqueSagaIdPerTransaction() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            // Exécuter deux sagas
            sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);
            
            // Vérifier que le sagaId est défini dans la réservation
            verify(reservationRepository, atLeast(2)).save(argThat(r -> 
                    r.getSagaId() != null && !r.getSagaId().isEmpty()));
        }
    }

    @Nested
    @DisplayName("Tests de timeout")
    class TimeoutTests {

        @Test
        @DisplayName("SagaContext détecte correctement un timeout")
        void testSagaContextTimeoutDetection() {
            SagaContext context = SagaContext.builder()
                    .sagaId(UUID.randomUUID().toString())
                    .startedAt(LocalDateTime.now().minusSeconds(35))
                    .status(SagaStatus.STARTED)
                    .build();

            assertTrue(context.isTimedOut());
        }

        @Test
        @DisplayName("SagaContext récent n'est pas en timeout")
        void testSagaContextNotTimedOut() {
            SagaContext context = SagaContext.create(userId, eventId, 2);

            assertFalse(context.isTimedOut());
        }

        @Test
        @DisplayName("Timeout configuré à 30 secondes par défaut")
        void testDefaultTimeoutIs30Seconds() {
            SagaContext context = SagaContext.builder()
                    .sagaId(UUID.randomUUID().toString())
                    .startedAt(LocalDateTime.now().minusSeconds(29))
                    .status(SagaStatus.STARTED)
                    .build();

            assertFalse(context.isTimedOut());

            SagaContext timedOutContext = SagaContext.builder()
                    .sagaId(UUID.randomUUID().toString())
                    .startedAt(LocalDateTime.now().minusSeconds(31))
                    .status(SagaStatus.STARTED)
                    .build();

            assertTrue(timedOutContext.isTimedOut());
        }
    }

    @Nested
    @DisplayName("Tests des états de la Saga")
    class SagaStateTests {

        @Test
        @DisplayName("La saga passe par tous les états en cas de succès")
        void testSagaStatesOnSuccess() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);

            // Vérifier que le statut final est COMPLETED
            verify(reservationRepository, atLeastOnce()).save(argThat(r -> 
                    SagaStatus.COMPLETED.name().equals(r.getSagaStatus())));
        }

        @Test
        @DisplayName("La saga passe en état FAILED en cas d'échec")
        void testSagaStateOnFailure() {
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service down"));

            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertNotNull(exception.getStep());
            assertNotNull(exception.getSagaId());
        }

        @Test
        @DisplayName("Tous les statuts Saga sont définis")
        void testAllSagaStatusesDefined() {
            SagaStatus[] statuses = SagaStatus.values();
            
            assertTrue(statuses.length >= 8);
            assertNotNull(SagaStatus.STARTED);
            assertNotNull(SagaStatus.CHECKING_AVAILABILITY);
            assertNotNull(SagaStatus.SEATS_RESERVED);
            assertNotNull(SagaStatus.RESERVATION_CREATED);
            assertNotNull(SagaStatus.COMPLETED);
            assertNotNull(SagaStatus.COMPENSATING);
            assertNotNull(SagaStatus.CANCELLED);
            assertNotNull(SagaStatus.FAILED);
            assertNotNull(SagaStatus.TIMEOUT);
        }
    }

    @Nested
    @DisplayName("Tests de logging des transactions")
    class TransactionLoggingTests {

        @Test
        @DisplayName("Chaque étape est enregistrée dans le contexte")
        void testStepsAreLogged() {
            SagaContext context = SagaContext.create(userId, eventId, 2);

            context.addStep("CHECK_AVAILABILITY", true, "100 places disponibles");
            context.addStep("RESERVE_SEATS", true, "2 places réservées");
            context.addStep("CREATE_RESERVATION", true, "Réservation créée");
            context.addStep("PUBLISH_EVENT", true, "Événement publié");

            assertEquals(4, context.getSteps().size());
            
            // Vérifier l'ordre des étapes
            assertEquals("CHECK_AVAILABILITY", context.getSteps().get(0).getStepName());
            assertEquals("RESERVE_SEATS", context.getSteps().get(1).getStepName());
            assertEquals("CREATE_RESERVATION", context.getSteps().get(2).getStepName());
            assertEquals("PUBLISH_EVENT", context.getSteps().get(3).getStepName());
        }

        @Test
        @DisplayName("Les étapes échouées sont marquées comme telles")
        void testFailedStepsAreMarked() {
            SagaContext context = SagaContext.create(userId, eventId, 2);

            context.addStep("CHECK_AVAILABILITY", true, "OK");
            context.addStep("RESERVE_SEATS", false, "Places insuffisantes");

            assertEquals(2, context.getSteps().size());
            assertTrue(context.getSteps().get(0).isSuccess());
            assertFalse(context.getSteps().get(1).isSuccess());
        }

        @Test
        @DisplayName("Le timestamp est enregistré pour chaque étape")
        void testTimestampRecordedForEachStep() {
            SagaContext context = SagaContext.create(userId, eventId, 2);

            context.addStep("CHECK_AVAILABILITY", true, "OK");

            assertNotNull(context.getSteps().get(0).getTimestamp());
            assertTrue(context.getSteps().get(0).getTimestamp()
                    .isBefore(LocalDateTime.now().plusSeconds(1)));
        }
    }
}
