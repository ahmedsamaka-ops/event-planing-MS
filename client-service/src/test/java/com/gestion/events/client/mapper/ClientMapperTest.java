package com.gestion.events.client.mapper;

import com.gestion.events.client.dto.ClientProfileDTO;
import com.gestion.events.client.dto.ClientRegistrationDTO;
import com.gestion.events.client.dto.ClientResponseDTO;
import com.gestion.events.client.entity.Client;
import com.gestion.events.client.entity.ClientRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour le ClientMapper
 */
class ClientMapperTest {

    private ClientMapper clientMapper;

    @BeforeEach
    void setUp() {
        clientMapper = new ClientMapper();
    }

    @Test
    @DisplayName("Devrait convertir ClientRegistrationDTO en entité Client")
    void shouldConvertRegistrationDTOToEntity() {
        ClientRegistrationDTO dto = ClientRegistrationDTO.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@example.com")
                .phone("0123456789")
                .address("123 Rue Paris")
                .build();

        Client client = clientMapper.toEntity(dto);

        assertNotNull(client);
        assertEquals("Jean", client.getFirstName());
        assertEquals("Dupont", client.getLastName());
        assertEquals("jean@example.com", client.getEmail());
        assertEquals("0123456789", client.getPhone());
        assertEquals("123 Rue Paris", client.getAddress());
    }

    @Test
    @DisplayName("Devrait retourner null si le DTO est null")
    void shouldReturnNullWhenDTOIsNull() {
        Client client = clientMapper.toEntity(null);
        assertNull(client);
    }

    @Test
    @DisplayName("Devrait convertir Client en ClientResponseDTO")
    void shouldConvertEntityToResponseDTO() {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .firstName("Marie")
                .lastName("Martin")
                .email("marie@example.com")
                .phone("0987654321")
                .address("456 Avenue Lyon")
                .role(ClientRole.ADMIN)
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        ClientResponseDTO dto = clientMapper.toResponseDTO(client);

        assertNotNull(dto);
        assertEquals(client.getId(), dto.getId());
        assertEquals("Marie", dto.getFirstName());
        assertEquals("Martin", dto.getLastName());
        assertEquals("Marie Martin", dto.getFullName());
        assertEquals("marie@example.com", dto.getEmail());
        assertEquals(ClientRole.ADMIN, dto.getRole());
        assertTrue(dto.getActive());
    }

    @Test
    @DisplayName("Devrait mettre à jour l'entité depuis ProfileDTO")
    void shouldUpdateEntityFromProfileDTO() {
        Client client = Client.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@example.com")
                .phone("0123456789")
                .build();

        ClientProfileDTO profileDTO = ClientProfileDTO.builder()
                .firstName("Jean-Pierre")
                .lastName("Martin")
                .phone("0999999999")
                .build();

        clientMapper.updateEntityFromDTO(profileDTO, client);

        assertEquals("Jean-Pierre", client.getFirstName());
        assertEquals("Martin", client.getLastName());
        assertEquals("jean@example.com", client.getEmail()); // Non modifié car null dans DTO
        assertEquals("0999999999", client.getPhone());
    }

    @Test
    @DisplayName("Ne devrait pas mettre à jour les champs null du ProfileDTO")
    void shouldNotUpdateNullFieldsFromProfileDTO() {
        Client client = Client.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@example.com")
                .phone("0123456789")
                .address("Adresse originale")
                .build();

        ClientProfileDTO profileDTO = ClientProfileDTO.builder()
                .firstName("Nouveau Prénom")
                // lastName est null
                // email est null
                // phone est null
                // address est null
                .build();

        clientMapper.updateEntityFromDTO(profileDTO, client);

        assertEquals("Nouveau Prénom", client.getFirstName());
        assertEquals("Dupont", client.getLastName()); // Inchangé
        assertEquals("jean@example.com", client.getEmail()); // Inchangé
        assertEquals("0123456789", client.getPhone()); // Inchangé
        assertEquals("Adresse originale", client.getAddress()); // Inchangé
    }

    @Test
    @DisplayName("Devrait convertir Client en ProfileDTO")
    void shouldConvertEntityToProfileDTO() {
        Client client = Client.builder()
                .firstName("Sophie")
                .lastName("Bernard")
                .email("sophie@example.com")
                .phone("0111111111")
                .address("789 Boulevard Marseille")
                .build();

        ClientProfileDTO dto = clientMapper.toProfileDTO(client);

        assertNotNull(dto);
        assertEquals("Sophie", dto.getFirstName());
        assertEquals("Bernard", dto.getLastName());
        assertEquals("sophie@example.com", dto.getEmail());
        assertEquals("0111111111", dto.getPhone());
        assertEquals("789 Boulevard Marseille", dto.getAddress());
    }
}
