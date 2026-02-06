# Resilience4j - Documentation de Résilience

## Vue d'ensemble

Ce document décrit l'implémentation complète de **Resilience4j** pour gérer les défaillances de services et assurer la résilience du système de gestion d'événements.

## Patterns Implémentés

### 1. **Circuit Breaker** 🔌
Empêche les appels répétés vers un service défaillant et permet une récupération progressive.

### 2. **Retry** 🔄
Réessaye automatiquement les appels échoués avec backoff exponentiel.

### 3. **Rate Limiter** ⏱️
Limite le nombre d'appels par période pour éviter la surcharge.

### 4. **Bulkhead** 🚧
Limite les appels concurrents pour isoler les ressources.

---

## Services Configurés

| Service | Patterns Actifs | Métriques |
|---------|----------------|-----------|
| **event-service** | Circuit Breaker, Retry, Rate Limiter, Bulkhead | ✅ |
| **reservation-service** | Circuit Breaker, Retry | ✅ |
| **api-gateway** | Circuit Breaker, Time Limiter | ✅ |

---

## Configuration Circuit Breaker

### Event Service - `reservationService`

```yaml
resilience4j:
  circuitbreaker:
    instances:
      reservationService:
        sliding-window-size: 20              # Taille de la fenêtre glissante
        minimum-number-of-calls: 10          # Nombre minimum d'appels avant évaluation
        wait-duration-in-open-state: 15s     # Durée en état OPEN avant HALF_OPEN
        failure-rate-threshold: 50           # Seuil de taux d'échec (50%)
        permitted-number-of-calls-in-half-open-state: 3  # Appels de test en HALF_OPEN
```

### États du Circuit Breaker

1. **CLOSED** (Normal) : Tous les appels passent
2. **OPEN** (Défaillant) : Tous les appels sont bloqués, fallback activé
3. **HALF_OPEN** (Test) : Quelques appels de test pour vérifier la récupération

---

## Configuration Retry

```yaml
resilience4j:
  retry:
    instances:
      reservationService:
        max-attempts: 3                        # 3 tentatives maximum
        wait-duration: 1s                      # 1 seconde entre tentatives
        enable-exponential-backoff: true       # Backoff exponentiel activé
        exponential-backoff-multiplier: 2      # Multiplie par 2 à chaque retry
```

**Séquence de retry** :
- Tentative 1 : Immédiate
- Tentative 2 : Après 1 seconde
- Tentative 3 : Après 2 secondes (1s * 2)

---

## Configuration Rate Limiter

```yaml
resilience4j:
  ratelimiter:
    instances:
      reservationService:
        limit-for-period: 10        # 10 appels maximum
        limit-refresh-period: 1s    # Par seconde
        timeout-duration: 0s        # Échec immédiat si limite atteinte
```

**Comportement** : Maximum 10 appels par seconde vers `reservation-service`. Au-delà, erreur immédiate.

---

## Configuration Bulkhead

```yaml
resilience4j:
  bulkhead:
    instances:
      reservationService:
        max-concurrent-calls: 10    # 10 appels concurrents max
        max-wait-duration: 0ms      # Pas d'attente si limite atteinte
```

**Comportement** : Maximum 10 threads simultanés pour appeler `reservation-service`. Isolation des ressources.

---

## Implémentation

### Wrapper avec Annotations

```java
@Service
public class ReservationClientWrapper {

    private final ReservationClient reservationClient;

    @CircuitBreaker(name = "reservationService", fallbackMethod = "getReservationCountFallback")
    @Retry(name = "reservationService")
    @RateLimiter(name = "reservationService")
    @Bulkhead(name = "reservationService")
    public Long getReservationCount(Long eventId) {
        return reservationClient.getReservationCount(eventId);
    }

    // Fallback method
    private Long getReservationCountFallback(Long eventId, Exception ex) {
        log.error("Fallback triggered for event {}: {}", eventId, ex.getMessage());
        return 0L;
    }
}
```

### API Gateway - Filtres Circuit Breaker

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: event-service
          uri: lb://event-service
          filters:
            - name: CircuitBreaker
              args:
                name: eventService
                fallbackUri: forward:/fallback/event-service
```

---

## Endpoints Actuator

### Vérifier l'État des Circuit Breakers

```bash
# État de santé avec circuit breakers
curl http://localhost:8082/actuator/health \
  -H "Authorization: Bearer $TOKEN"
