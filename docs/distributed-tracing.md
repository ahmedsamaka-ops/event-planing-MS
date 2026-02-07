# Distributed Tracing - Documentation

## Vue d'ensemble

Le système de gestion d'événements utilise **Micrometer Tracing** avec **Brave** comme implémentation et **Zipkin** comme backend de visualisation pour le tracing distribué.

## Architecture

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   API Gateway   │────▶│ Reservation Svc │────▶│   Event Svc     │
│  (trace start)  │     │ (span propagé)  │     │ (span propagé)  │
└─────────────────┘     └─────────────────┘     └─────────────────┘
         │                      │                       │
         │                      ▼                       │
         │              ┌─────────────────┐             │
         │              │     Kafka       │             │
         │              │ (trace headers) │             │
         │              └─────────────────┘             │
         │                      │                       │
         ▼                      ▼                       ▼
┌─────────────────────────────────────────────────────────────────┐
│                           Zipkin                                 │
│                    http://localhost:9411                         │
└─────────────────────────────────────────────────────────────────┘
```

## Configuration

### Dépendances (pom.xml)

Chaque microservice inclut :

```xml
<!-- Micrometer Tracing avec Brave -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>

<!-- Reporter Zipkin -->
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
```

### Configuration (application.yaml)

```yaml
management:
  tracing:
    sampling:
      probability: 1.0  # 100% des traces en dev, réduire en prod (0.1 = 10%)
  zipkin:
    tracing:
      endpoint: http://localhost:9411/api/v2/spans
```

### Sampling Rate Recommandé

| Environnement | Probability | Description |
|---------------|-------------|-------------|
| Development   | 1.0         | 100% des requêtes tracées |
| Staging       | 0.5         | 50% des requêtes tracées |
| Production    | 0.1         | 10% des requêtes tracées |

## Spans Personnalisés

### Annotation @Observed

L'annotation `@Observed` crée automatiquement des spans pour les méthodes annotées :

```java
@Observed(name = "reservation.create", contextualName = "create-reservation")
public ReservationResponseDTO createReservation(ReservationCreateDTO dto, UUID userId) {
    // ...
}
```

### Spans Disponibles

#### Reservation Service
| Span Name | Contexte | Description |
|-----------|----------|-------------|
| `reservation.create` | create-reservation | Création d'une réservation |
| `reservation.get` | get-reservation-by-id | Récupération d'une réservation |
| `reservation.update` | update-reservation | Mise à jour d'une réservation |
| `reservation.cancel` | cancel-reservation | Annulation d'une réservation |
| `reservation.confirm` | confirm-reservation | Confirmation d'une réservation |
| `saga.createReservation` | saga-create-reservation | Saga de création de réservation |
| `http.client.event.getInfo` | get-event-info | Appel HTTP vers Event Service |
| `http.client.event.checkAvailability` | check-event-availability | Vérification disponibilité |
| `http.client.event.reserveSeats` | reserve-event-seats | Réservation de places |
| `http.client.event.releaseSeats` | release-event-seats | Libération de places |
| `kafka.publish.reservation.created` | publish-reservation-created | Publication Kafka création |
| `kafka.publish.reservation.confirmed` | publish-reservation-confirmed | Publication Kafka confirmation |
| `kafka.publish.reservation.modified` | publish-reservation-modified | Publication Kafka modification |
| `kafka.publish.reservation.cancelled` | publish-reservation-cancelled | Publication Kafka annulation |
| `kafka.publish.reservation.expired` | publish-reservation-expired | Publication Kafka expiration |

#### Event Service
| Span Name | Contexte | Description |
|-----------|----------|-------------|
| `event.create` | create-event | Création d'un événement |
| `event.update` | update-event | Mise à jour d'un événement |
| `event.get` | get-event-by-id | Récupération d'un événement |
| `event.checkAvailability` | check-availability | Vérification disponibilité |
| `event.reservePlaces` | reserve-places | Réservation de places |
| `event.releasePlaces` | release-places | Libération de places |

#### Auth Service
| Span Name | Contexte | Description |
|-----------|----------|-------------|
| `auth.register` | user-registration | Inscription utilisateur |
| `auth.login` | user-login | Connexion utilisateur |
| `auth.refreshToken` | refresh-token | Rafraîchissement de token |

#### Client Service
| Span Name | Contexte | Description |
|-----------|----------|-------------|
| `kafka.consume.reservation.event` | consume-reservation-event | Consommation événement Kafka |

## Propagation des Traces

### REST (HTTP)

Les headers de trace sont automatiquement propagés via les headers HTTP standard W3C :
- `traceparent`: Contient le trace ID et span ID
- `tracestate`: Informations supplémentaires de contexte

### Kafka

La propagation est activée via `ObservationEnabled` sur KafkaTemplate et KafkaListener :

```java
// Producer
@Bean
public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
    KafkaTemplate<String, Object> template = new KafkaTemplate<>(producerFactory);
    template.setObservationEnabled(true);
    return template;
}

