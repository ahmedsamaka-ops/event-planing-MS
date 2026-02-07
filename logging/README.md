# 📂 Dossier Logging

Configuration complète du système de logging centralisé avec Loki + Grafana.

## 📁 Structure

```
logging/
├── loki-config.yml                   # Configuration Loki
├── promtail-config.yml               # Configuration Promtail (file scraper)
└── grafana/
    ├── provisioning/
    │   ├── datasources/
    │   │   └── datasources.yml       # Auto-provisioning Loki datasource
    │   ├── dashboards/
    │   │   └── dashboards.yml        # Auto-provisioning dashboards
    │   └── alerting/
    │       ├── loki-alerts.yml       # Règles d'alerte
    │       └── notification-policies.yml  # Configuration notifications
    └── dashboards/
        └── microservices-logs-dashboard.json  # Dashboard principal
```

## 🚀 Démarrage Rapide

```powershell
# Démarrer la stack
.\start-logging.ps1

# OU manuellement
docker-compose -f docker-compose-logging.yml up -d
```

## 🔧 Configuration

### Loki (loki-config.yml)

- **Port** : 3100
- **Storage** : Filesystem (local)
- **Retention** : 14 jours
- **Compression** : Activée
- **Limits** : 10MB/s ingestion rate

### Promtail (promtail-config.yml)

- **Port** : 9080
- **Log path** : `/var/log/app/*.log`
- **Format** : JSON parsing automatique
- **Labels** : service, level, trace_id

### Grafana

- **Port** : 3000
- **Credentials** : admin / admin123
- **Datasource** : Loki (auto-provisioned)
- **Dashboards** : Auto-provisioned

## 📊 Dashboards Disponibles

### 1. Microservices Logs Dashboard
- Erreurs par service (pie chart)
- Logs par niveau (time series)
- Logs récents (logs panel)
- Erreurs récentes (logs panel)
- Top 10 traces (table)
- Volume de logs par service (time series)

**UID** : `microservices-logs`  
**URL** : http://localhost:3000/d/microservices-logs

## 🚨 Alertes Configurées

| Alerte | Seuil | Gravité |
|--------|-------|---------|
| **HighErrorRate** | > 5% erreurs | Warning |
| **CriticalErrors** | Logs "critical/fatal" | Critical |
| **DatabaseConnectionError** | > 3 erreurs DB | Critical |
| **AuthenticationFailures** | > 10 échecs auth | Warning |
| **CircuitBreakerOpen** | Circuit ouvert | Warning |
| **ServiceNoLogs** | Pas de logs 3min | Critical |
| **OutOfMemoryError** | OOM détecté | Critical |
| **SlowRequests** | > 10 requêtes >5s | Warning |

## 📝 Modifier la Configuration

### Ajouter un nouveau dashboard

1. Créer le fichier JSON dans `grafana/dashboards/`
2. Redémarrer Grafana : `docker-compose -f docker-compose-logging.yml restart grafana`

### Ajouter une alerte

1. Éditer `grafana/provisioning/alerting/loki-alerts.yml`
2. Ajouter une nouvelle règle
3. Redémarrer Grafana

### Configurer les notifications

1. Éditer `grafana/provisioning/alerting/notification-policies.yml`
2. Décommenter et configurer Slack/Email/etc.
3. Redémarrer Grafana

## 🔍 Tester la Configuration

```bash
# Vérifier Loki
curl http://localhost:3100/ready

# Voir les labels disponibles
curl http://localhost:3100/loki/api/v1/labels

# Tester une requête
curl -G -s "http://localhost:3100/loki/api/v1/query" \
  --data-urlencode 'query={service="event-service"}'

# Voir les métriques Loki
curl http://localhost:3100/metrics
```

## 🐛 Troubleshooting

### Loki ne démarre pas
```bash
# Voir les logs
docker logs loki

# Vérifier la configuration
docker exec loki cat /etc/loki/loki-config.yml
```

### Grafana ne trouve pas Loki
```bash
# Tester depuis Grafana
docker exec grafana-logging curl http://loki:3100/ready

# Vérifier le network
docker network inspect logging-network
```

### Dashboards manquants
```bash
# Vérifier le provisioning
docker exec grafana-logging ls /etc/grafana/provisioning/dashboards
docker exec grafana-logging ls /var/lib/grafana/dashboards

# Recharger les dashboards
# Grafana UI > Configuration > Dashboards > Reload
```

## 📚 Documentation

Pour la documentation complète, voir [../LOGGING.md](../LOGGING.md)

## 🔗 Liens Utiles

- **Loki** : http://localhost:3100
- **Grafana** : http://localhost:3000
- **Promtail Metrics** : http://localhost:9080/metrics
- **Loki Metrics** : http://localhost:3100/metrics

## 📞 Support

En cas de problème :
1. Consulter [../LOGGING.md](../LOGGING.md) (section Troubleshooting)
2. Voir les logs : `docker-compose -f ../docker-compose-logging.yml logs`
3. Tester les endpoints manuellement (voir ci-dessus)
