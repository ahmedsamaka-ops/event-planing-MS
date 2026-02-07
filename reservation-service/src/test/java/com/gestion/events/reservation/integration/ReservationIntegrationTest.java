package com.gestion.events.reservation.integration;

import com.gestion.events.reservation.client.EventServiceClient;
import com.gestion.events.reservation.dto.EventInfoDTO;
import com.gestion.events.reservation.dto.ReservationCreateDTO;
import com.gestion.events.reservation.dto.ReservationResponseDTO;
import com.gestion.events.reservation.dto.ReservationUpdateDTO;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.exception.EventServiceUnavailableException;
import com.gestion.events.reservation.exception.InsufficientSeatsException;
import com.gestion.events.reservation.repository.ReservationRepository;
import com.gestion.events.reservation.service.ReservationService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests d'intégration pour le service de réservation.
 * Teste l'intégration complète avec la base de données et les services mockés.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ReservationIntegrationTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ReservationRepository reservationRepository;

    @MockBean
    private EventServiceClient eventServiceClient;

    private UUID userId;
    private Long eventId;
    private EventInfoDTO eventInfo;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        eventId = 1L;

        eventInfo = EventInfoDTO.builder()
                .id(eventId)
                .title("Concert Test Integration")
                .availableSeats(100)
                .price(new BigDecimal("50.00"))
                .date(LocalDateTime.now().plusDays(30))
                .build();

        // Configuration par défaut du mock
        when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);
        when(eventServiceClient.checkAvailability(anyLong(), anyInt())).thenReturn(true);
        when(eventServiceClient.reserveSeats(anyLong(), anyInt())).thenReturn(true);
        when(eventServiceClient.releaseSeats(anyLong(), anyInt())).thenReturn(true);
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll();
    }

    @Nested
    @DisplayName("Tests du flux complet de réservation")
    class FullReservationFlowTests {

        @Test
        @DisplayName("Flux complet: création -> confirmation -> annulation")
        @Transactional
        void testFullReservationLifecycle() {
            // 1. Création
            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .build();

            ReservationResponseDTO created = reservationService.createReservation(createDTO, userId);

            assertNotNull(created);
            assertNotNull(created.getId());
            assertEquals(ReservationStatus.PENDING, created.getStatus());
            assertEquals(2, created.getNombrePlaces());

            // Vérifier en base
            Reservation inDb = reservationRepository.findById(created.getId()).orElseThrow();
            assertEquals(ReservationStatus.PENDING, inDb.getStatus());

            // 2. Confirmation
            ReservationResponseDTO confirmed = reservationService.confirmReservation(created.getId());

            assertEquals(ReservationStatus.CONFIRMED, confirmed.getStatus());

            // 3. Annulation
            reservationService.cancelReservation(created.getId(), userId, "Test annulation");

            Reservation cancelled = reservationRepository.findById(created.getId()).orElseThrow();
            assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());

            // Vérifier que les places ont été libérées
            verify(eventServiceClient).releaseSeats(eventId, 2);
        }

        @Test
        @DisplayName("Flux complet: création -> modification -> expiration")
        @Transactional
        void testReservationModificationAndExpiration() {
            // 1. Création
            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .build();

            ReservationResponseDTO created = reservationService.createReservation(createDTO, userId);

            // 2. Modification (augmentation)
            ReservationUpdateDTO updateDTO = ReservationUpdateDTO.builder()
                    .nombrePlaces(4)
                    .build();

            ReservationResponseDTO updated = reservationService.updateReservation(
                    created.getId(), updateDTO, userId);

            assertEquals(4, updated.getNombrePlaces());
            verify(eventServiceClient).reserveSeats(eventId, 2); // 2 places supplémentaires

            // 3. Expiration
            reservationService.expireReservation(created.getId());

            Reservation expired = reservationRepository.findById(created.getId()).orElseThrow();
            assertEquals(ReservationStatus.EXPIRED, expired.getStatus());
        }
    }

    @Nested
    @DisplayName("Tests d'idempotence")
    class IdempotenceTests {

        @Test
        @DisplayName("Création idempotente avec la même clé")
        @Transactional
        void testIdempotentCreation() {
            String idempotencyKey = "test-idempotency-" + System.currentTimeMillis();

            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .idempotencyKey(idempotencyKey)
                    .build();

            // Première création
            ReservationResponseDTO first = reservationService.createReservation(createDTO, userId);

            // Deuxième création avec la même clé
            ReservationResponseDTO second = reservationService.createReservation(createDTO, userId);

            // Doit retourner la même réservation
            assertEquals(first.getId(), second.getId());

            // Vérifier qu'une seule réservation existe
            long count = reservationRepository.count();
            assertEquals(1, count);

            // Vérifier que reserveSeats n'a été appelé qu'une fois
            verify(eventServiceClient, times(1)).reserveSeats(anyLong(), anyInt());
        }

        @Test
        @DisplayName("Clé d'idempotence unique par utilisateur/événement")
        @Transactional
        void testUniqueIdempotencyKey() {
            ReservationCreateDTO createDTO1 = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .idempotencyKey("key-user1-event1")
                    .build();

            ReservationCreateDTO createDTO2 = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(3)
                    .idempotencyKey("key-user2-event1")
                    .build();

            UUID user2 = UUID.randomUUID();

            ReservationResponseDTO res1 = reservationService.createReservation(createDTO1, userId);
            ReservationResponseDTO res2 = reservationService.createReservation(createDTO2, user2);

            assertNotEquals(res1.getId(), res2.getId());
            assertEquals(2, reservationRepository.count());
        }
    }

    @Nested
    @DisplayName("Tests de communication inter-services")
    class InterServiceCommunicationTests {

        @Test
        @DisplayName("Création échoue si le service événement est indisponible")
        void testCreationFailsWhenEventServiceUnavailable() {
            when(eventServiceClient.getEventInfo(eventId))
                    .thenThrow(new EventServiceUnavailableException("Service down"));

            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .build();

            assertThrows(Exception.class,
                    () -> reservationService.createReservation(createDTO, userId));

            // Aucune réservation ne doit être créée
            assertEquals(0, reservationRepository.count());
        }

        @Test
        @DisplayName("Création échoue si pas assez de places")
        void testCreationFailsWhenInsufficientSeats() {
            eventInfo.setAvailableSeats(1);
            when(eventServiceClient.getEventInfo(eventId)).thenReturn(eventInfo);

            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(5)
                    .build();

            assertThrows(InsufficientSeatsException.class,
                    () -> reservationService.createReservation(createDTO, userId));

            assertEquals(0, reservationRepository.count());
        }

        @Test
        @DisplayName("Annulation continue même si la libération des places échoue")
        @Transactional
        void testCancellationContinuesOnReleaseFailure() {
            // Créer une réservation
            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .build();

            ReservationResponseDTO created = reservationService.createReservation(createDTO, userId);

            // Simuler l'échec de libération
            doThrow(new EventServiceUnavailableException("Service down"))
                    .when(eventServiceClient).releaseSeats(anyLong(), anyInt());

            // L'annulation ne doit pas échouer
            assertDoesNotThrow(() ->
                    reservationService.cancelReservation(created.getId(), userId, "Test"));

            // La réservation doit être annulée
            Reservation cancelled = reservationRepository.findById(created.getId()).orElseThrow();
            assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());
        }
    }

    @Nested
    @DisplayName("Tests de requêtes repository")
    class RepositoryQueryTests {

        @Test
        @DisplayName("Recherche par utilisateur retourne les bonnes réservations")
        @Transactional
        void testFindByUserId() {
            // Créer plusieurs réservations pour différents utilisateurs
            UUID user2 = UUID.randomUUID();

            createReservationForUser(userId, 1L);
            createReservationForUser(userId, 2L);
            createReservationForUser(user2, 3L);

            var result = reservationService.getReservationsByUserId(userId, PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("Recherche par événement retourne les bonnes réservations")
        @Transactional
        void testFindByEventId() {
            createReservationForUser(userId, eventId);
            createReservationForUser(UUID.randomUUID(), eventId);
            createReservationForUser(UUID.randomUUID(), 999L);

            var result = reservationService.getReservationsByEventId(eventId, PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("Recherche par statut retourne les bonnes réservations")
        @Transactional
        void testFindByStatus() {
            // Créer des réservations avec différents statuts
            ReservationResponseDTO pending = createReservationForUser(userId, 1L);
            ReservationResponseDTO confirmed = createReservationForUser(UUID.randomUUID(), 2L);
            reservationService.confirmReservation(confirmed.getId());

            var pendingResults = reservationService.getReservationsByStatus(
                    ReservationStatus.PENDING, PageRequest.of(0, 10));
            var confirmedResults = reservationService.getReservationsByStatus(
                    ReservationStatus.CONFIRMED, PageRequest.of(0, 10));

            assertEquals(1, pendingResults.getTotalElements());
            assertEquals(1, confirmedResults.getTotalElements());
        }

        private ReservationResponseDTO createReservationForUser(UUID user, Long event) {
            EventInfoDTO info = EventInfoDTO.builder()
                    .id(event)
                    .title("Event " + event)
                    .availableSeats(100)
                    .price(new BigDecimal("50.00"))
                    .build();
            when(eventServiceClient.getEventInfo(event)).thenReturn(info);

            ReservationCreateDTO dto = ReservationCreateDTO.builder()
                    .eventId(event)
                    .nombrePlaces(1)
                    .idempotencyKey("key-" + user + "-" + event + "-" + System.nanoTime())
                    .build();

            return reservationService.createReservation(dto, user);
        }
    }

    @Nested
    @DisplayName("Tests de gestion transactionnelle")
    class TransactionTests {

        @Test
        @DisplayName("Rollback en cas d'erreur lors de la sauvegarde")
        void testRollbackOnSaveError() {
            // Ce test vérifie que la transaction est rollback si une erreur survient
            when(eventServiceClient.reserveSeats(anyLong(), anyInt()))
                    .thenReturn(true)
                    .thenThrow(new RuntimeException("Simulated error"));

            ReservationCreateDTO createDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .build();

            // Première création réussit
            ReservationResponseDTO first = reservationService.createReservation(createDTO, userId);
            assertNotNull(first);

            // Deuxième création échoue (utilisateur différent pour éviter la duplication)
            UUID user2 = UUID.randomUUID();
            assertThrows(Exception.class,
                    () -> reservationService.createReservation(createDTO, user2));

            // Vérifier qu'une seule réservation existe
            assertEquals(1, reservationRepository.count());
        }
    }
}
