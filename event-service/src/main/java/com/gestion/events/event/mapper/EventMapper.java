package com.gestion.events.event.mapper;

import com.gestion.events.event.dto.EventCreateDTO;
import com.gestion.events.event.dto.EventDTO;
import com.gestion.events.event.model.Event;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventDTO toDto(Event event) {
        if (event == null) {
            return null;
        }
        return EventDTO.builder()
                .id(event.getId())
                .titre(event.getTitre())
                .description(event.getDescription())
                .categorie(event.getCategorie())
                .lieu(event.getLieu())
                .region(event.getRegion())
                .dateDebut(event.getDateDebut())
                .dateFin(event.getDateFin())
                .prix(event.getPrix())
                .placesDisponibles(event.getPlacesDisponibles())
                .placesTotales(event.getPlacesTotales())
                .managerId(event.getManagerId())
                .build();
    }

    public Event toEntity(EventCreateDTO createDTO) {
        if (createDTO == null) {
            return null;
        }
        return Event.builder()
                .titre(createDTO.getTitre())
                .description(createDTO.getDescription())
                .categorie(createDTO.getCategorie())
                .lieu(createDTO.getLieu())
                .region(createDTO.getRegion())
                .dateDebut(createDTO.getDateDebut())
                .dateFin(createDTO.getDateFin())
                .prix(createDTO.getPrix())
                .placesTotales(createDTO.getPlacesTotales())
                .placesDisponibles(createDTO.getPlacesTotales()) // Initialement, places disponibles = places totales
                .managerId(createDTO.getManagerId())
                .build();
    }
}
