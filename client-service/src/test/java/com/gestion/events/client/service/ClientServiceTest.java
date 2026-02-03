package com.gestion.events.client.service;

import com.gestion.events.client.dto.ClientProfileDTO;
import com.gestion.events.client.dto.ClientRegistrationDTO;
import com.gestion.events.client.dto.ClientResponseDTO;
import com.gestion.events.client.entity.Client;
import com.gestion.events.client.entity.ClientRole;
import com.gestion.events.client.exception.ClientNotFoundException;
import com.gestion.events.client.exception.EmailAlreadyExistsException;
import com.gestion.events.client.mapper.ClientMapper;
import com.gestion.events.client.repository.ClientRepository;
import com.gestion.events.client.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour le ClientService
 */
@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Spy
    private ClientMapper clientMapper = new ClientMapper();

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client testClient;
    private UUID clientId;

    @BeforeEach
    void setUp() {
        clientId = UUID.randomUUID();
        testClient = Client.builder()
                .id(clientId)
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean.dupont@example.com")
                .phone("0123456789")
                .address("123 Rue de Paris")
                .role(ClientRole.CLIENT)
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Devrait enregistrer un nouveau client avec succès")
    void shouldRegisterClientSuccessfully() {
        // Given
        ClientRegistrationDTO registrationDTO = ClientRegistrationDTO.builder()
                .firstName("Marie")
                .lastName("Martin")
                .email("marie@example.com")
                .phone("0987654321")
                .build();

        when(clientRepository.existsByEmail("marie@example.com")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> {
            Client saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        // When
        ClientResponseDTO result = clientService.registerClient(registrationDTO);

        // Then
        assertNotNull(result);
        assertEquals("Marie", result.getFirstName());
        assertEquals("Martin", result.getLastName());
        verify(clientRepository).existsByEmail("marie@example.com");
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    @DisplayName("Devrait lever EmailAlreadyExistsException si l'email existe")
    void shouldThrowExceptionWhenEmailExists() {
        // Given
        ClientRegistrationDTO registrationDTO = ClientRegistrationDTO.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean.dupont@example.com")
                .build();

        when(clientRepository.existsByEmail("jean.dupont@example.com")).thenReturn(true);

        // When & Then
        assertThrows(EmailAlreadyExistsException.class, () -> {
            clientService.registerClient(registrationDTO);
        });

        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("Devrait retourner le client par ID")
    void shouldGetClientById() {
        // Given
        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));

        // When
        ClientResponseDTO result = clientService.getClientById(clientId);

        // Then
        assertNotNull(result);
        assertEquals(clientId, result.getId());
        assertEquals("Jean", result.getFirstName());
        verify(clientRepository).findById(clientId);
    }

    @Test
    @DisplayName("Devrait lever ClientNotFoundException si le client n'existe pas")
    void shouldThrowExceptionWhenClientNotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(clientRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ClientNotFoundException.class, () -> {
            clientService.getClientById(nonExistentId);
        });
    }

    @Test
    @DisplayName("Devrait retourner le client par email")
    void shouldGetClientByEmail() {
        // Given
        when(clientRepository.findByEmail("jean.dupont@example.com"))
                .thenReturn(Optional.of(testClient));

        // When
        ClientResponseDTO result = clientService.getClientByEmail("jean.dupont@example.com");

        // Then
        assertNotNull(result);
        assertEquals("jean.dupont@example.com", result.getEmail());
    }

    @Test
    @DisplayName("Devrait mettre à jour le profil client")
    void shouldUpdateClientProfile() {
        // Given
        ClientProfileDTO updateDTO = ClientProfileDTO.builder()
                .firstName("Jean-Pierre")
                .phone("0111111111")
                .build();

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When
        ClientResponseDTO result = clientService.updateClientProfile(clientId, updateDTO);

        // Then
        assertNotNull(result);
        verify(clientRepository).findById(clientId);
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    @DisplayName("Devrait désactiver le client lors de la suppression")
    void shouldDeactivateClientOnDelete() {
        // Given
        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // When
        clientService.deleteClient(clientId);

        // Then
        assertFalse(testClient.getActive());
        verify(clientRepository).save(testClient);
    }

    @Test
    @DisplayName("Devrait vérifier si l'email existe")
    void shouldCheckIfEmailExists() {
        // Given
        when(clientRepository.existsByEmail("test@example.com")).thenReturn(true);
        when(clientRepository.existsByEmail("unknown@example.com")).thenReturn(false);

        // When & Then
        assertTrue(clientService.emailExists("test@example.com"));
        assertFalse(clientService.emailExists("unknown@example.com"));
    }
}
