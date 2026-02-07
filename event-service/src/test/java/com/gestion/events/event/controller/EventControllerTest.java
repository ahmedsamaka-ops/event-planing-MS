package com.gestion.events.event.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.events.event.dto.EventCreateDTO;
import com.gestion.events.event.dto.EventDTO;
import com.gestion.events.event.dto.EventSearchDTO;
import com.gestion.events.event.dto.EventStatisticsDTO;
import com.gestion.events.event.model.EventCategory;
import com.gestion.events.event.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @Autowired
    private ObjectMapper objectMapper;

    private EventDTO eventDTO;
    private EventCreateDTO eventCreateDTO;

    @BeforeEach
    void setUp() {
        eventDTO = EventDTO.builder()
                .id(1L)
                .titre("Test Event")
                .categorie(EventCategory.CONCERT)
                .lieu("Paris")
                .prix(50.0)
                .build();

        eventCreateDTO = new EventCreateDTO();
        eventCreateDTO.setTitre("Test Event");
        eventCreateDTO.setCategorie(EventCategory.CONCERT);
        eventCreateDTO.setLieu("Paris");
        eventCreateDTO.setPlacesTotales(100);
        eventCreateDTO.setPrix(50.0);
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createEvent_ShouldSucceed_WhenManager() throws Exception {
        when(eventService.createEvent(any(EventCreateDTO.class))).thenReturn(eventDTO);

        mockMvc.perform(post("/api/events")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventCreateDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.titre").value("Test Event"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void createEvent_ShouldForbidden_WhenClient() throws Exception {
        mockMvc.perform(post("/api/events")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventCreateDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser // any authenticated user, or anonymous if security allows public access to GET
    void getAllEvents_ShouldReturnPage() throws Exception {
        Page<EventDTO> eventPage = new PageImpl<>(Collections.singletonList(eventDTO));
        when(eventService.getAllEvents(any(Pageable.class))).thenReturn(eventPage);

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void deleteEvent_ShouldSucceed_WhenManager() throws Exception {
        doNothing().when(eventService).deleteEvent(1L);

        mockMvc.perform(delete("/api/events/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void searchEvents_ShouldReturnResults() throws Exception {
        Page<EventDTO> eventPage = new PageImpl<>(Collections.singletonList(eventDTO));
        when(eventService.searchEvents(any(EventSearchDTO.class), any(Pageable.class))).thenReturn(eventPage);

        mockMvc.perform(get("/api/events/search")
                .param("titre", "Test")
                .param("categorie", "CONCERT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titre").value("Test Event"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getEventStatistics_ShouldReturnStats_WhenManager() throws Exception {
        EventStatisticsDTO stats = new EventStatisticsDTO();
        stats.setEventId(1L);
        stats.setRevenue(1000.0);

        when(eventService.getEventStatistics(1L)).thenReturn(stats);

        mockMvc.perform(get("/api/events/1/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenue").value(1000.0));
    }

    // ==================== TESTS POUR LES NOUVEAUX ENDPOINTS ====================

    @Test
    @WithMockUser
    void checkAvailability_ShouldReturnTrue_WhenSeatsAvailable() throws Exception {
        when(eventService.checkAvailability(1L, 5)).thenReturn(true);

        mockMvc.perform(get("/api/events/1/availability")
                .param("seats", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @WithMockUser
    void checkAvailability_ShouldReturnFalse_WhenSeatsNotAvailable() throws Exception {
        when(eventService.checkAvailability(1L, 100)).thenReturn(false);

        mockMvc.perform(get("/api/events/1/availability")
                .param("seats", "100"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    @WithMockUser
    void reserveSeats_ShouldSucceed() throws Exception {
        doNothing().when(eventService).reservePlaces(1L, 5);

        mockMvc.perform(post("/api/events/1/reserve")
                .with(csrf())
                .param("seats", "5"))
                .andExpect(status().isOk());

        verify(eventService).reservePlaces(1L, 5);
    }

    @Test
    @WithMockUser
    void reserveSeats_ShouldFail_WhenNotEnoughSeats() throws Exception {
        doThrow(new RuntimeException("Not enough places available"))
                .when(eventService).reservePlaces(1L, 1000);

        mockMvc.perform(post("/api/events/1/reserve")
                .with(csrf())
                .param("seats", "1000"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser
    void releaseSeats_ShouldSucceed() throws Exception {
        doNothing().when(eventService).releasePlaces(1L, 5);

        mockMvc.perform(post("/api/events/1/release")
                .with(csrf())
                .param("seats", "5"))
                .andExpect(status().isOk());

        verify(eventService).releasePlaces(1L, 5);
    }

    @Test
    @WithMockUser
    void releaseSeats_ShouldFail_WhenEventNotFound() throws Exception {
        doThrow(new RuntimeException("Event not found"))
                .when(eventService).releasePlaces(999L, 5);

        mockMvc.perform(post("/api/events/999/release")
                .with(csrf())
                .param("seats", "5"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser
    void getEventById_ShouldReturnEvent() throws Exception {
        when(eventService.getEventById(1L)).thenReturn(eventDTO);

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.titre").value("Test Event"));
    }

    @Test
    @WithMockUser
    void getEventById_ShouldReturn500_WhenNotFound() throws Exception {
        when(eventService.getEventById(999L)).thenThrow(new RuntimeException("Event not found"));

        mockMvc.perform(get("/api/events/999"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateEvent_ShouldSucceed_WhenManager() throws Exception {
        when(eventService.updateEvent(eq(1L), any(EventCreateDTO.class))).thenReturn(eventDTO);

        mockMvc.perform(put("/api/events/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventCreateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void updateEvent_ShouldForbidden_WhenClient() throws Exception {
        mockMvc.perform(put("/api/events/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eventCreateDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void getEventsByManager_ShouldReturnEvents() throws Exception {
        Page<EventDTO> eventPage = new PageImpl<>(Collections.singletonList(eventDTO));
        when(eventService.getEventsByManager(eq("manager-123"), any(Pageable.class))).thenReturn(eventPage);

        mockMvc.perform(get("/api/events/manager/manager-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void getEventsByManager_ShouldForbidden_WhenClient() throws Exception {
        mockMvc.perform(get("/api/events/manager/manager-123"))
                .andExpect(status().isForbidden());
    }
}
