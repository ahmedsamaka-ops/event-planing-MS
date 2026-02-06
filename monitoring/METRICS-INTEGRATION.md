# 📊 Guide d'Intégration des Métriques Business

Guide complet pour utiliser les métriques personnalisées dans vos services.

## 🎯 Métriques Déjà Créées

### Event Service - EventMetrics.java
**Localisation** : `event-service/src/main/java/com/gestion/events/event/metrics/EventMetrics.java`

**Métriques** :
- `events.created` - Compteur d'événements créés
- `events.deleted` - Compteur d'événements supprimés
- `offers.created` - Compteur d'offres promotionnelles créées
- `events.views` - Compteur de vues d'événements
- `event.search.duration` - Timer pour la durée de recherche

### Reservation Service - ReservationMetrics.java
**Localisation** : `reservation-service/src/main/java/com/gestion/events/reservation/metrics/ReservationMetrics.java`

**Métriques** :
- `reservations.created` - Compteur de réservations créées
- `reservations.cancelled` - Compteur de réservations annulées
- `reservations.confirmed` - Compteur de réservations confirmées
- `reservations.active` - Gauge pour réservations actives
- `reservation.processing.duration` - Timer pour durée de traitement

### Client Service - ClientMetrics.java
**Localisation** : `client-service/src/main/java/com/gestion/events/client/metrics/ClientMetrics.java`

**Métriques** :
- `clients.registered` - Compteur de clients enregistrés
- `clients.updated` - Compteur de clients mis à jour
- `clients.deleted` - Compteur de clients supprimés
- `clients.total` - Gauge pour total de clients
- `client.search.duration` - Timer pour durée de recherche

### Auth Service - AuthMetrics.java
**Localisation** : `auth-service/src/main/java/com/gestion/events/auth/metrics/AuthMetrics.java`

**Métriques** :
- `auth.login.success` - Compteur de connexions réussies
- `auth.login.failure` - Compteur d'échecs de connexion
- `auth.register` - Compteur d'enregistrements
- `auth.token.refresh` - Compteur de rafraîchissements token

## 🔧 Comment Utiliser les Métriques

### 1. Injecter la classe de métriques

```java
@Service
@RequiredArgsConstructor
public class EventService {
    
    private final EventMetrics eventMetrics;  // Injection automatique
    private final EventRepository eventRepository;
    
    // ... votre code
}
```

### 2. Utiliser les Counters (Compteurs)

Les compteurs s'incrémentent à chaque action :

```java
public Event createEvent(EventDTO eventDTO) {
    Event event = new Event();
    // ... logique de création
    
    Event savedEvent = eventRepository.save(event);
    
    // Incrémenter le compteur
    eventMetrics.incrementEventsCreated();
    
    return savedEvent;
}

public void deleteEvent(Long id) {
    eventRepository.deleteById(id);
    
    // Incrémenter le compteur de suppression
    eventMetrics.incrementEventsDeleted();
}
```

### 3. Utiliser les Timers (Durée)

Les timers mesurent le temps d'exécution :

```java
public List<Event> searchEvents(String query) {
    // Enregistrer le temps d'exécution
    return eventMetrics.getEventSearchTimer().record(() -> {
        // Code dont on veut mesurer la durée
        return eventRepository.search(query);
    });
}

// OU avec try-with-resources
public List<Event> searchEvents(String query) {
    Timer.Sample sample = Timer.start(registry);
    try {
        List<Event> results = eventRepository.search(query);
        return results;
    } finally {
        sample.stop(eventMetrics.getEventSearchTimer());
    }
}
```

### 4. Utiliser les Gauges (Valeurs courantes)

Les gauges affichent une valeur qui peut monter/descendre :

```java
@Scheduled(fixedRate = 60000) // Chaque minute
public void updateActiveReservationsCount() {
    long activeCount = reservationRepository.countByStatus(ReservationStatus.ACTIVE);
    reservationMetrics.setActiveReservations((int) activeCount);
}

// OU directement après modification
public Reservation createReservation(ReservationDTO dto) {
    Reservation reservation = new Reservation();
    // ... logique de création
    
    Reservation saved = reservationRepository.save(reservation);
    
    // Incrémenter le compteur ET mettre à jour la gauge
    reservationMetrics.incrementReservationsCreated();
    
    return saved;
}
```

