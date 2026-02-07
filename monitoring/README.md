# 📊 Monitoring Infrastructure - Prometheus & Grafana

Configuration complète du système de monitoring avec Prometheus, Grafana et Alertmanager.

## 📁 Structure

```
monitoring/
├── prometheus/
│   ├── prometheus.yml          # Configuration Prometheus (scrape configs)
│   └── alerts.yml              # 13 règles d'alerte
├── alertmanager/
│   └── alertmanager.yml        # Configuration des notifications
└── grafana/
    ├── provisioning/
    │   ├── datasources/
    │   │   └── datasources.yml # Auto-provisioning Prometheus
    │   └── dashboards/
    │       └── dashboards.yml  # Auto-provisioning dashboards
    └── dashboards/             # Dashboards JSON (à créer)
```

## 🚀 Démarrage Rapide

```powershell
# Démarrer la stack
.\start-monitoring.ps1

# OU manuellement
docker-compose -f docker-compose-monitoring.yml up -d
```

## 🔧 Configuration

### Prometheus (prometheus.yml)

- **Port** : 9090
- **Scrape Interval** : 15s
- **Retention** : 30 jours
- **Targets** : 6 microservices + node-exporter

### Grafana

- **Port** : 3001 (pour éviter conflit avec Grafana logging)
- **Credentials** : admin / admin123
- **Datasource** : Prometheus (auto-provisioned)

### Alertmanager

- **Port** : 9093
- **Routes** : Critical, Warning, Database, Performance
- **Notifications** : Webhook (configurable pour Email/Slack)

### Node Exporter

- **Port** : 9100
- **Métriques** : CPU, Memory, Disk, Network

## 📊 Métriques Collectées

### Métriques JVM (automatiques)
- `jvm_memory_used_bytes` - Utilisation mémoire
- `jvm_memory_max_bytes` - Mémoire maximale
- `jvm_gc_pause_seconds` - Temps de GC
- `jvm_threads_live` - Threads actifs
- `process_cpu_usage` - Utilisation CPU

### Métriques HTTP (automatiques)
- `http_server_requests_seconds_count` - Nombre de requêtes
- `http_server_requests_seconds_sum` - Temps total
- `http_server_requests_seconds_max` - Temps maximum

### Métriques Database (automatiques)
- `hikaricp_connections_active` - Connexions actives
- `hikaricp_connections_max` - Connexions max
- `spring_data_repository_invocations_seconds` - Temps requêtes DB

### Métriques Resilience4j (automatiques)
- `resilience4j_circuitbreaker_state` - État circuit breaker
- `resilience4j_circuitbreaker_calls_seconds` - Appels
- `resilience4j_ratelimiter_available_permissions` - Rate limiter

### Métriques Business (personnalisées)

#### Event Service
- `events_created_total` - Événements créés
- `events_deleted_total` - Événements supprimés
- `offers_created_total` - Offres créées
- `events_views_total` - Vues d'événements
- `event_search_duration_seconds` - Durée de recherche

#### Reservation Service
- `reservations_created_total` - Réservations créées
- `reservations_cancelled_total` - Réservations annulées
- `reservations_confirmed_total` - Réservations confirmées
- `reservations_active` - Réservations actives
- `reservation_processing_duration_seconds` - Durée de traitement

#### Client Service
- `clients_registered_total` - Clients enregistrés
- `clients_updated_total` - Clients mis à jour
- `clients_deleted_total` - Clients supprimés
- `clients_total` - Total clients
- `client_search_duration_seconds` - Durée de recherche

#### Auth Service
- `auth_login_success_total` - Connexions réussies
- `auth_login_failure_total` - Échecs de connexion
- `auth_register_total` - Enregistrements
- `auth_token_refresh_total` - Rafraîchissements token

## 🚨 Alertes Configurées (13)

| Alerte | Condition | Sévérité | Délai |
|--------|-----------|----------|-------|
| **ServiceDown** | Service inaccessible | Critical | 1min |
| **HighErrorRate** | > 5% d'erreurs | Warning | 5min |
| **HighLatency** | P95 > 2s | Warning | 5min |
| **HighCPUUsage** | > 80% CPU | Warning | 10min |
| **HighMemoryUsage** | > 85% heap | Warning | 5min |
| **DatabaseConnectionPoolExhausted** | > 90% connexions | Critical | 2min |
| **CircuitBreakerOpen** | Circuit ouvert | Warning | 1min |
| **HighRequestRate** | > 100 req/s | Info | 5min |
| **KafkaConsumerLag** | > 1000 messages | Warning | 5min |
| **HighGCTime** | > 10% temps GC | Warning | 5min |
| **ThreadPoolExhausted** | > 90% threads | Critical | 2min |
| **DiskSpaceLow** | < 10% disponible | Warning | 5min |
| **SlowDatabaseQueries** | P95 > 1s | Warning | 5min |