```

**Réponse exemple** :
```json
{
  "status": "UP",
  "components": {
    "circuitBreakers": {
      "status": "UP",
      "details": {
        "reservationService": {
          "status": "UP",
          "details": {
            "state": "CLOSED",
            "failureRate": "0.0%",
            "slowCallRate": "0.0%",
            "bufferedCalls": 5,
            "failedCalls": 0,
            "slowCalls": 0,
            "notPermittedCalls": 0
          }
        }
      }
    }
  }
}
```

### Liste des Circuit Breakers

```bash
curl http://localhost:8082/actuator/circuitbreakers \
  -H "Authorization: Bearer $TOKEN"
```

**Réponse** :
```json
{
  "circuitBreakers": {
    "reservationService": {
      "state": "CLOSED",
      "metrics": {
        "failureRate": 0.0,
        "numberOfBufferedCalls": 10,
        "numberOfFailedCalls": 0,
        "numberOfSuccessfulCalls": 10
      }
    }
  }
}
```

### Métriques Prometheus

```bash
curl http://localhost:8082/actuator/metrics/resilience4j.circuitbreaker.calls \
  -H "Authorization: Bearer $TOKEN"
```

**Métriques disponibles** :
- `resilience4j.circuitbreaker.calls` : Nombre d'appels (success/failed)
- `resilience4j.circuitbreaker.state` : État actuel (0=CLOSED, 1=OPEN, 2=HALF_OPEN)
- `resilience4j.circuitbreaker.failure.rate` : Taux d'échec
- `resilience4j.retry.calls` : Appels avec retry
- `resilience4j.ratelimiter.available.permissions` : Permissions disponibles
- `resilience4j.bulkhead.available.concurrent.calls` : Appels concurrents disponibles

---

## Scénarios de Test

### Test 1 : Circuit Breaker Normal (CLOSED)

**Étapes** :
1. Démarrer `event-service` et `reservation-service`
2. Appeler `/api/events/1/statistics`
3. Vérifier que l'appel réussit

```bash
curl http://localhost:8082/api/events/1/statistics \
  -H "Authorization: Bearer $TOKEN"
```

**Résultat attendu** : Réponse avec statistiques complètes.

---

### Test 2 : Fallback (Service Down)

**Étapes** :
1. Démarrer `event-service`
2. **Arrêter** `reservation-service`
3. Appeler `/api/events/1/statistics`

```bash
# Arrêter reservation-service
curl -X POST http://localhost:8083/actuator/shutdown

# Appeler event-service
curl http://localhost:8082/api/events/1/statistics \
  -H "Authorization: Bearer $TOKEN"
```

**Résultat attendu** :
- `reservationCount`: 0 (valeur de fallback)
- Aucune erreur 500
- Logs : "Fallback triggered for event 1"

---

### Test 3 : Circuit Breaker OPEN (Défaillances répétées)

**Étapes** :
1. Arrêter `reservation-service`
2. Appeler 10 fois `/api/events/1/statistics` rapidement

```bash
for i in {1..10}; do
  curl http://localhost:8082/api/events/1/statistics \
    -H "Authorization: Bearer $TOKEN"
  echo "Call $i"
done

# Vérifier l'état du circuit breaker
curl http://localhost:8082/actuator/circuitbreakers \
  -H "Authorization: Bearer $TOKEN"
```

**Résultat attendu** :
- État : `"state": "OPEN"`
- Appels suivants : Échec immédiat sans appeler le service
- Fallback activé automatiquement

---

### Test 4 : Retry Mechanism

**Étapes** :
1. Simuler une défaillance temporaire (service instable)
2. Observer les logs de retry

**Logs attendus** :
```
2026-02-06 10:00:00 INFO  - Calling reservation service to get count for event 1
2026-02-06 10:00:01 WARN  - Retry attempt 1 for reservationService
2026-02-06 10:00:03 WARN  - Retry attempt 2 for reservationService
2026-02-06 10:00:07 INFO  - Call succeeded after 3 attempts
```

---

### Test 5 : Rate Limiter

**Étapes** :
1. Envoyer 15 requêtes rapidement (limite : 10/seconde)

```bash
for i in {1..15}; do
  curl http://localhost:8082/api/events/1/statistics \
    -H "Authorization: Bearer $TOKEN" &
