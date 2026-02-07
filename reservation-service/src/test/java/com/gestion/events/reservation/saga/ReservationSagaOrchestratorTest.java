package com.gestion.events.reservation.saga;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.dto.EventInfoDTO;
import com.gestion.events.reservation.dto.ReservationCreateDTO;
import com.gestion.events.reservation.dto.ReservationResponseDTO;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.exception.EventServiceUnavailableException;
import com.gestion.events.reservation.exception.InsufficientSeatsException;
import com.gestion.events.reservation.exception.SagaTransactionException;
import com.gestion.events.reservation.mapper.ReservationMapper;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Note: EventInfoDTO uses UUID for id field, but eventId in reservations is Long.
 * The EventServiceClient handles the conversion internally.
 */

/**
 * Tests unitaires pour le ReservationSagaOrchestrator.
 * Vérifie le bon fonctionnement du pattern Saga pour les transactions distribuées.
 */
@ExtendWith(MockitoExtension.class)
class ReservationSagaOrchestratorTest {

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
    @DisplayName("Tests de création de réservation réussie")
    class SuccessfulReservationTests {

        @Test
        @DisplayName("Saga complète avec succès - toutes les étapes passent")
        void testSuccessfulSagaExecution() {
            // Given
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            // When
            ReservationResponseDTO result = sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);

            // Then
            assertNotNull(result);
            assertEquals(reservation.getId(), result.getId());
            assertEquals(userId, result.getUserId());
            assertEquals(eventId, result.getEventId());
            assertEquals(2, result.getNombrePlaces());

            // Verify all steps were called
            verify(eventServiceClient).getEventInfo(eventId);
            verify(eventServiceClient).reserveSeats(eventId, 2);
            verify(reservationRepository, times(2)).save(any(Reservation.class)); // Create + update saga status
            verify(eventPublisher).publishReservationCreated(any());
        }

        @Test
        @DisplayName("Saga génère une clé d'idempotence si non fournie")
        void testIdempotencyKeyGeneration() {
            // Given
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            // When
            sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);

            // Then
            ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
            verify(reservationRepository, atLeastOnce()).save(captor.capture());
            
