package com.gestion.events.client.service.impl;

import com.gestion.events.client.dto.*;
import com.gestion.events.client.entity.Client;
import com.gestion.events.client.exception.ClientNotFoundException;
import com.gestion.events.client.exception.EmailAlreadyExistsException;
import com.gestion.events.client.exception.ReservationServiceUnavailableException;
import com.gestion.events.client.mapper.ClientMapper;
import com.gestion.events.client.repository.ClientRepository;
import com.gestion.events.client.service.ClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implémentation du service de gestion des clients
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final RestTemplate restTemplate;

    @Value("${services.reservation.url:http://localhost:8083}")
    private String reservationServiceUrl;

    @Override
    public ClientResponseDTO registerClient(ClientRegistrationDTO registrationDTO) {
        log.info("Tentative d'inscription du client avec email: {}", registrationDTO.getEmail());

        // Vérifier si l'email existe déjà
        if (clientRepository.existsByEmail(registrationDTO.getEmail())) {
            log.warn("Email déjà utilisé: {}", registrationDTO.getEmail());
            throw new EmailAlreadyExistsException(registrationDTO.getEmail());
        }

        // Créer l'entité client
        Client client = clientMapper.toEntity(registrationDTO);
        
        // Sauvegarder le client
        Client savedClient = clientRepository.save(client);
        log.info("Client enregistré avec succès. ID: {}", savedClient.getId());

        return clientMapper.toResponseDTO(savedClient);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponseDTO getClientById(UUID id) {
        log.info("Recherche du client avec ID: {}", id);

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Client non trouvé avec ID: {}", id);
                    return new ClientNotFoundException(id);
                });

        return clientMapper.toResponseDTO(client);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponseDTO getClientByEmail(String email) {
        log.info("Recherche du client avec email: {}", email);

        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Client non trouvé avec email: {}", email);
                    return new ClientNotFoundException("email", email);
                });

        return clientMapper.toResponseDTO(client);
    }

    @Override
    public ClientResponseDTO updateClientProfile(UUID id, ClientProfileDTO profileDTO) {
        log.info("Mise à jour du profil client ID: {}", id);

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Client non trouvé pour mise à jour. ID: {}", id);
                    return new ClientNotFoundException(id);
                });

        // Vérifier si le nouvel email n'est pas déjà utilisé par un autre client
        if (profileDTO.getEmail() != null && 
            !profileDTO.getEmail().equals(client.getEmail()) &&
            clientRepository.existsByEmail(profileDTO.getEmail())) {
            log.warn("Email déjà utilisé par un autre client: {}", profileDTO.getEmail());
            throw new EmailAlreadyExistsException(profileDTO.getEmail());
        }

        // Mettre à jour les champs
        clientMapper.updateEntityFromDTO(profileDTO, client);
        
        Client updatedClient = clientRepository.save(client);
        log.info("Profil client mis à jour avec succès. ID: {}", id);

        return clientMapper.toResponseDTO(updatedClient);
    }

    @Override
    public void deleteClient(UUID id) {
        log.info("Suppression (soft) du client ID: {}", id);

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Client non trouvé pour suppression. ID: {}", id);
                    return new ClientNotFoundException(id);
                });

        // Soft delete - désactiver le client
        client.setActive(false);
        clientRepository.save(client);
        log.info("Client désactivé avec succès. ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientResponseDTO> getAllClients(Pageable pageable) {
        log.info("Récupération de tous les clients. Page: {}, Taille: {}", 
                pageable.getPageNumber(), pageable.getPageSize());

        return clientRepository.findByActiveTrue(pageable)
                .map(clientMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDTO> searchClientsByName(String name) {
        log.info("Recherche des clients par nom: {}", name);

        return clientRepository.findByNameContaining(name).stream()
                .map(clientMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return clientRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ReservationHistoryDTO> getClientReservations(
            UUID clientId, 
            String status, 
            String sortBy, 
            String sortDirection,
            int page, 
            int size) {
        
        log.info("Récupération de l'historique des réservations pour client ID: {}", clientId);

        // Vérifier que le client existe
        if (!clientRepository.existsById(clientId)) {
            log.error("Client non trouvé pour récupération des réservations. ID: {}", clientId);
            throw new ClientNotFoundException(clientId);
        }

        try {
            // Construire l'URL avec les paramètres
            String url = String.format(
                "%s/api/reservations/client/%s?page=%d&size=%d&sortBy=%s&sortDirection=%s",
                reservationServiceUrl, clientId, page, size, 
                sortBy != null ? sortBy : "reservationDate",
                sortDirection != null ? sortDirection : "desc"
            );

            if (status != null && !status.isEmpty()) {
                url += "&status=" + status;
            }

            log.debug("Appel au service réservation: {}", url);

            // Appeler le service de réservation
            @SuppressWarnings("unchecked")
            PageResponseDTO<ReservationHistoryDTO> response = restTemplate.getForObject(
                url, 
                PageResponseDTO.class
            );

            if (response != null) {
                log.info("Historique récupéré avec succès. {} réservations trouvées", 
                        response.getTotalElements());
                return response;
            }

            // Retourner une réponse vide si null
            return createEmptyPageResponse(page, size);

        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.info("Aucune réservation trouvée pour le client ID: {}", clientId);
                return createEmptyPageResponse(page, size);
            }
            log.error("Erreur HTTP lors de l'appel au service réservation: {}", e.getMessage());
            throw new ReservationServiceUnavailableException(
                "Erreur lors de la récupération des réservations", e);
        } catch (RestClientException e) {
            log.error("Service de réservation indisponible: {}", e.getMessage());
            throw new ReservationServiceUnavailableException(
                "Le service de réservation est temporairement indisponible. Veuillez réessayer plus tard.", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponseDTO getCurrentClientProfile(String email) {
        log.info("Récupération du profil du client connecté: {}", email);
        return getClientByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClientResponseDTO> searchClients(String search, Pageable pageable) {
        log.info("Recherche de clients avec terme: {}", search);

        if (search == null || search.trim().isEmpty()) {
            return getAllClients(pageable);
        }

        return clientRepository.searchClients(search.trim(), pageable)
                .map(clientMapper::toResponseDTO);
    }

    /**
     * Crée une réponse de page vide
     */
    private PageResponseDTO<ReservationHistoryDTO> createEmptyPageResponse(int page, int size) {
        return PageResponseDTO.<ReservationHistoryDTO>builder()
                .content(new ArrayList<>())
                .page(page)
                .size(size)
                .totalElements(0)
                .totalPages(0)
                .first(true)
                .last(true)
                .build();
    }
}
