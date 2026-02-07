package com.gestion.events.event.service.impl;

import com.gestion.events.event.dto.EventCreateDTO;
import com.gestion.events.event.dto.EventDTO;
import com.gestion.events.event.dto.EventSearchDTO;
import com.gestion.events.event.dto.EventStatisticsDTO;
import com.gestion.events.event.mapper.EventMapper;
import com.gestion.events.event.model.Event;
import com.gestion.events.event.model.Offer;
import com.gestion.events.event.repository.EventRepository;
import com.gestion.events.event.repository.EventSpecification;
import com.gestion.events.event.repository.OfferRepository;
import com.gestion.events.event.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final OfferRepository offerRepository;
    private final EventMapper eventMapper;

    @Override
    @Transactional
    public EventDTO createEvent(EventCreateDTO eventCreateDTO) {
        log.info("Creating event: {}", eventCreateDTO.getTitre());
        Event event = eventMapper.toEntity(eventCreateDTO);
        event = eventRepository.save(event);
        return eventMapper.toDto(event);
    }

    @Override
    @Transactional
    public EventDTO updateEvent(Long id, EventCreateDTO eventCreateDTO) {
        log.info("Updating event with id: {}", id);
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));

        // Update fields
        existingEvent.setTitre(eventCreateDTO.getTitre());
        existingEvent.setDescription(eventCreateDTO.getDescription());
        existingEvent.setCategorie(eventCreateDTO.getCategorie());
        existingEvent.setLieu(eventCreateDTO.getLieu());
        existingEvent.setRegion(eventCreateDTO.getRegion());
        existingEvent.setDateDebut(eventCreateDTO.getDateDebut());
        existingEvent.setDateFin(eventCreateDTO.getDateFin());
        existingEvent.setPrix(eventCreateDTO.getPrix());

        // Handle places capacity change logic if needed, for simplicity set
        // straightforward
        if (!existingEvent.getPlacesTotales().equals(eventCreateDTO.getPlacesTotales())) {
            int diff = eventCreateDTO.getPlacesTotales() - existingEvent.getPlacesTotales();
            existingEvent.setPlacesTotales(eventCreateDTO.getPlacesTotales());
            existingEvent.setPlacesDisponibles(existingEvent.getPlacesDisponibles() + diff);
        }

        existingEvent = eventRepository.save(existingEvent);
        return eventMapper.toDto(existingEvent);
    }

    @Override
    @Transactional(readOnly = true)
    public EventDTO getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));

        // Increment view count (could be async or separate method to avoid write on
        // read)
        // For strict read-only transaction, we shouldn't save.
        // Ideally view count is handled separately. For now, we just return DTO.
        return eventMapper.toDto(event);
    }

    @Override
    @Transactional
    public void deleteEvent(Long id) {
        log.info("Deleting event with id: {}", id);
        if (!eventRepository.existsById(id)) {
            throw new RuntimeException("Event not found with id: " + id);
        }
        eventRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventDTO> getAllEvents(Pageable pageable) {
        return eventRepository.findAll(pageable).map(eventMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventDTO> searchEvents(EventSearchDTO searchDTO, Pageable pageable) {
        Specification<Event> spec = EventSpecification.getSpecification(searchDTO);
        return eventRepository.findAll(spec, pageable).map(eventMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventDTO> getEventsByRegion(String region) {
        return eventRepository.findByRegion(region).stream()
                .map(eventMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkAvailability(Long eventId, int placesRequested) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return event.getPlacesDisponibles() >= placesRequested;
    }

    @Override
    @Transactional
    public void reservePlaces(Long eventId, int placesToReserve) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getPlacesDisponibles() < placesToReserve) {
            throw new RuntimeException("Not enough places available");
        }

        event.setPlacesDisponibles(event.getPlacesDisponibles() - placesToReserve);
        eventRepository.save(event);
    }

    @Override
    @Transactional
    public Offer createOffer(Long eventId, Double prixPromo, LocalDateTime dateExpiration) {
        if (!eventRepository.existsById(eventId)) {
            throw new RuntimeException("Event not found");
        }

        Offer offer = Offer.builder()
                .idEvent(eventId)
                .prixPromo(prixPromo)
                .dateExpiration(dateExpiration)
                .build();

        return offerRepository.save(offer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Offer> getOffersByEvent(Long eventId) {
        return offerRepository.findByIdEvent(eventId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventDTO> getEventsByManager(String managerId, Pageable pageable) {
        return eventRepository.findByManagerId(managerId, pageable).map(eventMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public EventStatisticsDTO getEventStatistics(Long eventId) {
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new RuntimeException("Event not found"));

        long occupiedParams = event.getPlacesTotales() - event.getPlacesDisponibles();
        double occupancyRate = (double) occupiedParams / event.getPlacesTotales() * 100;
        double revenue = occupiedParams * event.getPrix();

        return EventStatisticsDTO.builder()
                .eventId(eventId)
                .eventTitle(event.getTitre())
                .viewCount(event.getViewCount())
                .reservationCount(occupiedParams)
                .occupancyRate(occupancyRate)
                .revenue(revenue)
                .build();
    }
}
