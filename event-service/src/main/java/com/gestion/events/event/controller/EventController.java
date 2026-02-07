package com.gestion.events.event.controller;

import com.gestion.events.event.dto.EventCreateDTO;
import com.gestion.events.event.dto.EventDTO;
import com.gestion.events.event.dto.EventSearchDTO;
import com.gestion.events.event.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.gestion.events.event.dto.EventStatisticsDTO;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "API de gestion des événements")
public class EventController {

    private final EventService eventService;

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Créer un nouvel événement", description = "Réservé aux managers")
    public ResponseEntity<EventDTO> createEvent(@Valid @RequestBody EventCreateDTO eventCreateDTO) {
        return new ResponseEntity<>(eventService.createEvent(eventCreateDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Mettre à jour un événement", description = "Réservé aux managers")
    public ResponseEntity<EventDTO> updateEvent(@PathVariable Long id,
            @Valid @RequestBody EventCreateDTO eventCreateDTO) {
        return ResponseEntity.ok(eventService.updateEvent(id, eventCreateDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Supprimer un événement", description = "Réservé aux managers")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir les détails d'un événement")
    public ResponseEntity<EventDTO> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    @GetMapping
    @Operation(summary = "Lister les événements (avec pagination)")
    public ResponseEntity<Page<EventDTO>> getAllEvents(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.getAllEvents(pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Recherche avancée d'événements")
    public ResponseEntity<Page<EventDTO>> searchEvents(@ModelAttribute EventSearchDTO searchDTO,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.searchEvents(searchDTO, pageable));
    }

    @GetMapping("/manager/{managerId}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Lister les événements d'un manager", description = "Retourne les événements créés par le manager")
    public ResponseEntity<Page<EventDTO>> getEventsByManager(@PathVariable String managerId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(eventService.getEventsByManager(managerId, pageable));
    }

    @GetMapping("/{id}/statistics")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Obtenir les statistiques d'un événement", description = "Vues, réservations, taux d'occupation, etc.")
    public ResponseEntity<EventStatisticsDTO> getEventStatistics(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEventStatistics(id));
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Vérifier la disponibilité des places", description = "Vérifie si le nombre de places demandé est disponible")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long id,
            @RequestParam int seats) {
        return ResponseEntity.ok(eventService.checkAvailability(id, seats));
    }

    @PostMapping("/{id}/reserve")
    @Operation(summary = "Réserver des places", description = "Réserve un nombre de places pour un événement (appelé par le service de réservation)")
    public ResponseEntity<Void> reserveSeats(
            @PathVariable Long id,
            @RequestParam int seats) {
        eventService.reservePlaces(id, seats);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/release")
    @Operation(summary = "Libérer des places", description = "Libère des places précédemment réservées (annulation/expiration)")
    public ResponseEntity<Void> releaseSeats(
            @PathVariable Long id,
            @RequestParam int seats) {
        eventService.releasePlaces(id, seats);
        return ResponseEntity.ok().build();
    }
}
