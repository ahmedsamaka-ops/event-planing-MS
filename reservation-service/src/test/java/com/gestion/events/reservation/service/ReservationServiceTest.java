package com.gestion.events.reservation.service;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.dto.*;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.exception.*;
import com.gestion.events.reservation.mapper.ReservationMapper;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import com.gestion.events.reservation.saga.ReservationSagaOrchestrator;
import com.gestion.events.reservation.service.impl.ReservationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le ReservationService.
 * Couvre tous les cas d'utilisation incluant les cas d'erreur.
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private EventServiceClient eventServiceClient;

    @Mock
    private ReservationEventPublisher eventPublisher;

    @Mock
    private ReservationSagaOrchestrator sagaOrchestrator;

    @Mock
    private ReservationHistoryService historyService;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private UUID userId;
    private Long eventId;
    private UUID reservationId;
    private Reservation reservation;
    private ReservationResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        eventId = 1L;
        reservationId = UUID.randomUUID();

        reservation = Reservation.builder()
                .id(reservationId)
                .userId(userId)
                .eventId(eventId)
                .nombrePlaces(2)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now())
                .build();

        responseDTO = ReservationResponseDTO.builder()
                .id(reservationId)
                .userId(userId)
                .eventId(eventId)
                .nombrePlaces(2)
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("100.00"))
                .modifiable(true)
                .cancellable(true)
                .build();
    }

    @Test
    @DisplayName("Récupérer une réservation par ID")
    void testGetReservationById() {
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationMapper.toResponseDTO(reservation)).thenReturn(responseDTO);
        when(eventServiceClient.getEventInfo(eventId))
                .thenThrow(new EventServiceUnavailableException("Service indisponible"));

        ReservationResponseDTO result = reservationService.getReservationById(reservationId);

        assertNotNull(result);
        assertEquals(reservationId, result.getId());
        assertEquals(userId, result.getUserId());
        verify(reservationRepository).findById(reservationId);
    }

    @Test
    @DisplayName("Réservation non trouvée lève une exception")
    void testGetReservationByIdNotFound() {
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.empty());

        assertThrows(ReservationNotFoundException.class, 
                () -> reservationService.getReservationById(reservationId));
    }

    @Test
    @DisplayName("Annuler une réservation avec succès")
    void testCancelReservation() {
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        reservationService.cancelReservation(reservationId, userId, "Test annulation");

        verify(reservationRepository).save(any(Reservation.class));
        verify(eventPublisher).publishReservationCancelled(
                eq(reservationId), eq(userId), eq(eventId), eq(2), anyString());
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    @DisplayName("Annuler une réservation d'un autre utilisateur échoue")
    void testCancelReservationUnauthorized() {
        UUID otherUserId = UUID.randomUUID();
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        assertThrows(ReservationNotModifiableException.class,
                () -> reservationService.cancelReservation(reservationId, otherUserId, "Test"));
    }

    @Test
    @DisplayName("Annuler une réservation déjà annulée échoue")
    void testCancelAlreadyCancelledReservation() {
        reservation.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        assertThrows(ReservationNotModifiableException.class,
                () -> reservationService.cancelReservation(reservationId, userId, "Test"));
    }

    @Test
    @DisplayName("Confirmer une réservation PENDING")
    void testConfirmReservation() {
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

        ReservationResponseDTO result = reservationService.confirmReservation(reservationId);

        assertNotNull(result);
        verify(reservationRepository).save(any(Reservation.class));
        verify(eventPublisher).publishReservationConfirmed(any());
    }

    @Test
    @DisplayName("Confirmer une réservation non-PENDING échoue")
    void testConfirmNonPendingReservation() {
        reservation.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        assertThrows(ReservationNotModifiableException.class,
                () -> reservationService.confirmReservation(reservationId));
    }

    @Test
    @DisplayName("Récupérer les réservations par utilisateur")
    void testGetReservationsByUserId() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservation> page = new PageImpl<>(List.of(reservation));
        
        when(reservationRepository.findByUserId(userId, pageable)).thenReturn(page);
        when(reservationMapper.toResponseDTOList(page)).thenReturn(List.of(responseDTO));

        PageResponseDTO<ReservationResponseDTO> result = 
                reservationService.getReservationsByUserId(userId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getTotalElements());
    }

    @Test
    @DisplayName("Récupérer les réservations par événement")
    void testGetReservationsByEventId() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Reservation> page = new PageImpl<>(List.of(reservation));
        
        when(reservationRepository.findByEventId(eventId, pageable)).thenReturn(page);
        when(reservationMapper.toResponseDTOList(page)).thenReturn(List.of(responseDTO));

        PageResponseDTO<ReservationResponseDTO> result = 
                reservationService.getReservationsByEventId(eventId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    @DisplayName("Récupérer les réservations expirées")
    void testGetExpiredReservations() {
        LocalDateTime oldDate = LocalDateTime.now().minusHours(25);
        reservation.setCreatedAt(oldDate);
        
        when(reservationRepository.findExpiredReservations(any(LocalDateTime.class)))
                .thenReturn(List.of(reservation));
        when(reservationMapper.toResponseDTO(reservation)).thenReturn(responseDTO);

        List<ReservationResponseDTO> result = reservationService.getExpiredReservations();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Expirer une réservation PENDING")
    void testExpireReservation() {
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        reservationService.expireReservation(reservationId);

        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
        verify(eventPublisher).publishReservationExpired(
                eq(reservationId), eq(userId), eq(eventId), eq(2));
    }

    @Test
    @DisplayName("Expirer une réservation non-PENDING est ignorée")
    void testExpireNonPendingReservation() {
        reservation.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        reservationService.expireReservation(reservationId);

        // Pas de sauvegarde car la réservation n'est pas PENDING
        verify(reservationRepository, never()).save(any());
        verify(eventPublisher, never()).publishReservationExpired(any(), any(), any(), anyInt());
    }

    @Test
    @DisplayName("Trouver par clé d'idempotence")
    void testFindByIdempotencyKey() {
        String key = "test-key-123";
        reservation.setIdempotencyKey(key);
        
        when(reservationRepository.findByIdempotencyKey(key)).thenReturn(Optional.of(reservation));
        when(reservationMapper.toResponseDTO(reservation)).thenReturn(responseDTO);

        ReservationResponseDTO result = reservationService.findByIdempotencyKey(key);

        assertNotNull(result);
        assertEquals(reservationId, result.getId());
    }

    @Test
    @DisplayName("Clé d'idempotence non trouvée retourne null")
    void testFindByIdempotencyKeyNotFound() {
        when(reservationRepository.findByIdempotencyKey("unknown-key")).thenReturn(Optional.empty());

        ReservationResponseDTO result = reservationService.findByIdempotencyKey("unknown-key");

        assertNull(result);
    }

    // ==================== NOUVEAUX TESTS - CAS D'ERREUR ====================

    @Nested
    @DisplayName("Tests de création de réservation")
    class CreateReservationTests {

        @Test
        @DisplayName("Création avec clé d'idempotence existante retourne la réservation existante")
        void testCreateWithExistingIdempotencyKey() {
            String idempotencyKey = "existing-key-123";
            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .idempotencyKey(idempotencyKey)
                    .build();

            when(reservationRepository.findByIdempotencyKey(idempotencyKey))
                    .thenReturn(Optional.of(reservation));
            when(reservationMapper.toResponseDTO(reservation)).thenReturn(responseDTO);

            ReservationResponseDTO result = reservationService.createReservation(createDTO, userId);

            assertNotNull(result);
            assertEquals(reservationId, result.getId());
            verify(sagaOrchestrator, never()).executeCreateReservationSaga(any(), any());
        }

        @Test
        @DisplayName("Création échoue si l'utilisateur a déjà une réservation active")
        void testCreateWithExistingActiveReservation() {
            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .build();

            when(reservationRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
            when(reservationRepository.existsByUserIdAndEventIdAndStatusIn(
                    eq(userId), eq(eventId), anyList())).thenReturn(true);

            assertThrows(DuplicateReservationException.class,
                    () -> reservationService.createReservation(createDTO, userId));
        }

        @Test
        @DisplayName("Création échoue si la saga échoue")
        void testCreateSagaFailure() {
            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .build();

            when(reservationRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
            when(reservationRepository.existsByUserIdAndEventIdAndStatusIn(
                    eq(userId), eq(eventId), anyList())).thenReturn(false);
            when(sagaOrchestrator.executeCreateReservationSaga(any(), eq(userId)))
                    .thenThrow(new SagaTransactionException("Saga failed", "saga-123", "RESERVE_SEATS", 
                            new RuntimeException("Not enough seats")));

            assertThrows(SagaTransactionException.class,
                    () -> reservationService.createReservation(createDTO, userId));
        }
    }

    @Nested
    @DisplayName("Tests de mise à jour de réservation")
    class UpdateReservationTests {

        @Test
        @DisplayName("Mise à jour réussie avec augmentation du nombre de places")
        void testUpdateIncreaseSeats() {
            ReservationUpdateDTO updateDTO = ReservationUpdateDTO.builder()
                    .nombrePlaces(4)
                    .build();

            EventInfoDTO eventInfo = EventInfoDTO.builder()
                    .id(UUID.randomUUID())
                    .price(new BigDecimal("50.00"))
                    .availableSeats(10)
                    .build();

            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(eventServiceClient.checkAvailability(eventId, 2)).thenReturn(true);
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            ReservationResponseDTO result = reservationService.updateReservation(reservationId, updateDTO, userId);

            assertNotNull(result);
            verify(eventServiceClient).reserveSeats(eventId, 2);
            verify(eventPublisher).publishReservationModified(any(), any(), any(), anyInt(), anyInt(), anyString());
        }

        @Test
        @DisplayName("Mise à jour réussie avec diminution du nombre de places")
        void testUpdateDecreaseSeats() {
            reservation.setNombrePlaces(4);
            ReservationUpdateDTO updateDTO = ReservationUpdateDTO.builder()
                    .nombrePlaces(2)
                    .build();

            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            ReservationResponseDTO result = reservationService.updateReservation(reservationId, updateDTO, userId);

            assertNotNull(result);
            verify(eventServiceClient).releaseSeats(eventId, 2);
        }

        @Test
        @DisplayName("Mise à jour échoue si places insuffisantes")
        void testUpdateInsufficientSeats() {
            ReservationUpdateDTO updateDTO = ReservationUpdateDTO.builder()
                    .nombrePlaces(10)
                    .build();

            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(eventServiceClient.checkAvailability(eventId, 8)).thenReturn(false);

            assertThrows(InsufficientSeatsException.class,
                    () -> reservationService.updateReservation(reservationId, updateDTO, userId));
        }

        @Test
        @DisplayName("Mise à jour échoue si réservation CANCELLED")
        void testUpdateCancelledReservation() {
            reservation.setStatus(ReservationStatus.CANCELLED);
            ReservationUpdateDTO updateDTO = ReservationUpdateDTO.builder()
                    .nombrePlaces(4)
                    .build();

            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

            assertThrows(ReservationNotModifiableException.class,
                    () -> reservationService.updateReservation(reservationId, updateDTO, userId));
        }

        @Test
        @DisplayName("Mise à jour échoue si réservation EXPIRED")
        void testUpdateExpiredReservation() {
            reservation.setStatus(ReservationStatus.EXPIRED);
            ReservationUpdateDTO updateDTO = ReservationUpdateDTO.builder()
                    .nombrePlaces(4)
                    .build();

            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

            assertThrows(ReservationNotModifiableException.class,
                    () -> reservationService.updateReservation(reservationId, updateDTO, userId));
        }

        @Test
        @DisplayName("Mise à jour gère l'indisponibilité du service événement pour le prix")
        void testUpdateWithEventServiceUnavailable() {
            reservation.setNombrePlaces(2);
            reservation.setPrixTotal(new BigDecimal("100.00"));
            
            ReservationUpdateDTO updateDTO = ReservationUpdateDTO.builder()
                    .nombrePlaces(4)
                    .build();

            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(eventServiceClient.checkAvailability(eventId, 2)).thenReturn(true);
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service down"));
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);

            // Should still succeed, using calculated price
            ReservationResponseDTO result = reservationService.updateReservation(reservationId, updateDTO, userId);

            assertNotNull(result);
        }
    }

    @Nested
    @DisplayName("Tests d'annulation de réservation")
    class CancelReservationTests {

        @Test
        @DisplayName("Annulation gère l'indisponibilité du service événement")
        void testCancelWithEventServiceUnavailable() {
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            doThrow(new EventServiceUnavailableException("Service down"))
                    .when(eventServiceClient).releaseSeats(anyLong(), anyInt());

            // Should not throw - cancellation continues even if release fails
            assertDoesNotThrow(() -> 
                    reservationService.cancelReservation(reservationId, userId, "Test"));

            assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        }

        @Test
        @DisplayName("Admin peut annuler n'importe quelle réservation (userId null)")
        void testAdminCanCancelAnyReservation() {
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

            assertDoesNotThrow(() -> 
                    reservationService.cancelReservation(reservationId, null, "Admin cancellation"));

            assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        }

        @Test
        @DisplayName("Annulation avec raison null utilise une raison par défaut")
        void testCancelWithNullReason() {
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

            reservationService.cancelReservation(reservationId, userId, null);

            verify(eventPublisher).publishReservationCancelled(
                    eq(reservationId), eq(userId), eq(eventId), eq(2), 
                    eq("Annulation par l'utilisateur"));
        }
    }

    @Nested
    @DisplayName("Tests de confirmation de réservation")
    class ConfirmReservationTests {

        @Test
        @DisplayName("Confirmation d'une réservation CONFIRMED échoue")
        void testConfirmAlreadyConfirmedReservation() {
            reservation.setStatus(ReservationStatus.CONFIRMED);
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

            assertThrows(ReservationNotModifiableException.class,
                    () -> reservationService.confirmReservation(reservationId));
        }

        @Test
        @DisplayName("Confirmation d'une réservation CANCELLED échoue")
        void testConfirmCancelledReservation() {
            reservation.setStatus(ReservationStatus.CANCELLED);
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

            assertThrows(ReservationNotModifiableException.class,
                    () -> reservationService.confirmReservation(reservationId));
        }

        @Test
        @DisplayName("Confirmation d'une réservation EXPIRED échoue")
        void testConfirmExpiredReservation() {
            reservation.setStatus(ReservationStatus.EXPIRED);
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

            assertThrows(ReservationNotModifiableException.class,
                    () -> reservationService.confirmReservation(reservationId));
        }
    }

    @Nested
    @DisplayName("Tests de recherche et pagination")
    class SearchAndPaginationTests {

        @Test
        @DisplayName("Recherche avancée avec tous les critères")
        void testSearchWithAllCriteria() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Reservation> page = new PageImpl<>(List.of(reservation));

            when(reservationRepository.searchReservations(
                    eq(userId), eq(eventId), eq(ReservationStatus.PENDING), 
                    isNull(), isNull(), eq(pageable))).thenReturn(page);
            when(reservationMapper.toResponseDTOList(page)).thenReturn(List.of(responseDTO));

            PageResponseDTO<ReservationResponseDTO> result = reservationService.searchReservations(
                    userId, eventId, ReservationStatus.PENDING, pageable);

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
        }

        @Test
        @DisplayName("Recherche par statut retourne une liste vide")
        void testSearchByStatusEmpty() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Reservation> emptyPage = new PageImpl<>(Collections.emptyList());

            when(reservationRepository.findByStatus(ReservationStatus.EXPIRED, pageable))
                    .thenReturn(emptyPage);
            when(reservationMapper.toResponseDTOList(emptyPage)).thenReturn(Collections.emptyList());

            PageResponseDTO<ReservationResponseDTO> result = 
                    reservationService.getReservationsByStatus(ReservationStatus.EXPIRED, pageable);

            assertNotNull(result);
            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("Pagination correcte - première page")
        void testPaginationFirstPage() {
            Pageable pageable = PageRequest.of(0, 2);
            Page<Reservation> page = new PageImpl<>(List.of(reservation, reservation), pageable, 5);

            when(reservationRepository.findByUserId(userId, pageable)).thenReturn(page);
            when(reservationMapper.toResponseDTOList(page)).thenReturn(List.of(responseDTO, responseDTO));

            PageResponseDTO<ReservationResponseDTO> result = 
                    reservationService.getReservationsByUserId(userId, pageable);

            assertTrue(result.isFirst());
            assertFalse(result.isLast());
            assertTrue(result.isHasNext());
            assertFalse(result.isHasPrevious());
            assertEquals(3, result.getTotalPages());
        }
    }

    @Nested
    @DisplayName("Tests d'expiration de réservation")
    class ExpireReservationTests {

        @Test
        @DisplayName("Expiration gère l'indisponibilité du service événement")
        void testExpireWithEventServiceUnavailable() {
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
            doThrow(new EventServiceUnavailableException("Service down"))
                    .when(eventServiceClient).releaseSeats(anyLong(), anyInt());

            // Should not throw
            assertDoesNotThrow(() -> reservationService.expireReservation(reservationId));

            assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
        }

        @Test
        @DisplayName("Liste des réservations expirées est vide")
        void testGetExpiredReservationsEmpty() {
            when(reservationRepository.findExpiredReservations(any(LocalDateTime.class)))
                    .thenReturn(Collections.emptyList());

            List<ReservationResponseDTO> result = reservationService.getExpiredReservations();

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("Tests de statistiques")
    class StatisticsTests {

        @Test
        @DisplayName("Compte les réservations confirmées")
        void testCountConfirmedReservations() {
            when(reservationRepository.countByEventIdAndStatus(eventId, ReservationStatus.CONFIRMED))
                    .thenReturn(5L);

            long count = reservationService.countConfirmedReservations(eventId);

            assertEquals(5L, count);
        }

        @Test
        @DisplayName("Statistiques de réservation par jour")
        void testGetReservationStats() {
            LocalDateTime now = LocalDateTime.now();
            Reservation r1 = Reservation.builder().createdAt(now).build();
            Reservation r2 = Reservation.builder().createdAt(now).build();
            Reservation r3 = Reservation.builder().createdAt(now.minusDays(1)).build();

            when(reservationRepository.findByEventId(eventId)).thenReturn(List.of(r1, r2, r3));

            var stats = reservationService.getReservationStats(eventId);

            assertNotNull(stats);
            assertEquals(2, stats.size());
            assertEquals(2L, stats.get(now.toLocalDate()));
            assertEquals(1L, stats.get(now.minusDays(1).toLocalDate()));
        }

        @Test
        @DisplayName("Statistiques vides pour un événement sans réservations")
        void testGetReservationStatsEmpty() {
            when(reservationRepository.findByEventId(eventId)).thenReturn(Collections.emptyList());

            var stats = reservationService.getReservationStats(eventId);

            assertNotNull(stats);
            assertTrue(stats.isEmpty());
        }
    }
}
