package com.gestion.events.auth.service;

import com.gestion.events.auth.dto.RegisterRequest;
import com.gestion.events.auth.dto.UserUpdateDTO;
import com.gestion.events.auth.entity.Role;
import com.gestion.events.auth.entity.User;
import com.gestion.events.auth.exception.UserNotFoundException;
import com.gestion.events.auth.repository.RoleRepository;
import com.gestion.events.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Crée un nouvel utilisateur
     */
    @Transactional
    public User createUser(RegisterRequest request) {
        log.info("Creating new user with username: {}", request.getUsername());

        // Check if username exists
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Username {} is already taken", request.getUsername());
            throw new com.gestion.events.auth.exception.UsernameAlreadyTakenException("Username is already taken");
        }

        // Check if email exists
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Email {} is already in use", request.getEmail());
            throw new com.gestion.events.auth.exception.EmailAlreadyInUseException("Email is already in use");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        // Assign roles
        Set<Role> roles = new HashSet<>();
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            for (String roleName : request.getRoles()) {
                Role role = roleRepository.findByName("ROLE_" + roleName.toUpperCase())
                        .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
                roles.add(role);
            }
        } else {
            // Default role is CLIENT
            Role clientRole = roleRepository.findByName("ROLE_CLIENT")
                    .orElseThrow(() -> new RuntimeException("Default role not found"));
            roles.add(clientRole);
        }
        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());
        return savedUser;
    }

    /**
     * Met à jour le profil d'un utilisateur
     */
    @Transactional
    public User updateUser(String username, UserUpdateDTO updateDTO) {
        log.info("Updating profile for user: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));

        if (updateDTO.getFirstName() != null) {
            user.setFirstName(updateDTO.getFirstName());
        }
        if (updateDTO.getLastName() != null) {
            user.setLastName(updateDTO.getLastName());
        }
        // Email update handling (check uniqueness if changed)
        if (updateDTO.getEmail() != null && !updateDTO.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(updateDTO.getEmail())) {
                log.warn("Email {} is already in use", updateDTO.getEmail());
                throw new RuntimeException("Email is already in use");
            }
            user.setEmail(updateDTO.getEmail());
        }

        User updatedUser = userRepository.save(user);
        log.info("Profile updated successfully for user: {}", username);
        return updatedUser;
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
    }
}
