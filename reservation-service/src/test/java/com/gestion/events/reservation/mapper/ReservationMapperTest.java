package com.gestion.events.reservation.mapper;

import com.gestion.events.reservation.dto.ReservationCreateDTO;
import com.gestion.events.reservation.dto.ReservationResponseDTO;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour le ReservationMapper.
 */
class ReservationMapperTest {

    private ReservationMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ReservationMapper();
    }

    @Test
    @DisplayName("Convertir DTO de création en entité")
    void testToEntity() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        BigDecimal prixTotal = new BigDecimal("150.00");
        
        ReservationCreateDTO dto = ReservationCreateDTO.builder()
                .eventId(eventId)
                .nombrePlaces(3)
                .idempotencyKey("test-key-123")
                .build();

        Reservation entity = mapper.toEntity(dto, userId, prixTotal);

        assertNotNull(entity);
        assertEquals(userId, entity.getUserId());
        assertEquals(eventId, entity.getEventId());
        assertEquals(3, entity.getNombrePlaces());
        assertEquals(prixTotal, entity.getPrixTotal());
        assertEquals(ReservationStatus.PENDING, entity.getStatus());
        assertEquals("test-key-123", entity.getIdempotencyKey());
        assertNotNull(entity.getDateReservation());
    }

    @Test
    @DisplayName("Convertir entité en DTO de réponse")
    void testToResponseDTO() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        
        Reservation entity = Reservation.builder()
                .id(id)
                .userId(userId)
                .eventId(eventId)
                .nombrePlaces(2)
                .dateReservation(now)
                .status(ReservationStatus.CONFIRMED)
                .prixTotal(new BigDecimal("100.00"))
                .createdAt(now.minusHours(1))
                .updatedAt(now)
                .build();

        ReservationResponseDTO dto = mapper.toResponseDTO(entity);

        assertNotNull(dto);
        assertEquals(id, dto.getId());
        assertEquals(userId, dto.getUserId());
        assertEquals(eventId, dto.getEventId());
        assertEquals(2, dto.getNombrePlaces());
        assertEquals(ReservationStatus.CONFIRMED, dto.getStatus());
        assertEquals(new BigDecimal("100.00"), dto.getPrixTotal());
        assertTrue(dto.isModifiable());
        assertTrue(dto.isCancellable());
    }

    @Test
    @DisplayName("Une réservation CANCELLED n'est pas modifiable dans le DTO")
    void testToResponseDTONotModifiable() {
        Reservation entity = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId(UUID.randomUUID())
                .nombrePlaces(1)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.CANCELLED)
                .prixTotal(BigDecimal.TEN)
                .build();

        ReservationResponseDTO dto = mapper.toResponseDTO(entity);

        assertFalse(dto.isModifiable());
        assertFalse(dto.isCancellable());
    }

    @Test
    @DisplayName("Convertir entité avec infos événement")
    void testToResponseDTOWithEventInfo() {
        Reservation entity = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId(UUID.randomUUID())
                .nombrePlaces(2)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(new BigDecimal("200.00"))
                .build();

        String eventTitle = "Concert Rock";
        LocalDateTime eventDate = LocalDateTime.now().plusDays(7);

        ReservationResponseDTO dto = mapper.toResponseDTO(entity, eventTitle, eventDate);

        assertNotNull(dto);
        assertEquals("Concert Rock", dto.getEventTitle());
        assertEquals(eventDate, dto.getEventDate());
    }

    @Test
    @DisplayName("Gestion des valeurs null")
    void testToResponseDTOWithNullValues() {
        Reservation entity = Reservation.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .eventId(UUID.randomUUID())
                .nombrePlaces(1)
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(BigDecimal.ZERO)
                .createdAt(null)
                .updatedAt(null)
                .build();

        ReservationResponseDTO dto = mapper.toResponseDTO(entity);

        assertNotNull(dto);
        assertNull(dto.getCreatedAt());
        assertNull(dto.getUpdatedAt());
    }
}
