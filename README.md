# Event Management System - Microservices Architecture

Architecture de microservices complète pour la gestion d'événements avec authentification JWT, messaging Kafka, et service discovery.

## 🏗️ Architecture

### Services
- **Discovery Server** (port 8761) - Eureka service registry
- **API Gateway** (port 8080) - Point d'entrée unique avec routage
- **Auth Service** (port 8085) - Authentification JWT centralisée
- **Event Service** (port 8082) - Gestion des événements
- **Reservation Service** (port 8083) - Gestion des réservations
- **Client Service** (port 8084) - Gestion des clients

### Technologies
- **Backend**: Spring Boot 3.2.5, Java 21+
- **Security**: Spring Security 6, JWT (jjwt 0.12.5)
- **Database**: PostgreSQL 15+
- **Messaging**: Apache Kafka
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **AOP**: Spring AOP pour la journalisation

## 🚀 Installation et Démarrage

### Prérequis
- **Java 21+** (JDK 21 ou supérieur)
- **Maven 3.8+** (ou utiliser le wrapper `mvnw`)
- **Docker** (pour PostgreSQL, Kafka, Redis)
- **PostgreSQL 15+** (via Docker ou local sur le port 5433)

### Configuration JAVA_HOME (Windows)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
```

### 1. Cloner le repository
```bash
git clone <repository-url>
cd event-system-complete
```

### 2. Créer les bases de données PostgreSQL
```sql
CREATE DATABASE events_db;
CREATE DATABASE reservations_db;
CREATE DATABASE clients_db;
CREATE DATABASE auth_db;
```

### 3. Démarrer Kafka
```bash
cd infra
docker-compose up -d
```

### 4. Compiler et démarrer
```bash
.\mvnw clean package -DskipTests
.\start-all-services.ps1
```

### 5. Tester
```powershell
.\test-jwt-final.ps1
```

## 🔐 Authentification JWT

### Login
```bash
POST http://localhost:8085/api/auth/login
{
  "username": "eventmanager",
  "password": "manager123"
}
```

### Utiliser le token
```
Authorization: Bearer <accessToken>
```

## 👥 Service Clients - API

### Endpoints disponibles

| Méthode | Endpoint | Description | Authentification |
|---------|----------|-------------|------------------|
| POST | `/api/clients/register` | Enregistrer un nouveau client | ✅ JWT |
| GET | `/api/clients/profile` | Obtenir le profil connecté | ✅ JWT |
| PUT | `/api/clients/profile` | Mettre à jour son profil | ✅ JWT |
| GET | `/api/clients/{id}` | Obtenir un client par ID | ✅ JWT |
| PUT | `/api/clients/{id}` | Mettre à jour un client | ✅ JWT |
| DELETE | `/api/clients/{id}` | Supprimer un client | ✅ JWT |
| GET | `/api/clients` | Lister tous les clients (paginé) | ✅ JWT |
| GET | `/api/clients/search?name=` | Rechercher par nom | ✅ JWT |
| GET | `/api/clients/{id}/reservations` | Historique des réservations | ✅ JWT |
| GET | `/api/clients/check-email?email=` | Vérifier si email existe | ✅ JWT |

### Exemple d'inscription client
```bash
POST http://localhost:8084/api/clients/register
Authorization: Bearer <token>
Content-Type: application/json

{
  "firstName": "Jean",
  "lastName": "Dupont",
  "email": "jean.dupont@example.com",
  "phone": "0123456789",
  "address": "123 Rue de Paris"
}
```

### Exemple de mise à jour du profil
```bash
PUT http://localhost:8084/api/clients/profile
Authorization: Bearer <token>
Content-Type: application/json

{
  "firstName": "Jean-Pierre",
  "phone": "0987654321"
}
```

### Historique des réservations (paginé)
```bash
GET http://localhost:8084/api/clients/{id}/reservations?page=0&size=10&status=CONFIRMED&sortBy=reservationDate&sortDirection=desc
Authorization: Bearer <token>
```

### Documentation Swagger
- Client Service: http://localhost:8084/swagger-ui/index.html
- Via Gateway: http://localhost:8080/client-service/swagger-ui/index.html

### Tester le Client Service seul
Pour tester uniquement le Client Service (sans tous les autres services) :

```powershell
# 1. Définir JAVA_HOME
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"

