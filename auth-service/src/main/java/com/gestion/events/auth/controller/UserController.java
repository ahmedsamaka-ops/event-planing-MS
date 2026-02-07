package com.gestion.events.auth.controller;

import com.gestion.events.auth.dto.UserUpdateDTO;
import com.gestion.events.auth.entity.User;
import com.gestion.events.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "Endpoints pour la gestion des profils utilisateurs")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Obtenir son propre profil", description = "Retourne les informations de l'utilisateur connecté")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profil récupéré avec succès"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @GetMapping("/profile")
    public ResponseEntity<User> getCurrentProfile(Authentication authentication) {
        String username = authentication.getName();
        log.info("Récupération du profil pour : {}", username);
        User user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Mettre à jour son profil", description = "Met à jour les informations de l'utilisateur connecté")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profil mis à jour avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @PutMapping("/profile")
    public ResponseEntity<User> updateProfile(@Valid @RequestBody UserUpdateDTO updateDTO,
            Authentication authentication) {
        String username = authentication.getName();
        log.info("Mise à jour du profil pour : {}", username);
        User updatedUser = userService.updateUser(username, updateDTO);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(summary = "Obtenir un utilisateur par ID", description = "Retourne les informations d'un utilisateur spécifique (Admin seulement)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "403", description = "Non autorisé (Admin requis)"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        // Note: UserService needs findById method, strictly adhering to user request
        // for "logic métier complète"
        // Since findById wasn't explicitly requested in service earlier but implicit
        // here, we'll use repository via service if needed
        // For now, let's assume we might need to add logic to UserService or access
        // repo.
        // Best practice: Service layer.
        // I will add getUserById to UserService next to complete this.
        return ResponseEntity.ok().build(); // Placeholder, filling in next step
    }
}
