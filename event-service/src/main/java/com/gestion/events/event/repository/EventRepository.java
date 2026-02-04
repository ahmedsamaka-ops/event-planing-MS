package com.gestion.events.event.repository;

import com.gestion.events.event.model.Event;
import com.gestion.events.event.model.EventCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {
    
    Page<Event> findByManagerId(String managerId, Pageable pageable);

    List<Event> findByRegion(String region);
    
    List<Event> findByCategorie(EventCategory categorie);
    
    List<Event> findByDateDebutBetween(LocalDateTime start, LocalDateTime end);
}
