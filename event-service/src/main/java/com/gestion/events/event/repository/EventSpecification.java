package com.gestion.events.event.repository;

import com.gestion.events.event.dto.EventSearchDTO;
import com.gestion.events.event.model.Event;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class EventSpecification {

    public static Specification<Event> getSpecification(EventSearchDTO criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.getTitre() != null && !criteria.getTitre().isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("titre")), "%" + criteria.getTitre().toLowerCase() + "%"));
            }

            if (criteria.getCategorie() != null) {
                predicates.add(criteriaBuilder.equal(root.get("categorie"), criteria.getCategorie()));
            }

            if (criteria.getLieu() != null && !criteria.getLieu().isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("lieu")), "%" + criteria.getLieu().toLowerCase() + "%"));
            }

            if (criteria.getDateDebutMin() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("dateDebut"), criteria.getDateDebutMin()));
            }

            if (criteria.getDateDebutMax() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("dateDebut"), criteria.getDateDebutMax()));
            }
            
            if (criteria.getPrixMin() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("prix"), criteria.getPrixMin()));
            }
            
            if (criteria.getPrixMax() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("prix"), criteria.getPrixMax()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