## 📝 Exemples d'Intégration Complète

### Event Service

```java
@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {
    
    private final EventRepository eventRepository;
    private final EventMetrics eventMetrics;
    
    @Override
    public Event createEvent(EventDTO eventDTO) {
        log.info("Creating event: {}", eventDTO.getTitle());
        
        Event event = eventMapper.toEntity(eventDTO);
        Event savedEvent = eventRepository.save(event);
        
        // Métriques
        eventMetrics.incrementEventsCreated();
        
        log.info("Event created with id: {}", savedEvent.getId());
        return savedEvent;
    }
    
    @Override
    public void deleteEvent(Long id) {
        log.info("Deleting event with id: {}", id);
        
        eventRepository.deleteById(id);
        
        // Métriques
        eventMetrics.incrementEventsDeleted();
        
        log.info("Event deleted successfully");
    }
    
    @Override
    public List<Event> searchEvents(SearchCriteria criteria) {
        log.debug("Searching events with criteria: {}", criteria);
        
        // Mesurer le temps de recherche
        return eventMetrics.getEventSearchTimer().record(() -> {
            List<Event> results = eventRepository.search(criteria);
            log.debug("Found {} events", results.size());
            return results;
        });
    }
    
    @Override
    public Event getEventById(Long id) {
        Event event = eventRepository.findById(id)
            .orElseThrow(() -> new EventNotFoundException(id));
        
        // Suivre les vues
        eventMetrics.incrementEventViews();
        
        return event;
    }
    
    @Override
    public Offer createOffer(Long eventId, OfferDTO offerDTO) {
        Event event = getEventById(eventId);
        
        Offer offer = new Offer();
        // ... création de l'offre
        
        Offer savedOffer = offerRepository.save(offer);
        
        // Métriques
        eventMetrics.incrementOffersCreated();
        
        return savedOffer;
    }
}
```

### Reservation Service

```java
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final ReservationMetrics reservationMetrics;
    
    @Override
    public Reservation createReservation(ReservationDTO dto) {
        log.info("Creating reservation for event: {}", dto.getEventId());
        
        // Mesurer le temps de traitement
        return reservationMetrics.getReservationProcessingTimer().record(() -> {
            Reservation reservation = new Reservation();
            // ... logique métier
            
            Reservation saved = reservationRepository.save(reservation);
            
            // Métriques
            reservationMetrics.incrementReservationsCreated();
            
            log.info("Reservation created with id: {}", saved.getId());
            return saved;
        });
    }
    
    @Override
    public Reservation confirmReservation(Long id) {
        Reservation reservation = findById(id);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        
        Reservation updated = reservationRepository.save(reservation);
        
        // Métriques
        reservationMetrics.incrementReservationsConfirmed();
        
        return updated;
    }
    
    @Override
    public void cancelReservation(Long id) {
        Reservation reservation = findById(id);
        reservation.setStatus(ReservationStatus.CANCELLED);
        
        reservationRepository.save(reservation);
        
        // Métriques
        reservationMetrics.incrementReservationsCancelled();
    }
    
    // Tâche planifiée pour mettre à jour la gauge
    @Scheduled(fixedRate = 30000) // Toutes les 30 secondes
    public void updateActiveReservationsGauge() {
        long activeCount = reservationRepository.countByStatus(ReservationStatus.ACTIVE);
        reservationMetrics.setActiveReservations((int) activeCount);
    }
}
```

### Auth Service

```java
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;
    private final AuthMetrics authMetrics;
    
    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            User user = authenticateUser(request);
            String token = tokenProvider.generateToken(user);
            
            // Succès
            authMetrics.incrementLoginSuccess();
            
            return new AuthResponse(token, user);
            
        } catch (AuthenticationException e) {
            // Échec
            authMetrics.incrementLoginFailure();
            throw e;
        }
    }
    
    @Override
    public User register(RegisterRequest request) {
        User user = new User();
        // ... création utilisateur
        
        User savedUser = userRepository.save(user);
        
        // Métriques
        authMetrics.incrementRegistrations();
        
        return savedUser;
    }
    
    @Override
    public String refreshToken(String oldToken) {
        String newToken = tokenProvider.refreshToken(oldToken);
        
        // Métriques
        authMetrics.incrementTokenRefresh();
        
        return newToken;
    }
}
```