## 📈 Dashboards à Créer

### 1. Microservices Overview
- **Panels** :
  - Services status (up/down)
  - Request rate par service
  - Error rate par service
  - P95 latency par service
  - Total requests (24h)

### 2. JVM Metrics
- **Panels** :
  - Heap memory usage
  - Non-heap memory usage
  - GC time
  - GC count
  - Thread count
  - Loaded classes

### 3. Business Metrics
- **Panels** :
  - Événements créés/jour
  - Réservations créées/jour
  - Clients enregistrés/jour
  - Connexions réussies/échouées
  - Revenue metrics (si applicable)

### 4. Infrastructure
- **Panels** :
  - CPU usage
  - Memory usage
  - Disk usage
  - Network I/O
  - Database connections
  - Kafka consumer lag

## 🧪 Tester la Configuration

### Vérifier Prometheus

```powershell
# Health check
curl http://localhost:9090/-/healthy

# Voir les targets
curl http://localhost:9090/api/v1/targets | jq

# Tester une requête
curl -G http://localhost:9090/api/v1/query `
  --data-urlencode 'query=up'
```

### Vérifier les Métriques

```powershell
# Vérifier métriques d'un service
curl http://localhost:8082/actuator/prometheus

# Vérifier métriques business
curl http://localhost:8082/actuator/prometheus | Select-String "events_created"
```

### Vérifier Alertmanager

```powershell
# Health check
curl http://localhost:9093/-/healthy

# Voir les alertes actives
curl http://localhost:9093/api/v2/alerts | jq
```

## 📊 Requêtes PromQL Utiles

### Performance
```promql
# Request rate
rate(http_server_requests_seconds_count[5m])

# P95 latency
histogram_quantile(0.95, 
  sum(rate(http_server_requests_seconds_bucket[5m])) by (service, le)
)

# Error rate
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) by (service)
```

### Resources
```promql
# CPU usage
process_cpu_usage * 100

# Heap usage
jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} * 100

# Database connections
hikaricp_connections_active / hikaricp_connections_max * 100
```

### Business
```promql
# Événements créés/heure
rate(events_created_total[1h]) * 3600

# Réservations actives
reservations_active

# Taux de succès login
rate(auth_login_success_total[5m]) / 
  (rate(auth_login_success_total[5m]) + rate(auth_login_failure_total[5m]))
```

## 🔔 Configuration des Notifications

### Email (exemple)

Éditer `monitoring/alertmanager/alertmanager.yml` :

```yaml
global:
  smtp_smarthost: 'smtp.gmail.com:587'
  smtp_from: 'alerts@example.com'
  smtp_auth_username: 'your-email@gmail.com'
  smtp_auth_password: 'your-app-password'

receivers:
  - name: 'critical-alerts'
    email_configs:
      - to: 'team@example.com'
        subject: '🚨 {{ .GroupLabels.alertname }}'
```

### Slack (exemple)

```yaml
receivers:
  - name: 'critical-alerts'
    slack_configs:
      - api_url: 'https://hooks.slack.com/services/YOUR/WEBHOOK/URL'
        channel: '#alerts'
        title: '{{ .GroupLabels.alertname }}'
```

## 🐛 Troubleshooting

### Prometheus ne collecte pas les métriques

```powershell
# Vérifier les targets
curl http://localhost:9090/api/v1/targets

# Si target DOWN, vérifier que le service expose /actuator/prometheus
curl http://localhost:8082/actuator/prometheus

# Vérifier les logs Prometheus
docker logs prometheus
```

### Grafana ne se connecte pas à Prometheus

```powershell
# Tester depuis le container Grafana
docker exec grafana-monitoring curl http://prometheus:9090/-/healthy

# Vérifier la datasource dans Grafana
# Configuration > Data Sources > Prometheus > Test
```

### Alertmanager ne reçoit pas les alertes

```powershell
# Vérifier que Prometheus envoie à Alertmanager
curl http://localhost:9090/api/v1/alertmanagers

# Vérifier les règles d'alerte
curl http://localhost:9090/api/v1/rules

# Logs Alertmanager
docker logs alertmanager
```

## 📚 Documentation Complète

Voir [../MONITORING.md](../MONITORING.md) pour la documentation détaillée.

## 🔗 Liens Utiles

- **Prometheus** : http://localhost:9090
- **Prometheus Targets** : http://localhost:9090/targets
- **Prometheus Alerts** : http://localhost:9090/alerts
- **Grafana** : http://localhost:3001
- **Alertmanager** : http://localhost:9093
- **Node Exporter** : http://localhost:9100/metrics

## 📞 Support

En cas de problème :
1. Consulter [../MONITORING.md](../MONITORING.md) (section Troubleshooting)
2. Voir les logs : `docker-compose -f docker-compose-monitoring.yml logs`
3. Vérifier les targets : http://localhost:9090/targets
4. Tester les endpoints actuator des services
