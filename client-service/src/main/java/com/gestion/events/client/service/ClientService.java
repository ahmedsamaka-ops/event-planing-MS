package com.gestion.events.client.service;

import com.gestion.events.client.dto.*;
import com.gestion.events.client.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Interface du service de gestion des clients
 */
public interface ClientService {

    /**
     * Enregistre un nouveau client
     */
    ClientResponseDTO registerClient(ClientRegistrationDTO registrationDTO);

    /**
     * Crée un client à partir d'un événement d'inscription utilisateur
     */
    void createClientFromUser(UserRegisteredEvent event);

    /**
     * Récupère un client par son ID
     */
    ClientResponseDTO getClientById(UUID id);

    /**
     * Récupère un client par son email
     */
    ClientResponseDTO getClientByEmail(String email);

    /**
     * Met à jour le profil d'un client
     */
    ClientResponseDTO updateClientProfile(UUID id, ClientProfileDTO profileDTO);

    /**
     * Supprime un client (soft delete)
     */
    void deleteClient(UUID id);

    /**
     * Récupère tous les clients (paginé)
     */
    Page<ClientResponseDTO> getAllClients(Pageable pageable);

    /**
     * Recherche des clients par nom
     */
    List<ClientResponseDTO> searchClientsByName(String name);

    /**
     * Vérifie si un email existe
     */
    boolean emailExists(String email);

    /**
     * Récupère l'historique des réservations d'un client
     */
    PageResponseDTO<ReservationHistoryDTO> getClientReservations(
            UUID clientId,
            String status,
            String sortBy,
            String sortDirection,
            int page,
            int size);

    /**
     * Récupère le profil du client connecté
     */
    ClientResponseDTO getCurrentClientProfile(String email);

    /**
     * Recherche paginée des clients
     */
    Page<ClientResponseDTO> searchClients(String search, Pageable pageable);
}
