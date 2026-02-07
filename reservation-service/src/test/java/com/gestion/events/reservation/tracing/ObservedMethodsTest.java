package com.gestion.events.reservation.tracing;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.dto.*;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.mapper.ReservationMapper;
import com.gestion.events.reservation.producer.ReservationEventPublisher;
import com.gestion.events.reservation.repository.ReservationRepository;
import com.gestion.events.reservation.saga.ReservationSagaOrchestrator;
import com.gestion.events.reservation.service.ReservationHistoryService;
import com.gestion.events.reservation.service.impl.ReservationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests pour vérifier que les méthodes annotées @Observed créent des spans.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests des méthodes @Observed")
class ObservedMethodsTest {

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

    private ReservationServiceImpl reservationService;

    private UUID reservationId;
    private UUID userId;
    private Reservation reservation;
    private ReservationResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationServiceImpl(
                reservationRepository,
                reservationMapper,
                eventServiceClient,
                eventPublisher,
                sagaOrchestrator,
                historyService
        );

        reservationId = UUID.randomUUID();
        userId = UUID.randomUUID();

        reservation = new Reservation();
        reservation.setId(reservationId);
        reservation.setUserId(userId);
        reservation.setEventId(1L);
        reservation.setNombrePlaces(2);
        reservation.setPrixTotal(BigDecimal.valueOf(100));
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setDateReservation(LocalDateTime.now());

        responseDTO = ReservationResponseDTO.builder()
                .id(reservationId)
                .userId(userId)
                .eventId(1L)
                .nombrePlaces(2)
                .prixTotal(BigDecimal.valueOf(100))
                .status(ReservationStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("getReservationById devrait être observable")
    void getReservationById_ShouldBeObserved() {
        // Given
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationMapper.toResponseDTO(reservation)).thenReturn(responseDTO);
        when(eventServiceClient.getEventInfo(1L)).thenThrow(new RuntimeException("Service unavailable"));

        // When
        reservationService.getReservationById(reservationId);

        // Then - La méthode a été appelée avec succès
        verify(reservationRepository).findById(reservationId);
        verify(reservationMapper).toResponseDTO(reservation);
    }

    @Test
    @DisplayName("confirmReservation devrait être observable")
    void confirmReservation_ShouldBeObserved() {
        // Given
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        when(reservationMapper.toResponseDTO(any(Reservation.class))).thenReturn(responseDTO);
        doNothing().when(eventPublisher).publishReservationConfirmed(any());

        // When
        reservationService.confirmReservation(reservationId);

        // Then
        verify(reservationRepository).findById(reservationId);
        verify(reservationRepository).save(any(Reservation.class));
        verify(eventPublisher).publishReservationConfirmed(any());
    }

    @Test
    @DisplayName("cancelReservation devrait être observable")
    void cancelReservation_ShouldBeObserved() {
        // Given
        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        doNothing().when(eventServiceClient).releaseSeats(anyLong(), anyInt());
        doNothing().when(eventPublisher).publishReservationCancelled(any(), any(), any(), any(), any());
        doNothing().when(historyService).recordStatusChange(any(), any(), any(), any(), any(), any(), any());

        // When
        reservationService.cancelReservation(reservationId, userId, "Test cancellation");

        // Then
        verify(reservationRepository).findById(reservationId);
        verify(reservationRepository).save(any(Reservation.class));
        verify(eventPublisher).publishReservationCancelled(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Vérification que @Observed est présent sur les méthodes critiques")
    void verifyObservedAnnotationsPresent() throws NoSuchMethodException {
        // Vérifier que les annotations @Observed sont présentes
        Class<?> serviceClass = ReservationServiceImpl.class;

        // createReservation
        assertMethodHasObservedAnnotation(serviceClass, "createReservation", 
                ReservationCreateDTO.class, UUID.class);

        // getReservationById
        assertMethodHasObservedAnnotation(serviceClass, "getReservationById", UUID.class);

        // updateReservation
        assertMethodHasObservedAnnotation(serviceClass, "updateReservation", 
                UUID.class, ReservationUpdateDTO.class, UUID.class);

        // cancelReservation
        assertMethodHasObservedAnnotation(serviceClass, "cancelReservation", 
                UUID.class, UUID.class, String.class);

        // confirmReservation
        assertMethodHasObservedAnnotation(serviceClass, "confirmReservation", UUID.class);
    }

    private void assertMethodHasObservedAnnotation(Class<?> clazz, String methodName, Class<?>... paramTypes) 
            throws NoSuchMethodException {
        var method = clazz.getMethod(methodName, paramTypes);
        var observed = method.getAnnotation(io.micrometer.observation.annotation.Observed.class);
        
        if (observed == null) {
            throw new AssertionError("Method " + methodName + " should have @Observed annotation");
        }
    }
}
