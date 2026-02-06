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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le ReservationService.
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

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private UUID userId;
    private UUID eventId;
    private UUID reservationId;
    private Reservation reservation;
    private ReservationResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        eventId = UUID.randomUUID();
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
}