# 2. Démarrer Docker (PostgreSQL, Kafka)
cd infra
docker-compose up -d

# 3. Compiler le client-service
cd ..
.\mvnw clean package -DskipTests -pl client-service

# 4. Lancer Eureka (dans une fenêtre PowerShell)
java -jar discovery-server\target\discovery-server-0.0.1-SNAPSHOT.jar

# 5. Lancer Client Service (dans une autre fenêtre PowerShell)
java -jar client-service\target\client-service-0.0.1-SNAPSHOT.jar

# 6. Ouvrir Swagger UI
# http://localhost:8084/swagger-ui/index.html
```

## 📝 Rôles

| Rôle | Event | Reservation | Client |
|------|-------|-------------|--------|
| CLIENT | ❌ | ✅ | ✅ |
| EVENT_MANAGER | ✅ | ✅ | ❌ |
| ADMIN | ✅ | ✅ | ✅ |

## 🔧 Ports

- 8761: Eureka
- 8080: Gateway
- 8085: Auth
- 8082: Events
- 8083: Reservations
- 8084: Clients
- 5433: PostgreSQL
- 9092: Kafka

## 📊 Journalisation AOP

Le service clients utilise Spring AOP pour la journalisation automatique :

### Fonctionnalités
- ✅ Log des entrées/sorties de méthodes
- ✅ Mesure du temps d'exécution
- ✅ Log des exceptions avec stack trace
- ✅ Masquage des données sensibles (passwords, tokens)
- ✅ Alertes de performance (>1s = LENT, >500ms = MOYEN)

### Exemple de logs
```
➡️  ENTRÉE: ClientServiceImpl.registerClient() avec arguments: [ClientRegistrationDTO(...)]
⏱️  PERFORMANCE: ClientServiceImpl.registerClient() - Temps d'exécution: 45ms
✅ SORTIE: ClientServiceImpl.registerClient() - Résultat: ClientResponseDTO(...)
```

## 🧪 Tests

### Exécuter les tests unitaires
```bash
.\mvnw test -pl client-service
```

### Tests disponibles
- `ClientTest` - Tests de l'entité Client
- `ClientMapperTest` - Tests du mapper
- `ClientServiceTest` - Tests du service

## 📁 Structure du Client Service

```
client-service/
├── src/main/java/com/gestion/events/client/
│   ├── aspect/
│   │   └── LoggingAspect.java          # AOP pour journalisation
│   ├── config/
│   │   ├── OpenApiConfig.java          # Configuration Swagger
│   │   ├── RestTemplateConfig.java     # Configuration RestTemplate
│   │   └── SecurityConfig.java         # Configuration sécurité JWT
│   ├── controller/
│   │   └── ClientController.java       # Contrôleur REST
│   ├── dto/
│   │   ├── ClientProfileDTO.java       # DTO mise à jour profil
│   │   ├── ClientRegistrationDTO.java  # DTO inscription
│   │   ├── ClientResponseDTO.java      # DTO réponse
│   │   ├── PageResponseDTO.java        # DTO pagination
│   │   └── ReservationHistoryDTO.java  # DTO historique
│   ├── entity/
│   │   ├── Client.java                 # Entité JPA
│   │   └── ClientRole.java             # Enum des rôles
│   ├── exception/
│   │   ├── ClientNotFoundException.java
│   │   ├── EmailAlreadyExistsException.java
│   │   ├── GlobalExceptionHandler.java
│   │   └── ReservationServiceUnavailableException.java
│   ├── mapper/
│   │   └── ClientMapper.java           # Mapper entité/DTO
│   ├── repository/
│   │   └── ClientRepository.java       # Repository JPA
│   └── service/
│       ├── ClientService.java          # Interface service
│       └── impl/
│           └── ClientServiceImpl.java  # Implémentation
└── src/test/java/                       # Tests unitaires
```
