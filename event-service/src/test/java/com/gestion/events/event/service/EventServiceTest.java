package com.gestion.events.event.service;

import com.gestion.events.event.client.ReservationClient;
import com.gestion.events.event.dto.EventCreateDTO;
import com.gestion.events.event.dto.EventDTO;
import com.gestion.events.event.dto.EventSearchDTO;
import com.gestion.events.event.mapper.EventMapper;
import com.gestion.events.event.model.Event;
import com.gestion.events.event.model.EventCategory;
import com.gestion.events.event.model.Offer;
import com.gestion.events.event.repository.EventRepository;
import com.gestion.events.event.repository.OfferRepository;
import com.gestion.events.event.service.impl.EventServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private ReservationClient reservationClient;

    @Mock
    private EventMapper eventMapper;

    @InjectMocks
    private EventServiceImpl eventService;

    private Event event;
    private EventDTO eventDTO;
    private EventCreateDTO eventCreateDTO;

    @BeforeEach
    void setUp() {
        event = Event.builder()
                .id(1L)
                .titre("Test Event")
                .categorie(EventCategory.CONFERENCE)
                .placesTotales(100)
                .placesDisponibles(100)
                .build();

        eventDTO = EventDTO.builder()
                .id(1L)
                .titre("Test Event")
                .build();

        eventCreateDTO = EventCreateDTO.builder()
                .titre("Test Event")
                .placesTotales(100)
                .build();
    }

    @Test
    void createEvent_ShouldReturnSavedEvent() {
        when(eventMapper.toEntity(any(EventCreateDTO.class))).thenReturn(event);
        when(eventRepository.save(any(Event.class))).thenReturn(event);
        when(eventMapper.toDto(any(Event.class))).thenReturn(eventDTO);

        EventDTO created = eventService.createEvent(eventCreateDTO);

        assertNotNull(created);
        assertEquals(eventDTO.getId(), created.getId());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void getEventById_ShouldReturnEvent_WhenFound() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventMapper.toDto(event)).thenReturn(eventDTO);

        EventDTO found = eventService.getEventById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
    }

    @Test
    void getEventById_ShouldThrowException_WhenNotFound() {
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> eventService.getEventById(1L));
    }

    @Test
    void reservePlaces_ShouldDecreaseAvailablePlaces() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        eventService.reservePlaces(1L, 10);

        assertEquals(90, event.getPlacesDisponibles());
        verify(eventRepository).save(event);
    }

    @Test
    void reservePlaces_ShouldThrowException_WhenNotEnoughPlaces() {
        event.setPlacesDisponibles(5);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertThrows(RuntimeException.class, () -> eventService.reservePlaces(1L, 10));
        verify(eventRepository, never()).save(event);
    }

    @Test
    void updateEvent_ShouldUpdateFields() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);
        when(eventMapper.toDto(any(Event.class))).thenReturn(eventDTO);

        eventCreateDTO.setTitre("Updated Title");
        eventCreateDTO.setPlacesTotales(150); // Increased by 50

        eventService.updateEvent(1L, eventCreateDTO);

        assertEquals("Updated Title", event.getTitre());
        assertEquals(150, event.getPlacesTotales());
        assertEquals(150, event.getPlacesDisponibles()); // 100 + 50
    }

    @Test
    void searchEvents_ShouldUseSpecification() {
        EventSearchDTO searchDTO = new EventSearchDTO();
        searchDTO.setTitre("Test");

        Pageable pageable = PageRequest.of(0, 10);
        Page<Event> eventPage = new PageImpl<>(Collections.singletonList(event));

        when(eventRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(eventPage);
        when(eventMapper.toDto(event)).thenReturn(eventDTO);

        Page<EventDTO> results = eventService.searchEvents(searchDTO, pageable);

        assertFalse(results.isEmpty());
        verify(eventRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void createOffer_ShouldSaveOffer() {
        when(eventRepository.existsById(1L)).thenReturn(true);
        when(offerRepository.save(any(Offer.class))).thenReturn(new Offer());

        Offer offer = eventService.createOffer(1L, 50.0, LocalDateTime.now().plusDays(1));

        assertNotNull(offer);
        verify(offerRepository).save(any(Offer.class));
    }

    @Test
    void getEventsByRegion_ShouldReturnList() {
        when(eventRepository.findByRegion("Paris")).thenReturn(List.of(event));
        when(eventMapper.toDto(event)).thenReturn(eventDTO);

        List<EventDTO> result = eventService.getEventsByRegion("Paris");

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void checkAvailability_ShouldReturnTrue_WhenPlacesAvailable() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        boolean result = eventService.checkAvailability(1L, 5);

        assertTrue(result);
    }

    @Test
    void getEventStatistics_ShouldCalculateCorrectly() {
        event.setPlacesTotales(100);
        event.setPlacesDisponibles(80); // 20 reserved
        event.setPrix(50.0);
        event.setViewCount(200L);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        var stats = eventService.getEventStatistics(1L);

        assertEquals(1L, stats.getEventId());
        assertEquals(20L, stats.getReservationCount()); // 100 - 80
        assertEquals(20.0, stats.getOccupancyRate()); // 20/100 * 100
        assertEquals(1000.0, stats.getRevenue()); // 20 * 50
    }

    // ==================== TESTS POUR releasePlaces ====================

    @Test
    void releasePlaces_ShouldIncreaseAvailablePlaces() {
        event.setPlacesDisponibles(80);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        eventService.releasePlaces(1L, 10);

        assertEquals(90, event.getPlacesDisponibles());
        verify(eventRepository).save(event);
    }

    @Test
    void releasePlaces_ShouldNotExceedTotalPlaces() {
        event.setPlacesTotales(100);
        event.setPlacesDisponibles(95);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        eventService.releasePlaces(1L, 10); // Would be 105, but capped at 100

        assertEquals(100, event.getPlacesDisponibles());
        verify(eventRepository).save(event);
    }

    @Test
    void releasePlaces_ShouldThrowException_WhenEventNotFound() {
        when(eventRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> eventService.releasePlaces(999L, 5));
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void releasePlaces_ShouldHandleZeroPlaces() {
        event.setPlacesDisponibles(80);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        eventService.releasePlaces(1L, 0);

        assertEquals(80, event.getPlacesDisponibles()); // No change
        verify(eventRepository).save(event);
    }

    // ==================== TESTS SUPPLÉMENTAIRES ====================

    @Test
    void checkAvailability_ShouldReturnFalse_WhenNotEnoughPlaces() {
        event.setPlacesDisponibles(3);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        boolean result = eventService.checkAvailability(1L, 5);

        assertFalse(result);
    }

    @Test
    void checkAvailability_ShouldReturnTrue_WhenExactPlacesAvailable() {
        event.setPlacesDisponibles(5);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        boolean result = eventService.checkAvailability(1L, 5);

        assertTrue(result);
    }

    @Test
    void deleteEvent_ShouldDeleteWhenExists() {
        when(eventRepository.existsById(1L)).thenReturn(true);
        doNothing().when(eventRepository).deleteById(1L);

        eventService.deleteEvent(1L);

        verify(eventRepository).deleteById(1L);
    }

    @Test
    void deleteEvent_ShouldThrowException_WhenNotExists() {
        when(eventRepository.existsById(999L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> eventService.deleteEvent(999L));
        verify(eventRepository, never()).deleteById(anyLong());
    }

    @Test
    void getAllEvents_ShouldReturnPaginatedResults() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Event> eventPage = new PageImpl<>(List.of(event));

        when(eventRepository.findAll(pageable)).thenReturn(eventPage);
        when(eventMapper.toDto(event)).thenReturn(eventDTO);

        Page<EventDTO> result = eventService.getAllEvents(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getOffersByEvent_ShouldReturnOffersList() {
        Offer offer = Offer.builder()
                .id(1L)
                .idEvent(1L)
                .prixPromo(45.0)
                .build();

        when(offerRepository.findByIdEvent(1L)).thenReturn(List.of(offer));

        List<Offer> offers = eventService.getOffersByEvent(1L);

        assertNotNull(offers);
        assertEquals(1, offers.size());
        assertEquals(45.0, offers.get(0).getPrixPromo());
    }

    @Test
    void createOffer_ShouldThrowException_WhenEventNotFound() {
        when(eventRepository.existsById(999L)).thenReturn(false);

        assertThrows(RuntimeException.class, 
                () -> eventService.createOffer(999L, 50.0, LocalDateTime.now().plusDays(1)));
        verify(offerRepository, never()).save(any(Offer.class));
    }

    @Test
    void getEventsByManager_ShouldReturnPaginatedResults() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Event> eventPage = new PageImpl<>(List.of(event));

        when(eventRepository.findByManagerId("manager-123", pageable)).thenReturn(eventPage);
        when(eventMapper.toDto(event)).thenReturn(eventDTO);

        Page<EventDTO> result = eventService.getEventsByManager("manager-123", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
