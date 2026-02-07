# Scripts de Test Resilience4j

Ce dossier contient des scripts pour tester manuellement les patterns de résilience implémentés avec Resilience4j.

## Scripts Disponibles

### Windows
```powershell
.\test-resilience.ps1
```

### Linux/Mac
```bash
chmod +x test-resilience.sh
./test-resilience.sh
```

## Tests Disponibles

### 1. Circuit Breaker CLOSED (État Normal)
- Vérifie que le circuit breaker fonctionne en mode normal
- L'appel à `/api/events/1/statistics` doit réussir
- État du circuit: `CLOSED`

### 2. Fallback (Service Down)
- **Prérequis:** Arrêter `reservation-service`
- Vérifie que le fallback retourne des valeurs par défaut
- `reservationCount` doit être `0`
- Aucune erreur n'est propagée à l'utilisateur

### 3. Circuit Breaker OPEN
- **Prérequis:** `reservation-service` toujours arrêté
- Envoie 10 requêtes pour déclencher l'ouverture du circuit
- Après 50% d'échecs sur 20 appels, le circuit doit s'ouvrir
- État du circuit: `OPEN` ou `HALF_OPEN`

### 4. Rate Limiter
- **Prérequis:** Redémarrer `reservation-service`
- Envoie 15 requêtes simultanées
- Limite configurée: 10 requêtes/seconde
- Au moins 5 requêtes doivent être rejetées

### 5. Gateway Circuit Breaker
- **Prérequis:** Arrêter `event-service`
- Teste le circuit breaker au niveau du gateway
- Doit retourner une réponse fallback avec code 503

### 6. Métriques Actuator
- Affiche toutes les métriques Resilience4j disponibles
- État détaillé des circuit breakers
- État des rate limiters
- Aucun prérequis, tous les services doivent être actifs

## Prérequis

### Services
Tous les services doivent être démarrés avant de lancer les tests:
```bash
# Terminal 1 - Eureka
cd discovery-server
mvnw spring-boot:run

# Terminal 2 - API Gateway
cd api-gateway
mvnw spring-boot:run

# Terminal 3 - Auth Service
cd auth-service
mvnw spring-boot:run

# Terminal 4 - Event Service
cd event-service
mvnw spring-boot:run

# Terminal 5 - Reservation Service
cd reservation-service
mvnw spring-boot:run

# Terminal 6 - Client Service
cd client-service
mvnw spring-boot:run
```

### Authentification
Les scripts se connectent automatiquement avec:
- **Username:** admin
- **Password:** admin123

Assurez-vous que ces credentials existent dans votre base de données.

### Dépendances (Linux/Mac uniquement)
- `jq` pour le parsing JSON
  ```bash
  # Ubuntu/Debian
  sudo apt-get install jq
  
  # macOS
  brew install jq
  ```

## Utilisation

### Mode Interactif
Les scripts affichent un menu interactif:
```
=========================================
Menu de Test
=========================================
1. Test 1: Circuit Breaker CLOSED
2. Test 2: Fallback (service down)
3. Test 3: Circuit Breaker OPEN
4. Test 4: Rate Limiter
5. Test 5: Gateway Circuit Breaker
6. Test 6: Métriques Actuator
7. Exécuter tous les tests
0. Quitter

Choisir un test (0-7):
```

### Exécution Automatique
Pour exécuter tous les tests d'un coup, choisir l'option `7`.

## Résultats Attendus

### ✅ Circuit Breaker Fonctionnel
```json
{
  "state": "CLOSED",
  "failureRate": "0.0%",
  "slowCallRate": "0.0%"
}
```

### ✅ Fallback Activé
```json
{
  "eventId": 1,
  "reservationCount": 0,
  "attendeeCount": 0
}
```

### ✅ Circuit OPEN
```json
{
  "state": "OPEN",
  "failureRate": "100.0%",
  "bufferedCalls": 20
}
```

### ✅ Rate Limiter
```
Résultats:
  - Succès: 10
  - Échecs: 5
✅ Rate Limiter actif (certaines requêtes rejetées)
```

## Endpoints Testés

| Endpoint | Pattern | Fallback |
|----------|---------|----------|
| `/api/events/{id}/statistics` | Circuit Breaker, Retry, Rate Limiter, Bulkhead | `reservationCount: 0` |
| `/api/events/{id}` (via Gateway) | Gateway Circuit Breaker | Fallback Controller |
| `/actuator/circuitbreakers` | - | - |
| `/actuator/ratelimiters` | - | - |

## Configuration Testée

### Circuit Breaker
```yaml
sliding-window-size: 20
failure-rate-threshold: 50
wait-duration-in-open-state: 15s
```

### Retry
```yaml
max-attempts: 3
wait-duration: 2s
exponential-backoff-multiplier: 2
```

### Rate Limiter
```yaml
limit-for-period: 10
limit-refresh-period: 1s
```

### Bulkhead
```yaml
max-concurrent-calls: 10
max-wait-duration: 1s
```

## Troubleshooting

### Erreur d'authentification
```
❌ Échec de l'authentification
```
**Solution:** Vérifier que `auth-service` est démarré et que les credentials sont corrects.

### Timeout de connexion
```
❌ Erreur: Connection refused
```
**Solution:** Vérifier que le service concerné est démarré sur le bon port.

### Tous les tests réussissent (Rate Limiter)
```
⚠️ Toutes les requêtes ont réussi
```
**Solution:** Les requêtes n'ont peut-être pas été envoyées assez rapidement. C'est normal dans certains environnements.

### Circuit ne s'ouvre pas
**Cause:** Il faut au moins 20 appels dans la fenêtre glissante avec 50% d'échecs.
**Solution:** Exécuter le test plusieurs fois ou ajuster la configuration.

## Tests Automatisés

Pour des tests plus rigoureux, utiliser les tests JUnit:
```bash
cd event-service
mvnw test -Dtest=CircuitBreakerTest
mvnw test -Dtest=Resilience4jActuatorTest
```

## Documentation

Pour plus de détails sur l'implémentation, consulter:
- [RESILIENCE4J.md](../RESILIENCE4J.md) - Documentation complète de Resilience4j
- [MONITORING.md](../MONITORING.md) - Documentation du monitoring

## Support

En cas de problème:
1. Vérifier que tous les services sont démarrés
2. Vérifier les logs des services
3. Consulter la documentation Resilience4j
4. Vérifier la configuration dans `application.yaml`
