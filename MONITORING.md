# Spring Boot Actuator Monitoring Documentation

## Vue d'ensemble

Ce document décrit la configuration complète du monitoring Spring Boot Actuator pour l'ensemble des microservices du système de gestion d'événements.

## Services Configurés

| Service | Port | Actuator Base URL | Description |
|---------|------|-------------------|-------------|
| **discovery-server** | 8761 | http://localhost:8761/actuator | Service de découverte Eureka |
| **api-gateway** | 8080 | http://localhost:8080/actuator | Gateway d'API |
| **auth-service** | 8085 | http://localhost:8085/actuator | Service d'authentification |
| **event-service** | 8082 | http://localhost:8082/actuator | Service de gestion des événements |
| **reservation-service** | 8083 | http://localhost:8083/actuator | Service de réservation |
| **client-service** | 8084 | http://localhost:8084/actuator | Service de gestion des clients |

---

## Endpoints Actuator Disponibles

### Endpoints Publics (sans authentification)

#### `/actuator/health`
Fournit l'état de santé du service et de ses dépendances.

**Exemple de requête :**
```bash
curl http://localhost:8082/actuator/health
```

**Réponse exemple :**
```json
{
  "status": "UP",
  "components": {
    "database": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "status": "Connection successful"
      }
    },
    "kafkaProducerHealthIndicator": {
      "status": "UP",
      "details": {
        "kafka": "Producer",
        "status": "Connected",
        "metrics-available": 42
      }
    },
    "diskSpace": {
      "status": "UP"
    }
  }
}
```

---

### Endpoints Sécurisés (nécessite ROLE_ADMIN)

Pour accéder aux endpoints sécurisés, vous devez fournir un token JWT avec le rôle ADMIN :

```bash
# Obtenir un token d'admin
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Utiliser le token pour accéder aux métriques
curl http://localhost:8082/actuator/metrics \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### `/actuator/info`
Informations sur l'application (nom, version, description, port).

**Exemple de requête :**
```bash
curl http://localhost:8082/actuator/info \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Réponse exemple :**
```json
{
  "app": {
    "name": "Event Service",
    "description": "Service de gestion des événements et offres promotionnelles",
    "version": "1.0.0",
    "port": "8082"
  }
}
```

#### `/actuator/metrics`
Liste toutes les métriques disponibles.

**Exemple de requête :**
```bash
curl http://localhost:8082/actuator/metrics \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Réponse exemple :**
```json
{
  "names": [
    "events.created",
    "events.deleted",
    "events.views",
    "offers.created",
    "event.search.duration",
    "batch.job.success",
    "batch.job.failure",
    "batch.job.duration",
    "jvm.memory.used",
    "system.cpu.usage",
    "http.server.requests"
  ]
}
```

#### `/actuator/metrics/{metricName}`
Détails d'une métrique spécifique.

**Exemple de requête :**
```bash
curl http://localhost:8082/actuator/metrics/events.created \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Réponse exemple :**
```json
{
  "name": "events.created",
  "description": "Total number of events created",
  "baseUnit": null,
  "measurements": [
    {
      "statistic": "COUNT",
      "value": 42.0
    }
  ],
  "availableTags": [
    {
      "tag": "application",
      "values": ["event-service"]
    }
  ]
}
```

#### `/actuator/prometheus`
Exposition des métriques au format Prometheus pour scraping.

**Exemple de requête :**
```bash
curl http://localhost:8082/actuator/prometheus \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Métriques Custom par Service

### Event Service (`event-service`)

| Métrique | Type | Description |
|----------|------|-------------|
| `events.created` | Counter | Nombre total d'événements créés |
| `events.deleted` | Counter | Nombre total d'événements supprimés |
| `events.views` | Counter | Nombre total de vues d'événements |
| `offers.created` | Counter | Nombre total d'offres promotionnelles créées |
| `event.search.duration` | Timer | Temps de recherche d'événements |
| `batch.job.success` | Counter | Nombre d'exécutions réussies du job batch |
| `batch.job.failure` | Counter | Nombre d'échecs du job batch |
| `batch.job.duration` | Timer | Durée d'exécution du job batch |

**Exemples d'utilisation :**
```bash
# Nombre d'événements créés
curl http://localhost:8082/actuator/metrics/events.created \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Temps moyen de recherche
curl http://localhost:8082/actuator/metrics/event.search.duration \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Statut du dernier job batch
curl http://localhost:8082/actuator/metrics/batch.job.success \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Auth Service (`auth-service`)

