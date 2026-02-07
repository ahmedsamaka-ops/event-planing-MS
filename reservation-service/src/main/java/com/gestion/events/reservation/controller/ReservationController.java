package com.gestion.events.reservation.controller;

import com.gestion.events.reservation.dto.*;
import com.gestion.events.reservation.entity.ReservationStatus;
import com.gestion.events.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des réservations.
 */
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Réservations", description = "API de gestion des réservations")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {

        private final ReservationService reservationService;

        @PostMapping
        @Operation(summary = "Créer une réservation", description = "Crée une nouvelle réservation pour l'utilisateur connecté")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Réservation créée avec succès", content = @Content(schema = @Schema(implementation = ReservationResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Données invalides"),
                        @ApiResponse(responseCode = "409", description = "Conflit (places insuffisantes ou réservation existante)"),
                        @ApiResponse(responseCode = "503", description = "Service événements indisponible")
        })
        public ResponseEntity<ReservationResponseDTO> createReservation(
                        @Valid @RequestBody ReservationCreateDTO dto) {

                UUID userId = getCurrentUserId();
                log.info("Création d'une réservation par l'utilisateur {}", userId);

                ReservationResponseDTO response = reservationService.createReservation(dto, userId);
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        @GetMapping("/{id}")
        @Operation(summary = "Obtenir une réservation", description = "Récupère les détails d'une réservation par son ID")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
                        @ApiResponse(responseCode = "404", description = "Réservation non trouvée")
        })
        public ResponseEntity<ReservationResponseDTO> getReservation(
                        @Parameter(description = "ID de la réservation") @PathVariable UUID id) {

                log.debug("Récupération de la réservation {}", id);
                ReservationResponseDTO response = reservationService.getReservationById(id);
                return ResponseEntity.ok(response);
        }

        @GetMapping("/user/{userId}")
        @Operation(summary = "Réservations par utilisateur", description = "Liste les réservations d'un utilisateur")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Liste des réservations")
        })
        public ResponseEntity<PageResponseDTO<ReservationResponseDTO>> getReservationsByUser(
                        @Parameter(description = "ID de l'utilisateur") @PathVariable UUID userId,
                        @Parameter(description = "Numéro de page") @RequestParam(defaultValue = "0") int page,
                        @Parameter(description = "Taille de page") @RequestParam(defaultValue = "10") int size,
                        @Parameter(description = "Champ de tri") @RequestParam(defaultValue = "createdAt") String sortBy,
                        @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "desc") String sortDir) {

                log.debug("Récupération des réservations pour l'utilisateur {}", userId);

                Pageable pageable = createPageable(page, size, sortBy, sortDir);
                PageResponseDTO<ReservationResponseDTO> response = reservationService.getReservationsByUserId(userId,
                                pageable);

                return ResponseEntity.ok(response);
        }

        @GetMapping("/my-reservations")
        @Operation(summary = "Mes réservations", description = "Liste les réservations de l'utilisateur connecté")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Liste des réservations")
        })
        public ResponseEntity<PageResponseDTO<ReservationResponseDTO>> getMyReservations(
                        @Parameter(description = "Numéro de page") @RequestParam(defaultValue = "0") int page,
                        @Parameter(description = "Taille de page") @RequestParam(defaultValue = "10") int size,
                        @Parameter(description = "Champ de tri") @RequestParam(defaultValue = "createdAt") String sortBy,
                        @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "desc") String sortDir) {

                UUID userId = getCurrentUserId();
                log.debug("Récupération des réservations pour l'utilisateur connecté {}", userId);

                Pageable pageable = createPageable(page, size, sortBy, sortDir);
                PageResponseDTO<ReservationResponseDTO> response = reservationService.getReservationsByUserId(userId,
                                pageable);

                return ResponseEntity.ok(response);
        }

        @GetMapping("/event/{eventId}")
        @Operation(summary = "Réservations par événement", description = "Liste les réservations pour un événement")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Liste des réservations")
        })
        public ResponseEntity<PageResponseDTO<ReservationResponseDTO>> getReservationsByEvent(
                        @Parameter(description = "ID de l'événement") @PathVariable Long eventId,
                        @Parameter(description = "Numéro de page") @RequestParam(defaultValue = "0") int page,
                        @Parameter(description = "Taille de page") @RequestParam(defaultValue = "10") int size,
                        @Parameter(description = "Champ de tri") @RequestParam(defaultValue = "createdAt") String sortBy,
                        @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "desc") String sortDir) {

                log.debug("Récupération des réservations pour l'événement {}", eventId);

                Pageable pageable = createPageable(page, size, sortBy, sortDir);
                PageResponseDTO<ReservationResponseDTO> response = reservationService.getReservationsByEventId(eventId,
                                pageable);

                return ResponseEntity.ok(response);
        }

        @PutMapping("/{id}")
        @Operation(summary = "Modifier une réservation", description = "Met à jour une réservation existante")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Réservation mise à jour"),
                        @ApiResponse(responseCode = "400", description = "Modification non autorisée"),
                        @ApiResponse(responseCode = "404", description = "Réservation non trouvée"),
                        @ApiResponse(responseCode = "409", description = "Places insuffisantes")
        })
        public ResponseEntity<ReservationResponseDTO> updateReservation(
                        @Parameter(description = "ID de la réservation") @PathVariable UUID id,
                        @Valid @RequestBody ReservationUpdateDTO dto) {

                UUID userId = getCurrentUserId();
                log.info("Mise à jour de la réservation {} par l'utilisateur {}", id, userId);

                ReservationResponseDTO response = reservationService.updateReservation(id, dto, userId);
                return ResponseEntity.ok(response);
        }

        @DeleteMapping("/{id}")
        @Operation(summary = "Annuler une réservation", description = "Annule une réservation existante")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Réservation annulée"),
                        @ApiResponse(responseCode = "400", description = "Annulation non autorisée"),
                        @ApiResponse(responseCode = "404", description = "Réservation non trouvée")
        })
        public ResponseEntity<Void> cancelReservation(
                        @Parameter(description = "ID de la réservation") @PathVariable UUID id,
                        @Parameter(description = "Raison de l'annulation") @RequestParam(required = false) String reason) {

                UUID userId = getCurrentUserId();
                log.info("Annulation de la réservation {} par l'utilisateur {}", id, userId);

                reservationService.cancelReservation(id, userId, reason);
                return ResponseEntity.noContent().build();
        }

        @PostMapping("/{id}/confirm")
        @Operation(summary = "Confirmer une réservation", description = "Confirme une réservation en attente")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Réservation confirmée"),
                        @ApiResponse(responseCode = "400", description = "Confirmation non autorisée"),
                        @ApiResponse(responseCode = "404", description = "Réservation non trouvée")
        })
        public ResponseEntity<ReservationResponseDTO> confirmReservation(
                        @Parameter(description = "ID de la réservation") @PathVariable UUID id) {

                log.info("Confirmation de la réservation {}", id);

                ReservationResponseDTO response = reservationService.confirmReservation(id);
                return ResponseEntity.ok(response);
        }

        @GetMapping("/search")
        @Operation(summary = "Rechercher des réservations", description = "Recherche avancée de réservations")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Résultats de la recherche")
        })
        public ResponseEntity<PageResponseDTO<ReservationResponseDTO>> searchReservations(
                        @Parameter(description = "ID utilisateur") @RequestParam(required = false) UUID userId,
                        @Parameter(description = "ID événement") @RequestParam(required = false) Long eventId,
                        @Parameter(description = "Statut") @RequestParam(required = false) ReservationStatus status,
                        @Parameter(description = "Numéro de page") @RequestParam(defaultValue = "0") int page,
                        @Parameter(description = "Taille de page") @RequestParam(defaultValue = "10") int size,
                        @Parameter(description = "Champ de tri") @RequestParam(defaultValue = "createdAt") String sortBy,
                        @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "desc") String sortDir) {

                log.debug("Recherche de réservations avec userId={}, eventId={}, status={}", userId, eventId, status);

                Pageable pageable = createPageable(page, size, sortBy, sortDir);
                PageResponseDTO<ReservationResponseDTO> response = reservationService.searchReservations(
                                userId, eventId, status, pageable);

                return ResponseEntity.ok(response);
        }

        @GetMapping("/status/{status}")
        @Operation(summary = "Réservations par statut", description = "Liste les réservations par statut")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Liste des réservations")
        })
        public ResponseEntity<PageResponseDTO<ReservationResponseDTO>> getReservationsByStatus(
                        @Parameter(description = "Statut recherché") @PathVariable ReservationStatus status,
                        @Parameter(description = "Numéro de page") @RequestParam(defaultValue = "0") int page,
                        @Parameter(description = "Taille de page") @RequestParam(defaultValue = "10") int size,
                        @Parameter(description = "Champ de tri") @RequestParam(defaultValue = "createdAt") String sortBy,
                        @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "desc") String sortDir) {

                log.debug("Récupération des réservations avec le statut {}", status);

                Pageable pageable = createPageable(page, size, sortBy, sortDir);
                PageResponseDTO<ReservationResponseDTO> response = reservationService.getReservationsByStatus(status,
                                pageable);

                return ResponseEntity.ok(response);
        }

        /**
         * Récupère l'ID de l'utilisateur connecté depuis le contexte de sécurité.
         * Note: Dans une implémentation réelle, l'ID serait extrait du JWT.
         */
        private UUID getCurrentUserId() {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication != null && authentication.getPrincipal() != null) {
                        // Dans une implémentation réelle, extraire l'UUID du JWT
                        // Pour l'instant, on génère un UUID basé sur le nom d'utilisateur
                        String username = authentication.getName();
                        return UUID.nameUUIDFromBytes(username.getBytes());
                }
                throw new IllegalStateException("Utilisateur non authentifié");
        }

        /**
         * Crée un objet Pageable à partir des paramètres de pagination.
         */
        private Pageable createPageable(int page, int size, String sortBy, String sortDir) {
                Sort sort = sortDir.equalsIgnoreCase("asc")
                                ? Sort.by(sortBy).ascending()
                                : Sort.by(sortBy).descending();
                return PageRequest.of(page, size, sort);
        }

        @GetMapping("/count/event/{eventId}")
        @Operation(summary = "Nombre de réservations confirmées", description = "Compte le nombre de réservations confirmées pour un événement")
        public ResponseEntity<Long> countConfirmedReservations(@PathVariable Long eventId) {
                log.debug("Comptage des réservations confirmées pour l'événement {}", eventId);
                return ResponseEntity.ok(reservationService.countConfirmedReservations(eventId));
        }

        @GetMapping("/stats/event/{eventId}")
        @Operation(summary = "Statistiques de réservation", description = "Récupère les statistiques de réservation par jour pour un événement")
        public ResponseEntity<java.util.Map<java.time.LocalDate, Long>> getReservationStats(
                        @PathVariable Long eventId) {
                log.debug("Récupération des statistiques pour l'événement {}", eventId);
                return ResponseEntity.ok(reservationService.getReservationStats(eventId));
        }
}
