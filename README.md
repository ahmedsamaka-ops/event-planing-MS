# Event Management System - Microservices Architecture

Architecture de microservices complète pour la gestion d'événements avec authentification JWT, messaging Kafka, et service discovery.

## 🏗️ Architecture

### Services
- **Discovery Server** (port 8761) - Eureka service registry
- **API Gateway** (port 8080) - Point d entrée unique avec routage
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

## 🚀 Installation et Démarrage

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
