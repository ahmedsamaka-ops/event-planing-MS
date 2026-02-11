package com.gestion.events.auth.service;

import com.gestion.events.auth.dto.*;
import com.gestion.events.auth.entity.RefreshToken;
import com.gestion.events.auth.entity.Role;
import com.gestion.events.auth.entity.User;
import com.gestion.events.auth.metrics.AuthMetrics;
import com.gestion.events.auth.repository.RoleRepository;
import com.gestion.events.auth.repository.UserRepository;
import com.gestion.events.auth.service.UserService;
import io.micrometer.observation.annotation.Observed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AuthService {

    private final UserService userService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final CustomUserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final AuthMetrics authMetrics;
    private final com.gestion.events.auth.producer.AuthProducer authProducer;
    private final UserRepository userRepository; // Kept for findByUsername in login

    public AuthService(
            UserService userService,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            CustomUserDetailsService userDetailsService,
            AuthenticationManager authenticationManager,
            AuthMetrics authMetrics,
            UserRepository userRepository,
            com.gestion.events.auth.producer.AuthProducer authProducer) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
        this.authenticationManager = authenticationManager;
        this.authMetrics = authMetrics;
        this.userRepository = userRepository;
        this.authProducer = authProducer;
    }

    @Observed(name = "auth.register", contextualName = "user-registration")
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        // Delegate user creation to UserService
        User savedUser = userService.createUser(request);

        authMetrics.incrementRegistrations();

        // Publish UserRegisteredEvent
        authProducer.sendUserRegistered(new UserRegisteredEvent(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName()));

        // Generate tokens
        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getUsername());
        String accessToken = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());

        log.info("User registered successfully: {}", savedUser.getUsername());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .roles(savedUser.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .build();
    }

    @Observed(name = "auth.login", contextualName = "user-login")
    public AuthResponse login(LoginRequest request) {
        try {
            // Authenticate user
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()));

            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
            
            // Support lookup by both username and email
            User user;
            if (request.getUsername().contains("@")) {
                user = userRepository.findByEmail(request.getUsername())
                        .orElseThrow(() -> new RuntimeException("User not found"));
            } else {
                user = userRepository.findByUsername(request.getUsername())
                        .orElseThrow(() -> new RuntimeException("User not found"));
            }

            // Generate tokens
            String accessToken = jwtService.generateToken(userDetails);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

            authMetrics.incrementLoginSuccess();

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getJwtExpiration())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                    .build();
        } catch (BadCredentialsException e) {
            authMetrics.incrementLoginFailure();
            throw e;
        }
    }

    @Observed(name = "auth.refreshToken", contextualName = "refresh-token")
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        authMetrics.incrementTokenRefresh();
        return refreshTokenService.findByToken(request.getRefreshToken())
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
                    String accessToken = jwtService.generateToken(userDetails);

                    return AuthResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(request.getRefreshToken())
                            .tokenType("Bearer")
                            .expiresIn(jwtService.getJwtExpiration())
                            .username(user.getUsername())
                            .email(user.getEmail())
                            .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                            .build();
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database"));
    }
}
