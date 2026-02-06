package com.gestion.events.reservation.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration OpenAPI/Swagger pour le service de réservation.
 */
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Authentification JWT - Entrez votre token"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI reservationServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Service de Réservation - API")
                        .description("API REST pour la gestion des réservations d'événements. " +
                                "Cette API permet de créer, modifier, annuler et consulter des réservations. " +
                                "Elle implémente le pattern Saga pour les transactions distribuées et " +
                                "utilise Kafka pour la communication asynchrone.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Équipe Réservation")
                                .email("reservation@events.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8083")
                                .description("Serveur de développement"),
                        new Server()
                                .url("http://localhost:8080/reservation-service")
                                .description("Via API Gateway")));
    }
}
