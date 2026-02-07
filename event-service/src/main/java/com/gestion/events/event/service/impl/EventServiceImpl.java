package com.gestion.events.event.service.impl;

import com.gestion.events.event.client.ReservationClientWrapper;
import com.gestion.events.event.dto.EventCreateDTO;
import com.gestion.events.event.dto.EventDTO;
import com.gestion.events.event.dto.EventSearchDTO;
import com.gestion.events.event.dto.EventStatisticsDTO;
import com.gestion.events.event.mapper.EventMapper;
import com.gestion.events.event.metrics.EventMetrics;
import com.gestion.events.event.model.Event;
import com.gestion.events.event.model.Offer;
import com.gestion.events.event.repository.EventRepository;
import com.gestion.events.event.repository.EventSpecification;
import com.gestion.events.event.repository.OfferRepository;
import com.gestion.events.event.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final OfferRepository offerRepository;
    private final EventMapper eventMapper;
    private final ReservationClientWrapper reservationClient;
    private final EventMetrics eventMetrics;

    @Override
    public EventDTO createEvent(EventCreateDTO eventCreateDTO) {
        Event event = eventMapper.toEntity(eventCreateDTO);
        // Ensure placesDisponibles is set to placesTotales on creation
        event.setPlacesDisponibles(event.getPlacesTotales());
        Event savedEvent = eventRepository.save(event);
        eventMetrics.incrementEventsCreated();
        return eventMapper.toDto(savedEvent);
    }

    @Override
    public EventDTO updateEvent(Long id, EventCreateDTO eventCreateDTO) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));

        event.setTitre(eventCreateDTO.getTitre());
        event.setDescription(eventCreateDTO.getDescription());
        event.setCategorie(eventCreateDTO.getCategorie());
        event.setLieu(eventCreateDTO.getLieu());
        event.setRegion(eventCreateDTO.getRegion());
        event.setDateDebut(eventCreateDTO.getDateDebut());
        event.setDateFin(eventCreateDTO.getDateFin());
        event.setPrix(eventCreateDTO.getPrix());
        event.setManagerId(eventCreateDTO.getManagerId());

        // Update places totales logic - if changed, how does it affect disponibles?
        // Simple logic: adjust disponibles by difference
        if (!event.getPlacesTotales().equals(eventCreateDTO.getPlacesTotales())) {
           int diff = eventCreateDTO.getPlacesTotales() - event.getPlacesTotales();
           event.setPlacesTotales(eventCreateDTO.getPlacesTotales());
           event.setPlacesDisponibles(event.getPlacesDisponibles() + diff);
        }

        Event updatedEvent = eventRepository.save(event);
        return eventMapper.toDto(updatedEvent);
    }

    @Override
    public EventDTO getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
        
        event.setViewCount(event.getViewCount() == null ? 1 : event.getViewCount() + 1);
        eventRepository.save(event);
        eventMetrics.incrementEventViews();
        
        return eventMapper.toDto(event);
    }

    @Override
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new RuntimeException("Event not found with id: " + id);
        }
        eventRepository.deleteById(id);
        eventMetrics.incrementEventsDeleted();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventDTO> getAllEvents(Pageable pageable) {
        return eventRepository.findAll(pageable)
                .map(eventMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventDTO> searchEvents(EventSearchDTO searchDTO, Pageable pageable) {
        return eventMetrics.getEventSearchTimer().record(() ->
            eventRepository.findAll(EventSpecification.getSpecification(searchDTO), pageable)
                    .map(eventMapper::toDto)
        );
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
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        return event.getPlacesDisponibles() >= placesRequested;
    }

    @Override
    public void reservePlaces(Long eventId, int placesToReserve) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        
        if (event.getPlacesDisponibles() < placesToReserve) {
            throw new RuntimeException("Not enough places available for event: " + eventId);
        }
        
        event.setPlacesDisponibles(event.getPlacesDisponibles() - placesToReserve);
        eventRepository.save(event);
    }

    @Override
    public Offer createOffer(Long eventId, Double prixPromo, LocalDateTime dateExpiration) {
        if (!eventRepository.existsById(eventId)) {
           throw new RuntimeException("Event not found with id: " + eventId);
        }

        Offer offer = new Offer();
        offer.setIdEvent(eventId);
        offer.setPrixPromo(prixPromo);
        offer.setDateExpiration(dateExpiration);
        
        Offer savedOffer = offerRepository.save(offer);
        eventMetrics.incrementOffersCreated();
        return savedOffer;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Offer> getOffersByEvent(Long eventId) {
        return offerRepository.findByIdEvent(eventId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventDTO> getEventsByManager(String managerId, Pageable pageable) {
        return eventRepository.findByManagerId(managerId, pageable)
                .map(eventMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public EventStatisticsDTO getEventStatistics(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        
        Long viewCount = event.getViewCount() == null ? 0 : event.getViewCount();
        Long reservationCount = 0L;
        Map<java.time.LocalDate, Long> stats = null;
        
        // Circuit breaker, retry, and fallback are handled in ReservationClientWrapper
        Long count = reservationClient.getReservationCount(eventId);
        if (count != null) reservationCount = count;
        
        stats = reservationClient.getReservationStats(eventId);

        double revenue = reservationCount * (event.getPrix() != null ? event.getPrix() : 0.0);
        
        double occupancyRate = 0.0;
        if (event.getPlacesTotales() != null && event.getPlacesTotales() > 0) {
            occupancyRate = (double) reservationCount / event.getPlacesTotales() * 100;
        }

        double conversionRate = 0.0;
        if (viewCount > 0) {
            conversionRate = (double) reservationCount / viewCount * 100;
        }

        return EventStatisticsDTO.builder()
                .eventId(event.getId())
                .eventTitle(event.getTitre())
                .viewCount(viewCount)
                .reservationCount(reservationCount)
                .occupancyRate(occupancyRate)
                .revenue(revenue)
                .conversionRate(conversionRate)
                .reservationsOverTime(stats)
                .build();
    }
}
