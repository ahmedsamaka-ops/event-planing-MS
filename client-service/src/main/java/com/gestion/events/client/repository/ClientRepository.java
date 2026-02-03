package com.gestion.events.client.repository;

import com.gestion.events.client.entity.Client;
import com.gestion.events.client.entity.ClientRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository pour l'entité Client
 */
@Repository
public interface ClientRepository extends JpaRepository<Client, UUID> {

    /**
     * Recherche un client par son email
     */
    Optional<Client> findByEmail(String email);

    /**
     * Vérifie si un email existe déjà
     */
    boolean existsByEmail(String email);

    /**
     * Recherche les clients par rôle
     */
    List<Client> findByRole(ClientRole role);

    /**
     * Recherche les clients actifs
     */
    List<Client> findByActiveTrue();

    /**
     * Recherche les clients par nom ou prénom (insensible à la casse)
     */
    @Query("SELECT c FROM Client c WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Client> findByNameContaining(@Param("name") String name);

    /**
     * Recherche paginée des clients actifs
     */
    Page<Client> findByActiveTrue(Pageable pageable);

    /**
     * Recherche les clients créés après une certaine date
     */
    List<Client> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Recherche les clients par email partiel (insensible à la casse)
     */
    @Query("SELECT c FROM Client c WHERE LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))")
    List<Client> findByEmailContaining(@Param("email") String email);

    /**
     * Compte le nombre de clients par rôle
     */
    long countByRole(ClientRole role);

    /**
     * Recherche paginée avec filtre sur le nom
     */
    @Query("SELECT c FROM Client c WHERE " +
           "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Client> searchClients(@Param("search") String search, Pageable pageable);
}