done
wait
```

**Résultat attendu** :
- 10 premières requêtes : Succès
- 5 dernières requêtes : Erreur `429 Too Many Requests` ou fallback

---

### Test 6 : Bulkhead (Concurrence)

**Étapes** :
1. Lancer 15 appels concurrents (limite : 10)

```bash
for i in {1..15}; do
  (curl http://localhost:8082/api/events/1/statistics \
    -H "Authorization: Bearer $TOKEN" &)
done
```

**Résultat attendu** :
- 10 appels traités simultanément
- 5 appels rejetés ou en attente

---

### Test 7 : Gateway Circuit Breaker

**Étapes** :
1. Arrêter `event-service`
2. Appeler via le gateway

```bash
curl http://localhost:8080/api/events/1 \
  -H "Authorization: Bearer $TOKEN"
```

**Résultat attendu** :
```json
{
  "timestamp": "2026-02-06T10:00:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Event Service is temporarily unavailable. Please try again later.",
  "service": "Event Service"
}
```

---

## Tests Automatisés

### Exécuter les Tests

```bash
cd event-service
.\mvnw test -Dtest=CircuitBreakerTest
.\mvnw test -Dtest=Resilience4jActuatorTest
```

### Tests Disponibles

| Test | Description |
|------|-------------|
| `testCircuitBreakerClosedState_SuccessfulCall` | Appel réussi en état CLOSED |
| `testCircuitBreakerFallback_OnException` | Fallback sur exception |
| `testCircuitBreakerOpensAfterFailureThreshold` | Ouverture après seuil |
| `testRetryMechanism` | Retry avec succès final |
| `testFallbackForGetReservationStats` | Fallback map vide |
| `testCircuitBreakersActuatorEndpoint` | Exposition Actuator |
| `testRateLimitersActuatorEndpoint` | Métriques Rate Limiter |

---

## Monitoring en Production

### Dashboard Grafana Recommandé

**Métriques à surveiller** :
1. **Taux d'échec** : `resilience4j.circuitbreaker.failure.rate`
2. **État du circuit** : `resilience4j.circuitbreaker.state`
3. **Appels rejetés** : `resilience4j.circuitbreaker.not.permitted.calls`
4. **Retry success rate** : `resilience4j.retry.calls{kind="successful_with_retry"}`

### Alertes Recommandées

```yaml
# Prometheus Alert Rules
groups:
  - name: resilience4j
    rules:
      - alert: CircuitBreakerOpen
        expr: resilience4j_circuitbreaker_state == 1
        for: 2m
        annotations:
          summary: "Circuit Breaker {{ $labels.name }} is OPEN"
      
      - alert: HighFailureRate
        expr: resilience4j_circuitbreaker_failure_rate > 50
        for: 5m
        annotations:
          summary: "High failure rate on {{ $labels.name }}"
```

---

## Troubleshooting

### Problème : Circuit Breaker toujours OPEN

**Causes possibles** :
1. Service cible réellement down
2. Timeout trop court
3. Taux d'échec trop bas

**Solution** :
```bash
# Vérifier l'état du service
curl http://localhost:8083/actuator/health

# Réinitialiser manuellement via actuator (si endpoint activé)
curl -X POST http://localhost:8082/actuator/circuitbreakers/reservationService/reset
```

### Problème : Fallback non déclenché

**Causes** :
1. Mauvaise signature de méthode fallback
2. Exception non configurée dans `record-exceptions`

**Solution** :
```java
// Signature correcte : mêmes paramètres + Exception
private Long getReservationCountFallback(Long eventId, Exception ex) {
    // ...
}
```

### Problème : Rate Limiter trop strict

**Solution** : Augmenter `limit-for-period` dans `application.yaml`

```yaml
resilience4j:
  ratelimiter:
    instances:
      reservationService:
        limit-for-period: 50  # Au lieu de 10
```

---

## Best Practices

1. **Toujours définir des fallbacks** : Ne jamais laisser propager les exceptions.
2. **Surveillance continue** : Monitorer l'état des circuit breakers en production.
3. **Tuning progressif** : Ajuster les seuils basés sur le comportement réel.
4. **Tests de charge** : Valider les limites avec des tests de charge réalistes.
5. **Logs détaillés** : Logger chaque déclenchement de fallback pour analyse.

---

## Références

- [Resilience4j Documentation](https://resilience4j.readme.io/)
- [Spring Cloud Circuit Breaker](https://spring.io/projects/spring-cloud-circuitbreaker)
- [Monitoring Docs](./MONITORING.md)

---

**Dernière mise à jour** : Février 2026
