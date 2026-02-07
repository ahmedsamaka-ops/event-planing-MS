package com.gestion.events.reservation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.events.reservation.dto.*;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.exception.*;
import com.gestion.events.reservation.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests unitaires pour le ReservationController.
 * Vérifie les endpoints REST, la validation, la sécurité et les codes HTTP.
 */
@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID reservationId;
    private UUID userId;
    private Long eventId;
    private ReservationResponseDTO responseDTO;
    private ReservationCreateDTO createDTO;
    private ReservationUpdateDTO updateDTO;
    private PageResponseDTO<ReservationResponseDTO> pageResponse;

    @BeforeEach
    void setUp() {
        reservationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        eventId = 1L;

        responseDTO = ReservationResponseDTO.builder()
                .id(reservationId)
                .userId(userId)
                .eventId(eventId)
                .nombrePlaces(2)
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("100.00"))
                .dateReservation(LocalDateTime.now())
                .modifiable(true)
                .cancellable(true)
                .build();

        createDTO = ReservationCreateDTO.builder()
                .eventId(eventId)
                .nombrePlaces(2)
                .build();

        updateDTO = ReservationUpdateDTO.builder()
                .nombrePlaces(4)
                .build();

        pageResponse = PageResponseDTO.<ReservationResponseDTO>builder()
                .content(List.of(responseDTO))
                .pageNumber(0)
                .pageSize(10)
                .totalElements(1)
                .totalPages(1)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }

    // ==================== TESTS DE CRÉATION ====================

    @Nested
    @DisplayName("POST /api/reservations - Création")
    class CreateReservationTests {

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Création réussie retourne 201 Created")
        void createReservation_Success_Returns201() throws Exception {
            when(reservationService.createReservation(any(ReservationCreateDTO.class), any(UUID.class)))
                    .thenReturn(responseDTO);

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createDTO)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(reservationId.toString()))
                    .andExpect(jsonPath("$.eventId").value(eventId))
                    .andExpect(jsonPath("$.nombrePlaces").value(2))
                    .andExpect(jsonPath("$.status").value("PENDING"));

            verify(reservationService).createReservation(any(ReservationCreateDTO.class), any(UUID.class));
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Création avec données invalides retourne 400 Bad Request")
        void createReservation_InvalidData_Returns400() throws Exception {
            ReservationCreateDTO invalidDTO = ReservationCreateDTO.builder()
                    .eventId(null) // eventId obligatoire
                    .nombrePlaces(0) // minimum 1
                    .build();

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDTO)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Création avec places insuffisantes retourne 409 Conflict")
        void createReservation_InsufficientSeats_Returns409() throws Exception {
            when(reservationService.createReservation(any(ReservationCreateDTO.class), any(UUID.class)))
                    .thenThrow(new InsufficientSeatsException(10, 5));

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createDTO)))
                    .andExpect(status().isConflict());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Création avec réservation dupliquée retourne 409 Conflict")
        void createReservation_Duplicate_Returns409() throws Exception {
            when(reservationService.createReservation(any(ReservationCreateDTO.class), any(UUID.class)))
                    .thenThrow(new DuplicateReservationException("Réservation existante"));

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createDTO)))
                    .andExpect(status().isConflict());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Création avec service indisponible retourne 503")
        void createReservation_ServiceUnavailable_Returns503() throws Exception {
            when(reservationService.createReservation(any(ReservationCreateDTO.class), any(UUID.class)))
                    .thenThrow(new EventServiceUnavailableException("Service down"));

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createDTO)))
                    .andExpect(status().isServiceUnavailable());
        }

        @Test
        @DisplayName("Création sans authentification retourne 401/403")
        void createReservation_Unauthenticated_Returns401() throws Exception {
            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createDTO)))
                    .andExpect(status().is4xxClientError());
        }
    }

    // ==================== TESTS DE LECTURE ====================

    @Nested
    @DisplayName("GET /api/reservations/{id} - Détails")
    class GetReservationTests {

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Lecture réussie retourne 200 OK")
        void getReservation_Success_Returns200() throws Exception {
            when(reservationService.getReservationById(reservationId)).thenReturn(responseDTO);

            mockMvc.perform(get("/api/reservations/{id}", reservationId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(reservationId.toString()))
                    .andExpect(jsonPath("$.status").value("PENDING"));
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Réservation non trouvée retourne 404 Not Found")
        void getReservation_NotFound_Returns404() throws Exception {
            when(reservationService.getReservationById(reservationId))
                    .thenThrow(new ReservationNotFoundException(reservationId));

            mockMvc.perform(get("/api/reservations/{id}", reservationId))
                    .andExpect(status().isNotFound());
        }
    }

    // ==================== TESTS PAR UTILISATEUR ====================

    @Nested
    @DisplayName("GET /api/reservations/user/{userId} - Par utilisateur")
    class GetByUserTests {

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Liste par utilisateur retourne 200 OK")
        void getByUser_Success_Returns200() throws Exception {
            when(reservationService.getReservationsByUserId(eq(userId), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/user/{userId}", userId)
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].id").value(reservationId.toString()))
                    .andExpect(jsonPath("$.totalElements").value(1));
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Liste avec pagination personnalisée")
        void getByUser_CustomPagination_Success() throws Exception {
            when(reservationService.getReservationsByUserId(eq(userId), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/user/{userId}", userId)
                            .param("page", "2")
                            .param("size", "5")
                            .param("sortBy", "dateReservation")
                            .param("sortDir", "asc"))
                    .andExpect(status().isOk());
        }
    }

    // ==================== TESTS PAR ÉVÉNEMENT ====================

    @Nested
    @DisplayName("GET /api/reservations/event/{eventId} - Par événement")
    class GetByEventTests {

        @Test
        @WithMockUser(roles = "EVENT_MANAGER")
        @DisplayName("Liste par événement retourne 200 OK")
        void getByEvent_Success_Returns200() throws Exception {
            when(reservationService.getReservationsByEventId(eq(eventId), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/event/{eventId}", eventId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.totalElements").value(1));
        }
    }

    // ==================== TESTS DE MODIFICATION ====================

    @Nested
    @DisplayName("PUT /api/reservations/{id} - Modification")
    class UpdateReservationTests {

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Modification réussie retourne 200 OK")
        void updateReservation_Success_Returns200() throws Exception {
            responseDTO.setNombrePlaces(4);
            when(reservationService.updateReservation(eq(reservationId), any(ReservationUpdateDTO.class), any(UUID.class)))
                    .thenReturn(responseDTO);

            mockMvc.perform(put("/api/reservations/{id}", reservationId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nombrePlaces").value(4));
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Modification non autorisée retourne 400 Bad Request")
        void updateReservation_NotModifiable_Returns400() throws Exception {
            when(reservationService.updateReservation(eq(reservationId), any(ReservationUpdateDTO.class), any(UUID.class)))
                    .thenThrow(new ReservationNotModifiableException("Réservation non modifiable"));

            mockMvc.perform(put("/api/reservations/{id}", reservationId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Modification avec places insuffisantes retourne 409")
        void updateReservation_InsufficientSeats_Returns409() throws Exception {
            when(reservationService.updateReservation(eq(reservationId), any(ReservationUpdateDTO.class), any(UUID.class)))
                    .thenThrow(new InsufficientSeatsException("Pas assez de places"));

            mockMvc.perform(put("/api/reservations/{id}", reservationId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isConflict());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Modification réservation non trouvée retourne 404")
        void updateReservation_NotFound_Returns404() throws Exception {
            when(reservationService.updateReservation(eq(reservationId), any(ReservationUpdateDTO.class), any(UUID.class)))
                    .thenThrow(new ReservationNotFoundException(reservationId));

            mockMvc.perform(put("/api/reservations/{id}", reservationId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isNotFound());
        }
    }

    // ==================== TESTS D'ANNULATION ====================

    @Nested
    @DisplayName("DELETE /api/reservations/{id} - Annulation")
    class CancelReservationTests {

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Annulation réussie retourne 204 No Content")
        void cancelReservation_Success_Returns204() throws Exception {
            doNothing().when(reservationService).cancelReservation(eq(reservationId), any(UUID.class), anyString());

            mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                            .with(csrf())
                            .param("reason", "Test annulation"))
                    .andExpect(status().isNoContent());

            verify(reservationService).cancelReservation(eq(reservationId), any(UUID.class), eq("Test annulation"));
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Annulation sans raison réussie")
        void cancelReservation_NoReason_Success() throws Exception {
            doNothing().when(reservationService).cancelReservation(eq(reservationId), any(UUID.class), isNull());

            mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                            .with(csrf()))
                    .andExpect(status().isNoContent());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Annulation non autorisée retourne 400")
        void cancelReservation_NotCancellable_Returns400() throws Exception {
            doThrow(new ReservationNotModifiableException("Annulation impossible"))
                    .when(reservationService).cancelReservation(eq(reservationId), any(UUID.class), any());

            mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                            .with(csrf()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Annulation réservation non trouvée retourne 404")
        void cancelReservation_NotFound_Returns404() throws Exception {
            doThrow(new ReservationNotFoundException(reservationId))
                    .when(reservationService).cancelReservation(eq(reservationId), any(UUID.class), any());

            mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                            .with(csrf()))
                    .andExpect(status().isNotFound());
        }
    }

    // ==================== TESTS DE CONFIRMATION ====================

    @Nested
    @DisplayName("POST /api/reservations/{id}/confirm - Confirmation")
    class ConfirmReservationTests {

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Confirmation réussie retourne 200 OK")
        void confirmReservation_Success_Returns200() throws Exception {
            responseDTO.setStatus(ReservationStatus.CONFIRMED);
            when(reservationService.confirmReservation(reservationId)).thenReturn(responseDTO);

            mockMvc.perform(post("/api/reservations/{id}/confirm", reservationId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CONFIRMED"));
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Confirmation non autorisée retourne 400")
        void confirmReservation_NotAllowed_Returns400() throws Exception {
            when(reservationService.confirmReservation(reservationId))
                    .thenThrow(new ReservationNotModifiableException("Déjà confirmée"));

            mockMvc.perform(post("/api/reservations/{id}/confirm", reservationId)
                            .with(csrf()))
                    .andExpect(status().isBadRequest());
        }
    }

    // ==================== TESTS DE RECHERCHE ====================

    @Nested
    @DisplayName("GET /api/reservations/search - Recherche")
    class SearchReservationsTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Recherche avec tous les critères retourne 200")
        void search_AllCriteria_Returns200() throws Exception {
            when(reservationService.searchReservations(any(), any(), any(), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/search")
                            .param("userId", userId.toString())
                            .param("eventId", eventId.toString())
                            .param("status", "PENDING"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Recherche sans critères retourne 200")
        void search_NoCriteria_Returns200() throws Exception {
            when(reservationService.searchReservations(isNull(), isNull(), isNull(), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/search"))
                    .andExpect(status().isOk());
        }
    }

    // ==================== TESTS PAR STATUT ====================

    @Nested
    @DisplayName("GET /api/reservations/status/{status} - Par statut")
    class GetByStatusTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Liste par statut PENDING retourne 200")
        void getByStatus_Pending_Returns200() throws Exception {
            when(reservationService.getReservationsByStatus(eq(ReservationStatus.PENDING), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/status/{status}", "PENDING"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].status").value("PENDING"));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Liste par statut CONFIRMED retourne 200")
        void getByStatus_Confirmed_Returns200() throws Exception {
            responseDTO.setStatus(ReservationStatus.CONFIRMED);
            pageResponse = PageResponseDTO.<ReservationResponseDTO>builder()
                    .content(List.of(responseDTO))
                    .totalElements(1)
                    .build();

            when(reservationService.getReservationsByStatus(eq(ReservationStatus.CONFIRMED), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/status/{status}", "CONFIRMED"))
                    .andExpect(status().isOk());
        }
    }

    // ==================== TESTS MES RÉSERVATIONS ====================

    @Nested
    @DisplayName("GET /api/reservations/my-reservations - Mes réservations")
    class GetMyReservationsTests {

        @Test
        @WithMockUser(username = "testuser", roles = "CLIENT")
        @DisplayName("Mes réservations retourne 200")
        void getMyReservations_Success_Returns200() throws Exception {
            when(reservationService.getReservationsByUserId(any(UUID.class), any(Pageable.class)))
                    .thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/my-reservations"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }
    }

    // ==================== TESTS STATISTIQUES ====================

    @Nested
    @DisplayName("Endpoints de statistiques")
    class StatisticsTests {

        @Test
        @WithMockUser(roles = "EVENT_MANAGER")
        @DisplayName("Comptage réservations confirmées retourne 200")
        void countConfirmed_Returns200() throws Exception {
            when(reservationService.countConfirmedReservations(eventId)).thenReturn(25L);

            mockMvc.perform(get("/api/reservations/count/event/{eventId}", eventId))
                    .andExpect(status().isOk())
                    .andExpect(content().string("25"));
        }

        @Test
        @WithMockUser(roles = "EVENT_MANAGER")
        @DisplayName("Statistiques par jour retourne 200")
        void getStats_Returns200() throws Exception {
            Map<LocalDate, Long> stats = Map.of(
                    LocalDate.now(), 10L,
                    LocalDate.now().minusDays(1), 5L
            );
            when(reservationService.getReservationStats(eventId)).thenReturn(stats);

            mockMvc.perform(get("/api/reservations/stats/event/{eventId}", eventId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isMap());
        }
    }

    // ==================== TESTS DE SÉCURITÉ ====================

    @Nested
    @DisplayName("Tests de sécurité par rôle")
    class SecurityTests {

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("CLIENT peut créer une réservation")
        void client_CanCreate() throws Exception {
            when(reservationService.createReservation(any(), any())).thenReturn(responseDTO);

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createDTO)))
                    .andExpect(status().isCreated());
        }

        @Test
        @WithMockUser(roles = "EVENT_MANAGER")
        @DisplayName("EVENT_MANAGER peut voir les réservations par événement")
        void eventManager_CanViewByEvent() throws Exception {
            when(reservationService.getReservationsByEventId(any(), any())).thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/event/{eventId}", eventId))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("ADMIN peut rechercher toutes les réservations")
        void admin_CanSearch() throws Exception {
            when(reservationService.searchReservations(any(), any(), any(), any())).thenReturn(pageResponse);

            mockMvc.perform(get("/api/reservations/search"))
                    .andExpect(status().isOk());
        }
    }

    // ==================== TESTS DE VALIDATION ====================

    @Nested
    @DisplayName("Tests de validation des données")
    class ValidationTests {

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Nombre de places négatif retourne 400")
        void validation_NegativePlaces_Returns400() throws Exception {
            ReservationCreateDTO invalidDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(-1)
                    .build();

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDTO)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Nombre de places > 100 retourne 400")
        void validation_TooManyPlaces_Returns400() throws Exception {
            ReservationCreateDTO invalidDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(150)
                    .build();

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDTO)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(roles = "CLIENT")
        @DisplayName("Prix unitaire négatif retourne 400")
        void validation_NegativePrice_Returns400() throws Exception {
            ReservationCreateDTO invalidDTO = ReservationCreateDTO.builder()
                    .eventId(eventId)
                    .nombrePlaces(2)
                    .prixUnitaire(new BigDecimal("-10.00"))
                    .build();

            mockMvc.perform(post("/api/reservations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDTO)))
                    .andExpect(status().isBadRequest());
        }
    }
}
