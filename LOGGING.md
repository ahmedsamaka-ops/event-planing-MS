# 📝 Logging Centralisé avec Loki/Grafana

> Guide complet pour le système de logging centralisé de l'architecture microservices

## 📋 Table des Matières

- [Vue d'Ensemble](#vue-densemble)
- [Architecture](#architecture)
- [Stack Technique](#stack-technique)
- [Installation et Démarrage](#installation-et-démarrage)
- [Configuration](#configuration)
- [Correlation IDs et Distributed Tracing](#correlation-ids-et-distributed-tracing)
- [Format des Logs](#format-des-logs)
- [Niveaux de Logs](#niveaux-de-logs)
- [Dashboards Grafana](#dashboards-grafana)
- [Alertes](#alertes)
- [Requêtes LogQL](#requêtes-logql)
- [Bonnes Pratiques](#bonnes-pratiques)
- [Troubleshooting](#troubleshooting)
- [Alternative ELK Stack](#alternative-elk-stack)

---

## 🎯 Vue d'Ensemble

Le système de logging centralisé permet de :

✅ **Agréger** tous les logs des microservices dans un seul endroit  
✅ **Rechercher** efficacement dans des millions de lignes de logs  
✅ **Tracer** les requêtes à travers plusieurs services (distributed tracing)  
✅ **Alerter** automatiquement sur les erreurs et anomalies  
✅ **Visualiser** les logs en temps réel avec des dashboards  
✅ **Analyser** les patterns et tendances

### Pourquoi Loki plutôt qu'ELK ?

| Critère | Loki | ELK |
|---------|------|-----|
| **Ressources** | Léger (~200MB RAM) | Lourd (~2GB RAM) |
| **Complexité** | Simple, 1 composant | Complexe, 3 composants |
| **Storage** | Efficace (compression) | Indexation complète |
| **Coût** | Faible | Élevé |
| **Intégration** | Native avec Grafana | Kibana séparé |
| **Labels** | Indexation par labels | Indexation full-text |

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      MICROSERVICES                          │
│                                                             │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │  Event   │  │Reserv.   │  │  Auth    │  │  Client  │  │
│  │ Service  │  │ Service  │  │ Service  │  │ Service  │  │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘  │
│       │             │              │              │         │
│       │ Logback     │              │              │         │
│       │ JSON        │              │              │         │
└───────┼─────────────┼──────────────┼──────────────┼─────────┘
        │             │              │              │
        │   ┌─────────▼──────────────▼──────────────▼──┐
        │   │         Loki Appender (HTTP)             │
        │   └──────────────────┬───────────────────────┘
        │                      │
        │   ┌──────────────────▼───────────────────────┐
        │   │           LOKI (Port 3100)               │
        │   │   - Log Aggregation                      │
        │   │   - Label Indexing                       │
        │   │   - Compression & Storage                │
        │   └──────────────────┬───────────────────────┘
        │                      │
        └──────────────────────┼───────────────────────┐
                               │                       │
        ┌──────────────────────▼───────┐  ┌───────────▼────────┐
        │  GRAFANA (Port 3000)         │  │  PROMTAIL          │
        │  - Dashboards                │  │  (File Scraper)    │
        │  - LogQL Queries             │  │  Optional          │
        │  - Alerts                    │  └────────────────────┘
        └──────────────────────────────┘
```

### Flux de Données

1. **Services** → Génèrent des logs en format JSON via Logback
2. **Loki Appender** → Envoie les logs directement à Loki via HTTP
3. **Loki** → Indexe par labels, compresse et stocke
4. **Grafana** → Consulte Loki pour afficher et analyser les logs
5. **Promtail** (Optional) → Scrape les fichiers de logs locaux

---

## 🛠️ Stack Technique

### Composants Principaux

| Composant | Version | Rôle |
|-----------|---------|------|
| **Loki** | 2.9.3 | Agrégation et stockage des logs |
| **Grafana** | 10.2.3 | Visualisation et dashboards |
| **Promtail** | 2.9.3 | Scraping de fichiers (optionnel) |
| **Logback** | 1.4.x | Framework de logging Java |
| **Logstash Encoder** | 7.4 | Format JSON pour Logback |
| **Loki4j Appender** | 1.5.1 | Envoi direct à Loki |
| **Micrometer Tracing** | 1.2.x | Distributed tracing (correlation IDs) |

---

## 🚀 Installation et Démarrage

### 1. Démarrer la Stack de Logging

```bash
# Démarrer Loki + Grafana + Promtail
docker-compose -f docker-compose-logging.yml up -d

# Vérifier que tout est démarré
docker-compose -f docker-compose-logging.yml ps

# Voir les logs
docker-compose -f docker-compose-logging.yml logs -f
```

### 2. Accéder à Grafana

```
URL: http://localhost:3000
Username: admin
Password: admin123
```

### 3. Vérifier Loki

```bash
# Tester l'endpoint Loki
curl http://localhost:3100/ready

# Voir les labels disponibles
curl http://localhost:3100/loki/api/v1/labels

# Tester une requête
curl -G -s "http://localhost:3100/loki/api/v1/query" \\
  --data-urlencode 'query={service="event-service"}'
```

### 4. Démarrer les Microservices

```bash
# Les services enverront automatiquement leurs logs à Loki
cd event-service
mvnw spring-boot:run

# Répéter pour tous les services
```

---

## ⚙️ Configuration

### Configuration Logback (logback-spring.xml)

Chaque service possède une configuration Logback avec 3 appenders :

#### 1. Console Appender (JSON)
```xml
<appender name="CONSOLE_JSON" class="ch.qos.logback.core.ConsoleAppender">
    <encoder class="net.logstash.logback.encoder.LogstashEncoder">
        <includeContext>true</includeContext>
        <includeMdc>true</includeMdc>
        <customFields>{"service_name":"${springAppName}"}</customFields>
    </encoder>
</appender>
```

#### 2. File Appender (pour Promtail)
```xml
<appender name="FILE_JSON" class="ch.qos.logback.core.rolling.RollingFileAppender">
    <file>logs/${springAppName}.log</file>
    <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
        <fileNamePattern>logs/${springAppName}-%d{yyyy-MM-dd}.%i.log</fileNamePattern>
        <maxHistory>30</maxHistory>
        <totalSizeCap>1GB</totalSizeCap>
    </rollingPolicy>
</appender>
```

#### 3. Loki Appender (envoi direct)
```xml
<appender name="LOKI" class="com.github.loki4j.logback.Loki4jAppender">
    <http>
        <url>http://localhost:3100/loki/api/v1/push</url>
    </http>
    <format>
        <label>
            <pattern>service=${springAppName},host=${HOSTNAME},level=%level</pattern>
        </label>
        <message>
            <pattern>
                {
                "timestamp": "%date{ISO8601}",
                "level": "%level",
                "service": "${springAppName}",
                "trace_id": "%mdc{trace_id}",
                "span_id": "%mdc{span_id}",
                "thread": "%thread",
                "logger": "%logger{36}",
                "message": "%message",
                "exception": "%exception{full}"
                }
            </pattern>
        </message>
    </format>
    <batchSize>100</batchSize>
    <batchTimeoutMs>10000</batchTimeoutMs>
</appender>
```

### Configuration application.yaml

```yaml
# Niveaux de logs
logging:
  level:
    root: INFO
    com.eventsystem: DEBUG
    org.springframework.web: DEBUG
    org.hibernate.SQL: DEBUG
    io.micrometer.tracing: DEBUG
  loki:
    url: http://localhost:3100

# Distributed Tracing
management:
  tracing:
    sampling:
      probability: 1.0  # 100% des requêtes (ajuster en production)
  zipkin:
    tracing:
      endpoint: http://localhost:9411/api/v2/spans
```

---

## 🔗 Correlation IDs et Distributed Tracing

### Qu'est-ce qu'un Correlation ID ?

Un **Correlation ID** (ou Trace ID) est un identifiant unique qui suit une requête à travers tous les microservices.

### Architecture du Tracing

```
Client Request
     │
     ▼
┌────────────────────────┐
│   API Gateway          │  trace_id: abc123
│   span_id: 001         │
└───────────┬────────────┘
            │
            ▼
┌────────────────────────┐
│   Event Service        │  trace_id: abc123
│   span_id: 002         │  parent_span: 001
└───────────┬────────────┘
            │
            ▼
┌────────────────────────┐
│ Reservation Service    │  trace_id: abc123
│   span_id: 003         │  parent_span: 002
└────────────────────────┘
```

### Implémentation

#### 1. TracingConfig (activé dans tous les services)
```java
@Configuration
public class TracingConfig {
    @Bean
    public ObservedAspect observedAspect(ObservationRegistry registry) {
        return new ObservedAspect(registry);
    }
}
```

#### 2. LoggingFilter (logs automatiques avec trace_id)
```java
@Component
public class LoggingFilter extends OncePerRequestFilter {
    private final Tracer tracer;

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) {
        String traceId = tracer.currentSpan().context().traceId();
        String spanId = tracer.currentSpan().context().spanId();
        
        log.info("Request: method={}, uri={}, trace_id={}, span_id={}", 
                request.getMethod(), request.getRequestURI(), traceId, spanId);
        
        filterChain.doFilter(request, response);
    }
}
```

### Propagation Automatique

Micrometer Tracing propage automatiquement les IDs via :
- **HTTP Headers** : `traceparent`, `tracestate`
- **MDC (Mapped Diagnostic Context)** : Disponible dans tous les logs
- **Feign Clients** : Interception automatique
- **Kafka Messages** : Headers de messages

### Recherche par Trace ID

```logql
# Tous les logs d'une requête spécifique
{trace_id="abc123"}

# Logs d'erreur pour une trace
{trace_id="abc123", level="ERROR"}

# Timeline d'une requête
{trace_id="abc123"} | logfmt | line_format "{{.timestamp}} [{{.service}}] {{.message}}"
```

---

## 📄 Format des Logs

### Structure JSON

```json
{
  "timestamp": "2026-02-06T14:35:22.123+01:00",
  "level": "INFO",
  "service": "event-service",
  "trace_id": "abc123def456",
  "span_id": "789ghi",
  "thread": "http-nio-8082-exec-1",
  "logger": "com.eventsystem.event.controller.EventController",
  "message": "Event created successfully",
  "event_id": 42,
  "user_id": "user123"
}
```

### Champs Standards

| Champ | Description | Obligatoire |
|-------|-------------|-------------|
| `timestamp` | ISO 8601 timestamp | ✅ |
| `level` | TRACE, DEBUG, INFO, WARN, ERROR | ✅ |
| `service` | Nom du microservice | ✅ |
| `trace_id` | Distributed tracing ID | ⚠️ Recommandé |
| `span_id` | Span ID dans la trace | ⚠️ Recommandé |
| `thread` | Thread name | ✅ |
| `logger` | Logger class name | ✅ |
| `message` | Log message | ✅ |
| `exception` | Stack trace (si erreur) | 📝 Conditionnel |

### Exemple de Logs par Niveau

```java
// INFO - Événements métier importants
log.info("Event created: eventId={}, name={}", event.getId(), event.getName());

// DEBUG - Détails techniques
log.debug("Fetching event from database: id={}", eventId);

// WARN - Situations anormales mais gérables
log.warn("Slow query detected: duration={}ms, query={}", duration, query);

// ERROR - Erreurs nécessitant attention
log.error("Failed to create event: {}", request, exception);

// TRACE - Détails très verbeux (désactivé par défaut)
log.trace("Entering method: createEvent with params: {}", params);
```

---

## 📊 Niveaux de Logs

### Configuration par Service

| Service | Root | Application | Spring | Hibernate |
|---------|------|-------------|--------|-----------|
| **Event Service** | INFO | DEBUG | INFO | DEBUG |
| **Reservation Service** | INFO | DEBUG | INFO | DEBUG |
| **Client Service** | INFO | DEBUG | INFO | DEBUG |
| **Auth Service** | INFO | DEBUG | DEBUG | DEBUG |
| **API Gateway** | INFO | DEBUG | DEBUG | - |
| **Discovery Server** | INFO | INFO | INFO | - |

### Niveaux par Catégorie

```yaml
logging:
  level:
    # Application code
    com.eventsystem: DEBUG
    
    # Spring Framework
    org.springframework: INFO
    org.springframework.web: DEBUG
    org.springframework.security: INFO
    
    # Database
    org.hibernate.SQL: DEBUG
    org.hibernate.type: TRACE
    
    # Feign / HTTP Clients
    feign: DEBUG
    
    # Resilience4j
    io.github.resilience4j: DEBUG
    
    # Tracing
    io.micrometer.tracing: DEBUG
    
    # Reduce noise
    org.apache.http: WARN
    com.zaxxer.hikari: WARN
```

### Ajuster en Production

```yaml
# Production - Réduire le volume
logging:
  level:
    root: WARN
    com.eventsystem: INFO
    org.springframework.web: INFO
    org.hibernate.SQL: WARN
    io.micrometer.tracing: INFO
```

---

## 📈 Dashboards Grafana

### Dashboard Principal : "Microservices Logs"

URL: `http://localhost:3000/d/microservices-logs`

#### Panels Disponibles

1. **Erreurs par Service** (Pie Chart)
   - Répartition des erreurs par microservice
   - Identifie rapidement les services problématiques

2. **Logs par Niveau (Rate)** (Time Series)
   - Évolution du volume de logs par niveau
   - Stacked area chart (ERROR, WARN, INFO)

3. **Logs Récents** (Logs Panel)
   - Flux de logs en temps réel
   - Filtres : service, niveau, recherche

4. **Erreurs Récentes** (Logs Panel)
   - Uniquement les logs ERROR
   - Stack traces complètes

5. **Top 10 Traces** (Table)
   - Traces avec le plus de logs
   - Identifie les requêtes problématiques

6. **Volume de Logs par Service** (Time Series)
   - Trafic de logs par service
   - Détecte les pics anormaux

#### Variables de Dashboard

- **$service** : Filtre par service (multi-select)
- **$level** : Filtre par niveau (multi-select)
- **$search** : Recherche full-text

### Requêtes LogQL Utiles

```logql
# Tous les logs d'un service
{service="event-service"}

# Erreurs uniquement
{level="ERROR"}

# Logs avec recherche
{service="event-service"} |~ "create"

# Rate d'erreurs par service
sum by (service) (rate({level="ERROR"}[5m]))

# Top 10 loggers par volume
topk(10, sum by (logger) (count_over_time({service="event-service"}[1h])))

# Durée moyenne des requêtes
avg_over_time({service="event-service"} 
  | json 
  | unwrap duration [5m])

# Recherche d'exceptions spécifiques
{level="ERROR"} |~ "NullPointerException"
```

---

## 🚨 Alertes

### Alertes Configurées

#### 1. **HighErrorRate** (Warning)
- **Condition** : Taux d'erreur > 5% sur 5 minutes
- **Action** : Investigation requise
- **Exemple** : 10 erreurs sur 200 requêtes

#### 2. **CriticalErrors** (Critical)
- **Condition** : Logs contenant "critical", "fatal", "severe"
- **Action** : Intervention immédiate
- **Exemple** : `CRITICAL: Database corruption detected`

#### 3. **DatabaseConnectionError** (Critical)
- **Condition** : > 3 erreurs de connexion DB en 5 min
- **Action** : Vérifier PostgreSQL
- **Exemple** : `Unable to acquire JDBC Connection`

#### 4. **AuthenticationFailures** (Warning)
- **Condition** : > 10 échecs d'auth en 5 min
- **Action** : Possible attaque ou mauvaise config
- **Exemple** : `Invalid credentials for user`

#### 5. **CircuitBreakerOpen** (Warning)
- **Condition** : Circuit breaker s'ouvre
- **Action** : Service degradé, vérifier dépendances
- **Exemple** : `Circuit breaker OPEN for reservationService`

#### 6. **ServiceNoLogs** (Critical)
- **Condition** : Aucun log depuis 3 minutes
- **Action** : Service probablement down
- **Exemple** : Service event-service ne répond plus

#### 7. **OutOfMemoryError** (Critical)
- **Condition** : OOM détecté
- **Action** : Redémarrage requis, augmenter heap
- **Exemple** : `java.lang.OutOfMemoryError: Java heap space`

### Configuration des Notifications

#### Slack
```yaml
contactPoints:
  - name: slack-notifications
    type: slack
    settings:
      url: https://hooks.slack.com/services/YOUR/WEBHOOK
      recipient: '#alerts'
      title: '[{{ .Status }}] {{ .GroupLabels.alertname }}'
```

#### Email
```yaml
contactPoints:
  - name: email-notifications
    type: email
    settings:
      addresses: alerts@example.com
```

### Tester les Alertes

```bash
# Générer des erreurs pour tester
curl -X POST http://localhost:8082/api/events \\
  -H "Content-Type: application/json" \\
  -d '{"invalid": "data"}'

# Répéter 10 fois pour déclencher l'alerte
for i in {1..10}; do curl -X POST ...; done
```

---

## 🔍 Requêtes LogQL

### Syntaxe de Base

```logql
# Label selector
{service="event-service"}

# Multiple labels
{service="event-service", level="ERROR"}

# Regex matching
{service=~".*-service"}

# Not equal
{service!="discovery-server"}
```

### Filtres de Ligne

```logql
# Contains
{service="event-service"} |= "create"

# Not contains
{service="event-service"} != "health"

# Regex match
{service="event-service"} |~ "create|update"

# Regex not match
{service="event-service"} !~ "DEBUG"
```

### Parsing JSON

```logql
# Parse JSON et afficher champ
{service="event-service"} 
  | json 
  | line_format "{{.timestamp}} - {{.message}}"

# Filter par champ JSON
{service="event-service"} 
  | json 
  | event_id > 100

# Unwrap numeric field
{service="event-service"} 
  | json 
  | unwrap duration
```

### Agrégations

```logql
# Count
count_over_time({service="event-service"}[5m])

# Rate
rate({level="ERROR"}[1m])

# Sum par label
sum by (service) (rate({level="ERROR"}[5m]))

# Average
avg_over_time({service="event-service"} | json | unwrap duration [5m])

# Quantiles
quantile_over_time(0.99, {service="event-service"} | json | unwrap duration [5m])
```

### Exemples Pratiques

#### Recherche d'un utilisateur spécifique
```logql
{service=~".*"} 
  | json 
  | user_id="user123"
```

#### Requêtes lentes (> 1s)
```logql
{service="event-service"} 
  | json 
  | duration > 1000
  | line_format "{{.timestamp}} - {{.message}} ({{.duration}}ms)"
```

#### Exceptions groupées
```logql
topk(5, sum by (exception) (count_over_time({level="ERROR"} | json [1h])))
```

#### Timeline d'une trace
```logql
{trace_id="abc123"} 
  | json 
  | line_format "{{.timestamp}} [{{.service}}:{{.span_id}}] {{.message}}"
```

---

## ✅ Bonnes Pratiques

### 1. Logging Structuré

```java
// ❌ Mauvais - Non structuré
log.info("User 123 created event with ID 42");

// ✅ Bon - Structuré avec paramètres
log.info("User created event: userId={}, eventId={}", userId, eventId);

// ✅ Excellent - Avec contexte métier
log.info("Event created: eventId={}, name={}, capacity={}, createdBy={}", 
    event.getId(), event.getName(), event.getCapacity(), userId);
```

### 2. Niveaux de Logs Appropriés

```java
// INFO - Événements métier
log.info("Payment processed: amount={}, orderId={}", amount, orderId);

// DEBUG - Détails techniques
log.debug("Querying database: sql={}, params={}", sql, params);

// WARN - Situations anormales
log.warn("Retry attempt {}/{} failed: service={}", attempt, maxAttempts, service);

// ERROR - Erreurs avec contexte
log.error("Failed to process order: orderId={}, reason={}", orderId, reason, e);
```

### 3. Pas de PII (Personal Identifiable Information)

```java
// ❌ Éviter de logger des données sensibles
log.info("User login: email={}, password={}", email, password);

// ✅ Logger uniquement l'ID
log.info("User login: userId={}", userId);

// ✅ Masquer les données sensibles
log.info("Payment: cardNumber={}****, amount={}", 
    cardNumber.substring(0, 4), amount);
```

### 4. Utiliser MDC pour le Contexte

```java
// Ajouter au contexte
MDC.put("userId", user.getId());
MDC.put("correlationId", correlationId);

try {
    // Tous les logs auront userId et correlationId
    log.info("Processing request");
    processRequest();
} finally {
    // Nettoyer le contexte
    MDC.clear();
}
```

### 5. Performance

```java
// ❌ Coûteux si DEBUG désactivé
log.debug("Data: " + expensiveOperation());

// ✅ Évaluation lazy
log.debug("Data: {}", () -> expensiveOperation());

// ✅ Guard clause
if (log.isDebugEnabled()) {
    log.debug("Data: {}", expensiveOperation());
}
```

### 6. Logs d'Erreur Complets

```java
// ❌ Perte de la stack trace
log.error("Error: " + e.getMessage());

// ✅ Stack trace complète
log.error("Failed to process: orderId={}", orderId, e);

// ✅ Avec contexte
log.error("Failed to process order: orderId={}, status={}, reason={}", 
    orderId, order.getStatus(), e.getMessage(), e);
```

---

## 🔧 Troubleshooting

### Problème : Logs n'apparaissent pas dans Loki

#### Vérifications

1. **Loki est accessible**
```bash
curl http://localhost:3100/ready
```

2. **URL Loki correcte dans logback-spring.xml**
```xml
<url>http://localhost:3100/loki/api/v1/push</url>
```

3. **Logs du service**
```bash
# Voir si Loki appender fonctionne
cd event-service
tail -f logs/event-service.log
```

4. **Vérifier les métriques Loki**
```bash
curl http://localhost:3100/metrics | grep loki_request
```

#### Solutions

- Redémarrer Loki : `docker-compose -f docker-compose-logging.yml restart loki`
- Vérifier les firewalls
- Augmenter `batchTimeoutMs` dans logback-spring.xml

### Problème : Pas de trace_id dans les logs

#### Vérifications

1. **TracingConfig chargé**
```bash
# Vérifier dans les logs de démarrage
grep "TracingConfig" event-service.log
```

2. **Dépendances présentes**
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
```

3. **Configuration tracing active**
```yaml
management:
  tracing:
    sampling:
      probability: 1.0
```

#### Solutions

- Redémarrer le service
- Vérifier que `@Component` est sur `LoggingFilter`
- Passer par API Gateway (propage les headers)

### Problème : Grafana ne trouve pas la datasource Loki

#### Vérifications

1. **Loki accessible depuis Grafana**
```bash
docker exec grafana-logging curl http://loki:3100/ready
```

2. **Datasource configurée**
```yaml
# logging/grafana/provisioning/datasources/datasources.yml
- name: Loki
  type: loki
  url: http://loki:3100
```

#### Solutions

- Recréer la datasource manuellement dans Grafana
- Vérifier networks Docker
- Redémarrer Grafana

### Problème : Dashboards ne chargent pas

#### Solutions

- Vérifier permissions fichiers : `chmod 644 logging/grafana/dashboards/*.json`
- Recharger provisioning : Settings → Dashboard → Reload

### Problème : Alertes ne se déclenchent pas

#### Vérifications

1. **Règles d'alerte chargées**
- Grafana → Alerting → Alert rules

2. **Contact points configurés**
- Grafana → Alerting → Contact points

#### Solutions

- Tester manuellement : Alerting → Alert rules → Test
- Vérifier les logs Grafana : `docker logs grafana-logging`

---

## 🔄 Alternative : ELK Stack

Si vous préférez utiliser Elasticsearch + Logstash + Kibana :

### Docker Compose ELK

```yaml
# Décommenter dans docker-compose-logging.yml
services:
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.11.3
    ports:
      - "9200:9200"
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false

  logstash:
    image: docker.elastic.co/logstash/logstash:8.11.3
    ports:
      - "5000:5000"
    volumes:
      - ./logging/logstash/logstash.conf:/usr/share/logstash/pipeline/logstash.conf

  kibana:
    image: docker.elastic.co/kibana/kibana:8.11.3
    ports:
      - "5601:5601"
    environment:
      - ELASTICSEARCH_HOSTS=http://elasticsearch:9200
```

### Configuration Logstash

```conf
# logging/logstash/logstash.conf
input {
  tcp {
    port => 5000
    codec => json
  }
}

filter {
  # Parse JSON logs
  json {
    source => "message"
  }
  
  # Extract trace info
  if [trace_id] {
    mutate {
      add_field => { "[@metadata][trace_id]" => "%{trace_id}" }
    }
  }
}

output {
  elasticsearch {
    hosts => ["elasticsearch:9200"]
    index => "microservices-logs-%{+YYYY.MM.dd}"
  }
}
```

### Logback pour Logstash

```xml
<!-- Remplacer Loki appender par -->
<appender name="LOGSTASH" class="net.logstash.logback.appender.LogstashTcpSocketAppender">
    <destination>localhost:5000</destination>
    <encoder class="net.logstash.logback.encoder.LogstashEncoder">
        <includeMdc>true</includeMdc>
    </encoder>
</appender>
```

### Avantages/Inconvénients

| Aspect | Loki | ELK |
|--------|------|-----|
| Setup | ⚡ Rapide | ⏱ Complexe |
| Ressources | 🟢 Léger | 🔴 Lourd |
| Recherche | 🟡 Par labels | 🟢 Full-text |
| Coût | 🟢 Gratuit | 🟡 Payant (X-Pack) |
| Écosystème | Grafana | Kibana |

---

## 📚 Ressources

### Documentation Officielle

- **Loki** : https://grafana.com/docs/loki/latest/
- **Grafana** : https://grafana.com/docs/grafana/latest/
- **LogQL** : https://grafana.com/docs/loki/latest/logql/
- **Micrometer Tracing** : https://micrometer.io/docs/tracing
- **Logback** : https://logback.qos.ch/documentation.html

### Exemples de Requêtes

- https://grafana.com/docs/loki/latest/logql/log_queries/
- https://github.com/grafana/loki/tree/main/examples

### Communauté

- **Slack Grafana** : https://slack.grafana.com/
- **Forum** : https://community.grafana.com/

---

## 🎯 Checklist de Vérification

Avant de déployer en production :

- [ ] ✅ Loki démarré et accessible
- [ ] ✅ Grafana accessible avec datasource Loki
- [ ] ✅ Tous les services envoient des logs
- [ ] ✅ Trace IDs présents dans tous les logs
- [ ] ✅ Dashboard "Microservices Logs" fonctionnel
- [ ] ✅ Alertes configurées et testées
- [ ] ✅ Contact points configurés (Slack/Email)
- [ ] ✅ Rétention configurée (14 jours par défaut)
- [ ] ✅ Niveaux de logs ajustés pour production
- [ ] ✅ Rotation des logs fichiers configurée
- [ ] ✅ Monitoring de Loki lui-même (métriques)
- [ ] ✅ Backup de la configuration Grafana

---

## 📞 Support

Pour toute question ou problème :

1. Consulter les logs : `docker-compose -f docker-compose-logging.yml logs`
2. Vérifier le troubleshooting ci-dessus
3. Tester les endpoints manuellement
4. Consulter la documentation officielle

---

**Version** : 1.0.0  
**Dernière mise à jour** : Février 2026  
**Auteur** : Events Management System Team