| Métrique | Type | Description |
|----------|------|-------------|
| `auth.login.success` | Counter | Nombre de connexions réussies |
| `auth.login.failure` | Counter | Nombre de tentatives de connexion échouées |
| `auth.register` | Counter | Nombre d'inscriptions |
| `auth.token.refresh` | Counter | Nombre de rafraîchissements de token |

**Exemples d'utilisation :**
```bash
# Taux de réussite des connexions
curl http://localhost:8085/actuator/metrics/auth.login.success \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Détection d'attaques par force brute
curl http://localhost:8085/actuator/metrics/auth.login.failure \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Reservation Service (`reservation-service`)

| Métrique | Type | Description |
|----------|------|-------------|
| `kafka.consumer.records.consumed.total` | Counter | Messages Kafka consommés |
| `kafka.producer.records.sent.total` | Counter | Messages Kafka produits |
| Spring Batch metrics (si applicable) | Various | Métriques de traitement par lot |

### Client Service, Gateway, Discovery Server

Métriques standards Spring Boot disponibles pour tous les services :
- **JVM** : `jvm.memory.used`, `jvm.threads.live`, `jvm.gc.pause`
- **HTTP** : `http.server.requests` (nombre, durée, statuts)
- **Database** : Connection pool metrics via HikariCP
- **Kafka** : Producer/Consumer metrics (pour services utilisant Kafka)

---

## Health Checks Personnalisés

### Event Service

| Health Indicator | Description |
|------------------|-------------|
| `DatabaseHealthIndicator` | Vérification de la connexion PostgreSQL (events_db) |
| `KafkaProducerHealthIndicator` | État du producer Kafka |
| `ReservationServiceHealthIndicator` | Connectivité avec reservation-service via Feign |

### Reservation Service

| Health Indicator | Description |
|------------------|-------------|
| `DatabaseHealthIndicator` | Vérification de la connexion PostgreSQL (reservations_db) |
| `KafkaHealthIndicator` | État du producer et consumer Kafka |

### Client Service & Auth Service

| Health Indicator | Description |
|------------------|-------------|
| `DatabaseHealthIndicator` | Vérification de la connexion PostgreSQL |

### API Gateway

| Health Indicator | Description |
|------------------|-------------|
| `EurekaHealthIndicator` | Vérification de la connexion à Eureka et services enregistrés |

---

## Configuration Kafka Metrics

Les services utilisant Kafka ont les métriques activées :

```yaml
spring:
  kafka:
    producer:
      properties:
        metrics.recording.level: INFO
    consumer:
      properties:
        metrics.recording.level: INFO
```

Cela expose :
- Taux de production/consommation de messages
- Latence des requêtes
- Taille des lots (batches)
- Consumer lag

---

## Intégration avec Prometheus & Grafana

### Configuration Prometheus

Créer un fichier `prometheus.yml` :

```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'spring-boot-services'
    metrics_path: '/actuator/prometheus'
    authorization:
      credentials: 'YOUR_ADMIN_JWT_TOKEN'  # Remplacer par un token valide
    static_configs:
      - targets:
          - 'localhost:8761'  # discovery-server
          - 'localhost:8080'  # api-gateway
          - 'localhost:8082'  # event-service
          - 'localhost:8083'  # reservation-service
          - 'localhost:8084'  # client-service
          - 'localhost:8085'  # auth-service
```

**Note importante :** Prometheus nécessite une authentification JWT avec ROLE_ADMIN. Pour une utilisation en production, considérez :
1. Créer un utilisateur dédié "monitoring" avec ROLE_ADMIN
2. Utiliser un token à longue durée de vie
3. Ou modifier la sécurité pour permettre l'accès depuis des IPs spécifiques

### Lancer Prometheus

```bash
docker run -d \
  --name prometheus \
  -p 9090:9090 \
  -v ./prometheus.yml:/etc/prometheus/prometheus.yml \
  prom/prometheus
