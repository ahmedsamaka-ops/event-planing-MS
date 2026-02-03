package com.gestion.events.client.mapper;

import com.gestion.events.client.dto.ClientProfileDTO;
import com.gestion.events.client.dto.ClientRegistrationDTO;
import com.gestion.events.client.dto.ClientResponseDTO;
import com.gestion.events.client.entity.Client;
import org.springframework.stereotype.Component;

/**
 * Mapper pour convertir entre les entités Client et les DTOs
 */
@Component
public class ClientMapper {

    /**
     * Convertit un DTO d'inscription en entité Client
     */
    public Client toEntity(ClientRegistrationDTO dto) {
        if (dto == null) {
            return null;
        }

        return Client.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .build();
    }

    /**
     * Convertit une entité Client en DTO de réponse
     */
    public ClientResponseDTO toResponseDTO(Client client) {
        if (client == null) {
            return null;
        }

        return ClientResponseDTO.builder()
                .id(client.getId())
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .fullName(client.getFullName())
                .email(client.getEmail())
                .phone(client.getPhone())
                .address(client.getAddress())
                .role(client.getRole())
                .active(client.getActive())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }

    /**
     * Met à jour une entité Client à partir d'un DTO de profil
     */
    public void updateEntityFromDTO(ClientProfileDTO dto, Client client) {
        if (dto == null || client == null) {
            return;
        }

        if (dto.getFirstName() != null) {
            client.setFirstName(dto.getFirstName());
        }
        if (dto.getLastName() != null) {
            client.setLastName(dto.getLastName());
        }
        if (dto.getEmail() != null) {
            client.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            client.setPhone(dto.getPhone());
        }
        if (dto.getAddress() != null) {
            client.setAddress(dto.getAddress());
        }
    }

    /**
     * Convertit une entité Client en DTO de profil
     */
    public ClientProfileDTO toProfileDTO(Client client) {
        if (client == null) {
            return null;
        }

        return ClientProfileDTO.builder()
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .email(client.getEmail())
                .phone(client.getPhone())
                .address(client.getAddress())
                .build();
    }
}
