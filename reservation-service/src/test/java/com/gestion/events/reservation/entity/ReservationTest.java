package com.gestion.events.reservation.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour l'entité Reservation.
 */
class ReservationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Création d'une réservation valide")
    void testCreateValidReservation() {
        Reservation reservation = Reservation.builder()
                .userId(UUID.randomUUID())
                .eventId(UUID.randomUUID())
                .nombrePlaces(2)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("150.00"))
                .build();

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertTrue(violations.isEmpty(), "Une réservation valide ne devrait pas avoir de violations");
    }

    @Test
    @DisplayName("Le nombre de places doit être positif")
    void testNombrePlacesMustBePositive() {
        Reservation reservation = Reservation.builder()
                .userId(UUID.randomUUID())
                .eventId(UUID.randomUUID())
                .nombrePlaces(0)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("150.00"))
                .build();

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertFalse(violations.isEmpty(), "Le nombre de places 0 devrait générer une violation");
    }

    @Test
    @DisplayName("Le nombre de places négatif génère une erreur")
    void testNombrePlacesNegative() {
        Reservation reservation = Reservation.builder()
                .userId(UUID.randomUUID())
                .eventId(UUID.randomUUID())
                .nombrePlaces(-5)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("150.00"))
                .build();

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertFalse(violations.isEmpty(), "Le nombre de places négatif devrait générer une violation");
    }

    @Test
    @DisplayName("Une réservation PENDING est modifiable")
    void testPendingReservationIsModifiable() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.PENDING)
                .build();

        assertTrue(reservation.isModifiable(), "Une réservation PENDING devrait être modifiable");
    }

    @Test
    @DisplayName("Une réservation CONFIRMED est modifiable")
    void testConfirmedReservationIsModifiable() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.CONFIRMED)
                .build();

        assertTrue(reservation.isModifiable(), "Une réservation CONFIRMED devrait être modifiable");
    }

    @Test
    @DisplayName("Une réservation CANCELLED n'est pas modifiable")
    void testCancelledReservationIsNotModifiable() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.CANCELLED)
                .build();

        assertFalse(reservation.isModifiable(), "Une réservation CANCELLED ne devrait pas être modifiable");
    }

    @Test
    @DisplayName("Une réservation EXPIRED n'est pas modifiable")
    void testExpiredReservationIsNotModifiable() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.EXPIRED)
                .build();

        assertFalse(reservation.isModifiable(), "Une réservation EXPIRED ne devrait pas être modifiable");
    }

    @Test
    @DisplayName("Une réservation PENDING est annulable")
    void testPendingReservationIsCancellable() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.PENDING)
                .build();

        assertTrue(reservation.isCancellable(), "Une réservation PENDING devrait être annulable");
    }

    @Test
    @DisplayName("Une réservation CONFIRMED est annulable")
    void testConfirmedReservationIsCancellable() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.CONFIRMED)
                .build();

        assertTrue(reservation.isCancellable(), "Une réservation CONFIRMED devrait être annulable");
    }

    @Test
    @DisplayName("Une réservation CANCELLED n'est pas annulable")
    void testCancelledReservationIsNotCancellable() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.CANCELLED)
                .build();

        assertFalse(reservation.isCancellable(), "Une réservation CANCELLED ne devrait pas être annulable");
    }

    @Test
    @DisplayName("Une réservation PENDING de plus de 24h est expirée")
    void testPendingReservationOlderThan24hIsExpired() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.PENDING)
                .createdAt(LocalDateTime.now().minusHours(25))
                .build();

        assertTrue(reservation.isExpired(), "Une réservation PENDING de plus de 24h devrait être expirée");
    }

    @Test
    @DisplayName("Une réservation PENDING de moins de 24h n'est pas expirée")
    void testPendingReservationLessThan24hIsNotExpired() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.PENDING)
                .createdAt(LocalDateTime.now().minusHours(12))
                .build();

        assertFalse(reservation.isExpired(), "Une réservation PENDING de moins de 24h ne devrait pas être expirée");
    }

    @Test
    @DisplayName("Une réservation CONFIRMED n'est jamais expirée")
    void testConfirmedReservationNeverExpires() {
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.CONFIRMED)
                .createdAt(LocalDateTime.now().minusHours(48))
                .build();

        assertFalse(reservation.isExpired(), "Une réservation CONFIRMED ne devrait jamais être expirée");
    }

    @Test
    @DisplayName("Le userId est obligatoire")
    void testUserIdIsRequired() {
        Reservation reservation = Reservation.builder()
                .eventId(UUID.randomUUID())
                .nombrePlaces(2)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("150.00"))
                .build();

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("userId")));
    }

    @Test
    @DisplayName("Le eventId est obligatoire")
    void testEventIdIsRequired() {
        Reservation reservation = Reservation.builder()
                .userId(UUID.randomUUID())
                .nombrePlaces(2)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("150.00"))
                .build();

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eventId")));
    }
}
