package com.gestion.events.event.dto;

import com.gestion.events.event.model.EventCategory;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventCreateDTO {

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    private String description;

    @NotNull(message = "La catégorie est obligatoire")
    private EventCategory categorie;

    @NotBlank(message = "Le lieu est obligatoire")
    private String lieu;

    private String region;

    @NotNull(message = "La date de début est obligatoire")
    @Future(message = "La date de début doit être dans le futur")
    private LocalDateTime dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Future(message = "La date de fin doit être dans le futur")
    private LocalDateTime dateFin;

    @Min(value = 0, message = "Le prix doit être positif")
    private Double prix;

    @Min(value = 1, message = "Le nombre de places totales doit être au moins 1")
    private Integer placesTotales;

    private String managerId;
}
