package com.gestion.events.reservation.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO pour la création d'une nouvelle réservation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationCreateDTO {

    @NotNull(message = "L'ID de l'événement est obligatoire")
    private UUID eventId;

    @NotNull(message = "Le nombre de places est obligatoire")
    @Min(value = 1, message = "Le nombre de places minimum est 1")
    @Max(value = 100, message = "Le nombre de places maximum est 100")
    private Integer nombrePlaces;

    /**
     * Clé d'idempotence fournie par le client pour éviter les doublons
     * Si non fournie, une clé sera générée automatiquement
     */
    private String idempotencyKey;

    /**
     * Prix unitaire par place (optionnel, sera récupéré de l'événement si non fourni)
     */
    @DecimalMin(value = "0.0", message = "Le prix unitaire ne peut pas être négatif")
    private BigDecimal prixUnitaire;
}
