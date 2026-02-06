package com.gestion.events.reservation.mapper;

import com.gestion.events.reservation.dto.ReservationCreateDTO;
import com.gestion.events.reservation.dto.ReservationResponseDTO;
import com.gestion.events.reservation.entity.Reservation;
import com.gestion.events.reservation.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Mapper pour convertir entre les entités Reservation et les DTOs.
 */
@Component
public class ReservationMapper {

    /**
     * Convertit un DTO de création en entité Reservation.
     *
     * @param dto DTO de création
     * @param userId ID de l'utilisateur qui fait la réservation
     * @param prixTotal Prix total calculé
     * @return Entité Reservation
     */
    public Reservation toEntity(ReservationCreateDTO dto, UUID userId, BigDecimal prixTotal) {
        return Reservation.builder()
                .userId(userId)
                .eventId(dto.getEventId())
                .nombrePlaces(dto.getNombrePlaces())
                .dateReservation(LocalDateTime.now())
                .status(ReservationStatus.PENDING)
                .prixTotal(prixTotal)
                .idempotencyKey(dto.getIdempotencyKey())
                .build();
    }

    /**
     * Convertit une entité Reservation en DTO de réponse.
     *
     * @param reservation Entité Reservation
     * @return DTO de réponse
     */
    public ReservationResponseDTO toResponseDTO(Reservation reservation) {
        return ReservationResponseDTO.builder()
                .id(reservation.getId())
                .userId(reservation.getUserId())
                .eventId(reservation.getEventId())
                .nombrePlaces(reservation.getNombrePlaces())
                .dateReservation(reservation.getDateReservation())
                .status(reservation.getStatus())
                .prixTotal(reservation.getPrixTotal())
                .createdAt(reservation.getCreatedAt())
                .updatedAt(reservation.getUpdatedAt())
                .modifiable(reservation.isModifiable())
                .cancellable(reservation.isCancellable())
                .build();
    }

    /**
     * Convertit une entité Reservation en DTO de réponse avec informations événement.
     *
     * @param reservation Entité Reservation
     * @param eventTitle Titre de l'événement
     * @param eventDate Date de l'événement
     * @return DTO de réponse enrichi
     */
    public ReservationResponseDTO toResponseDTO(Reservation reservation, String eventTitle, LocalDateTime eventDate) {
        ReservationResponseDTO dto = toResponseDTO(reservation);
        dto.setEventTitle(eventTitle);
        dto.setEventDate(eventDate);
        return dto;
    }

    /**
     * Convertit une liste d'entités en liste de DTOs.
     *
     * @param reservations Liste d'entités
     * @return Liste de DTOs
     */
    public List<ReservationResponseDTO> toResponseDTOList(List<Reservation> reservations) {
        return reservations.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une page d'entités en page de DTOs.
     *
     * @param page Page d'entités
     * @return Liste de DTOs
     */
    public List<ReservationResponseDTO> toResponseDTOList(Page<Reservation> page) {
        return page.getContent().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}