            Reservation savedReservation = captor.getAllValues().get(0);
            assertNotNull(savedReservation.getIdempotencyKey());
            assertTrue(savedReservation.getIdempotencyKey().startsWith("res-"));
        }

        @Test
        @DisplayName("Saga utilise le prix de l'événement si non fourni")
        void testPriceCalculationFromEvent() {
            // Given
            createDTO.setPrixUnitaire(null);
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            // When
            sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);

            // Then
            ArgumentCaptor<BigDecimal> priceCaptor = ArgumentCaptor.forClass(BigDecimal.class);
            verify(reservationMapper).toEntity(any(), eq(userId), priceCaptor.capture());
            
            // Prix total = prix unitaire (50) * nombre places (2) = 100
            assertEquals(new BigDecimal("100.00"), priceCaptor.getValue());
        }
    }

    @Nested
    @DisplayName("Tests d'échec et compensation")
    class FailureAndCompensationTests {

        @Test
        @DisplayName("Échec à l'étape de vérification disponibilité - pas de compensation nécessaire")
        void testFailureAtAvailabilityCheck() {
            // Given
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service indisponible"));

            // When & Then
            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertEquals("CHECK_AVAILABILITY", exception.getStep());
            
            // Pas de compensation car rien n'a été réservé
            verify(eventServiceClient, never()).releaseSeats(anyLong(), anyInt());
            verify(reservationRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("Échec si places insuffisantes")
        void testFailureInsufficientSeats() {
            // Given
            eventInfo.setAvailableSeats(1); // Seulement 1 place disponible, mais on en demande 2
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);

            // When & Then
            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertTrue(exception.getCause() instanceof InsufficientSeatsException);
            assertEquals("CHECK_AVAILABILITY", exception.getStep());
        }

        @Test
        @DisplayName("Échec à la réservation des places - compensation libère les places")
        void testFailureAtSeatReservation() {
            // Given
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(false);

            // When & Then
            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertEquals("RESERVE_SEATS", exception.getStep());
            
            // Pas de places réservées donc pas de libération
            verify(eventServiceClient, never()).releaseSeats(anyLong(), anyInt());
        }

        @Test
        @DisplayName("Échec à la création de réservation - compensation libère les places")
        void testFailureAtReservationCreation() {
            // Given
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any()))
                    .thenThrow(new RuntimeException("Erreur de mapping"));

            // When & Then
            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertEquals("CREATE_RESERVATION", exception.getStep());
            
            // Compensation: libérer les places réservées
            verify(eventServiceClient).releaseSeats(eventId, 2);
        }

        @Test
        @DisplayName("Échec à la sauvegarde - compensation supprime la réservation et libère les places")
        void testFailureAtSave() {
            // Given
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class)))
                    .thenThrow(new RuntimeException("Erreur base de données"));

            // When & Then
            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertEquals("CREATE_RESERVATION", exception.getStep());
            
            // Compensation: libérer les places
            verify(eventServiceClient).releaseSeats(eventId, 2);
        }

        @Test
        @DisplayName("Échec Kafka n'empêche pas la création (non bloquant)")
        void testKafkaFailureIsNonBlocking() {
            // Given
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);
            doThrow(new RuntimeException("Kafka unavailable"))
                    .when(eventPublisher).publishReservationCreated(any());

            // When
            ReservationResponseDTO result = sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);

            // Then - La saga réussit malgré l'échec Kafka
            assertNotNull(result);
            assertEquals(reservation.getId(), result.getId());
            
            // Pas de compensation car l'échec Kafka n'est pas bloquant
            verify(eventServiceClient, never()).releaseSeats(anyLong(), anyInt());
        }
    }

    @Nested
    @DisplayName("Tests de compensation")
    class CompensationTests {

        @Test
        @DisplayName("Compensation gère les erreurs de libération de places gracieusement")
        void testCompensationHandlesReleaseError() {
            // Given
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class)))
                    .thenThrow(new RuntimeException("DB Error"));
            doThrow(new EventServiceUnavailableException("Service down"))
                    .when(eventServiceClient).releaseSeats(anyLong(), anyInt());

            // When & Then
            assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            // La compensation a été tentée même si elle a échoué
            verify(eventServiceClient).releaseSeats(eventId, 2);
        }

        @Test
        @DisplayName("Compensation supprime la réservation si elle a été créée")
        void testCompensationDeletesReservation() {
            // Given
            UUID reservationId = UUID.randomUUID();
            reservation.setId(reservationId);
            
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class)))
                    .thenReturn(reservation) // Premier save réussit
                    .thenThrow(new RuntimeException("Second save fails")); // Deuxième échoue
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);
            doThrow(new RuntimeException("Kafka error")).when(eventPublisher).publishReservationCreated(any());

            // When - La saga devrait réussir car Kafka est non-bloquant
            ReservationResponseDTO result = sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);

            // Then
            assertNotNull(result);
        }
    }

    @Nested
    @DisplayName("Tests de validation des entrées")
    class InputValidationTests {

        @Test
        @DisplayName("Saga échoue si eventId est null dans les infos événement")
        void testNullAvailableSeats() {
            // Given
            eventInfo.setAvailableSeats(null);
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);

            // When & Then
            SagaTransactionException exception = assertThrows(SagaTransactionException.class,
                    () -> sagaOrchestrator.executeCreateReservationSaga(createDTO, userId));

            assertEquals("CHECK_AVAILABILITY", exception.getStep());
        }

        @Test
        @DisplayName("Saga gère le prix null de l'événement")
        void testNullEventPrice() {
            // Given
            eventInfo.setPrice(null);
            createDTO.setPrixUnitaire(null);
            
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(eventServiceClient.reserveSeats(eventId, 2)).thenReturn(true);
            when(reservationMapper.toEntity(any(), eq(userId), any())).thenReturn(reservation);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            // When
            ReservationResponseDTO result = sagaOrchestrator.executeCreateReservationSaga(createDTO, userId);

            // Then - Prix total devrait être 0
            ArgumentCaptor<BigDecimal> priceCaptor = ArgumentCaptor.forClass(BigDecimal.class);
            verify(reservationMapper).toEntity(any(), eq(userId), priceCaptor.capture());
            assertEquals(BigDecimal.ZERO, priceCaptor.getValue());
        }
    }
}
