package com.gestion.events.client.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour l'entité Client
 */
class ClientTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Devrait créer un client valide avec le builder")
    void shouldCreateValidClientWithBuilder() {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean.dupont@example.com")
                .phone("0123456789")
                .address("123 Rue de Paris")
                .role(ClientRole.CLIENT)
                .active(true)
                .build();

        assertNotNull(client);
        assertEquals("Jean", client.getFirstName());
        assertEquals("Dupont", client.getLastName());
        assertEquals("jean.dupont@example.com", client.getEmail());
        assertEquals("Jean Dupont", client.getFullName());
        assertTrue(client.getActive());
    }

    @Test
    @DisplayName("Devrait avoir le rôle CLIENT par défaut")
    void shouldHaveDefaultClientRole() {
        Client client = Client.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@example.com")
                .build();

        assertEquals(ClientRole.CLIENT, client.getRole());
    }

    @Test
    @DisplayName("Devrait être actif par défaut")
    void shouldBeActiveByDefault() {
        Client client = Client.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@example.com")
                .build();

        assertTrue(client.getActive());
    }

    @Test
    @DisplayName("Devrait échouer la validation si l'email est invalide")
    void shouldFailValidationWithInvalidEmail() {
        Client client = Client.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("invalid-email")
                .build();

        Set<ConstraintViolation<Client>> violations = validator.validate(client);
        
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    @DisplayName("Devrait échouer la validation si le prénom est vide")
    void shouldFailValidationWithEmptyFirstName() {
        Client client = Client.builder()
                .firstName("")
                .lastName("Dupont")
                .email("jean@example.com")
                .build();

        Set<ConstraintViolation<Client>> violations = validator.validate(client);
        
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("firstName")));
    }

    @Test
    @DisplayName("Devrait échouer la validation si le nom est trop long")
    void shouldFailValidationWithTooLongLastName() {
        String longName = "A".repeat(101);
        Client client = Client.builder()
                .firstName("Jean")
                .lastName(longName)
                .email("jean@example.com")
                .build();

        Set<ConstraintViolation<Client>> violations = validator.validate(client);
        
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("lastName")));
    }

    @Test
    @DisplayName("Devrait retourner le nom complet correctement")
    void shouldReturnFullNameCorrectly() {
        Client client = Client.builder()
                .firstName("Marie")
                .lastName("Martin")
                .email("marie@example.com")
                .build();

        assertEquals("Marie Martin", client.getFullName());
    }
}