## ⚠️ Bonnes Pratiques

### 1. Placement des Métriques

✅ **BON** :
```java
public Event createEvent(EventDTO dto) {
    Event event = new Event();
    // ... logique métier
    Event saved = eventRepository.save(event);
    
    // Métriques APRÈS succès
    eventMetrics.incrementEventsCreated();
    
    return saved;
}
```

❌ **MAUVAIS** :
```java
public Event createEvent(EventDTO dto) {
    // Métriques AVANT le traitement (comptage incorrect si erreur)
    eventMetrics.incrementEventsCreated();
    
    Event event = new Event();
    Event saved = eventRepository.save(event); // Peut échouer
    
    return saved;
}
```

### 2. Gestion des Erreurs

```java
public Event createEvent(EventDTO dto) {
    try {
        Event event = new Event();
        Event saved = eventRepository.save(event);
        
        // Métriques uniquement en cas de succès
        eventMetrics.incrementEventsCreated();
        
        return saved;
        
    } catch (Exception e) {
        // NE PAS incrémenter les métriques en cas d'erreur
        log.error("Failed to create event", e);
        throw e;
    }
}
```

### 3. Timers avec Try-Finally

```java
public List<Event> searchEvents(SearchCriteria criteria) {
    Timer.Sample sample = Timer.start(meterRegistry);
    
    try {
        return eventRepository.search(criteria);
    } finally {
        // TOUJOURS arrêter le timer (même en cas d'erreur)
        sample.stop(eventMetrics.getEventSearchTimer());
    }
}
```

### 4. Tags pour Filtrage

Si vous voulez plus de détails (par exemple, par type d'événement) :

```java
@Component
public class EventMetrics {
    
    private final MeterRegistry registry;
    
    public void incrementEventsCreated(String eventType) {
        Counter.builder("events.created")
                .tag("type", eventType)  // Tag pour filtrage
                .description("Events created by type")
                .register(registry)
                .increment();
    }
}

// Utilisation
eventMetrics.incrementEventsCreated("CONCERT");
```

Requête Prometheus :
```promql
# Total tous types
sum(events_created_total)

# Par type
sum(events_created_total) by (type)

# Seulement concerts
events_created_total{type="CONCERT"}
```

## 🧪 Tester les Métriques

### 1. Vérifier Exposition

```powershell
# Voir toutes les métriques
curl http://localhost:8082/actuator/prometheus

# Filtrer métriques business
curl http://localhost:8082/actuator/prometheus | Select-String "events_created"
curl http://localhost:8082/actuator/prometheus | Select-String "reservations"
```

### 2. Consulter dans Prometheus

```
# URL
http://localhost:9090

# Requêtes
events_created_total
rate(events_created_total[5m])
increase(reservations_created_total[1h])
```

### 3. Visualiser dans Grafana

```
# URL
http://localhost:3001

# Dashboard: Business Metrics
# Panels montrent automatiquement vos métriques
```

## 📚 Ressources

- Documentation Micrometer : https://micrometer.io/docs
- Prometheus Query : https://prometheus.io/docs/prometheus/latest/querying/basics/
- Grafana Dashboards : https://grafana.com/docs/grafana/latest/dashboards/

## ✅ Checklist d'Intégration

Pour chaque service :

- [ ] Classe de métriques créée (@Component)
- [ ] Métriques injectées dans les services
- [ ] Compteurs placés après succès des opérations
- [ ] Timers utilisés pour opérations longues
- [ ] Gauges mises à jour régulièrement (scheduled)
- [ ] Tests manuels des métriques (/actuator/prometheus)
- [ ] Vérification dans Prometheus (targets UP)
- [ ] Dashboards Grafana créés/importés
- [ ] Alertes configurées si nécessaire

## 🎯 Métriques à Ajouter (Suggestions)

### Event Service
- `event.capacity.utilization` - Taux de remplissage
- `event.revenue` - Revenus générés
- `event.cancellation.rate` - Taux d'annulation

### Reservation Service  
- `reservation.payment.success` - Paiements réussis
- `reservation.payment.failure` - Échecs de paiement
- `reservation.refund` - Remboursements

### Client Service
- `client.loyalty.points` - Points de fidélité
- `client.active.sessions` - Sessions actives

Ces métriques peuvent être ajoutées en suivant le même pattern !