```

Accès : http://localhost:9090

### Dashboards Grafana Recommandés

1. **JVM (Micrometer)** - ID: 4701
2. **Spring Boot Statistics** - ID: 6756
3. **Custom Dashboard** pour métriques métier

```bash
docker run -d \
  --name grafana \
  -p 3000:3000 \
  grafana/grafana
```

Accès : http://localhost:3000 (admin/admin)

---

## Exemples de Requêtes Utiles

### Surveillance de la Santé Globale

```bash
#!/bin/bash
# healthcheck.sh - Vérifier la santé de tous les services

services=("8761" "8080" "8082" "8083" "8084" "8085")
for port in "${services[@]}"; do
  echo "Checking service on port $port..."
  curl -s http://localhost:$port/actuator/health | jq '.status'
done
```

### Surveillance des Métriques Métier

```bash
#!/bin/bash
# business-metrics.sh - Collecter les métriques métier importantes

TOKEN="YOUR_ADMIN_JWT_TOKEN"

echo "Events created:"
curl -s -H "Authorization: Bearer $TOKEN" \
  http://localhost:8082/actuator/metrics/events.created | jq '.measurements[0].value'

echo "Login success rate:"
curl -s -H "Authorization: Bearer $TOKEN" \
  http://localhost:8085/actuator/metrics/auth.login.success | jq '.measurements[0].value'

echo "Login failures:"
curl -s -H "Authorization: Bearer $TOKEN" \
  http://localhost:8085/actuator/metrics/auth.login.failure | jq '.measurements[0].value'
```

### Surveillance du Job Batch

```bash
# Vérifier l'exécution du job de nettoyage des offres expirées
curl -s -H "Authorization: Bearer $TOKEN" \
  http://localhost:8082/actuator/metrics/batch.job.success | jq

curl -s -H "Authorization: Bearer $TOKEN" \
  http://localhost:8082/actuator/metrics/batch.job.duration | jq
```

---

## Alerting Recommendations

### Alertes Critiques

1. **Service Down** : `up{job="spring-boot-services"} == 0`
2. **Database Connection Failure** : Health check status != UP
3. **High Login Failure Rate** : `rate(auth_login_failure[5m]) > 10`
4. **Batch Job Failure** : `batch_job_failure > 0`
5. **High Memory Usage** : `jvm_memory_used_bytes / jvm_memory_max_bytes > 0.9`

### Alertes Warning

1. **Slow Response Time** : `http_server_requests_seconds_sum / http_server_requests_seconds_count > 1`
2. **Kafka Consumer Lag** : Consumer lag > 1000 messages
3. **Low Available Places** : Custom metric for event capacity < 10%

---

## Troubleshooting

### Problème : Actuator 401/403 Unauthorized

**Solution :** Vérifier que vous utilisez un token JWT valide avec ROLE_ADMIN.

```bash
# Connexion en tant qu'admin
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"your_admin_password"}'
```

### Problème : Métriques custom non visibles

**Solution :** Vérifier que les beans `MeterRegistry` sont correctement injectés et que les métriques sont enregistrées au démarrage.

```bash
# Lister toutes les métriques disponibles
curl http://localhost:8082/actuator/metrics \
  -H "Authorization: Bearer $TOKEN" | jq '.names'
```

### Problème : Health check DOWN

**Solution :** Consulter les détails du health check :

```bash
# Health details (nécessite authentification pour voir les détails)
curl http://localhost:8082/actuator/health \
  -H "Authorization: Bearer $TOKEN" | jq
```

---

## Best Practices

1. **Sécurité** : Toujours protéger les endpoints actuator (sauf `/health`) avec ROLE_ADMIN
2. **Monitoring** : Utiliser Prometheus + Grafana pour visualisation en temps réel
3. **Alerting** : Configurer des alertes sur les métriques critiques
4. **Logging** : Corréler les logs avec les métriques (utiliser trace IDs)
5. **Performance** : Les métriques ont un faible impact, mais limiter le nombre de métriques custom
6. **Documentation** : Documenter chaque métrique custom et son utilité

---

## Contact & Support

Pour toute question relative au monitoring :
- **Équipe DevOps** : devops@votre-entreprise.com
- **Documentation Spring Boot Actuator** : https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html
- **Prometheus** : https://prometheus.io/docs/
- **Grafana** : https://grafana.com/docs/
