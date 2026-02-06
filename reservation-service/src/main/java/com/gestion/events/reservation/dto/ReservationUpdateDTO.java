package com.gestion.events.reservation.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la mise à jour d'une réservation existante.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationUpdateDTO {

    @Min(value = 1, message = "Le nombre de places minimum est 1")
    @Max(value = 100, message = "Le nombre de places maximum est 100")
    private Integer nombrePlaces;
}
