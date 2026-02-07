package com.gestion.events.event.service;

import com.gestion.events.event.dto.EventCreateDTO;
import com.gestion.events.event.dto.EventDTO;
import com.gestion.events.event.dto.EventSearchDTO;
import com.gestion.events.event.model.Offer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import com.gestion.events.event.dto.EventStatisticsDTO;

public interface EventService {
    EventDTO createEvent(EventCreateDTO eventCreateDTO);
    EventDTO updateEvent(Long id, EventCreateDTO eventCreateDTO);
    EventDTO getEventById(Long id);
    void deleteEvent(Long id);
    
    Page<EventDTO> getAllEvents(Pageable pageable);
    Page<EventDTO> searchEvents(EventSearchDTO searchDTO, Pageable pageable);
    
    // Custom searches
    List<EventDTO> getEventsByRegion(String region);
    
    // Availability
    boolean checkAvailability(Long eventId, int placesRequested);
    void reservePlaces(Long eventId, int placesToReserve);
    void releasePlaces(Long eventId, int placesToRelease);
    
    // Offers
    Offer createOffer(Long eventId, Double prixPromo, LocalDateTime dateExpiration);
    List<Offer> getOffersByEvent(Long eventId);

    Page<EventDTO> getEventsByManager(String managerId, Pageable pageable);
    EventStatisticsDTO getEventStatistics(Long eventId);
}
