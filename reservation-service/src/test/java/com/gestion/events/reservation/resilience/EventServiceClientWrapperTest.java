package com.gestion.events.reservation.resilience;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.client.EventServiceClientWrapper;
import com.gestion.events.reservation.dto.EventInfoDTO;
import com.gestion.events.reservation.exception.EventServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour EventServiceClientWrapper.
 * Vérifie le comportement des fallbacks et la gestion des erreurs.
 */
@ExtendWith(MockitoExtension.class)
class EventServiceClientWrapperTest {

    @Mock
    private EventServiceClient eventServiceClient;

    @InjectMocks
    private EventServiceClientWrapper wrapper;

    private EventInfoDTO eventInfo;
    private Long eventId;

    @BeforeEach
    void setUp() {
        eventId = 1L;
        eventInfo = EventInfoDTO.builder()
                .id(UUID.randomUUID())
                .title("Concert Test")
                .availableSeats(100)
                .price(new BigDecimal("50.00"))
                .build();
    }

    @Nested
    @DisplayName("Tests getEventInfo")
    class GetEventInfoTests {

        @Test
        @DisplayName("Retourne les infos de l'événement quand le service est disponible")
        void returnsEventInfoWhenServiceAvailable() {
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);

            EventInfoDTO result = wrapper.getEventInfo(eventId);

            assertNotNull(result);
            assertEquals(eventInfo.getTitle(), result.getTitle());
            assertEquals(eventInfo.getAvailableSeats(), result.getAvailableSeats());
            verify(eventServiceClient).getEventInfo(eventId);
        }

        @Test
        @DisplayName("Propage l'exception quand le service échoue (pas de fallback silencieux)")
        void propagatesExceptionWhenServiceFails() {
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service down"));

            // Le wrapper devrait propager l'exception car on ne peut pas
            // retourner de données fictives pour une opération critique
            assertThrows(EventServiceUnavailableException.class,
                    () -> wrapper.getEventInfo(eventId));
        }
    }

    @Nested
    @DisplayName("Tests checkAvailability")
    class CheckAvailabilityTests {

        @Test
        @DisplayName("Retourne true quand les places sont disponibles")
        void returnsTrueWhenSeatsAvailable() {
            when(eventServiceClient.checkAvailability(eventId, 5)).thenReturn(true);

            boolean result = wrapper.checkAvailability(eventId, 5);

            assertTrue(result);
            verify(eventServiceClient).checkAvailability(eventId, 5);
        }

        @Test
        @DisplayName("Retourne false quand les places ne sont pas disponibles")
        void returnsFalseWhenSeatsNotAvailable() {
            when(eventServiceClient.checkAvailability(eventId, 200)).thenReturn(false);

            boolean result = wrapper.checkAvailability(eventId, 200);

            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("Tests reserveSeats")
    class ReserveSeatsTests {

        @Test
        @DisplayName("Retourne true quand la réservation réussit")
        void returnsTrueWhenReservationSucceeds() {
            when(eventServiceClient.reserveSeats(eventId, 5)).thenReturn(true);

            boolean result = wrapper.reserveSeats(eventId, 5);

            assertTrue(result);
            verify(eventServiceClient).reserveSeats(eventId, 5);
        }

        @Test
        @DisplayName("Retourne false quand la réservation échoue")
        void returnsFalseWhenReservationFails() {
            when(eventServiceClient.reserveSeats(eventId, 5)).thenReturn(false);

            boolean result = wrapper.reserveSeats(eventId, 5);

            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("Tests releaseSeats")
    class ReleaseSeatsTests {

        @Test
        @DisplayName("Retourne true quand la libération réussit")
        void returnsTrueWhenReleaseSucceeds() {
            when(eventServiceClient.releaseSeats(eventId, 5)).thenReturn(true);

            boolean result = wrapper.releaseSeats(eventId, 5);

            assertTrue(result);
            verify(eventServiceClient).releaseSeats(eventId, 5);
        }

        @Test
        @DisplayName("Retourne false quand la libération échoue")
        void returnsFalseWhenReleaseFails() {
            when(eventServiceClient.releaseSeats(eventId, 5)).thenReturn(false);

            boolean result = wrapper.releaseSeats(eventId, 5);

            assertFalse(result);
        }
    }
}