// Consumer
@Bean
public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
        ConsumerFactory<String, Object> consumerFactory) {
    ConcurrentKafkaListenerContainerFactory<String, Object> factory = 
            new ConcurrentKafkaListenerContainerFactory<>();
    factory.setConsumerFactory(consumerFactory);
    factory.getContainerProperties().setObservationEnabled(true);
    return factory;
}
```

## Visualisation

### Zipkin UI

Accéder à Zipkin : http://localhost:9411

**Fonctionnalités :**
- Recherche de traces par service, durée, tags
- Visualisation du flux de requêtes entre services
- Identification des goulots d'étranglement
- Analyse des erreurs

### Grafana Dashboards

Le dashboard "Distributed Tracing & Performance" (`distributed-tracing-dashboard.json`) affiche :

1. **Overview**
   - Total Requests/s
   - P95 Latency global
   - Error Rate %
   - Services en bonne santé

2. **Service Latencies**
   - P95 par endpoint pour chaque service
   - Comparaison des temps de réponse

3. **Custom Spans (@Observed)**
   - Latence des opérations de réservation
   - Latence des opérations Kafka

4. **Inter-Service Communication**
   - Latence des appels entre services
   - Distribution des codes de statut HTTP

5. **Authentication Performance**
   - Latence login/register/refresh
   - Taux de succès/échec

6. **Trace Links**
   - Logs récents avec trace_id pour corrélation

## Démarrage

### Docker Compose

```bash
# Démarrer Zipkin
docker-compose -f docker-compose-monitoring.yml up -d zipkin

# Vérifier que Zipkin est accessible
curl http://localhost:9411/health
```

### Vérification

1. Effectuer une requête API (ex: créer une réservation)
2. Ouvrir Zipkin : http://localhost:9411
3. Rechercher par service ou trace ID
4. Visualiser le flux complet de la requête

## Métriques Exposées

Les métriques de tracing sont exposées via Actuator :

```bash
# Métriques de spans
curl http://localhost:8083/actuator/metrics/reservation.create

# Prometheus format
curl http://localhost:8083/actuator/prometheus | grep reservation_create
```

## Troubleshooting

### Traces non visibles dans Zipkin

1. Vérifier que Zipkin est démarré : `docker ps | grep zipkin`
2. Vérifier la configuration `management.zipkin.tracing.endpoint`
3. Vérifier le sampling rate n'est pas à 0
4. Vérifier les logs pour erreurs de connexion

### Traces incomplètes

1. Vérifier que tous les services ont les dépendances tracing
2. Vérifier la propagation des headers (RestTemplate, Feign, Kafka)
3. Vérifier que `ObservationEnabled` est activé pour Kafka

### Performance dégradée

1. Réduire le sampling rate en production
2. Utiliser un collecteur Zipkin dédié
3. Configurer la rétention des traces

## Bonnes Pratiques

1. **Nommage des spans** : Utiliser un format cohérent `service.operation`
2. **Tags** : Ajouter des tags pertinents pour le filtrage
3. **Sampling** : Ajuster selon l'environnement
4. **Rétention** : Configurer la durée de conservation des traces
5. **Alerting** : Configurer des alertes sur les latences anormales
