package com.gestion.events.client.controller;

import com.gestion.events.client.dto.*;
import com.gestion.events.client.service.ClientService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des clients
 */
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Clients", description = "API de gestion des clients")
@SecurityRequirement(name = "bearerAuth")
public class ClientController {

    private final ClientService clientService;

    /**
     * Enregistre un nouveau client
     */
    @PostMapping("/register")
    @Operation(summary = "Enregistrer un nouveau client", 
               description = "Crée un nouveau profil client dans le système")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Client créé avec succès",
                     content = @Content(schema = @Schema(implementation = ClientResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    })
    public ResponseEntity<ClientResponseDTO> registerClient(
            @Valid @RequestBody ClientRegistrationDTO registrationDTO) {
        log.info("POST /api/clients/register - Inscription nouveau client");
        ClientResponseDTO response = clientService.registerClient(registrationDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Récupère le profil du client connecté
     */
    @GetMapping("/profile")
    @Operation(summary = "Obtenir le profil du client connecté",
               description = "Retourne les informations du profil de l'utilisateur authentifié")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Profil récupéré avec succès"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "404", description = "Client non trouvé")
    })
    public ResponseEntity<ClientResponseDTO> getCurrentProfile() {
        log.info("GET /api/clients/profile - Récupération du profil connecté");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        try {
            ClientResponseDTO response = clientService.getCurrentClientProfile(email);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Si le client n'existe pas dans la base clients, on crée un profil basique
            log.info("Client non trouvé dans la base, création d'un profil basique pour: {}", email);
            ClientResponseDTO basicProfile = ClientResponseDTO.builder()
                    .email(email)
                    .firstName("Utilisateur")
                    .lastName("Authentifié")
                    .fullName("Utilisateur Authentifié")
                    .active(true)
                    .build();
            return ResponseEntity.ok(basicProfile);
        }
    }

    /**
     * Met à jour le profil du client connecté
     */
    @PutMapping("/profile")
    @Operation(summary = "Mettre à jour le profil du client connecté",
               description = "Met à jour les informations du profil de l'utilisateur authentifié")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Profil mis à jour avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "404", description = "Client non trouvé"),
        @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    })
    public ResponseEntity<ClientResponseDTO> updateCurrentProfile(
            @Valid @RequestBody ClientProfileDTO profileDTO) {
        log.info("PUT /api/clients/profile - Mise à jour du profil");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        ClientResponseDTO currentClient = clientService.getClientByEmail(email);
        ClientResponseDTO response = clientService.updateClientProfile(currentClient.getId(), profileDTO);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère un client par son ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un client par ID",
               description = "Retourne les informations d'un client spécifique")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Client trouvé"),
        @ApiResponse(responseCode = "404", description = "Client non trouvé")
    })
    public ResponseEntity<ClientResponseDTO> getClientById(
            @Parameter(description = "ID du client") @PathVariable UUID id) {
        log.info("GET /api/clients/{} - Récupération client par ID", id);
        ClientResponseDTO response = clientService.getClientById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Met à jour un client par son ID
     */
    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un client",
               description = "Met à jour les informations d'un client spécifique")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Client mis à jour"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Client non trouvé"),
        @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    })
    public ResponseEntity<ClientResponseDTO> updateClient(
            @Parameter(description = "ID du client") @PathVariable UUID id,
            @Valid @RequestBody ClientProfileDTO profileDTO) {
        log.info("PUT /api/clients/{} - Mise à jour client", id);
        ClientResponseDTO response = clientService.updateClientProfile(id, profileDTO);
        return ResponseEntity.ok(response);
    }

    /**
     * Supprime un client (soft delete)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un client",
               description = "Désactive un client (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Client supprimé"),
        @ApiResponse(responseCode = "404", description = "Client non trouvé")
    })
    public ResponseEntity<Void> deleteClient(
            @Parameter(description = "ID du client") @PathVariable UUID id) {
        log.info("DELETE /api/clients/{} - Suppression client", id);
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Liste tous les clients (paginé)
     */
    @GetMapping
    @Operation(summary = "Lister tous les clients",
               description = "Retourne une liste paginée des clients actifs")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste des clients")
    })
    public ResponseEntity<Page<ClientResponseDTO>> getAllClients(
            @Parameter(description = "Numéro de page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Champ de tri") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "desc") String sortDirection,
            @Parameter(description = "Terme de recherche") @RequestParam(required = false) String search) {
        
        log.info("GET /api/clients - Liste des clients. Page: {}, Size: {}, Search: {}", page, size, search);
        
        Sort sort = sortDirection.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<ClientResponseDTO> response;
        if (search != null && !search.trim().isEmpty()) {
            response = clientService.searchClients(search, pageable);
        } else {
            response = clientService.getAllClients(pageable);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Recherche des clients par nom
     */
    @GetMapping("/search")
    @Operation(summary = "Rechercher des clients",
               description = "Recherche des clients par nom ou prénom")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Résultats de recherche")
    })
    public ResponseEntity<List<ClientResponseDTO>> searchClients(
            @Parameter(description = "Terme de recherche") @RequestParam String name) {
        log.info("GET /api/clients/search?name={} - Recherche clients", name);
        List<ClientResponseDTO> response = clientService.searchClientsByName(name);
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère l'historique des réservations d'un client
     */
    @GetMapping("/{id}/reservations")
    @Operation(summary = "Obtenir l'historique des réservations",
               description = "Retourne l'historique paginé des réservations d'un client")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Historique des réservations"),
        @ApiResponse(responseCode = "404", description = "Client non trouvé"),
        @ApiResponse(responseCode = "503", description = "Service de réservation indisponible")
    })
    public ResponseEntity<PageResponseDTO<ReservationHistoryDTO>> getClientReservations(
            @Parameter(description = "ID du client") @PathVariable UUID id,
            @Parameter(description = "Filtre par statut") @RequestParam(required = false) String status,
            @Parameter(description = "Champ de tri") @RequestParam(defaultValue = "reservationDate") String sortBy,
            @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "desc") String sortDirection,
            @Parameter(description = "Numéro de page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page") @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/clients/{}/reservations - Historique des réservations", id);
        
        PageResponseDTO<ReservationHistoryDTO> response = clientService.getClientReservations(
                id, status, sortBy, sortDirection, page, size);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Vérifie si un email existe
     */
    @GetMapping("/check-email")
    @Operation(summary = "Vérifier si un email existe",
               description = "Vérifie si un email est déjà utilisé")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Résultat de la vérification")
    })
    public ResponseEntity<Boolean> checkEmailExists(
            @Parameter(description = "Email à vérifier") @RequestParam String email) {
        log.info("GET /api/clients/check-email?email={} - Vérification email", email);
        boolean exists = clientService.emailExists(email);
        return ResponseEntity.ok(exists);
    }
}
