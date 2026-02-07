# Software Design Document (SDD)
## Event Management System - Microservices Architecture

---

**Version:** 1.0  
**Date:** 1 Février 2026  
**Status:** Final  
**Auteur:** Équipe Architecture  
**Classification:** Interne

---

## Historique des révisions

| Version | Date | Auteur | Description |
|---------|------|--------|-------------|
| 0.1 | 15 Jan 2026 | Équipe Dev | Draft initial |
| 0.5 | 25 Jan 2026 | Architecte | Review architecture |
| 1.0 | 1 Fév 2026 | Lead Tech | Version finale approuvée |

---

## Approbations

| Rôle | Nom | Signature | Date |
|------|-----|-----------|------|
| Architecte Principal | | | |
| Lead Développeur | | | |
| Product Owner | | | |
| Responsable Sécurité | | | |

---

# Table des matières

1. [Vue d'ensemble et objectifs du projet](#1-vue-densemble-et-objectifs-du-projet)
   - 1.1 [Contexte](#11-contexte)
   - 1.2 [Objectifs](#12-objectifs)
   - 1.3 [Portée](#13-portée)
   - 1.4 [Parties prenantes](#14-parties-prenantes)
   - 1.5 [Contraintes](#15-contraintes)

2. [Architecture globale](#2-architecture-globale)
   - 2.1 [Vue conceptuelle (C4 - Niveau 1)](#21-vue-conceptuelle-c4---niveau-1)
   - 2.2 [Vue containers (C4 - Niveau 2)](#22-vue-containers-c4---niveau-2)
   - 2.3 [Vue composants (C4 - Niveau 3)](#23-vue-composants-c4---niveau-3)
   - 2.4 [Architecture de déploiement](#24-architecture-de-déploiement)
   - 2.5 [Patterns architecturaux](#25-patterns-architecturaux)

3. [Conception détaillée par microservice](#3-conception-détaillée-par-microservice)
   - 3.1 [Discovery Server (Eureka)](#31-discovery-server-eureka)
   - 3.2 [API Gateway](#32-api-gateway)
   - 3.3 [Auth Service](#33-auth-service)
   - 3.4 [Event Service](#34-event-service)
   - 3.5 [Reservation Service](#35-reservation-service)
   - 3.6 [Client Service](#36-client-service)

4. [Modèle de données](#4-modèle-de-données)
   - 4.1 [Modèle Conceptuel de Données (MCD)](#41-modèle-conceptuel-de-données-mcd)
   - 4.2 [Modèle Logique de Données (MLD)](#42-modèle-logique-de-données-mld)
   - 4.3 [Diagrammes de classes](#43-diagrammes-de-classes)
   - 4.4 [Schémas de bases de données](#44-schémas-de-bases-de-données)

5. [Spécifications API](#5-spécifications-api)
   - 5.1 [API Gateway endpoints](#51-api-gateway-endpoints)
   - 5.2 [Auth Service API](#52-auth-service-api)
   - 5.3 [Event Service API](#53-event-service-api)
   - 5.4 [Reservation Service API](#54-reservation-service-api)
   - 5.5 [Client Service API](#55-client-service-api)

6. [Événements et messages asynchrones](#6-événements-et-messages-asynchrones)
   - 6.1 [Architecture Kafka](#61-architecture-kafka)
   - 6.2 [Topics et partitions](#62-topics-et-partitions)
   - 6.3 [Schémas des événements](#63-schémas-des-événements)
   - 6.4 [Producteurs et consommateurs](#64-producteurs-et-consommateurs)

7. [Sécurité et authentification](#7-sécurité-et-authentification)
   - 7.1 [Stratégie de sécurité](#71-stratégie-de-sécurité)
   - 7.2 [Authentification JWT](#72-authentification-jwt)
   - 7.3 [Autorisation RBAC](#73-autorisation-rbac)
   - 7.4 [Gestion des secrets](#74-gestion-des-secrets)
   - 7.5 [CORS et CSRF](#75-cors-et-csrf)

8. [Gestion des transactions distribuées](#8-gestion-des-transactions-distribuées)
   - 8.1 [Pattern Saga](#81-pattern-saga)
   - 8.2 [Choreography vs Orchestration](#82-choreography-vs-orchestration)
   - 8.3 [Compensation et rollback](#83-compensation-et-rollback)
   - 8.4 [Idempotence](#84-idempotence)

9. [Patterns et best practices](#9-patterns-et-best-practices)
   - 9.1 [Design patterns](#91-design-patterns)
   - 9.2 [Microservices patterns](#92-microservices-patterns)
   - 9.3 [Resilience patterns](#93-resilience-patterns)
   - 9.4 [Data patterns](#94-data-patterns)

10. [Configuration et déploiement](#10-configuration-et-déploiement)
    - 10.1 [Environnements](#101-environnements)
    - 10.2 [Configuration externalisée](#102-configuration-externalisée)
    - 10.3 [CI/CD Pipeline](#103-cicd-pipeline)
    - 10.4 [Containerisation Docker](#104-containerisation-docker)
    - 10.5 [Orchestration Kubernetes](#105-orchestration-kubernetes)

11. [Monitoring et observabilité](#11-monitoring-et-observabilité)
    - 11.1 [Logging](#111-logging)
    - 11.2 [Métriques](#112-métriques)
    - 11.3 [Tracing distribué](#113-tracing-distribué)
    - 11.4 [Health checks](#114-health-checks)
    - 11.5 [Alerting](#115-alerting)

12. [Annexes](#12-annexes)
    - 12.1 [Diagrammes de cas d'utilisation](#121-diagrammes-de-cas-dutilisation)
    - 12.2 [Diagrammes de séquence](#122-diagrammes-de-séquence)
    - 12.3 [Diagrammes d'activité](#123-diagrammes-dactivité)
    - 12.4 [Glossaire](#124-glossaire)
    - 12.5 [Références](#125-références)
    - 12.6 [Index](#126-index)

---

# 1. Vue d'ensemble et objectifs du projet

## 1.1 Contexte

Le **Event Management System** est une plateforme de gestion d'événements conçue pour permettre la création, la publication et la réservation d'événements en ligne. Le système remplace une architecture monolithique existante par une architecture microservices moderne pour améliorer la scalabilité, la maintenabilité et la résilience.

### 1.1.1 Problèmes de l'architecture existante

- **Monolithe difficile à maintenir** : Couplage fort entre modules
- **Scalabilité limitée** : Impossible de scaler uniquement les modules critiques
- **Déploiements risqués** : Un bug affecte tout le système
- **Time-to-market lent** : Modifications nécessitent rebuild complet
- **Équipes bloquées** : Pas de développement parallèle efficace

### 1.1.2 Drivers business

- **Croissance rapide** : 10x plus d'utilisateurs attendus en 2 ans
- **Disponibilité 99.9%** : SLA critique pour événements en temps réel
- **Innovation rapide** : Nouvelles fonctionnalités chaque mois
- **Expérience utilisateur** : Réponses < 500ms
- **Conformité RGPD** : Gestion stricte des données personnelles

## 1.2 Objectifs

### 1.2.1 Objectifs fonctionnels

| Objectif | Description | Priorité |
|----------|-------------|----------|
| **OF-01** | Gérer le cycle de vie complet des événements | P0 |
| **OF-02** | Permettre les réservations en temps réel | P0 |
| **OF-03** | Gérer les profils clients | P1 |
| **OF-04** | Système de notifications push | P1 |
| **OF-05** | Gestion des offres promotionnelles | P2 |

### 1.2.2 Objectifs non-fonctionnels

| Objectif | Métrique | Cible |
|----------|----------|-------|
| **ONF-01 Performance** | Latence P95 API | < 500ms |
| **ONF-02 Disponibilité** | Uptime | 99.9% |
| **ONF-03 Scalabilité** | Requêtes/sec | 10,000 |
| **ONF-04 Sécurité** | Vulnérabilités critiques | 0 |
| **ONF-05 Maintenabilité** | Code coverage | > 80% |

## 1.3 Portée

### 1.3.1 Dans le périmètre (In Scope)

✅ Gestion complète des événements (CRUD)  
✅ Système de réservations avec confirmation  
✅ Gestion des clients et profils  
✅ Authentification et autorisation JWT  
✅ Messaging asynchrone (Kafka)  
✅ API RESTful pour tous les services  
✅ Monitoring et observabilité  

### 1.3.2 Hors périmètre (Out of Scope)

❌ Paiement en ligne (intégration future)  
❌ Application mobile native  
❌ Système de recommandations (ML)  
❌ Multi-tenancy  
❌ Internationalisation (i18n)  

## 1.4 Parties prenantes

| Rôle | Responsabilité | Contact |
|------|----------------|---------|
| **Product Owner** | Vision produit, priorisation | |
| **Architecte Solution** | Design architecture, standards | |
| **Lead Développeur** | Implémentation, code review | |
| **DevOps Engineer** | CI/CD, infrastructure | |
| **QA Lead** | Stratégie tests, validation | |
| **Security Officer** | Audit sécurité, conformité | |

## 1.5 Contraintes

### 1.5.1 Contraintes techniques

- **CT-01** : Java 21+ obligatoire (standardisation entreprise)
- **CT-02** : PostgreSQL comme SGBD (compétences équipe)
- **CT-03** : Spring Boot 3.x (framework choisi)
- **CT-04** : Déploiement cloud AWS (stratégie entreprise)
- **CT-05** : Kafka pour messaging (infrastructure existante)

### 1.5.2 Contraintes de ressources

- **CR-01** : Budget infra : 50k€/an
- **CR-02** : Équipe dev : 4 développeurs
- **CR-03** : Timeline : 6 mois pour MVP
- **CR-04** : Formation équipe : 2 semaines

### 1.5.3 Contraintes réglementaires

- **CRG-01** : RGPD - Droit à l'oubli
- **CRG-02** : Conservation données max 3 ans
- **CRG-03** : Logs d'audit obligatoires
- **CRG-04** : Encryption données sensibles

---

# 2. Architecture globale

## 2.1 Vue conceptuelle (C4 - Niveau 1)

```
┌─────────────────────────────────────────────────────────────┐
│                    CONTEXT DIAGRAM                          │
└─────────────────────────────────────────────────────────────┘

    ┌──────────┐                                 ┌──────────┐
    │  Client  │                                 │  Admin   │
    │   Web    │                                 │  Portal  │
    └────┬─────┘                                 └────┬─────┘
         │                                            │
         │ HTTPS                                      │ HTTPS
         │                                            │
         └──────────────────┬───────────────────────┘
                            │
                            ▼
              ┌─────────────────────────────┐
              │  Event Management System    │
              │                             │
              │  - Gestion événements       │
              │  - Réservations             │
              │  - Profils clients          │
              │  - Authentification JWT     │
              └─────────────┬───────────────┘
                            │
            ┌───────────────┼───────────────┐
            │               │               │
            ▼               ▼               ▼
    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │PostgreSQL│    │  Kafka   │    │  Email   │
    │ Database │    │ Messaging│    │ Service  │
    └──────────┘    └──────────┘    └──────────┘
```

### 2.1.1 Acteurs externes

**Client Web**
- Utilisateur final recherchant et réservant des événements
- Interface web responsive
- Authentification requise pour réservations

**Admin Portal**
- Organisateurs d'événements (EVENT_MANAGER)
- Administrateurs système (ADMIN)
- Gestion complète des événements et réservations

### 2.1.2 Systèmes externes

**PostgreSQL** : Base de données relationnelle  
**Kafka** : Bus de messages asynchrone  
**Email Service** : Service SMTP pour notifications (futur)

## 2.2 Vue containers (C4 - Niveau 2)

```
┌───────────────────────────────────────────────────────────────────┐
│                     CONTAINER DIAGRAM                             │
└───────────────────────────────────────────────────────────────────┘

┌─────────┐                                          ┌─────────┐
│ Browser │                                          │  Admin  │
└────┬────┘                                          └────┬────┘
     │                                                    │
     │ HTTPS/REST                                         │
     │                                                    │
     └────────────────────┬──────────────────────────────┘
                          │
                          ▼
              ┌───────────────────────┐
              │    API Gateway        │
              │  (Spring Cloud)       │
              │  Port: 8080           │
              └───────────┬───────────┘
                          │
          ┌───────────────┼───────────────────┬──────────────┐
          │               │                   │              │
          ▼               ▼                   ▼              ▼
    ┌─────────┐    ┌──────────┐       ┌──────────┐   ┌──────────┐
    │  Auth   │    │  Event   │       │Reserv.   │   │  Client  │
    │ Service │    │ Service  │       │Service   │   │ Service  │
    │ :8085   │    │  :8082   │       │  :8083   │   │  :8084   │
    └────┬────┘    └────┬─────┘       └────┬─────┘   └────┬─────┘
         │              │                   │              │
         │    ┌─────────┴───────────────────┴──────────────┘
         │    │                 Kafka Topics
         │    │         (event-created, reservation-confirmed)
         │    ▼
         │  ┌──────────────────┐
         │  │  Apache Kafka    │
         │  │  Port: 9092      │
         │  └──────────────────┘
         │
         ▼
    ┌─────────┐    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │auth_db  │    │events_db │    │reserv_db │    │clients_db│
    │PostgSQL │    │PostgSQL  │    │PostgSQL  │    │PostgSQL  │
    └─────────┘    └──────────┘    └──────────┘    └──────────┘

              ┌───────────────────────┐
              │  Discovery Server     │
              │  (Eureka)             │
              │  Port: 8761           │
              └───────────────────────┘
                     △
                     │ Register/Discover
                     │
              (All services register here)
```

### 2.2.1 Containers - Description détaillée

#### API Gateway (Spring Cloud Gateway)
- **Technologie** : Spring Cloud Gateway 3.2.5
- **Port** : 8080
- **Responsabilités** :
  - Point d'entrée unique pour tous les clients
  - Routage vers les microservices
  - Load balancing
  - Rate limiting
  - Logging centralisé
- **Patterns** : Gateway Routing, Gateway Aggregation

#### Discovery Server (Netflix Eureka)
- **Technologie** : Spring Cloud Netflix Eureka
- **Port** : 8761
- **Responsabilités** :
  - Service registry
  - Service discovery
  - Health monitoring
  - Load balancing client-side
- **Patterns** : Service Registry, Self Registration

#### Auth Service
- **Technologie** : Spring Boot 3.2.5 + Spring Security 6
- **Port** : 8085
- **Base de données** : auth_db (PostgreSQL)
- **Responsabilités** :
  - Authentification utilisateurs
  - Génération tokens JWT
  - Gestion refresh tokens
  - RBAC (Role-Based Access Control)
- **Patterns** : Token-based Authentication, Repository Pattern

#### Event Service
- **Technologie** : Spring Boot 3.2.5 + Spring Data JPA
- **Port** : 8082
- **Base de données** : events_db (PostgreSQL)
- **Responsabilités** :
  - CRUD événements
  - Publication événements (Kafka)
  - Gestion disponibilités
  - Validation business rules
- **Patterns** : Domain Model, Event Sourcing (partiel)

#### Reservation Service
- **Technologie** : Spring Boot 3.2.5 + Kafka Consumer
- **Port** : 8083
- **Base de données** : reservations_db (PostgreSQL)
- **Responsabilités** :
  - Création réservations
  - Confirmation/Annulation
  - Consommation événements (Kafka)
  - Gestion stock places
- **Patterns** : Saga Pattern, Idempotent Consumer

#### Client Service
- **Technologie** : Spring Boot 3.2.5
- **Port** : 8084
- **Base de données** : clients_db (PostgreSQL)
- **Responsabilités** :
  - Gestion profils clients
  - Historique réservations
  - Préférences utilisateur
- **Patterns** : CQRS (futur), Repository Pattern

## 2.3 Vue composants (C4 - Niveau 3)

### 2.3.1 Auth Service - Composants

```
┌────────────────────────────────────────────────────────────┐
│                   AUTH SERVICE                             │
├────────────────────────────────────────────────────────────┤
│                                                            │
│  ┌──────────────────────────────────────────────────┐    │
│  │         AuthController (REST)                    │    │
│  │  POST /api/auth/login                            │    │
│  │  POST /api/auth/register                         │    │
│  │  POST /api/auth/refresh                          │    │
│  └────────────┬─────────────────────────────────────┘    │
│               │                                            │
│               ▼                                            │
│  ┌──────────────────────────────────────────────────┐    │
│  │         AuthService (Business Logic)             │    │
│  │  - authenticate()                                │    │
│  │  - registerUser()                                │    │
│  │  - refreshAccessToken()                          │    │
│  └────────────┬─────────────────────────────────────┘    │
│               │                                            │
│       ┌───────┴────────┐                                  │
│       ▼                ▼                                   │
│  ┌─────────┐    ┌──────────────┐                         │
│  │  JWT    │    │RefreshToken  │                         │
│  │ Service │    │   Service    │                         │
│  └─────────┘    └──────────────┘                         │
│       │                │                                   │
│       │                ▼                                   │
│       │    ┌───────────────────────┐                     │
│       │    │   Repositories        │                     │
│       │    │  - UserRepository     │                     │
│       │    │  - RoleRepository     │                     │
│       │    │  - RefreshTokenRepo   │                     │
│       │    └───────────┬───────────┘                     │
│       │                │                                   │
│       │                ▼                                   │
│       │    ┌───────────────────────┐                     │
│       │    │   Entities (JPA)      │                     │
│       │    │  - User               │                     │
│       │    │  - Role               │                     │
│       │    │  - RefreshToken       │                     │
│       │    └───────────┬───────────┘                     │
│       │                │                                   │
│       │                ▼                                   │
│       │         ┌──────────┐                              │
│       └────────►│ auth_db  │                              │
│                 │PostgreSQL│                              │
│                 └──────────┘                              │
│                                                            │
│  ┌──────────────────────────────────────────────────┐    │
│  │         SecurityConfig                           │    │
│  │  - JWT Filter Chain                              │    │
│  │  - Password Encoder (BCrypt)                     │    │
│  │  - CORS Configuration                            │    │
│  └──────────────────────────────────────────────────┘    │
└────────────────────────────────────────────────────────────┘
```

### 2.3.2 Event Service - Composants

```
┌────────────────────────────────────────────────────────────┐
│                   EVENT SERVICE                            │
├────────────────────────────────────────────────────────────┤
│                                                            │
│  ┌──────────────────────────────────────────────────┐    │
│  │     EventController (REST)                       │    │
│  │  GET    /api/events                              │    │
│  │  POST   /api/events                              │    │
│  │  PUT    /api/events/{id}                         │    │
│  │  DELETE /api/events/{id}                         │    │
│  │  POST   /api/test/events/publish (test)          │    │
│  └────────────┬─────────────────────────────────────┘    │
│               │                                            │
│               ▼                                            │
│  ┌──────────────────────────────────────────────────┐    │
│  │     EventService (Business Logic)                │    │
│  │  - createEvent()                                 │    │
│  │  - updateEvent()                                 │    │
│  │  - deleteEvent()                                 │    │
│  │  - publishEvent()                                │    │
│  └────────────┬─────────────────────────────────────┘    │
│               │                                            │
│       ┌───────┴────────┐                                  │
│       ▼                ▼                                   │
│  ┌─────────┐    ┌──────────────┐                         │
│  │  Event  │    │    Event     │                         │
│  │Repository│   │   Producer   │                         │
│  └────┬────┘    │   (Kafka)    │                         │
│       │         └──────┬───────┘                          │
│       │                │                                   │
│       ▼                ▼                                   │
│  ┌─────────┐    ┌──────────────┐                         │
│  │events_db│    │ Kafka Topic  │                         │
│  │PostgrSQL│    │event-created │                         │
│  └─────────┘    └──────────────┘                         │
│                                                            │
│  ┌──────────────────────────────────────────────────┐    │
│  │    JwtAuthenticationFilter                       │    │
│  │  - Validate JWT                                  │    │
│  │  - Extract roles                                 │    │
│  │  - Set SecurityContext                           │    │
│  └──────────────────────────────────────────────────┘    │
└────────────────────────────────────────────────────────────┘
```

## 2.4 Architecture de déploiement

```
┌─────────────────────────────────────────────────────────────────┐
│                    DEPLOYMENT DIAGRAM                           │
│                    (Production AWS)                             │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│  VPC (10.0.0.0/16)                                              │
│                                                                 │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │  Public Subnet (10.0.1.0/24)                              │ │
│  │                                                           │ │
│  │   ┌──────────────┐          ┌──────────────┐            │ │
│  │   │   ALB        │          │   Bastion    │            │ │
│  │   │(Load Balance)│          │   Host       │            │ │
│  │   └──────┬───────┘          └──────────────┘            │ │
│  └──────────┼──────────────────────────────────────────────┘ │
│             │                                                  │
│  ┌──────────┼──────────────────────────────────────────────┐ │
│  │  Private Subnet - App (10.0.2.0/24)                     │ │
│  │          │                                               │ │
│  │   ┌──────▼───────┐                                      │ │
│  │   │  ECS Cluster │                                      │ │
│  │   ├──────────────┤                                      │ │
│  │   │              │                                      │ │
│  │   │ ┌──────────┐ │  ┌──────────┐  ┌──────────┐        │ │
│  │   │ │Discovery │ │  │   API    │  │  Auth    │        │ │
│  │   │ │ Server   │ │  │ Gateway  │  │ Service  │        │ │
│  │   │ │(Fargate) │ │  │(Fargate) │  │(Fargate) │        │ │
│  │   │ └──────────┘ │  └──────────┘  └──────────┘        │ │
│  │   │              │                                      │ │
│  │   │ ┌──────────┐ │  ┌──────────┐  ┌──────────┐        │ │
│  │   │ │  Event   │ │  │Reserv.   │  │  Client  │        │ │
│  │   │ │ Service  │ │  │ Service  │  │ Service  │        │ │
│  │   │ │(Fargate) │ │  │(Fargate) │  │(Fargate) │        │ │
│  │   │ └──────────┘ │  └──────────┘  └──────────┘        │ │
│  │   └──────────────┘                                      │ │
│  └──────────┬──────────────────────────────────────────────┘ │
│             │                                                  │
│  ┌──────────┼──────────────────────────────────────────────┐ │
│  │  Private Subnet - Data (10.0.3.0/24)                    │ │
│  │          │                                               │ │
│  │   ┌──────▼───────┐          ┌──────────────┐           │ │
│  │   │   RDS        │          │     MSK      │           │ │
│  │   │  PostgreSQL  │          │   (Kafka)    │           │ │
│  │   │ Multi-AZ     │          │   3 Brokers  │           │ │
│  │   └──────────────┘          └──────────────┘           │ │
│  └──────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘

        ┌──────────────┐          ┌──────────────┐
        │     S3       │          │  CloudWatch  │
        │   Logs       │          │   Metrics    │
        └──────────────┘          └──────────────┘
```

### 2.4.1 Composants d'infrastructure

| Composant | Service AWS | Configuration | Rôle |
|-----------|-------------|---------------|------|
| **Load Balancer** | ALB | 2 AZ, HTTPS | Distribution trafic |
| **Container Platform** | ECS Fargate | Auto-scaling | Exécution services |
| **Service Discovery** | AWS Cloud Map | DNS-based | Découverte services |
| **Database** | RDS PostgreSQL | Multi-AZ, 14.x | Persistance données |
| **Messaging** | MSK (Kafka) | 3 brokers | Communication async |
| **Secrets** | Secrets Manager | Encryption KMS | Gestion credentials |
| **Monitoring** | CloudWatch | Logs + Metrics | Observabilité |
| **DNS** | Route 53 | Failover | Résolution noms |

## 2.5 Patterns architecturaux

### 2.5.1 Microservices Patterns appliqués

| Pattern | Description | Implémentation |
|---------|-------------|----------------|
| **Database per Service** | Chaque service a sa propre DB | 4 bases PostgreSQL isolées |
| **API Gateway** | Point d'entrée unique | Spring Cloud Gateway |
| **Service Discovery** | Découverte dynamique services | Netflix Eureka |
| **Circuit Breaker** | Protection contre cascading failures | Resilience4j (futur) |
| **Event-Driven** | Communication asynchrone | Apache Kafka |
| **Saga Pattern** | Transactions distribuées | Choreography-based |
| **CQRS** | Séparation lecture/écriture | Partiel (Event Service) |
| **Strangler Fig** | Migration progressive | N/A (greenfield) |

### 2.5.2 Principes d'architecture

**Single Responsibility**
- Chaque service a une responsabilité unique et bien définie
- Bounded context clair (DDD)

**Loose Coupling**
- Services communiquent via API REST et événements
- Pas de couplage base de données
- Contrats d'interface versionnés

**High Cohesion**
- Fonctionnalités liées regroupées dans le même service
- Limites de contexte respectées

**Autonomous Services**
- Déployables indépendamment
- Peuvent fonctionner en mode dégradé
- Ownership équipe claire

---

# 3. Conception détaillée par microservice

## 3.1 Discovery Server (Eureka)

### 3.1.1 Responsabilités

- **Service Registry** : Enregistrement des microservices
- **Service Discovery** : Résolution des adresses des services
- **Health Monitoring** : Surveillance de la santé des instances
- **Load Balancing** : Distribution client-side

### 3.1.2 Configuration

```yaml
# application.yaml
server:
  port: 8761

eureka:
  client:
    register-with-eureka: false
    fetch-registry: false
  server:
    enable-self-preservation: false
    eviction-interval-timer-in-ms: 10000
```

### 3.1.3 Endpoints

| Endpoint | Description |
|----------|-------------|
| `GET /eureka/apps` | Liste tous les services enregistrés |
| `GET /eureka/apps/{appId}` | Détails d'un service |
| `POST /eureka/apps/{appId}` | Enregistrement d'une instance |
| `DELETE /eureka/apps/{appId}/{instanceId}` | Désenregistrement |

### 3.1.4 Diagramme de composants

```
┌─────────────────────────────────────────┐
│      Discovery Server (Eureka)          │
├─────────────────────────────────────────┤
│                                         │
│  ┌───────────────────────────────────┐ │
│  │  EurekaServerApplication          │ │
│  │  @EnableEurekaServer              │ │
│  └───────────────────────────────────┘ │
│                                         │
│  ┌───────────────────────────────────┐ │
│  │  Service Registry                 │ │
│  │  - Application Registry           │ │
│  │  - Instance Registry              │ │
│  │  - Lease Manager                  │ │
│  └───────────────────────────────────┘ │
│                                         │
│  ┌───────────────────────────────────┐ │
│  │  Health Check Monitor             │ │
│  │  - Heartbeat Receiver             │ │
│  │  - Instance Status Manager        │ │
│  │  - Eviction Task                  │ │
│  └───────────────────────────────────┘ │
│                                         │
│  ┌───────────────────────────────────┐ │
│  │  REST API                         │ │
│  │  /eureka/*                        │ │
│  └───────────────────────────────────┘ │
│                                         │
└─────────────────────────────────────────┘
```

## 3.2 API Gateway

### 3.2.1 Responsabilités

- **Routing** : Redirection vers les microservices appropriés
- **Load Balancing** : Distribution de charge
- **Authentication** : Validation JWT (optionnel, délégué à auth-service)
- **Rate Limiting** : Protection contre abus
- **Request/Response Transformation** : Modification headers
- **Logging** : Centralisation des logs

### 3.2.2 Routes configurées

```yaml
spring:
  cloud:
    gateway:
      routes:
        # Auth Service
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/api/auth/**
          
        # Event Service
        - id: event-service
          uri: lb://event-service
          predicates:
            - Path=/api/events/**,/api/test/events/**
          
        # Reservation Service
        - id: reservation-service
          uri: lb://reservation-service
          predicates:
            - Path=/api/reservations/**,/api/test/reservations/**
          
        # Client Service
        - id: client-service
          uri: lb://client-service
          predicates:
            - Path=/api/clients/**
```

### 3.2.3 Filters

**GlobalLoggingFilter**
```java
@Component
public class GlobalLoggingFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, 
                              GatewayFilterChain chain) {
        log.info("Request: {} {}", 
            exchange.getRequest().getMethod(),
            exchange.getRequest().getURI());
        return chain.filter(exchange);
    }
}
```

### 3.2.4 Diagramme de flux

```
┌─────────┐
│ Client  │
└────┬────┘
     │ HTTP Request
     ▼
┌─────────────────────────────────────┐
│       API Gateway :8080             │
├─────────────────────────────────────┤
│  1. Route Matching                  │
│     - Path predicate                │
│     - Method predicate              │
│                                     │
│  2. Filters (Pre)                   │
│     - GlobalLoggingFilter           │
│     - RateLimitFilter               │
│                                     │
│  3. Load Balancing                  │
│     - Eureka client lookup          │
│     - Round-robin selection         │
│                                     │
│  4. Forward Request                 │
│     ──────────────────────────────► Service
│                                     │
│  5. Filters (Post)                  │
│     - Response headers              │
│     - CORS headers                  │
│                                     │
│  6. Return Response                 │
└─────────────────────────────────────┘
     │
     ▼
┌─────────┐
│ Client  │
└─────────┘
```

## 3.3 Auth Service

### 3.3.1 Architecture en couches

```
┌──────────────────────────────────────────────────┐
│              Presentation Layer                  │
│  ┌────────────────────────────────────────────┐ │
│  │  AuthController                            │ │
│  │  - POST /api/auth/login                    │ │
│  │  - POST /api/auth/register                 │ │
│  │  - POST /api/auth/refresh                  │ │
│  └────────────────────────────────────────────┘ │
└──────────────────┬───────────────────────────────┘
                   │
┌──────────────────┴───────────────────────────────┐
│              Business Layer                      │
│  ┌────────────────────────────────────────────┐ │
│  │  AuthService                               │ │
│  │  + register(RegisterRequest): AuthResponse │ │
│  │  + login(LoginRequest): AuthResponse       │ │
│  │  + refreshToken(String): AuthResponse      │ │
│  └────────────────────────────────────────────┘ │
│                                                  │
│  ┌────────────────┐  ┌──────────────────────┐  │
│  │  JwtService    │  │ RefreshTokenService  │  │
│  │  + generate()  │  │ + create()           │  │
│  │  + validate()  │  │ + verify()           │  │
│  │  + extract()   │  │ + delete()           │  │
│  └────────────────┘  └──────────────────────┘  │
└──────────────────┬───────────────────────────────┘
                   │
┌──────────────────┴───────────────────────────────┐
│              Persistence Layer                   │
│  ┌────────────────────────────────────────────┐ │
│  │  Repositories (Spring Data JPA)            │ │
│  │  - UserRepository                          │ │
│  │  - RoleRepository                          │ │
│  │  - RefreshTokenRepository                  │ │
│  └────────────────────────────────────────────┘ │
│                                                  │
│  ┌────────────────────────────────────────────┐ │
│  │  Entities                                  │ │
│  │  - User (username, email, password)        │ │
│  │  - Role (name)                             │ │
│  │  - RefreshToken (token, expiryDate)        │ │
│  └────────────────────────────────────────────┘ │
└──────────────────┬───────────────────────────────┘
                   │
              ┌────▼─────┐
              │ auth_db  │
              │PostgreSQL│
              └──────────┘
```

### 3.3.2 Modèle de données

**Table: users**
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
```

**Table: roles**
```sql
CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(50) UNIQUE NOT NULL
);

INSERT INTO roles (name) VALUES 
    ('ROLE_CLIENT'),
    ('ROLE_EVENT_MANAGER'),
    ('ROLE_ADMIN');
```

**Table: user_roles (Many-to-Many)**
```sql
CREATE TABLE user_roles (
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE INDEX idx_user_roles_user ON user_roles(user_id);
CREATE INDEX idx_user_roles_role ON user_roles(role_id);
```

**Table: refresh_tokens**
```sql
CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    token VARCHAR(255) UNIQUE NOT NULL,
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);
```

### 3.3.3 Flux d'authentification JWT

```
┌─────────┐                                    ┌─────────────┐
│ Client  │                                    │Auth Service │
└────┬────┘                                    └──────┬──────┘
     │                                                │
     │ 1. POST /api/auth/login                       │
     │    {username, password}                       │
     ├──────────────────────────────────────────────►│
     │                                                │
     │                                         2. Load User from DB
     │                                         3. Validate Password (BCrypt)
     │                                         4. Generate JWT Token
     │                                         5. Create Refresh Token
     │                                         6. Save Refresh Token in DB
     │                                                │
     │ 7. Return tokens                              │
     │    {accessToken, refreshToken, expiresIn}     │
     │◄──────────────────────────────────────────────┤
     │                                                │
     │ 8. Request with JWT                           │
     │    Authorization: Bearer <token>              │
     ├──────────────────────────────────────────────►│
     │                                                │
     │                                         9. Validate JWT
     │                                        10. Extract claims
     │                                        11. Process request
     │                                                │
     │ 12. Return response                           │
     │◄──────────────────────────────────────────────┤
     │                                                │
     │ 13. POST /api/auth/refresh (when token expires)
     │     {refreshToken}                            │
     ├──────────────────────────────────────────────►│
     │                                                │
     │                                        14. Validate refresh token
     │                                        15. Check expiry
     │                                        16. Generate new access token
     │                                                │
     │ 17. Return new access token                   │
     │     {accessToken, expiresIn}                  │
     │◄──────────────────────────────────────────────┤
     │                                                │
```

### 3.3.4 Sécurité - Configuration Spring Security

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configure(http))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated())
            .build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
```

### 3.3.5 JWT Token Structure

**Header**
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

**Payload**
```json
{
  "sub": "eventmanager",
  "roles": ["ROLE_EVENT_MANAGER"],
  "iat": 1706745600,
  "exp": 1706832000
}
```

**Signature**
```
HMACSHA256(
  base64UrlEncode(header) + "." +
  base64UrlEncode(payload),
  secret_key
)
```

**Configuration JWT**
- **Algorithm** : HS256
- **Secret** : 256-bit key (stocké dans Secrets Manager)
- **Access Token TTL** : 24 heures
- **Refresh Token TTL** : 7 jours

## 3.4 Event Service

### 3.4.1 Responsabilités

- Gestion CRUD des événements
- Publication d'événements via Kafka
- Validation des règles métier
- Gestion de la disponibilité des places

### 3.4.2 Modèle de domaine

```
┌────────────────────────────────────────────┐
│           Event (Aggregate Root)           │
├────────────────────────────────────────────┤
│ - id: UUID                                 │
│ - title: String                            │
│ - description: String                      │
│ - location: String                         │
│ - date: LocalDateTime                      │
│ - availableSeats: Integer                  │
│ - totalSeats: Integer                      │
│ - price: BigDecimal                        │
│ - status: EventStatus                      │
│ - createdAt: Timestamp                     │
│ - updatedAt: Timestamp                     │
├────────────────────────────────────────────┤
│ + create()                                 │
│ + update()                                 │
│ + publish()                                │
│ + cancel()                                 │
│ + reserveSeats(int): boolean               │
│ + releaseSeats(int)                        │
└────────────────────────────────────────────┘
         │
         │ publishes
         ▼
┌────────────────────────────────────────────┐
│       EventCreatedEvent (Domain Event)     │
├────────────────────────────────────────────┤
│ - eventId: UUID                            │
│ - title: String                            │
│ - date: LocalDateTime                      │
│ - availableSeats: Integer                  │
│ - publishedAt: Timestamp                   │
└────────────────────────────────────────────┘
```

### 3.4.3 Schéma base de données

```sql
CREATE TABLE events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    location VARCHAR(255),
    event_date TIMESTAMP NOT NULL,
    available_seats INTEGER NOT NULL CHECK (available_seats >= 0),
    total_seats INTEGER NOT NULL CHECK (total_seats > 0),
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_seats CHECK (available_seats <= total_seats)
);

CREATE INDEX idx_events_date ON events(event_date);
CREATE INDEX idx_events_status ON events(status);
CREATE INDEX idx_events_location ON events(location);

-- Enum status
CREATE TYPE event_status AS ENUM ('DRAFT', 'PUBLISHED', 'CANCELLED', 'COMPLETED');
```

### 3.4.4 Endpoints REST

| Méthode | Endpoint | Description | Auth Required | Rôles |
|---------|----------|-------------|---------------|-------|
| GET | `/api/events` | Liste tous les événements | Non | - |
| GET | `/api/events/{id}` | Détails d'un événement | Non | - |
| POST | `/api/events` | Créer un événement | Oui | EVENT_MANAGER, ADMIN |
| PUT | `/api/events/{id}` | Modifier un événement | Oui | EVENT_MANAGER, ADMIN |
| DELETE | `/api/events/{id}` | Supprimer un événement | Oui | ADMIN |
| POST | `/api/events/{id}/publish` | Publier un événement | Oui | EVENT_MANAGER, ADMIN |
| POST | `/api/test/events/publish` | Test publication (dev) | Oui | EVENT_MANAGER, ADMIN |

### 3.4.5 Kafka Producer

```java
@Service
@RequiredArgsConstructor
public class EventProducer {
    
    private final KafkaTemplate<String, EventCreatedEvent> kafkaTemplate;
    private static final String TOPIC = "event-created";
    
    public void publishEventCreated(Event event) {
        EventCreatedEvent domainEvent = EventCreatedEvent.builder()
            .eventId(event.getId())
            .title(event.getTitle())
            .date(event.getDate())
            .availableSeats(event.getAvailableSeats())
            .publishedAt(Instant.now())
            .build();
            
        kafkaTemplate.send(TOPIC, event.getId().toString(), domainEvent)
            .thenAccept(result -> 
                log.info("Event published: {}", domainEvent.getEventId()))
            .exceptionally(ex -> {
                log.error("Failed to publish event", ex);
                return null;
            });
    }
}
```

### 3.4.6 Règles métier (Business Rules)

**BR-01: Validation des places**
- `availableSeats` ≤ `totalSeats`
- `availableSeats` ≥ 0
- Impossible de réduire `totalSeats` en dessous des réservations existantes

**BR-02: Statut de l'événement**
```
DRAFT → PUBLISHED → COMPLETED
   ↓         ↓
 CANCELLED  CANCELLED
```

**BR-03: Publication**
- Événement ne peut être publié que s'il est en statut DRAFT
- Date de l'événement doit être future
- Au moins 1 place disponible

**BR-04: Modification**
- Événement PUBLISHED : modification limitée (description, prix)
- Événement COMPLETED : lecture seule
- Événement CANCELLED : lecture seule

## 3.5 Reservation Service

### 3.5.1 Architecture

```
┌──────────────────────────────────────────────────┐
│          Reservation Service                     │
├──────────────────────────────────────────────────┤
│                                                  │
│  ┌────────────────────────────────────────────┐ │
│  │  Kafka Consumer (EventConsumer)            │ │
│  │  - Écoute topic: event-created             │ │
│  │  - Création cache disponibilité            │ │
│  └────────────┬───────────────────────────────┘ │
│               │                                  │
│               ▼                                  │
│  ┌────────────────────────────────────────────┐ │
│  │  ReservationController (REST)              │ │
│  │  POST /api/reservations                    │ │
│  │  GET  /api/reservations/{id}               │ │
│  │  PUT  /api/reservations/{id}/confirm       │ │
│  │  DELETE /api/reservations/{id}             │ │
│  └────────────┬───────────────────────────────┘ │
│               │                                  │
│               ▼                                  │
│  ┌────────────────────────────────────────────┐ │
│  │  ReservationService (Business Logic)       │ │
│  │  + createReservation()                     │ │
│  │  + confirmReservation()                    │ │
│  │  + cancelReservation()                     │ │
│  └────────────┬───────────────────────────────┘ │
│               │                                  │
│       ┌───────┴────────┐                        │
│       ▼                ▼                         │
│  ┌──────────┐  ┌────────────────┐              │
│  │Repository│  │  Kafka Producer │              │
│  │          │  │  Topic:         │              │
│  │          │  │  reservation-   │              │
│  │          │  │  confirmed      │              │
│  └────┬─────┘  └────────────────┘              │
│       │                                          │
│       ▼                                          │
│  ┌──────────────┐                               │
│  │reservations_db│                              │
│  │  PostgreSQL   │                              │
│  └──────────────┘                               │
└──────────────────────────────────────────────────┘
```

### 3.5.2 Modèle de données

```sql
CREATE TABLE reservations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    event_id UUID NOT NULL,
    client_id UUID NOT NULL,
    number_of_seats INTEGER NOT NULL CHECK (number_of_seats > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reservation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    confirmation_date TIMESTAMP,
    cancellation_date TIMESTAMP,
    total_price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reservations_event ON reservations(event_id);
CREATE INDEX idx_reservations_client ON reservations(client_id);
CREATE INDEX idx_reservations_status ON reservations(status);

CREATE TYPE reservation_status AS ENUM (
    'PENDING', 
    'CONFIRMED', 
    'CANCELLED', 
    'EXPIRED'
);
```

### 3.5.3 Saga - Processus de réservation

```
┌──────────────────────────────────────────────────────────────┐
│          Reservation Saga (Choreography Pattern)             │
└──────────────────────────────────────────────────────────────┘

Event Service          Reservation Service        Client Service
     │                        │                         │
     │  1. EventCreated       │                         │
     ├───────────────────────►│                         │
     │                        │                         │
     │                   2. Cache event                 │
     │                      availability                │
     │                        │                         │
     │                        │  3. POST /reservations  │
     │                        │◄────────────────────────┤
     │                        │                         │
     │                   4. Create reservation          │
     │                      (PENDING)                   │
     │                        │                         │
     │                   5. Check availability          │
     │                        │                         │
     │  6. Reserve seats      │                         │
     │  (optimistic lock)     │                         │
     │◄───────────────────────┤                         │
     │                        │                         │
     │  7. Seats reserved     │                         │
     │  (if available)        │                         │
     ├───────────────────────►│                         │
     │                        │                         │
     │                   8. Update status               │
     │                      CONFIRMED                   │
     │                        │                         │
     │                        │  9. ReservationConfirmed│
     │                        ├────────────────────────►│
     │                        │                         │
     │                        │                    10. Send
     │                        │                     notification
     │                        │                         │
     │                        │  11. Response           │
     │                        ├────────────────────────►│
     │                        │                         │

Compensation si échec:
     │  ❌ Seats unavailable  │                         │
     ├───────────────────────►│                         │
     │                        │                         │
     │                   12. Cancel reservation         │
     │                      (CANCELLED)                 │
     │                        │                         │
     │                        │  13. Notification échec │
     │                        ├────────────────────────►│
```

### 3.5.4 Idempotence et gestion des doublons

**Clé d'idempotence**
```java
@Table(name = "reservations",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"event_id", "client_id", "idempotency_key"}
       ))
public class Reservation {
    // ...
    private String idempotencyKey; // Client-provided or auto-generated
}
```

**Vérification avant création**
```java
public Reservation createReservation(ReservationRequest request) {
    // Check if reservation already exists with same idempotency key
    Optional<Reservation> existing = repository
        .findByIdempotencyKey(request.getIdempotencyKey());
    
    if (existing.isPresent()) {
        return existing.get(); // Return existing (idempotent)
    }
    
    // Create new reservation
    // ...
}
```

## 3.6 Client Service

### 3.6.1 Responsabilités

- Gestion des profils clients
- Historique des réservations
- Préférences utilisateur
- Notifications (consommateur Kafka)

### 3.6.2 Modèle de données

```sql
CREATE TABLE clients (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL UNIQUE, -- Référence auth_db.users.id
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    city VARCHAR(100),
    postal_code VARCHAR(10),
    country VARCHAR(50),
    preferences JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_clients_user ON clients(user_id);
CREATE INDEX idx_clients_name ON clients(last_name, first_name);

CREATE TABLE client_reservation_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    client_id UUID REFERENCES clients(id) ON DELETE CASCADE,
    reservation_id UUID NOT NULL,
    event_id UUID NOT NULL,
    event_title VARCHAR(200),
    reservation_date TIMESTAMP NOT NULL,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_history_client ON client_reservation_history(client_id);
CREATE INDEX idx_history_reservation ON client_reservation_history(reservation_id);
```

### 3.6.3 Kafka Consumer

```java
@Service
@RequiredArgsConstructor
public class ReservationConsumer {
    
    private final ClientService clientService;
    
    @KafkaListener(topics = "reservation-confirmed", 
                   groupId = "client-service")
    public void handleReservationConfirmed(
            ReservationConfirmedEvent event) {
        
        log.info("Received reservation confirmed: {}", 
                 event.getReservationId());
        
        // Add to client history
        clientService.addReservationToHistory(
            event.getClientId(),
            event.getReservationId(),
            event.getEventId(),
            event.getEventTitle()
        );
        
        // Send notification (future)
        // notificationService.sendConfirmation(event);
    }
}
```

---

# 4. Modèle de données

## 4.1 Modèle Conceptuel de Données (MCD)

```
┌─────────────────────────────────────────────────────────────┐
│                  MCD - Event Management System              │
└─────────────────────────────────────────────────────────────┘

┌──────────┐          ┌──────────┐          ┌──────────┐
│   USER   │──────────│   ROLE   │          │  EVENT   │
└──────────┘    M:N   └──────────┘          └──────────┘
  │                                             │
  │ 1:1                                         │ 1:N
  │                                             │
  ▼                                             ▼
┌──────────┐          ┌──────────────┐    ┌──────────┐
│  CLIENT  │──────────│ RESERVATION  │────│          │
└──────────┘    1:N   └──────────────┘ M:1│          │
                                           └──────────┘

Cardinalités:
- Un USER a 1 à N ROLES (Many-to-Many via user_roles)
- Un USER est associé à 0 ou 1 CLIENT (One-to-One optionnel)
- Un CLIENT a 0 à N RESERVATIONS (One-to-Many)
- Un EVENT a 0 à N RESERVATIONS (One-to-Many)
- Une RESERVATION concerne 1 CLIENT et 1 EVENT (Many-to-One)
```

### 4.1.1 Entités principales

**USER**
- Identifiant unique (UUID)
- Credentials (username, email, password crypté)
- Métadonnées (created_at, updated_at)

**ROLE**
- Identifiant unique (UUID)
- Nom du rôle (ROLE_CLIENT, ROLE_EVENT_MANAGER, ROLE_ADMIN)

**CLIENT**
- Identifiant unique (UUID)
- Référence vers USER (user_id)
- Informations personnelles (nom, prénom, téléphone)
- Adresse complète
- Préférences (JSONB)

**EVENT**
- Identifiant unique (UUID)
- Informations événement (titre, description, lieu)
- Détails temporels (date événement)
- Gestion capacité (places totales, places disponibles)
- Tarification (prix)
- Statut (DRAFT, PUBLISHED, CANCELLED, COMPLETED)

**RESERVATION**
- Identifiant unique (UUID)
- Références (event_id, client_id)
- Quantité (nombre de places)
- Statut (PENDING, CONFIRMED, CANCELLED, EXPIRED)
- Dates (réservation, confirmation, annulation)
- Montant total

## 4.2 Modèle Logique de Données (MLD)

### 4.2.1 Base de données: auth_db

**users**
- id (PK, UUID)
- username (UNIQUE, NOT NULL)
- email (UNIQUE, NOT NULL)
- password (NOT NULL, BCrypt hash)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**roles**
- id (PK, UUID)
- name (UNIQUE, NOT NULL)

**user_roles**
- user_id (FK → users.id, PK)
- role_id (FK → roles.id, PK)

**refresh_tokens**
- id (PK, UUID)
- token (UNIQUE, NOT NULL)
- user_id (FK → users.id)
- expiry_date (TIMESTAMP, NOT NULL)
- created_at (TIMESTAMP)

### 4.2.2 Base de données: events_db

**events**
- id (PK, UUID)
- title (NOT NULL)
- description (TEXT)
- location (VARCHAR)
- event_date (TIMESTAMP, NOT NULL)
- available_seats (INTEGER, NOT NULL, CHECK ≥ 0)
- total_seats (INTEGER, NOT NULL, CHECK > 0)
- price (DECIMAL(10,2), NOT NULL, CHECK ≥ 0)
- status (ENUM: DRAFT|PUBLISHED|CANCELLED|COMPLETED)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)
- CONSTRAINT: available_seats ≤ total_seats

### 4.2.3 Base de données: reservations_db

**reservations**
- id (PK, UUID)
- event_id (UUID, NOT NULL, NOT FK - cross-database)
- client_id (UUID, NOT NULL, NOT FK - cross-database)
- number_of_seats (INTEGER, NOT NULL, CHECK > 0)
- status (ENUM: PENDING|CONFIRMED|CANCELLED|EXPIRED)
- reservation_date (TIMESTAMP)
- confirmation_date (TIMESTAMP)
- cancellation_date (TIMESTAMP)
- total_price (DECIMAL(10,2), NOT NULL)
- idempotency_key (VARCHAR, UNIQUE)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

### 4.2.4 Base de données: clients_db

**clients**
- id (PK, UUID)
- user_id (UUID, UNIQUE, NOT NULL, NOT FK - cross-database)
- first_name (VARCHAR(100), NOT NULL)
- last_name (VARCHAR(100), NOT NULL)
- phone (VARCHAR(20))
- address (VARCHAR(255))
- city (VARCHAR(100))
- postal_code (VARCHAR(10))
- country (VARCHAR(50))
- preferences (JSONB)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**client_reservation_history**
- id (PK, UUID)
- client_id (FK → clients.id)
- reservation_id (UUID, NOT NULL)
- event_id (UUID, NOT NULL)
- event_title (VARCHAR(200))
- reservation_date (TIMESTAMP, NOT NULL)
- status (VARCHAR(20))
- created_at (TIMESTAMP)

### 4.2.5 Index et optimisations

**auth_db**
```sql
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);
CREATE INDEX idx_user_roles_user ON user_roles(user_id);
CREATE INDEX idx_user_roles_role ON user_roles(role_id);
```

**events_db**
```sql
CREATE INDEX idx_events_date ON events(event_date);
CREATE INDEX idx_events_status ON events(status);
CREATE INDEX idx_events_location ON events(location);
```

**reservations_db**
```sql
CREATE INDEX idx_reservations_event ON reservations(event_id);
CREATE INDEX idx_reservations_client ON reservations(client_id);
CREATE INDEX idx_reservations_status ON reservations(status);
CREATE INDEX idx_reservations_idempotency ON reservations(idempotency_key);
```

**clients_db**
```sql
CREATE INDEX idx_clients_user ON clients(user_id);
CREATE INDEX idx_clients_name ON clients(last_name, first_name);
CREATE INDEX idx_history_client ON client_reservation_history(client_id);
CREATE INDEX idx_history_reservation ON client_reservation_history(reservation_id);
```

## 4.3 Diagrammes de classes

### 4.3.1 Auth Service - Class Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    Auth Service Domain                      │
└─────────────────────────────────────────────────────────────┘

┌──────────────────────────┐
│    <<Entity>>            │
│         User             │
├──────────────────────────┤
│ - id: UUID               │
│ - username: String       │
│ - email: String          │
│ - password: String       │
│ - roles: Set<Role>       │
│ - createdAt: Instant     │
│ - updatedAt: Instant     │
├──────────────────────────┤
│ + addRole(Role)          │
│ + removeRole(Role)       │
│ + hasRole(String): bool  │
└──────────┬───────────────┘
           │ *
           │ has
           │
           ▼ *
┌──────────────────────────┐
│    <<Entity>>            │
│         Role             │
├──────────────────────────┤
│ - id: UUID               │
│ - name: String           │
├──────────────────────────┤
│ + isAdmin(): boolean     │
└──────────────────────────┘

┌──────────────────────────┐        ┌──────────────────────────┐
│    <<Entity>>            │        │   <<Value Object>>       │
│   RefreshToken           │        │    JwtToken              │
├──────────────────────────┤        ├──────────────────────────┤
│ - id: UUID               │        │ - token: String          │
│ - token: String          │        │ - subject: String        │
│ - user: User             │        │ - roles: List<String>    │
│ - expiryDate: Instant    │        │ - issuedAt: Instant      │
│ - createdAt: Instant     │        │ - expiresAt: Instant     │
├──────────────────────────┤        ├──────────────────────────┤
│ + isExpired(): boolean   │        │ + isValid(): boolean     │
│ + verify(): boolean      │        │ + isExpired(): boolean   │
└──────────────────────────┘        │ + getClaims(): Map       │
                                     └──────────────────────────┘

┌──────────────────────────┐        ┌──────────────────────────┐
│   <<Service>>            │        │   <<Service>>            │
│    AuthService           │        │    JwtService            │
├──────────────────────────┤        ├──────────────────────────┤
│ + register()             │        │ + generateToken()        │
│ + login()                │        │ + validateToken()        │
│ + refreshToken()         │        │ + extractUsername()      │
└──────────────────────────┘        │ + extractRoles()         │
                                     └──────────────────────────┘
```

### 4.3.2 Event Service - Class Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                   Event Service Domain                      │
└─────────────────────────────────────────────────────────────┘

┌────────────────────────────────────┐
│    <<Aggregate Root>>              │
│          Event                     │
├────────────────────────────────────┤
│ - id: UUID                         │
│ - title: String                    │
│ - description: String              │
│ - location: String                 │
│ - eventDate: LocalDateTime         │
│ - availableSeats: Integer          │
│ - totalSeats: Integer              │
│ - price: BigDecimal                │
│ - status: EventStatus              │
│ - createdAt: Instant               │
│ - updatedAt: Instant               │
├────────────────────────────────────┤
│ + publish(): void                  │
│ + cancel(): void                   │
│ + complete(): void                 │
│ + reserveSeats(int): boolean       │
│ + releaseSeats(int): void          │
│ + canBeModified(): boolean         │
│ + isAvailable(): boolean           │
└────────────┬───────────────────────┘
             │ uses
             │
             ▼
┌────────────────────────────────────┐
│    <<Enum>>                        │
│      EventStatus                   │
├────────────────────────────────────┤
│ DRAFT                              │
│ PUBLISHED                          │
│ CANCELLED                          │
│ COMPLETED                          │
└────────────────────────────────────┘

┌────────────────────────────────────┐
│    <<Domain Event>>                │
│    EventCreatedEvent               │
├────────────────────────────────────┤
│ - eventId: UUID                    │
│ - title: String                    │
│ - date: LocalDateTime              │
│ - availableSeats: Integer          │
│ - publishedAt: Instant             │
└────────────────────────────────────┘

┌────────────────────────────────────┐
│    <<Service>>                     │
│    EventService                    │
├────────────────────────────────────┤
│ + createEvent()                    │
│ + updateEvent()                    │
│ + deleteEvent()                    │
│ + publishEvent()                   │
│ + findAllPublished()               │
└────────────┬───────────────────────┘
             │ uses
             │
             ▼
┌────────────────────────────────────┐
│    <<Service>>                     │
│    EventProducer                   │
├────────────────────────────────────┤
│ + publishEventCreated(Event)       │
└────────────────────────────────────┘
```

### 4.3.3 Reservation Service - Class Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                 Reservation Service Domain                  │
└─────────────────────────────────────────────────────────────┘

┌────────────────────────────────────┐
│    <<Aggregate Root>>              │
│       Reservation                  │
├────────────────────────────────────┤
│ - id: UUID                         │
│ - eventId: UUID                    │
│ - clientId: UUID                   │
│ - numberOfSeats: Integer           │
│ - status: ReservationStatus        │
│ - reservationDate: Instant         │
│ - confirmationDate: Instant        │
│ - cancellationDate: Instant        │
│ - totalPrice: BigDecimal           │
│ - idempotencyKey: String           │
├────────────────────────────────────┤
│ + confirm(): void                  │
│ + cancel(): void                   │
│ + expire(): void                   │
│ + isConfirmed(): boolean           │
│ + canBeCancelled(): boolean        │
└────────────┬───────────────────────┘
             │ uses
             │
             ▼
┌────────────────────────────────────┐
│    <<Enum>>                        │
│    ReservationStatus               │
├────────────────────────────────────┤
│ PENDING                            │
│ CONFIRMED                          │
│ CANCELLED                          │
│ EXPIRED                            │
└────────────────────────────────────┘

┌────────────────────────────────────┐
│    <<Domain Event>>                │
│  ReservationConfirmedEvent         │
├────────────────────────────────────┤
│ - reservationId: UUID              │
│ - eventId: UUID                    │
│ - clientId: UUID                   │
│ - eventTitle: String               │
│ - confirmedAt: Instant             │
└────────────────────────────────────┘

┌────────────────────────────────────┐
│    <<Service>>                     │
│   ReservationService               │
├────────────────────────────────────┤
│ + createReservation()              │
│ + confirmReservation()             │
│ + cancelReservation()              │
│ + findByClient()                   │
└────────────┬───────────────────────┘
             │
             ├─────► EventConsumer
             │       (Kafka)
             │
             └─────► ReservationProducer
                     (Kafka)
```

## 4.4 Schémas de bases de données - ERD

### 4.4.1 auth_db - Entity Relationship Diagram

```
┌─────────────────────┐           ┌─────────────────────┐
│      users          │           │      roles          │
├─────────────────────┤           ├─────────────────────┤
│ ▪ id (PK)           │           │ ▪ id (PK)           │
│   username (UQ)     │           │   name (UQ)         │
│   email (UQ)        │           └─────────────────────┘
│   password          │                     △
│   created_at        │                     │
│   updated_at        │                     │
└──────────┬──────────┘                     │
           │                                │
           │ 1                              │ N
           │                                │
           │         ┌──────────────────────┴──────┐
           │         │     user_roles              │
           │         ├─────────────────────────────┤
           └────────►│ ▪ user_id (FK, PK)          │
             N       │ ▪ role_id (FK, PK)          │
                     └─────────────────────────────┘

┌─────────────────────┐
│  refresh_tokens     │
├─────────────────────┤
│ ▪ id (PK)           │
│   token (UQ)        │
│   user_id (FK) ────────┐
│   expiry_date       │   │
│   created_at        │   │
└─────────────────────┘   │
                          │ N:1
                          │
                     ┌────▼──────┐
                     │   users   │
                     └───────────┘

Légende:
▪ : Primary Key
UQ: Unique
FK: Foreign Key
```

### 4.4.2 events_db - Entity Relationship Diagram

```
┌──────────────────────────────────────┐
│            events                    │
├──────────────────────────────────────┤
│ ▪ id (PK, UUID)                      │
│   title                              │
│   description                        │
│   location                           │
│   event_date                         │
│   available_seats                    │
│   total_seats                        │
│   price                              │
│   status (ENUM)                      │
│   created_at                         │
│   updated_at                         │
├──────────────────────────────────────┤
│ Constraints:                         │
│ • available_seats ≤ total_seats      │
│ • available_seats ≥ 0                │
│ • total_seats > 0                    │
│ • price ≥ 0                          │
└──────────────────────────────────────┘

Indexes:
• idx_events_date ON event_date
• idx_events_status ON status
• idx_events_location ON location
```

### 4.4.3 reservations_db - Entity Relationship Diagram

```
┌──────────────────────────────────────┐
│         reservations                 │
├──────────────────────────────────────┤
│ ▪ id (PK, UUID)                      │
│   event_id (UUID)                    │ ─────► events.id
│   client_id (UUID)                   │ ─────► clients.id
│   number_of_seats                    │        (cross-db ref)
│   status (ENUM)                      │
│   reservation_date                   │
│   confirmation_date                  │
│   cancellation_date                  │
│   total_price                        │
│   idempotency_key (UQ)               │
│   created_at                         │
│   updated_at                         │
├──────────────────────────────────────┤
│ Constraints:                         │
│ • number_of_seats > 0                │
│ • UNIQUE(event_id, client_id,        │
│          idempotency_key)            │
└──────────────────────────────────────┘

Indexes:
• idx_reservations_event ON event_id
• idx_reservations_client ON client_id
• idx_reservations_status ON status
• idx_reservations_idempotency ON idempotency_key

Note: event_id et client_id ne sont PAS des FK 
car ils référencent d'autres bases (pattern Database-per-Service)
```

### 4.4.4 clients_db - Entity Relationship Diagram

```
┌──────────────────────────────────────┐
│            clients                   │
├──────────────────────────────────────┤
│ ▪ id (PK, UUID)                      │
│   user_id (UQ, UUID)                 │ ─────► users.id
│   first_name                         │        (cross-db ref)
│   last_name                          │
│   phone                              │
│   address                            │
│   city                               │
│   postal_code                        │
│   country                            │
│   preferences (JSONB)                │
│   created_at                         │
│   updated_at                         │
└──────────┬───────────────────────────┘
           │ 1
           │
           │ N
           ▼
┌──────────────────────────────────────┐
│   client_reservation_history         │
├──────────────────────────────────────┤
│ ▪ id (PK, UUID)                      │
│   client_id (FK)                     │
│   reservation_id (UUID)              │
│   event_id (UUID)                    │
│   event_title                        │
│   reservation_date                   │
│   status                             │
│   created_at                         │
└──────────────────────────────────────┘

Indexes:
• idx_clients_user ON user_id
• idx_clients_name ON (last_name, first_name)
• idx_history_client ON client_id
• idx_history_reservation ON reservation_id
```

---

# 5. Spécifications API

## 5.1 API Gateway endpoints

### 5.1.1 Configuration des routes

| Route Pattern | Service cible | Description |
|--------------|---------------|-------------|
| `/api/auth/**` | auth-service | Authentification |
| `/api/events/**` | event-service | Gestion événements |
| `/api/reservations/**` | reservation-service | Réservations |
| `/api/clients/**` | client-service | Profils clients |
| `/actuator/**` | ALL | Health checks |

### 5.1.2 Headers standards

**Request Headers**
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
Accept: application/json
X-Request-ID: <UUID>  (pour traçabilité)
```

**Response Headers**
```
Content-Type: application/json
X-Request-ID: <UUID>  (echo du request)
X-Response-Time: <milliseconds>
```

## 5.2 Auth Service API

### 5.2.1 POST /api/auth/register

**Description** : Créer un nouveau compte utilisateur

**Request Body**
```json
{
  "username": "string (3-50 chars)",
  "email": "string (email format)",
  "password": "string (min 8 chars)",
  "roles": ["ROLE_CLIENT"] // Optional, default: ROLE_CLIENT
}
```

**Response 201 Created**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

**Erreurs possibles**
- `400 Bad Request` : Validation failed
- `409 Conflict` : Username or email already exists

### 5.2.2 POST /api/auth/login

**Description** : Authentification utilisateur

**Request Body**
```json
{
  "username": "string",
  "password": "string"
}
```

**Response 200 OK**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

**Erreurs possibles**
- `401 Unauthorized` : Invalid credentials
- `403 Forbidden` : Account locked/disabled

### 5.2.3 POST /api/auth/refresh

**Description** : Renouveler l'access token

**Request Body**
```json
{
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
}
```

**Response 200 OK**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

**Erreurs possibles**
- `401 Unauthorized` : Invalid or expired refresh token
- `404 Not Found` : Refresh token not found

## 5.3 Event Service API

### 5.3.1 GET /api/events

**Description** : Liste tous les événements publiés

**Query Parameters**
```
?status=PUBLISHED      (optional, filter by status)
&location=Paris        (optional, filter by location)
&from=2026-03-01       (optional, date min)
&to=2026-06-30         (optional, date max)
&page=0                (default: 0)
&size=20               (default: 20, max: 100)
```

**Response 200 OK**
```json
{
  "content": [
    {
      "id": "123e4567-e89b-12d3-a456-426614174000",
      "title": "Concert Rock Festival",
      "description": "Un festival de rock incroyable",
      "location": "Paris",
      "eventDate": "2026-06-15T20:00:00",
      "availableSeats": 500,
      "totalSeats": 1000,
      "price": 50.00,
      "status": "PUBLISHED"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 42,
  "totalPages": 3
}
```

### 5.3.2 GET /api/events/{id}

**Description** : Détails d'un événement

**Response 200 OK**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "title": "Concert Rock Festival",
  "description": "Un festival de rock incroyable avec des groupes internationaux",
  "location": "Stade de France, Paris",
  "eventDate": "2026-06-15T20:00:00",
  "availableSeats": 500,
  "totalSeats": 1000,
  "price": 50.00,
  "status": "PUBLISHED",
  "createdAt": "2026-01-15T10:30:00Z",
  "updatedAt": "2026-01-20T14:20:00Z"
}
```

**Erreurs**
- `404 Not Found` : Event not found

### 5.3.3 POST /api/events

**Description** : Créer un nouvel événement

**Auth Required** : Oui  
**Roles** : ROLE_EVENT_MANAGER, ROLE_ADMIN

**Request Body**
```json
{
  "title": "Concert Rock Festival",
  "description": "Un festival de rock incroyable",
  "location": "Stade de France, Paris",
  "eventDate": "2026-06-15T20:00:00",
  "totalSeats": 1000,
  "price": 50.00
}
```

**Response 201 Created**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "title": "Concert Rock Festival",
  "status": "DRAFT",
  "availableSeats": 1000,
  ...
}
```

**Validation Rules**
- `title` : required, 3-200 chars
- `eventDate` : required, must be future
- `totalSeats` : required, > 0
- `price` : required, ≥ 0

**Erreurs**
- `400 Bad Request` : Validation failed
- `401 Unauthorized` : Not authenticated
- `403 Forbidden` : Insufficient permissions

### 5.3.4 PUT /api/events/{id}

**Description** : Modifier un événement

**Auth Required** : Oui  
**Roles** : ROLE_EVENT_MANAGER, ROLE_ADMIN

**Request Body**
```json
{
  "title": "Concert Rock Festival - Updated",
  "description": "Description mise à jour",
  "price": 55.00
}
```

**Business Rules**
- DRAFT : Toutes modifications autorisées
- PUBLISHED : Modifications limitées (description, prix)
- CANCELLED/COMPLETED : Lecture seule

**Response 200 OK** : Event updated
**Erreurs**
- `403 Forbidden` : Cannot modify event in current status
- `404 Not Found` : Event not found

### 5.3.5 DELETE /api/events/{id}

**Description** : Supprimer un événement

**Auth Required** : Oui  
**Roles** : ROLE_ADMIN

**Response 204 No Content**

**Business Rules**
- Impossible de supprimer un événement avec réservations confirmées
- Soft delete recommandé (status = CANCELLED)

**Erreurs**
- `403 Forbidden` : Only admins can delete
- `409 Conflict` : Event has confirmed reservations

### 5.3.6 POST /api/events/{id}/publish

**Description** : Publier un événement (DRAFT → PUBLISHED)

**Auth Required** : Oui  
**Roles** : ROLE_EVENT_MANAGER, ROLE_ADMIN

**Response 200 OK**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "status": "PUBLISHED",
  "publishedAt": "2026-02-01T15:30:00Z"
}
```

**Side Effects**
- Kafka event `event-created` publié
- Notification aux abonnés (futur)

**Erreurs**
- `400 Bad Request` : Event not in DRAFT status
- `422 Unprocessable Entity` : Event date in past

## 5.4 Reservation Service API

### 5.4.1 POST /api/reservations

**Description** : Créer une nouvelle réservation

**Auth Required** : Oui  
**Roles** : ROLE_CLIENT, ROLE_EVENT_MANAGER, ROLE_ADMIN

**Request Body**
```json
{
  "eventId": "123e4567-e89b-12d3-a456-426614174000",
  "numberOfSeats": 2,
  "idempotencyKey": "client-generated-uuid" // Optional
}
```

**Response 201 Created**
```json
{
  "id": "789e4567-e89b-12d3-a456-426614174999",
  "eventId": "123e4567-e89b-12d3-a456-426614174000",
  "clientId": "456e4567-e89b-12d3-a456-426614174111",
  "numberOfSeats": 2,
  "status": "PENDING",
  "totalPrice": 100.00,
  "reservationDate": "2026-02-01T16:00:00Z"
}
```

**Business Logic**
1. Vérifier disponibilité des places
2. Créer réservation en statut PENDING
3. Réserver les places (appel Event Service)
4. Confirmer réservation (CONFIRMED)
5. Publier événement `reservation-confirmed`

**Idempotence**
- Si `idempotencyKey` fourni et réservation existe → retourne réservation existante
- Pas de duplication

**Erreurs**
- `400 Bad Request` : Invalid data
- `404 Not Found` : Event not found
- `409 Conflict` : Not enough seats available
- `422 Unprocessable Entity` : Event not published or date passed

### 5.4.2 GET /api/reservations/{id}

**Description** : Détails d'une réservation

**Auth Required** : Oui  
**Access Control** : Propriétaire ou ADMIN

**Response 200 OK**
```json
{
  "id": "789e4567-e89b-12d3-a456-426614174999",
  "eventId": "123e4567-e89b-12d3-a456-426614174000",
  "eventTitle": "Concert Rock Festival",
  "eventDate": "2026-06-15T20:00:00",
  "clientId": "456e4567-e89b-12d3-a456-426614174111",
  "numberOfSeats": 2,
  "status": "CONFIRMED",
  "totalPrice": 100.00,
  "reservationDate": "2026-02-01T16:00:00Z",
  "confirmationDate": "2026-02-01T16:00:15Z"
}
```

### 5.4.3 PUT /api/reservations/{id}/confirm

**Description** : Confirmer une réservation (si en PENDING)

**Auth Required** : Oui  
**Roles** : ROLE_EVENT_MANAGER, ROLE_ADMIN

**Response 200 OK**
```json
{
  "id": "789e4567-e89b-12d3-a456-426614174999",
  "status": "CONFIRMED",
  "confirmationDate": "2026-02-01T17:00:00Z"
}
```

### 5.4.4 DELETE /api/reservations/{id}

**Description** : Annuler une réservation

**Auth Required** : Oui  
**Access Control** : Propriétaire ou ADMIN

**Response 204 No Content**

**Business Logic**
1. Changer status → CANCELLED
2. Libérer les places (appel Event Service)
3. Publier événement `reservation-cancelled`

**Erreurs**
- `403 Forbidden` : Cannot cancel (too late, event passed)
- `404 Not Found` : Reservation not found

### 5.4.5 GET /api/reservations

**Description** : Liste des réservations (filtrées par client)

**Auth Required** : Oui

**Query Parameters**
```
?status=CONFIRMED
&page=0
&size=20
```

**Response 200 OK**
```json
{
  "content": [
    {
      "id": "789e4567-e89b-12d3-a456-426614174999",
      "eventTitle": "Concert Rock Festival",
      "eventDate": "2026-06-15T20:00:00",
      "numberOfSeats": 2,
      "status": "CONFIRMED",
      "totalPrice": 100.00
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 5
}
```

## 5.5 Client Service API

### 5.5.1 GET /api/clients/me

**Description** : Profil du client connecté

**Auth Required** : Oui  
**Roles** : ROLE_CLIENT, ROLE_ADMIN

**Response 200 OK**
```json
{
  "id": "456e4567-e89b-12d3-a456-426614174111",
  "userId": "111e4567-e89b-12d3-a456-426614174000",
  "firstName": "Jean",
  "lastName": "Dupont",
  "email": "jean.dupont@example.com",
  "phone": "+33612345678",
  "address": "10 Rue de la Paix",
  "city": "Paris",
  "postalCode": "75001",
  "country": "France",
  "preferences": {
    "newsletterEnabled": true,
    "favoriteGenres": ["Rock", "Jazz"]
  }
}
```

### 5.5.2 PUT /api/clients/me

**Description** : Modifier son profil

**Auth Required** : Oui

**Request Body**
```json
{
  "firstName": "Jean",
  "lastName": "Dupont",
  "phone": "+33612345678",
  "address": "10 Rue de la Paix",
  "city": "Paris",
  "postalCode": "75001",
  "country": "France",
  "preferences": {
    "newsletterEnabled": true,
    "favoriteGenres": ["Rock", "Jazz", "Pop"]
  }
}
```

**Response 200 OK** : Updated client

### 5.5.3 GET /api/clients/me/reservations

**Description** : Historique des réservations du client

**Auth Required** : Oui

**Response 200 OK**
```json
{
  "reservations": [
    {
      "reservationId": "789e4567-e89b-12d3-a456-426614174999",
      "eventId": "123e4567-e89b-12d3-a456-426614174000",
      "eventTitle": "Concert Rock Festival",
      "eventDate": "2026-06-15T20:00:00",
      "numberOfSeats": 2,
      "status": "CONFIRMED",
      "reservationDate": "2026-02-01T16:00:00Z"
    }
  ]
}
```

---

# 6. Événements et messages asynchrones

## 6.1 Architecture Kafka

### 6.1.1 Topologie Kafka

```
┌─────────────────────────────────────────────────────────────┐
│                   Kafka Cluster                             │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌───────────┐    ┌───────────┐    ┌───────────┐         │
│  │  Broker 1 │    │  Broker 2 │    │  Broker 3 │         │
│  │  (Leader) │    │ (Follower)│    │ (Follower)│         │
│  └─────┬─────┘    └─────┬─────┘    └─────┬─────┘         │
│        │                 │                 │                │
│        └─────────────────┴─────────────────┘                │
│                    Replication                               │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Zookeeper Ensemble                      │  │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐          │  │
│  │  │  ZK 1    │  │  ZK 2    │  │  ZK 3    │          │  │
│  │  └──────────┘  └──────────┘  └──────────┘          │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘

Producers:                        Consumers:
┌──────────────┐                 ┌──────────────────┐
│Event Service │────────────────►│Reservation Svc   │
└──────────────┘                 │(Consumer Group 1)│
                                 └──────────────────┘
┌──────────────┐                 
│Reservation   │                 ┌──────────────────┐
│   Service    │────────────────►│Client Service    │
└──────────────┘                 │(Consumer Group 2)│
                                 └──────────────────┘
```

### 6.1.2 Configuration Kafka

**Broker Configuration**
```properties
# Server basics
broker.id=1
num.network.threads=8
num.io.threads=8
socket.send.buffer.bytes=102400
socket.receive.buffer.bytes=102400
socket.request.max.bytes=104857600

# Log configuration
log.dirs=/var/kafka-logs
num.partitions=3
num.recovery.threads.per.data.dir=1
log.retention.hours=168
log.segment.bytes=1073741824
log.retention.check.interval.ms=300000

# Replication
default.replication.factor=3
min.insync.replicas=2
replica.lag.time.max.ms=10000

# Zookeeper
zookeeper.connect=zk1:2181,zk2:2181,zk3:2181
zookeeper.connection.timeout.ms=18000
```

**Producer Configuration (Spring Boot)**
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
      acks: all
      retries: 3
      batch-size: 16384
      linger-ms: 10
      buffer-memory: 33554432
      compression-type: snappy
      properties:
        enable.idempotence: true
        max.in.flight.requests.per.connection: 5
```

**Consumer Configuration (Spring Boot)**
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      group-id: ${spring.application.name}
      auto-offset-reset: earliest
      enable-auto-commit: false
      max-poll-records: 100
      properties:
        spring.json.trusted.packages: "*"
        isolation.level: read_committed
    listener:
      ack-mode: manual
```

## 6.2 Topics et partitions

### 6.2.1 Stratégie de partitionnement

| Topic | Partitions | Replication Factor | Clé de partition | Stratégie |
|-------|-----------|-------------------|------------------|-----------|
| **event-created** | 3 | 3 | event.id | Hash par ID événement |
| **reservation-confirmed** | 3 | 3 | reservation.id | Hash par ID réservation |
| **reservation-cancelled** | 3 | 3 | reservation.id | Hash par ID réservation |
| **availability-changed** | 3 | 3 | event.id | Hash par ID événement |
| **client-notification** | 3 | 3 | client.id | Hash par ID client |

### 6.2.2 Configuration des topics

```java
@Configuration
public class KafkaTopicConfig {
    
    @Bean
    public NewTopic eventCreatedTopic() {
        return TopicBuilder.name("event-created")
            .partitions(3)
            .replicas(3)
            .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
            .config(TopicConfig.RETENTION_MS_CONFIG, "604800000") // 7 days
            .config(TopicConfig.COMPRESSION_TYPE_CONFIG, "snappy")
            .build();
    }
    
    @Bean
    public NewTopic reservationConfirmedTopic() {
        return TopicBuilder.name("reservation-confirmed")
            .partitions(3)
            .replicas(3)
            .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
            .config(TopicConfig.RETENTION_MS_CONFIG, "2592000000") // 30 days
            .build();
    }
}
```

### 6.2.3 Ordre des messages

**Garantie d'ordre**
- Messages avec la **même clé** → même partition → ordre garanti
- Messages dans **partitions différentes** → pas de garantie d'ordre global
- Utilisation de **clés de partition** pour garantir l'ordre par entité

**Exemple** : Tous les événements pour un même `event.id` sont traités dans l'ordre

## 6.3 Schémas des événements

### 6.3.1 EventCreatedEvent

**Schéma JSON**
```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "EventCreatedEvent",
  "type": "object",
  "required": ["eventId", "title", "date", "availableSeats", "publishedAt"],
  "properties": {
    "eventId": {
      "type": "string",
      "format": "uuid",
      "description": "Unique identifier of the event"
    },
    "title": {
      "type": "string",
      "minLength": 1,
      "maxLength": 200,
      "description": "Event title"
    },
    "date": {
      "type": "string",
      "format": "date-time",
      "description": "Event date in ISO-8601 format"
    },
    "availableSeats": {
      "type": "integer",
      "minimum": 0,
      "description": "Number of available seats"
    },
    "publishedAt": {
      "type": "string",
      "format": "date-time",
      "description": "Publication timestamp"
    }
  }
}
```

**Exemple de message**
```json
{
  "eventId": "123e4567-e89b-12d3-a456-426614174000",
  "title": "Concert Rock Festival",
  "date": "2026-06-15T20:00:00Z",
  "availableSeats": 1000,
  "publishedAt": "2026-02-01T10:30:00Z"
}
```

### 6.3.2 ReservationConfirmedEvent

**Schéma JSON**
```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "ReservationConfirmedEvent",
  "type": "object",
  "required": ["reservationId", "eventId", "clientId", "numberOfSeats", "confirmedAt"],
  "properties": {
    "reservationId": {
      "type": "string",
      "format": "uuid"
    },
    "eventId": {
      "type": "string",
      "format": "uuid"
    },
    "clientId": {
      "type": "string",
      "format": "uuid"
    },
    "eventTitle": {
      "type": "string"
    },
    "numberOfSeats": {
      "type": "integer",
      "minimum": 1
    },
    "totalPrice": {
      "type": "number",
      "minimum": 0
    },
    "confirmedAt": {
      "type": "string",
      "format": "date-time"
    }
  }
}
```

### 6.3.3 Avro Schemas (Production)

**EventCreatedEvent.avsc**
```json
{
  "type": "record",
  "name": "EventCreatedEvent",
  "namespace": "com.gestion.events.avro",
  "fields": [
    {
      "name": "eventId",
      "type": "string",
      "doc": "UUID of the event"
    },
    {
      "name": "title",
      "type": "string"
    },
    {
      "name": "date",
      "type": {
        "type": "long",
        "logicalType": "timestamp-millis"
      }
    },
    {
      "name": "availableSeats",
      "type": "int"
    },
    {
      "name": "publishedAt",
      "type": {
        "type": "long",
        "logicalType": "timestamp-millis"
      }
    }
  ]
}
```

**Avantages Avro** (recommandé pour production) :
- Sérialisation binaire compacte
- Schema Registry pour versioning
- Compatibilité forward/backward
- Typage fort
- Performance supérieure

## 6.4 Producteurs et consommateurs

### 6.4.1 Event Producer (Event Service)

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class EventProducer {
    
    private final KafkaTemplate<String, EventCreatedEvent> kafkaTemplate;
    private static final String TOPIC = "event-created";
    
    public CompletableFuture<SendResult<String, EventCreatedEvent>> 
            publishEventCreated(Event event) {
        
        EventCreatedEvent domainEvent = EventCreatedEvent.builder()
            .eventId(event.getId().toString())
            .title(event.getTitle())
            .date(event.getEventDate())
            .availableSeats(event.getAvailableSeats())
            .publishedAt(Instant.now())
            .build();
        
        // Partition key = event ID for ordering guarantee
        String key = event.getId().toString();
        
        return kafkaTemplate.send(TOPIC, key, domainEvent)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    RecordMetadata metadata = result.getRecordMetadata();
                    log.info("Event published successfully: topic={}, partition={}, offset={}", 
                        metadata.topic(), metadata.partition(), metadata.offset());
                } else {
                    log.error("Failed to publish event: {}", event.getId(), ex);
                    // Fallback: store in outbox table for retry
                }
            });
    }
}
```

### 6.4.2 Event Consumer (Reservation Service)

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class EventConsumer {
    
    private final EventCacheService eventCacheService;
    
    @KafkaListener(
        topics = "event-created",
        groupId = "reservation-service",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleEventCreated(
            @Payload EventCreatedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        
        log.info("Received event-created: eventId={}, partition={}, offset={}", 
            event.getEventId(), partition, offset);
        
        try {
            // Update local cache of event availability
            eventCacheService.cacheEventAvailability(
                UUID.fromString(event.getEventId()),
                event.getAvailableSeats()
            );
            
            // Manual commit only after successful processing
            acknowledgment.acknowledge();
            
            log.info("Event cached successfully: {}", event.getEventId());
            
        } catch (Exception ex) {
            log.error("Failed to process event-created: {}", event.getEventId(), ex);
            // Don't acknowledge - message will be redelivered
            throw ex; // Trigger retry
        }
    }
}
```

### 6.4.3 Gestion des erreurs et retry

**Configuration retry**
```java
@Configuration
public class KafkaConsumerConfig {
    
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> 
            kafkaListenerContainerFactory(
                ConsumerFactory<String, Object> consumerFactory) {
        
        ConcurrentKafkaListenerContainerFactory<String, Object> factory =
            new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setConcurrency(3); // 3 consumers per partition
        factory.getContainerProperties().setAckMode(
            ContainerProperties.AckMode.MANUAL);
        
        // Retry configuration
        factory.setCommonErrorHandler(
            new DefaultErrorHandler(
                new FixedBackOff(1000L, 3L) // 3 retries, 1s interval
            )
        );
        
        return factory;
    }
}
```

**Dead Letter Queue (DLQ)**
```java
@Bean
public DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(
        KafkaTemplate<String, Object> kafkaTemplate) {
    
    return new DeadLetterPublishingRecoverer(kafkaTemplate,
        (record, ex) -> {
            // Send to DLQ topic
            return new TopicPartition(
                record.topic() + ".DLT", // Dead Letter Topic
                record.partition()
            );
        }
    );
}
```

### 6.4.4 Monitoring Kafka

**Métriques clés**
```java
@Component
public class KafkaMetrics {
    
    private final MeterRegistry meterRegistry;
    
    public void recordProducerSuccess(String topic) {
        meterRegistry.counter("kafka.producer.success", 
            "topic", topic).increment();
    }
    
    public void recordProducerError(String topic, Exception ex) {
        meterRegistry.counter("kafka.producer.error",
            "topic", topic, 
            "exception", ex.getClass().getSimpleName()).increment();
    }
    
    public void recordConsumerLag(String topic, int partition, long lag) {
        meterRegistry.gauge("kafka.consumer.lag",
            Tags.of("topic", topic, "partition", String.valueOf(partition)),
            lag);
    }
}
```

---

# 7. Sécurité et authentification

## 7.1 Stratégie de sécurité

### 7.1.1 Modèle de sécurité en couches

```
┌─────────────────────────────────────────────────────────────┐
│                    Security Layers                          │
└─────────────────────────────────────────────────────────────┘

Layer 1: Network Security
┌─────────────────────────────────────────────────────────────┐
│ - VPC isolation                                             │
│ - Security Groups / Firewall rules                          │
│ - TLS/SSL encryption (HTTPS)                                │
│ - DDoS protection (CloudFlare/AWS Shield)                   │
└─────────────────────────────────────────────────────────────┘

Layer 2: API Gateway Security
┌─────────────────────────────────────────────────────────────┐
│ - Rate limiting (100 req/min per IP)                        │
│ - Request validation                                        │
│ - CORS policy enforcement                                   │
│ - API key validation (optional)                             │
└─────────────────────────────────────────────────────────────┘

Layer 3: Authentication
┌─────────────────────────────────────────────────────────────┐
│ - JWT token validation                                      │
│ - Token signature verification (HS256)                      │
│ - Token expiration check                                    │
│ - Refresh token mechanism                                   │
└─────────────────────────────────────────────────────────────┘

Layer 4: Authorization (RBAC)
┌─────────────────────────────────────────────────────────────┐
│ - Role-based access control                                 │
│ - Method-level security (@PreAuthorize)                     │
│ - Resource ownership validation                             │
└─────────────────────────────────────────────────────────────┘

Layer 5: Data Security
┌─────────────────────────────────────────────────────────────┐
│ - Password encryption (BCrypt, strength 12)                 │
│ - Sensitive data encryption at rest                         │
│ - SQL injection prevention (Prepared Statements)            │
│ - XSS protection                                            │
└─────────────────────────────────────────────────────────────┘

Layer 6: Audit & Monitoring
┌─────────────────────────────────────────────────────────────┐
│ - Security event logging                                    │
│ - Failed authentication tracking                            │
│ - Anomaly detection                                         │
│ - Compliance reporting                                      │
└─────────────────────────────────────────────────────────────┘
```

### 7.1.2 Threat Model

| Menace | Impact | Probabilité | Mitigation |
|--------|--------|-------------|------------|
| **SQL Injection** | Élevé | Moyen | Prepared Statements, ORM |
| **XSS** | Moyen | Moyen | Input sanitization, CSP headers |
| **CSRF** | Moyen | Faible | Stateless JWT (pas de cookies) |
| **Brute Force** | Élevé | Élevé | Rate limiting, account lockout |
| **Token Theft** | Élevé | Moyen | HTTPS only, short TTL, refresh tokens |
| **DDoS** | Élevé | Moyen | CloudFlare, rate limiting, auto-scaling |
| **Man-in-the-Middle** | Élevé | Faible | TLS 1.3, certificate pinning |
| **Insider Threat** | Élevé | Faible | RBAC, audit logs, least privilege |

## 7.2 Authentification JWT

### 7.2.1 Flux complet d'authentification

```
┌─────────────────────────────────────────────────────────────┐
│           Complete JWT Authentication Flow                  │
└─────────────────────────────────────────────────────────────┘

Client              API Gateway        Auth Service        Service
  │                      │                   │                 │
  │ 1. Login Request     │                   │                 │
  │ (username/password)  │                   │                 │
  ├─────────────────────►│                   │                 │
  │                      │ 2. Forward        │                 │
  │                      ├──────────────────►│                 │
  │                      │                   │ 3. Validate     │
  │                      │                   │    credentials  │
  │                      │                   │ 4. Load user    │
  │                      │                   │    + roles      │
  │                      │                   │ 5. Generate JWT │
  │                      │                   │    (HS256)      │
  │                      │                   │ 6. Create       │
  │                      │                   │    refresh token│
  │                      │ 7. Return tokens  │                 │
  │                      │◄──────────────────┤                 │
  │ 8. Tokens            │                   │                 │
  │◄─────────────────────┤                   │                 │
  │                      │                   │                 │
  │ 9. API Request       │                   │                 │
  │    + Bearer token    │                   │                 │
  ├─────────────────────►│                   │                 │
  │                      │ 10. Extract JWT   │                 │
  │                      │ 11. Route request │                 │
  │                      ├──────────────────────────────────────►│
  │                      │                   │                 │
  │                      │                   │        12. JwtAuthFilter
  │                      │                   │        13. Validate token
  │                      │                   │        14. Extract claims
  │                      │                   │        15. Set SecurityContext
  │                      │                   │        16. Process request
  │                      │                   │                 │
  │                      │ 17. Response      │                 │
  │◄─────────────────────┼───────────────────────────────────────┤
  │                      │                   │                 │
  │ 18. Token expires    │                   │                 │
  │ 19. Refresh request  │                   │                 │
  │    + refresh token   │                   │                 │
  ├─────────────────────►│                   │                 │
  │                      ├──────────────────►│                 │
  │                      │                   │ 20. Validate    │
  │                      │                   │     refresh     │
  │                      │                   │ 21. Generate    │
  │                      │                   │     new JWT     │
  │                      │◄──────────────────┤                 │
  │ 22. New JWT          │                   │                 │
  │◄─────────────────────┤                   │                 │
```

### 7.2.2 Structure JWT détaillée

**Header**
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

**Payload (Claims)**
```json
{
  "sub": "eventmanager",
  "roles": ["ROLE_EVENT_MANAGER"],
  "iat": 1738368000,
  "exp": 1738454400,
  "jti": "550e8400-e29b-41d4-a716-446655440000"
}
```

**Claims expliqués**
- `sub` (Subject) : Username de l'utilisateur
- `roles` : Liste des rôles (custom claim)
- `iat` (Issued At) : Timestamp de création
- `exp` (Expiration) : Timestamp d'expiration
- `jti` (JWT ID) : Identifiant unique (pour révocation future)

**Signature**
```
HMACSHA256(
  base64UrlEncode(header) + "." + base64UrlEncode(payload),
  secret
)
```

### 7.2.3 Implémentation JwtService

```java
@Service
public class JwtService {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration:86400000}") // 24h default
    private long jwtExpiration;
    
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        
        // Add roles to claims
        List<String> roles = userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());
        claims.put("roles", roles);
        
        return Jwts.builder()
            .claims(claims)
            .subject(userDetails.getUsername())
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
            .signWith(getSigningKey(), Jwts.SIG.HS256)
            .compact();
    }
    
    public boolean isTokenValid(String token) {
        try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
    
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("roles", List.class);
    }
    
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
```

### 7.2.4 JwtAuthenticationFilter

```java
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        final String authHeader = request.getHeader("Authorization");
        
        // Skip if no Authorization header or not Bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            final String jwt = authHeader.substring(7);
            final String username = jwtService.extractUsername(jwt);
            
            // Authenticate if not already authenticated
            if (username != null && 
                SecurityContextHolder.getContext().getAuthentication() == null) {
                
                if (jwtService.isTokenValid(jwt)) {
                    // Extract roles from JWT
                    List<String> roles = jwtService.extractRoles(jwt);
                    List<SimpleGrantedAuthority> authorities = roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
                    
                    // Create authentication token
                    UsernamePasswordAuthenticationToken authToken = 
                        new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            authorities
                        );
                    
                    authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    
                    // Set security context
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication", e);
        }
        
        filterChain.doFilter(request, response);
    }
}
```

## 7.3 Autorisation RBAC

### 7.3.1 Définition des rôles

| Rôle | Description | Permissions |
|------|-------------|-------------|
| **ROLE_CLIENT** | Utilisateur standard | - Voir événements<br>- Créer réservations<br>- Gérer son profil |
| **ROLE_EVENT_MANAGER** | Organisateur d'événements | - Tout ROLE_CLIENT<br>- Créer événements<br>- Modifier événements<br>- Publier événements<br>- Voir réservations |
| **ROLE_ADMIN** | Administrateur système | - Toutes permissions<br>- Supprimer événements<br>- Gérer utilisateurs<br>- Accès aux logs |

### 7.3.2 Matrice d'autorisation

| Resource | Endpoint | CLIENT | EVENT_MANAGER | ADMIN |
|----------|----------|--------|---------------|-------|
| **Events** | GET /api/events | ✅ | ✅ | ✅ |
| | POST /api/events | ❌ | ✅ | ✅ |
| | PUT /api/events/{id} | ❌ | ✅ | ✅ |
| | DELETE /api/events/{id} | ❌ | ❌ | ✅ |
| **Reservations** | POST /api/reservations | ✅ | ✅ | ✅ |
| | GET /api/reservations | ✅ (own) | ✅ (all) | ✅ (all) |
| | DELETE /api/reservations/{id} | ✅ (own) | ✅ | ✅ |
| **Clients** | GET /api/clients/me | ✅ | ✅ | ✅ |
| | PUT /api/clients/me | ✅ | ✅ | ✅ |
| | GET /api/clients/{id} | ❌ | ❌ | ✅ |

### 7.3.3 Implémentation Spring Security

**SecurityConfig avec filtres**
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) 
            throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configure(http))
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/swagger-ui/**", "/api-docs/**").permitAll()
                
                // Events endpoints
                .requestMatchers(HttpMethod.GET, "/api/events/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/events/**")
                    .hasAnyAuthority("ROLE_EVENT_MANAGER", "ROLE_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/events/**")
                    .hasAnyAuthority("ROLE_EVENT_MANAGER", "ROLE_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/events/**")
                    .hasAuthority("ROLE_ADMIN")
                
                // Reservations endpoints
                .requestMatchers("/api/reservations/**")
                    .hasAnyAuthority("ROLE_CLIENT", "ROLE_EVENT_MANAGER", "ROLE_ADMIN")
                
                // Clients endpoints
                .requestMatchers("/api/clients/**")
                    .hasAnyAuthority("ROLE_CLIENT", "ROLE_ADMIN")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // Strength 12 for security
    }
}
```

**Method-level security**
```java
@Service
public class ReservationService {
    
    @PreAuthorize("hasAnyRole('CLIENT', 'EVENT_MANAGER', 'ADMIN')")
    public Reservation createReservation(ReservationRequest request) {
        // Only authenticated users with specified roles
    }
    
    @PreAuthorize("hasRole('ADMIN') or #reservation.clientId == authentication.principal.id")
    public void cancelReservation(Reservation reservation) {
        // Admin can cancel any, users can cancel their own only
    }
    
    @PostAuthorize("returnObject.clientId == authentication.principal.id or hasRole('ADMIN')")
    public Reservation getReservation(UUID id) {
        // Filter results based on ownership
    }
}
```

## 7.4 Gestion des secrets

### 7.4.1 Stratégie de gestion des secrets

**Environnements**

| Secret | Dev | Test | Prod |
|--------|-----|------|------|
| **JWT Secret** | Hardcoded | Env var | AWS Secrets Manager |
| **DB Password** | Hardcoded | Env var | AWS Secrets Manager |
| **Kafka Credentials** | None | Basic auth | SASL_SSL |
| **API Keys** | Mock | Test keys | Secrets Manager |

**AWS Secrets Manager Integration**
```java
@Configuration
public class SecretsConfig {
    
    @Bean
    public AWSSecretsManager secretsManager() {
        return AWSSecretsManagerClientBuilder.standard()
            .withRegion(Regions.EU_WEST_1)
            .build();
    }
    
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource(AWSSecretsManager secretsManager) {
        // Retrieve DB credentials from Secrets Manager
        String secretName = "prod/event-system/db";
        GetSecretValueRequest request = new GetSecretValueRequest()
            .withSecretId(secretName);
        
        GetSecretValueResult result = secretsManager.getSecretValue(request);
        String secret = result.getSecretString();
        
        // Parse and configure DataSource
        // ...
    }
}
```

### 7.4.2 Rotation des secrets

**Stratégie de rotation**
```
JWT Secret:
- Rotation: Tous les 90 jours
- Processus: Blue-green deployment avec double validation

Database Passwords:
- Rotation: Tous les 30 jours
- Automatique via AWS Secrets Manager

API Keys:
- Rotation: Sur demande ou après compromission
- Révocation immédiate possible
```

## 7.5 CORS et CSRF

### 7.5.1 Configuration CORS

```java
@Configuration
public class CorsConfig {
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allowed origins
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",      // Dev frontend
            "https://app.example.com"     // Prod frontend
        ));
        
        // Allowed methods
        configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));
        
        // Allowed headers
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-Request-ID"
        ));
        
        // Exposed headers
        configuration.setExposedHeaders(Arrays.asList(
            "X-Request-ID",
            "X-Response-Time"
        ));
        
        // Allow credentials
        configuration.setAllowCredentials(true);
        
        // Max age for preflight
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = 
            new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}
```

### 7.5.2 CSRF Protection

**Pourquoi désactivé**
- Architecture **stateless** avec JWT
- Tokens dans **header Authorization** (pas de cookies)
- Pas de vulnérabilité CSRF sans cookies de session

**Si cookies nécessaires** (futur)
```java
http
    .csrf(csrf -> csrf
        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler())
    );
```

---

# 8. Gestion des transactions distribuées

## 8.1 Pattern Saga

### 8.1.1 Définition

Le **pattern Saga** est une approche pour gérer les transactions distribuées dans une architecture microservices. Au lieu d'une transaction ACID globale (impossible entre bases de données séparées), une saga est une **séquence de transactions locales** coordonnées.

**Caractéristiques**
- Chaque service exécute sa propre transaction locale
- Publish d'un événement pour déclencher l'étape suivante
- En cas d'échec : **transactions compensatoires** pour annuler les changements

### 8.1.2 Saga de réservation - Vue d'ensemble

```
┌────────────────────────────────────────────────────────────┐
│           Reservation Saga - Happy Path                    │
└────────────────────────────────────────────────────────────┘

Event Service          Reservation Service      Client Service
     │                        │                        │
     │ 1. EventCreated        │                        │
     ├───────────────────────►│                        │
     │                        │                        │
     │                   2. Cache event                │
     │                      availability               │
     │                        │                        │
     │                        │ 3. POST /reservations  │
     │                        │◄───────────────────────┤
     │                        │                        │
     │                   4. Create Reservation         │
     │                      (status=PENDING)           │
     │                        │                        │
     │  5. Reserve seats      │                        │
     │     (optimistic lock)  │                        │
     │◄───────────────────────┤                        │
     │                        │                        │
     │  6. Seats reserved     │                        │
     │     (if available)     │                        │
     ├───────────────────────►│                        │
     │                        │                        │
     │                   7. Update status              │
     │                      CONFIRMED                  │
     │                        │                        │
     │                        │ 8. ReservationConfirmed│
     │                        ├───────────────────────►│
     │                        │                        │
     │                        │                   9. Add to
     │                        │                      history
     │                        │                        │
     │                        │ 10. Notification       │
     │                        ├───────────────────────►│
     │                        │                        │
     │                        │ 11. Response 201       │
     │                        ├───────────────────────►│

┌────────────────────────────────────────────────────────────┐
│          Reservation Saga - Compensation Path              │
└────────────────────────────────────────────────────────────┘

     │                        │                        │
     │  ❌ Seats unavailable  │                        │
     ├───────────────────────►│                        │
     │                        │                        │
     │                  12. Compensation:              │
     │                      Cancel reservation         │
     │                      (status=CANCELLED)         │
     │                        │                        │
     │                        │ 13. ReservationCancelled
     │                        ├───────────────────────►│
     │                        │                        │
     │                        │                  14. Notify
     │                        │                      failure
     │                        │                        │
     │                        │ 15. Response 409       │
     │                        ├───────────────────────►│
```

## 8.2 Choreography vs Orchestration

### 8.2.1 Comparaison

| Critère | Choreography | Orchestration |
|---------|--------------|---------------|
| **Coordination** | Décentralisée (événements) | Centralisée (orchestrateur) |
| **Couplage** | Faible | Plus élevé |
| **Complexité** | Répartie dans les services | Concentrée dans orchestrateur |
| **Visibilité** | Difficile à tracer | Vue centralisée claire |
| **Scalabilité** | Excellente | Orchestrateur = bottleneck |
| **Cas d'usage** | Workflows simples (2-4 étapes) | Workflows complexes (>5 étapes) |

### 8.2.2 Implémentation actuelle (Choreography)

**Pourquoi Choreography pour notre système**
- Workflow simple (2-3 services max par saga)
- Autonomie des services maximale
- Pas de point de défaillance unique
- Performance : pas de hop supplémentaire

**Exemple : EventCreated → ReservationConfirmed**
```java
// Event Service: Publish event
eventProducer.publishEventCreated(event);

// Reservation Service: React to event
@KafkaListener(topics = "event-created")
public void onEventCreated(EventCreatedEvent event) {
    eventCacheService.cacheAvailability(event);
}

// Client Service: React to reservation
@KafkaListener(topics = "reservation-confirmed")
public void onReservationConfirmed(ReservationConfirmedEvent event) {
    clientService.addToHistory(event);
}
```

### 8.2.3 Orchestration (Future - pour workflows complexes)

**Quand utiliser Orchestration**
- Saga avec >5 services participants
- Logique métier complexe avec conditionnels
- Besoin de visibilité centralisée
- Conformité/audit strict

**Exemple d'implémentation avec Temporal/Camunda**
```java
@WorkflowInterface
public interface ReservationWorkflow {
    
    @WorkflowMethod
    ReservationResult reserveSeats(ReservationRequest request);
}

@WorkflowImpl
public class ReservationWorkflowImpl implements ReservationWorkflow {
    
    private final EventServiceActivities eventService = 
        Workflow.newActivityStub(EventServiceActivities.class);
    
    private final PaymentServiceActivities paymentService = 
        Workflow.newActivityStub(PaymentServiceActivities.class);
    
    @Override
    public ReservationResult reserveSeats(ReservationRequest request) {
        // Step 1: Reserve seats
        try {
            eventService.reserveSeats(request.getEventId(), request.getSeats());
        } catch (Exception e) {
            return ReservationResult.failure("Seats unavailable");
        }
        
        // Step 2: Process payment
        try {
            paymentService.charge(request.getClientId(), request.getAmount());
        } catch (Exception e) {
            // Compensate: Release seats
            eventService.releaseSeats(request.getEventId(), request.getSeats());
            return ReservationResult.failure("Payment failed");
        }
        
        // Step 3: Confirm reservation
        return ReservationResult.success();
    }
}
```

## 8.3 Compensation et rollback

### 8.3.1 Transactions compensatoires

**Principe**
- Impossible d'annuler (rollback) une transaction validée
- À la place : exécuter une **transaction compensatoire** qui annule les effets

**Exemple : Annulation de réservation**

| Transaction originale | Transaction compensatoire |
|----------------------|---------------------------|
| `reserveSeats(eventId, 2)` | `releaseSeats(eventId, 2)` |
| `chargePayment(clientId, 100€)` | `refundPayment(clientId, 100€)` |
| `createReservation(data)` | `cancelReservation(id)` |

### 8.3.2 Implémentation des compensations

**ReservationService - Compensation logic**
```java
@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {
    
    private final ReservationRepository repository;
    private final EventServiceClient eventServiceClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    public Reservation createReservation(ReservationRequest request) {
        // Step 1: Create reservation (PENDING)
        Reservation reservation = Reservation.builder()
            .eventId(request.getEventId())
            .clientId(request.getClientId())
            .numberOfSeats(request.getNumberOfSeats())
            .status(ReservationStatus.PENDING)
            .build();
        
        reservation = repository.save(reservation);
        
        try {
            // Step 2: Reserve seats in Event Service
            boolean success = eventServiceClient.reserveSeats(
                request.getEventId(),
                request.getNumberOfSeats()
            );
            
            if (!success) {
                // Compensation: Cancel reservation
                compensateCancelReservation(reservation);
                throw new SeatsUnavailableException();
            }
            
            // Step 3: Confirm reservation
            reservation.setStatus(ReservationStatus.CONFIRMED);
            reservation.setConfirmationDate(Instant.now());
            reservation = repository.save(reservation);
            
            // Step 4: Publish success event
            publishReservationConfirmed(reservation);
            
            return reservation;
            
        } catch (Exception e) {
            // Compensation in case of any error
            compensateCancelReservation(reservation);
            throw e;
        }
    }
    
    private void compensateCancelReservation(Reservation reservation) {
        log.warn("Compensating reservation: {}", reservation.getId());
        
        // Update status
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancellationDate(Instant.now());
        repository.save(reservation);
        
        // Publish cancellation event
        publishReservationCancelled(reservation);
    }
    
    public void cancelReservation(UUID reservationId) {
        Reservation reservation = repository.findById(reservationId)
            .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new InvalidReservationStateException();
        }
        
        // Compensation transaction
        try {
            // Step 1: Release seats in Event Service
            eventServiceClient.releaseSeats(
                reservation.getEventId(),
                reservation.getNumberOfSeats()
            );
            
            // Step 2: Cancel reservation
            reservation.setStatus(ReservationStatus.CANCELLED);
            reservation.setCancellationDate(Instant.now());
            repository.save(reservation);
            
            // Step 3: Publish event
            publishReservationCancelled(reservation);
            
        } catch (Exception e) {
            log.error("Failed to cancel reservation: {}", reservationId, e);
            // Mark as failed for manual intervention
            reservation.setStatus(ReservationStatus.FAILED);
            repository.save(reservation);
            throw e;
        }
    }
}
```

### 8.3.3 Gestion des échecs partiels

**Stratégies**

1. **Retry avec backoff exponentiel**
```java
@Retryable(
    value = {ServiceUnavailableException.class},
    maxAttempts = 3,
    backoff = @Backoff(delay = 1000, multiplier = 2)
)
public boolean reserveSeats(UUID eventId, int seats) {
    // Call to Event Service
}
```

2. **Circuit Breaker**
```java
@CircuitBreaker(name = "eventService", fallbackMethod = "reserveSeatsFallback")
public boolean reserveSeats(UUID eventId, int seats) {
    // Call to Event Service
}

public boolean reserveSeatsFallback(UUID eventId, int seats, Exception ex) {
    log.error("Event Service unavailable, using fallback", ex);
    // Return cached availability or queue for later
    return false;
}
```

3. **Outbox Pattern** (pour garantie de publication)
```java
@Transactional
public void createReservationWithOutbox(ReservationRequest request) {
    // 1. Save reservation
    Reservation reservation = repository.save(...);
    
    // 2. Save event in outbox table (same transaction)
    OutboxEvent outboxEvent = OutboxEvent.builder()
        .aggregateId(reservation.getId())
        .eventType("ReservationConfirmed")
        .payload(toJson(reservation))
        .build();
    
    outboxRepository.save(outboxEvent);
    
    // 3. Background job publishes from outbox to Kafka
}
```

## 8.4 Idempotence

### 8.4.1 Importance de l'idempotence

**Problème**
- Messages Kafka peuvent être redelivrés
- Requêtes HTTP peuvent être retryées
- Réseau peut causer duplications

**Solution : Idempotence**
- Une opération peut être exécutée **plusieurs fois** avec le **même résultat**
- Pas d'effets de bord duplicatifs

### 8.4.2 Implémentation de l'idempotence

**1. Idempotency Key (Client-provided)**
```java
@Entity
@Table(uniqueConstraints = {
    @UniqueConstraint(
        columnNames = {"event_id", "client_id", "idempotency_key"}
    )
})
public class Reservation {
    // ...
    
    @Column(name = "idempotency_key", unique = true)
    private String idempotencyKey;
}

@Service
public class ReservationService {
    
    public Reservation createReservation(ReservationRequest request) {
        // Check if already exists with same idempotency key
        Optional<Reservation> existing = repository
            .findByIdempotencyKey(request.getIdempotencyKey());
        
        if (existing.isPresent()) {
            log.info("Idempotent request detected, returning existing reservation");
            return existing.get(); // Return existing, don't create duplicate
        }
        
        // Create new reservation
        Reservation reservation = Reservation.builder()
            .idempotencyKey(request.getIdempotencyKey())
            // ... other fields
            .build();
        
        return repository.save(reservation);
    }
}
```

**2. Kafka Consumer Idempotence**
```java
@KafkaListener(topics = "event-created")
@Transactional
public void handleEventCreated(EventCreatedEvent event) {
    UUID eventId = UUID.fromString(event.getEventId());
    
    // Check if event already processed
    if (processedEventRepository.existsByEventId(eventId)) {
        log.info("Event already processed, skipping: {}", eventId);
        return; // Idempotent: don't process again
    }
    
    // Process event
    eventCacheService.cacheEventAvailability(eventId, event.getAvailableSeats());
    
    // Mark as processed
    processedEventRepository.save(
        new ProcessedEvent(eventId, Instant.now())
    );
}
```

**3. Natural Idempotence**
```java
// UPDATE is naturally idempotent
UPDATE events SET status = 'PUBLISHED' WHERE id = '123';

// DELETE is naturally idempotent (idempotent if using WHERE clause)
DELETE FROM reservations WHERE id = '456';

// SELECT is always idempotent
SELECT * FROM events WHERE id = '789';
```

### 8.4.3 Stratégies d'idempotence

| Stratégie | Description | Cas d'usage |
|-----------|-------------|-------------|
| **Idempotency Key** | Clé unique client-fournie | API publiques, retries clients |
| **Deduplication Table** | Table de tracking des IDs traités | Kafka consumers, async processing |
| **Natural Idempotence** | Opération naturellement idempotente | UPDATE, DELETE avec WHERE |
| **Version Number** | Optimistic locking avec version | Concurrent updates |
| **Unique Constraints** | DB constraints empêchent duplicates | Business unique keys |

---

# 9. Patterns et best practices

## 9.1 Design Patterns utilisés

### 9.1.1 Domain-Driven Design (DDD)

**Bounded Contexts**
```
┌────────────────────────────────────────────────────────────┐
│                  Bounded Contexts Map                      │
└────────────────────────────────────────────────────────────┘

┌──────────────┐      ┌──────────────┐      ┌──────────────┐
│Auth Context  │      │Event Context │      │Reservation   │
│              │      │              │      │  Context     │
│- User        │      │- Event       │      │- Reservation │
│- Role        │      │- Availability│      │- Seat        │
│- Token       │      │              │      │              │
└──────┬───────┘      └──────┬───────┘      └──────┬───────┘
       │                     │                     │
       │                     │                     │
       └─────────────────────┴─────────────────────┘
                             │
                    ┌────────▼───────┐
                    │Client Context  │
                    │                │
                    │- Client        │
                    │- Preferences   │
                    │- History       │
                    └────────────────┘
```

**Aggregates**
- **Event Aggregate** : Event (root) + EventStatus
- **Reservation Aggregate** : Reservation (root) + ReservationStatus
- **User Aggregate** : User (root) + Roles

**Value Objects**
```java
// Immutable value object
@Embeddable
public class JwtToken {
    private final String accessToken;
    private final String refreshToken;
    private final String tokenType;
    private final long expiresIn;
    
    // No setters, equality based on value
}

@Embeddable
public class Money {
    private final BigDecimal amount;
    private final Currency currency;
    
    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new CurrencyMismatchException();
        }
        return new Money(
            this.amount.add(other.amount),
            this.currency
        );
    }
}
```

### 9.1.2 Repository Pattern

**Interface**
```java
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    
    // Derived query methods
    List<Reservation> findByClientId(UUID clientId);
    List<Reservation> findByEventId(UUID eventId);
    
    // Custom query
    @Query("SELECT r FROM Reservation r WHERE r.status = :status " +
           "AND r.createdAt >= :since")
    List<Reservation> findByStatusSince(
        @Param("status") ReservationStatus status,
        @Param("since") Instant since
    );
    
    // Native query for complex cases
    @Query(value = "SELECT * FROM reservations r " +
           "WHERE r.event_id = :eventId " +
           "AND r.status = 'CONFIRMED' " +
           "FOR UPDATE", nativeQuery = true)
    List<Reservation> findConfirmedByEventIdForUpdate(
        @Param("eventId") UUID eventId
    );
    
    // Check idempotency
    Optional<Reservation> findByIdempotencyKey(String idempotencyKey);
}
```

**Avantages**
- Abstraction de la persistance
- Testabilité (mock facile)
- Queries métier expressives

### 9.1.3 Factory Pattern

```java
@Component
public class ReservationFactory {
    
    public Reservation createReservation(
            Event event,
            Client client,
            int numberOfSeats,
            String idempotencyKey) {
        
        // Business validation
        if (event.getAvailableSeats() < numberOfSeats) {
            throw new InsufficientSeatsException();
        }
        
        // Calculate price
        Money totalPrice = event.getPrice().multiply(numberOfSeats);
        
        // Build aggregate
        return Reservation.builder()
            .id(UUID.randomUUID())
            .eventId(event.getId())
            .clientId(client.getId())
            .numberOfSeats(numberOfSeats)
            .totalPrice(totalPrice)
            .status(ReservationStatus.PENDING)
            .idempotencyKey(idempotencyKey)
            .createdAt(Instant.now())
            .build();
    }
}
```

### 9.1.4 Strategy Pattern

**Payment Strategy**
```java
public interface PaymentStrategy {
    PaymentResult processPayment(Payment payment);
}

@Service
public class CreditCardPaymentStrategy implements PaymentStrategy {
    @Override
    public PaymentResult processPayment(Payment payment) {
        // Credit card processing logic
    }
}

@Service
public class PayPalPaymentStrategy implements PaymentStrategy {
    @Override
    public PaymentResult processPayment(Payment payment) {
        // PayPal processing logic
    }
}

@Service
public class PaymentService {
    
    private final Map<PaymentMethod, PaymentStrategy> strategies;
    
    public PaymentService(List<PaymentStrategy> strategyList) {
        this.strategies = strategyList.stream()
            .collect(Collectors.toMap(
                this::getPaymentMethod,
                Function.identity()
            ));
    }
    
    public PaymentResult processPayment(Payment payment) {
        PaymentStrategy strategy = strategies.get(payment.getMethod());
        return strategy.processPayment(payment);
    }
}
```

### 9.1.5 Observer Pattern (Event-Driven)

```java
@Component
public class ApplicationEventPublisher {
    
    private final ApplicationEventPublisher eventPublisher;
    
    public void publishReservationConfirmed(Reservation reservation) {
        ReservationConfirmedEvent event = new ReservationConfirmedEvent(
            this,
            reservation
        );
        eventPublisher.publishEvent(event);
    }
}

@Component
public class EmailNotificationListener {
    
    @EventListener
    public void onReservationConfirmed(ReservationConfirmedEvent event) {
        Reservation reservation = event.getReservation();
        emailService.sendConfirmationEmail(reservation);
    }
}

@Component
public class AnalyticsListener {
    
    @EventListener
    @Async
    public void onReservationConfirmed(ReservationConfirmedEvent event) {
        analyticsService.trackReservation(event.getReservation());
    }
}
```

## 9.2 Microservices Patterns

### 9.2.1 Database per Service

**Principe**
- Chaque service possède **sa propre base de données**
- Pas d'accès direct aux bases des autres services
- Communication via API ou événements

**Avantages**
- Indépendance technologique
- Scalabilité indépendante
- Isolation des pannes
- Évolution indépendante du schéma

**Inconvénients**
- Pas de joins cross-DB
- Transactions distribuées complexes
- Duplication de données

**Implémentation dans notre système**
```yaml
# auth-service
spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/auth_db

# event-service
spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/events_db

# reservation-service
spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/reservations_db

# client-service
spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/clients_db
```

### 9.2.2 API Gateway Pattern

**Responsabilités**
1. **Routing** : Diriger les requêtes vers le bon service
2. **Authentication** : Valider JWT avant routing
3. **Rate Limiting** : Protéger contre abus
4. **Load Balancing** : Distribuer la charge
5. **Request/Response Transformation** : Adapter les formats
6. **Logging** : Tracer toutes les requêtes

**Implémentation Spring Cloud Gateway**
```java
@Configuration
public class GatewayConfig {
    
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            // Auth service
            .route("auth-service", r -> r
                .path("/api/auth/**")
                .filters(f -> f
                    .stripPrefix(1)
                    .addRequestHeader("X-Gateway", "true")
                    .retry(config -> config
                        .setRetries(3)
                        .setStatuses(HttpStatus.SERVICE_UNAVAILABLE)
                    )
                )
                .uri("lb://AUTH-SERVICE")
            )
            // Event service with circuit breaker
            .route("event-service", r -> r
                .path("/api/events/**")
                .filters(f -> f
                    .stripPrefix(1)
                    .circuitBreaker(config -> config
                        .setName("eventServiceCircuitBreaker")
                        .setFallbackUri("forward:/fallback/events")
                    )
                )
                .uri("lb://EVENT-SERVICE")
            )
            .build();
    }
}
```

### 9.2.3 Service Discovery

**Eureka Configuration**
```yaml
# Discovery Server
eureka:
  server:
    enable-self-preservation: false
    eviction-interval-timer-in-ms: 10000
  client:
    register-with-eureka: false
    fetch-registry: false

# Microservice (event-service)
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    healthcheck:
      enabled: true
  instance:
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30
    metadata-map:
      version: 1.0.0
      environment: production
```

**Service Discovery Flow**
```
1. Service starts → Register with Eureka
2. Eureka stores service instance metadata
3. Client queries Eureka for "EVENT-SERVICE"
4. Eureka returns list of instances
5. Client load balances across instances
6. Service sends heartbeat every 10s
7. If no heartbeat → Eureka evicts after 30s
```

### 9.2.4 Circuit Breaker

**Resilience4j Configuration**
```yaml
resilience4j:
  circuitbreaker:
    instances:
      eventService:
        registerHealthIndicator: true
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        permittedNumberOfCallsInHalfOpenState: 3
        automaticTransitionFromOpenToHalfOpenEnabled: true
        waitDurationInOpenState: 5s
        failureRateThreshold: 50
        eventConsumerBufferSize: 10
```

**States**
```
CLOSED (normal) → OPEN (failures) → HALF_OPEN (testing) → CLOSED
       ↓                                    ↓
    50% failures                       3 successful calls
    in last 10                         → back to CLOSED
```

**Implémentation**
```java
@Service
public class EventServiceClient {
    
    @CircuitBreaker(
        name = "eventService",
        fallbackMethod = "getEventFallback"
    )
    public Event getEvent(UUID eventId) {
        return restTemplate.getForObject(
            "http://EVENT-SERVICE/events/" + eventId,
            Event.class
        );
    }
    
    public Event getEventFallback(UUID eventId, Exception ex) {
        log.error("Event service unavailable, using fallback", ex);
        
        // Return cached data or degraded response
        return eventCacheService.getCachedEvent(eventId)
            .orElseThrow(() -> new ServiceUnavailableException());
    }
}
```

### 9.2.5 CQRS (Command Query Responsibility Segregation)

**Concept**
- **Command** : Modification de données (write)
- **Query** : Lecture de données (read)
- Séparation des modèles et optimisation spécifique

**Exemple dans Event Service**

**Command Model** (write optimized)
```java
@Entity
@Table(name = "events")
public class Event {
    @Id
    private UUID id;
    private String title;
    private Instant eventDate;
    private int totalSeats;
    private int availableSeats;
    
    // Business methods for state changes
    public void publish() {
        if (this.status != EventStatus.DRAFT) {
            throw new InvalidStateException();
        }
        this.status = EventStatus.PUBLISHED;
        this.publishedAt = Instant.now();
    }
}

@Service
public class EventCommandService {
    
    @Transactional
    public Event createEvent(CreateEventCommand command) {
        Event event = Event.create(command);
        return repository.save(event);
    }
}
```

**Query Model** (read optimized)
```java
@Entity
@Table(name = "event_read_model")
@Immutable
public class EventReadModel {
    @Id
    private UUID id;
    private String title;
    private Instant eventDate;
    private int availableSeats;
    private BigDecimal price;
    
    // Denormalized for fast reads
    private String organizerName;
    private String venueName;
    private int totalReservations;
    
    // No setters - read-only
}

@Service
public class EventQueryService {
    
    public Page<EventReadModel> searchEvents(
            String keyword,
            Pageable pageable) {
        return readModelRepository.searchByKeyword(keyword, pageable);
    }
}
```

**Event Sourcing** (optionnel - pour historique complet)
```java
@Entity
@Table(name = "event_events")
public class EventEvent {
    @Id
    private UUID id;
    private UUID aggregateId;
    private String eventType;
    private String payload;
    private Instant occurredAt;
}

// Rebuild state from events
public Event rebuildFromHistory(UUID eventId) {
    List<EventEvent> history = eventEventRepository
        .findByAggregateIdOrderByOccurredAt(eventId);
    
    Event event = new Event();
    for (EventEvent e : history) {
        event.apply(e);
    }
    return event;
}
```

## 9.3 Best Practices

### 9.3.1 Error Handling

**Global Exception Handler**
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(Instant.now())
            .status(HttpStatus.NOT_FOUND.value())
            .error("Not Found")
            .message(ex.getMessage())
            .build();
        
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(error);
    }
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            ValidationException ex) {
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(Instant.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Validation Error")
            .message(ex.getMessage())
            .violations(ex.getViolations())
            .build();
        
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Unexpected error", ex);
        
        ErrorResponse error = ErrorResponse.builder()
            .timestamp(Instant.now())
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .error("Internal Server Error")
            .message("An unexpected error occurred")
            .build();
        
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(error);
    }
}
```

### 9.3.2 Input Validation

**Bean Validation**
```java
@Data
public class CreateEventRequest {
    
    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
    private String title;
    
    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    
    @NotNull(message = "Event date is required")
    @Future(message = "Event date must be in the future")
    private Instant eventDate;
    
    @NotNull(message = "Total seats is required")
    @Min(value = 1, message = "Total seats must be at least 1")
    @Max(value = 100000, message = "Total seats cannot exceed 100000")
    private Integer totalSeats;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;
}

@RestController
@Validated
public class EventController {
    
    @PostMapping("/events")
    public ResponseEntity<Event> createEvent(
            @Valid @RequestBody CreateEventRequest request) {
        // If validation fails, ValidationException is thrown automatically
        Event event = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(event);
    }
}
```

### 9.3.3 API Versioning

**URL Versioning**
```java
@RestController
@RequestMapping("/api/v1/events")
public class EventControllerV1 {
    // Version 1 implementation
}

@RestController
@RequestMapping("/api/v2/events")
public class EventControllerV2 {
    // Version 2 with breaking changes
}
```

**Header Versioning** (recommandé)
```java
@RestController
@RequestMapping("/api/events")
public class EventController {
    
    @GetMapping(headers = "API-Version=1")
    public List<EventDtoV1> getEventsV1() {
        // Return v1 format
    }
    
    @GetMapping(headers = "API-Version=2")
    public List<EventDtoV2> getEventsV2() {
        // Return v2 format with additional fields
    }
}
```

### 9.3.4 Caching Strategy

**Spring Cache Configuration**
```java
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
            "events", "eventAvailability", "userRoles"
        );
        
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(1000)
            .recordStats()
        );
        
        return cacheManager;
    }
}

@Service
public class EventService {
    
    @Cacheable(value = "events", key = "#id")
    public Event getEvent(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new EventNotFoundException(id));
    }
    
    @CacheEvict(value = "events", key = "#event.id")
    public Event updateEvent(Event event) {
        return repository.save(event);
    }
    
    @CacheEvict(value = "events", allEntries = true)
    public void clearAllEventsCache() {
        // Clear entire cache
    }
}
```

**Redis Cache** (production)
```yaml
spring:
  cache:
    type: redis
  redis:
    host: localhost
    port: 6379
    password: ${REDIS_PASSWORD}
    timeout: 2000ms
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 2
```

### 9.3.5 Logging Best Practices

**Structured Logging**
```java
@Slf4j
@Service
public class ReservationService {
    
    public Reservation createReservation(ReservationRequest request) {
        // Log entry with context
        log.info("Creating reservation: eventId={}, clientId={}, seats={}",
            request.getEventId(),
            request.getClientId(),
            request.getNumberOfSeats()
        );
        
        try {
            Reservation reservation = processReservation(request);
            
            // Log success with result
            log.info("Reservation created successfully: id={}, status={}",
                reservation.getId(),
                reservation.getStatus()
            );
            
            return reservation;
            
        } catch (SeatsUnavailableException ex) {
            // Log business exception (WARN level)
            log.warn("Failed to create reservation - seats unavailable: eventId={}",
                request.getEventId()
            );
            throw ex;
            
        } catch (Exception ex) {
            // Log technical exception (ERROR level)
            log.error("Unexpected error creating reservation: eventId={}, clientId={}",
                request.getEventId(),
                request.getClientId(),
                ex // Exception as last parameter for stack trace
            );
            throw ex;
        }
    }
}
```

**Logback Configuration**
```xml
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <includeMdc>true</includeMdc>
            <includeContext>true</includeContext>
            <includeCallerData>true</includeCallerData>
        </encoder>
    </appender>
    
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/application.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/application.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxHistory>30</maxHistory>
            <totalSizeCap>1GB</totalSizeCap>
        </rollingPolicy>
        <encoder>
            <pattern>%d{ISO8601} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
    
    <logger name="com.gestion.events" level="DEBUG"/>
    <logger name="org.springframework.web" level="INFO"/>
    <logger name="org.hibernate.SQL" level="DEBUG"/>
</configuration>
```

---

# 10. Configuration et déploiement

## 10.1 Gestion de la configuration

### 10.1.1 Profils Spring

**application.yaml (base)**
```yaml
spring:
  application:
    name: event-service
  
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}

# Common configuration
logging:
  level:
    root: INFO
    com.gestion.events: DEBUG

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

**application-dev.yaml**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5433/events_db
    username: postgres
    password: postgres
  
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: create-drop
  
  kafka:
    bootstrap-servers: localhost:9092

jwt:
  secret: dev-secret-key-change-in-production
  expiration: 86400000

logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

**application-prod.yaml**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
  
  jpa:
    show-sql: false
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true
  
  kafka:
    bootstrap-servers: ${KAFKA_BROKERS}
    properties:
      security.protocol: SASL_SSL
      sasl:
        mechanism: SCRAM-SHA-512
        jaas:
          config: org.apache.kafka.common.security.scram.ScramLoginModule required username="${KAFKA_USERNAME}" password="${KAFKA_PASSWORD}";

jwt:
  secret: ${JWT_SECRET}
  expiration: ${JWT_EXPIRATION:86400000}

logging:
  level:
    root: WARN
    com.gestion.events: INFO
  file:
    name: /var/log/event-service/application.log
```

### 10.1.2 Externalized Configuration

**Environment Variables**
```bash
# .env (development)
SPRING_PROFILES_ACTIVE=dev
DB_HOST=localhost
DB_PORT=5433
DB_NAME=events_db
DB_USERNAME=postgres
DB_PASSWORD=postgres
KAFKA_BROKERS=localhost:9092
JWT_SECRET=my-dev-secret-key
```

**AWS Systems Manager Parameter Store** (production)
```java
@Configuration
public class ParameterStoreConfig {
    
    @Bean
    public AWSSimpleSystemsManagement ssmClient() {
        return AWSSimpleSystemsManagementClientBuilder
            .standard()
            .withRegion(Regions.EU_WEST_1)
            .build();
    }
    
    @Bean
    public String jwtSecret(AWSSimpleSystemsManagement ssmClient) {
        GetParameterRequest request = new GetParameterRequest()
            .withName("/event-system/prod/jwt-secret")
            .withWithDecryption(true);
        
        GetParameterResult result = ssmClient.getParameter(request);
        return result.getParameter().getValue();
    }
}
```

### 10.1.3 Spring Cloud Config Server (future)

**Architecture**
```
Git Repository (config repo)
      │
      ├── application.yaml (common)
      ├── event-service-dev.yaml
      ├── event-service-prod.yaml
      └── auth-service-prod.yaml
      │
      ▼
Config Server (port 8888)
      │
      ▼
Microservices (fetch config at startup)
```

**Config Server**
```yaml
spring:
  cloud:
    config:
      server:
        git:
          uri: https://github.com/yourorg/config-repo
          default-label: main
          search-paths: '{application}'
```

**Client (Event Service)**
```yaml
spring:
  cloud:
    config:
      uri: http://config-server:8888
      fail-fast: true
      retry:
        max-attempts: 6
        initial-interval: 1000
```

## 10.2 Containerization avec Docker

### 10.2.1 Dockerfile pour microservices

**event-service/Dockerfile**
```dockerfile
# Multi-stage build for optimal image size
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom and download dependencies (cached layer)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests

# Production image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Expose port
EXPOSE 8082

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8082/actuator/health || exit 1

# Run application
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", \
  "app.jar"]
```

### 10.2.2 Docker Compose - Stack complète

**docker-compose.yml**
```yaml
version: '3.8'

services:
  # PostgreSQL Database
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5433:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
      - ./infra/init-db.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - event-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5

  # Zookeeper
  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    ports:
      - "2181:2181"
    networks:
      - event-network

  # Kafka
  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:29092,PLAINTEXT_HOST://localhost:9092
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT
      KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"
    networks:
      - event-network
    healthcheck:
      test: ["CMD", "kafka-broker-api-versions", "--bootstrap-server", "localhost:9092"]
      interval: 30s
      timeout: 10s
      retries: 5

  # Discovery Server (Eureka)
  discovery-server:
    build:
      context: ./discovery-server
      dockerfile: Dockerfile
    ports:
      - "8761:8761"
    networks:
      - event-network
    healthcheck:
      test: ["CMD", "wget", "--quiet", "--tries=1", "--spider", "http://localhost:8761/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 5

  # API Gateway
  api-gateway:
    build:
      context: ./api-gateway
      dockerfile: Dockerfile
    depends_on:
      - discovery-server
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://discovery-server:8761/eureka/
    networks:
      - event-network

  # Auth Service
  auth-service:
    build:
      context: ./auth-service
      dockerfile: Dockerfile
    depends_on:
      - postgres
      - discovery-server
    ports:
      - "8085:8085"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/auth_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://discovery-server:8761/eureka/
      JWT_SECRET: docker-jwt-secret-change-in-production
    networks:
      - event-network

  # Event Service
  event-service:
    build:
      context: ./event-service
      dockerfile: Dockerfile
    depends_on:
      - postgres
      - kafka
      - discovery-server
    ports:
      - "8082:8082"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/events_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:29092
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://discovery-server:8761/eureka/
    networks:
      - event-network

  # Reservation Service
  reservation-service:
    build:
      context: ./reservation-service
      dockerfile: Dockerfile
    depends_on:
      - postgres
      - kafka
      - discovery-server
    ports:
      - "8083:8083"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/reservations_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:29092
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://discovery-server:8761/eureka/
    networks:
      - event-network

  # Client Service
  client-service:
    build:
      context: ./client-service
      dockerfile: Dockerfile
    depends_on:
      - postgres
      - kafka
      - discovery-server
    ports:
      - "8084:8084"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/clients_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:29092
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://discovery-server:8761/eureka/
    networks:
      - event-network

volumes:
  postgres-data:

networks:
  event-network:
    driver: bridge
```

### 10.2.3 Build et démarrage

**Script de build**
```bash
#!/bin/bash
# build-all.sh

echo "Building all microservices..."

services=("discovery-server" "api-gateway" "auth-service" "event-service" "reservation-service" "client-service")

for service in "${services[@]}"; do
    echo "Building $service..."
    cd $service
    mvn clean package -DskipTests
    docker build -t event-system/$service:latest .
    cd ..
done

echo "All services built successfully!"
```

**Démarrage**
```bash
# Start infrastructure only
docker-compose up -d postgres zookeeper kafka

# Wait for infrastructure
sleep 30

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

## 10.3 Orchestration avec Kubernetes

### 10.3.1 Kubernetes Manifests

**event-service-deployment.yaml**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: event-service
  namespace: event-system
  labels:
    app: event-service
    version: v1
spec:
  replicas: 3
  selector:
    matchLabels:
      app: event-service
  template:
    metadata:
      labels:
        app: event-service
        version: v1
    spec:
      containers:
      - name: event-service
        image: event-system/event-service:1.0.0
        ports:
        - containerPort: 8082
          name: http
          protocol: TCP
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: SPRING_DATASOURCE_URL
          value: "jdbc:postgresql://postgres-service:5432/events_db"
        - name: SPRING_DATASOURCE_USERNAME
          valueFrom:
            secretKeyRef:
              name: postgres-credentials
              key: username
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: postgres-credentials
              key: password
        - name: SPRING_KAFKA_BOOTSTRAP_SERVERS
          value: "kafka-service:9092"
        - name: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
          value: "http://discovery-server:8761/eureka/"
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: jwt-secret
              key: secret
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8082
          initialDelaySeconds: 60
          periodSeconds: 10
          timeoutSeconds: 5
          failureThreshold: 3
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8082
          initialDelaySeconds: 30
          periodSeconds: 10
          timeoutSeconds: 5
          failureThreshold: 3
---
apiVersion: v1
kind: Service
metadata:
  name: event-service
  namespace: event-system
  labels:
    app: event-service
spec:
  type: ClusterIP
  ports:
  - port: 8082
    targetPort: 8082
    protocol: TCP
    name: http
  selector:
    app: event-service
```

**secrets.yaml**
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: postgres-credentials
  namespace: event-system
type: Opaque
stringData:
  username: postgres
  password: <base64-encoded-password>
---
apiVersion: v1
kind: Secret
metadata:
  name: jwt-secret
  namespace: event-system
type: Opaque
stringData:
  secret: <base64-encoded-jwt-secret>
```

**ingress.yaml**
```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: event-system-ingress
  namespace: event-system
  annotations:
    kubernetes.io/ingress.class: "nginx"
    cert-manager.io/cluster-issuer: "letsencrypt-prod"
    nginx.ingress.kubernetes.io/rate-limit: "100"
spec:
  tls:
  - hosts:
    - api.event-system.com
    secretName: event-system-tls
  rules:
  - host: api.event-system.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: api-gateway
            port:
              number: 8080
```

### 10.3.2 Horizontal Pod Autoscaler

```yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: event-service-hpa
  namespace: event-system
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: event-service
  minReplicas: 3
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
  behavior:
    scaleUp:
      stabilizationWindowSeconds: 60
      policies:
      - type: Percent
        value: 50
        periodSeconds: 60
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
      - type: Pods
        value: 1
        periodSeconds: 60
```

## 10.4 CI/CD Pipeline

### 10.4.1 GitLab CI/CD

**.gitlab-ci.yml**
```yaml
stages:
  - build
  - test
  - package
  - deploy

variables:
  MAVEN_OPTS: "-Dmaven.repo.local=.m2/repository"
  DOCKER_REGISTRY: registry.gitlab.com/yourorg/event-system

cache:
  paths:
    - .m2/repository

# Build all services
build:
  stage: build
  image: maven:3.9-eclipse-temurin-21
  script:
    - cd $SERVICE_NAME
    - mvn clean compile
  parallel:
    matrix:
      - SERVICE_NAME:
          - discovery-server
          - api-gateway
          - auth-service
          - event-service
          - reservation-service
          - client-service
  artifacts:
    paths:
      - */target/
    expire_in: 1 hour

# Unit tests
unit-tests:
  stage: test
  image: maven:3.9-eclipse-temurin-21
  script:
    - cd $SERVICE_NAME
    - mvn test
  parallel:
    matrix:
      - SERVICE_NAME:
          - auth-service
          - event-service
          - reservation-service
          - client-service
  coverage: '/Total.*?([0-9]{1,3})%/'
  artifacts:
    reports:
      junit:
        - */target/surefire-reports/TEST-*.xml

# Integration tests
integration-tests:
  stage: test
  image: maven:3.9-eclipse-temurin-21
  services:
    - postgres:16-alpine
    - confluentinc/cp-kafka:7.5.0
  variables:
    POSTGRES_DB: test_db
    POSTGRES_USER: test
    POSTGRES_PASSWORD: test
  script:
    - cd $SERVICE_NAME
    - mvn verify -P integration-tests
  parallel:
    matrix:
      - SERVICE_NAME:
          - auth-service
          - event-service
          - reservation-service

# Build Docker images
package:
  stage: package
  image: docker:24
  services:
    - docker:24-dind
  before_script:
    - docker login -u $CI_REGISTRY_USER -p $CI_REGISTRY_PASSWORD $CI_REGISTRY
  script:
    - cd $SERVICE_NAME
    - docker build -t $DOCKER_REGISTRY/$SERVICE_NAME:$CI_COMMIT_SHORT_SHA .
    - docker build -t $DOCKER_REGISTRY/$SERVICE_NAME:latest .
    - docker push $DOCKER_REGISTRY/$SERVICE_NAME:$CI_COMMIT_SHORT_SHA
    - docker push $DOCKER_REGISTRY/$SERVICE_NAME:latest
  parallel:
    matrix:
      - SERVICE_NAME:
          - discovery-server
          - api-gateway
          - auth-service
          - event-service
          - reservation-service
          - client-service
  only:
    - main
    - develop

# Deploy to staging
deploy-staging:
  stage: deploy
  image: bitnami/kubectl:latest
  script:
    - kubectl config set-cluster k8s --server="$K8S_SERVER"
    - kubectl config set-credentials gitlab --token="$K8S_TOKEN"
    - kubectl config set-context default --cluster=k8s --user=gitlab
    - kubectl config use-context default
    - kubectl set image deployment/$SERVICE_NAME $SERVICE_NAME=$DOCKER_REGISTRY/$SERVICE_NAME:$CI_COMMIT_SHORT_SHA -n event-system-staging
    - kubectl rollout status deployment/$SERVICE_NAME -n event-system-staging
  parallel:
    matrix:
      - SERVICE_NAME:
          - discovery-server
          - api-gateway
          - auth-service
          - event-service
          - reservation-service
          - client-service
  environment:
    name: staging
    url: https://staging.event-system.com
  only:
    - develop

# Deploy to production (manual)
deploy-production:
  stage: deploy
  image: bitnami/kubectl:latest
  script:
    - kubectl config set-cluster k8s --server="$K8S_SERVER"
    - kubectl config set-credentials gitlab --token="$K8S_TOKEN"
    - kubectl config set-context default --cluster=k8s --user=gitlab
    - kubectl config use-context default
    - kubectl set image deployment/$SERVICE_NAME $SERVICE_NAME=$DOCKER_REGISTRY/$SERVICE_NAME:$CI_COMMIT_SHORT_SHA -n event-system-prod
    - kubectl rollout status deployment/$SERVICE_NAME -n event-system-prod
  parallel:
    matrix:
      - SERVICE_NAME:
          - discovery-server
          - api-gateway
          - auth-service
          - event-service
          - reservation-service
          - client-service
  environment:
    name: production
    url: https://api.event-system.com
  when: manual
  only:
    - main
```

### 10.4.2 Deployment Strategies

**Blue-Green Deployment**
```yaml
# Blue deployment (current)
apiVersion: apps/v1
kind: Deployment
metadata:
  name: event-service-blue
  labels:
    app: event-service
    version: blue
spec:
  replicas: 3
  selector:
    matchLabels:
      app: event-service
      version: blue
  template:
    metadata:
      labels:
        app: event-service
        version: blue
    spec:
      containers:
      - name: event-service
        image: event-system/event-service:1.0.0

---
# Green deployment (new)
apiVersion: apps/v1
kind: Deployment
metadata:
  name: event-service-green
  labels:
    app: event-service
    version: green
spec:
  replicas: 3
  selector:
    matchLabels:
      app: event-service
      version: green
  template:
    metadata:
      labels:
        app: event-service
        version: green
    spec:
      containers:
      - name: event-service
        image: event-system/event-service:1.1.0

---
# Service switches between blue and green
apiVersion: v1
kind: Service
metadata:
  name: event-service
spec:
  selector:
    app: event-service
    version: blue  # Change to 'green' to switch
  ports:
  - port: 8082
```

**Canary Deployment**
```yaml
# Stable version (90%)
apiVersion: apps/v1
kind: Deployment
metadata:
  name: event-service-stable
spec:
  replicas: 9
  selector:
    matchLabels:
      app: event-service
      track: stable
  template:
    metadata:
      labels:
        app: event-service
        track: stable
    spec:
      containers:
      - name: event-service
        image: event-system/event-service:1.0.0

---
# Canary version (10%)
apiVersion: apps/v1
kind: Deployment
metadata:
  name: event-service-canary
spec:
  replicas: 1
  selector:
    matchLabels:
      app: event-service
      track: canary
  template:
    metadata:
      labels:
        app: event-service
        track: canary
    spec:
      containers:
      - name: event-service
        image: event-system/event-service:1.1.0

---
# Service load balances across both
apiVersion: v1
kind: Service
metadata:
  name: event-service
spec:
  selector:
    app: event-service  # Matches both stable and canary
  ports:
  - port: 8082
```

---

# 11. Monitoring et observabilité

## 11.1 Stratégie d'observabilité

### 11.1.1 Les trois piliers

```
┌────────────────────────────────────────────────────────────┐
│              Observability Pillars                         │
└────────────────────────────────────────────────────────────┘

┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   METRICS    │    │     LOGS     │    │    TRACES    │
│              │    │              │    │              │
│ - CPU usage  │    │ - Error logs │    │ - Request    │
│ - Memory     │    │ - Access logs│    │   flow       │
│ - Request/s  │    │ - Audit logs │    │ - Latency    │
│ - Latency    │    │ - Debug info │    │ - Bottlenecks│
│              │    │              │    │              │
│ Prometheus   │    │ Loki/ELK     │    │ Zipkin/Jaeger│
└──────┬───────┘    └──────┬───────┘    └──────┬───────┘
       │                   │                   │
       └───────────────────┴───────────────────┘
                          │
                  ┌───────▼────────┐
                  │   Grafana      │
                  │  (Unified UI)  │
                  └────────────────┘
```

### 11.1.2 Objectifs de monitoring

| Catégorie | Objectif | Seuil d'alerte |
|-----------|----------|----------------|
| **Disponibilité** | 99.9% uptime | < 99.5% |
| **Performance** | p95 latency < 500ms | > 1000ms |
| **Throughput** | Supporter 1000 req/s | < 500 req/s |
| **Erreurs** | Error rate < 0.1% | > 1% |
| **Saturation** | CPU < 70%, Memory < 80% | CPU > 85%, Memory > 90% |

## 11.2 Logging

### 11.2.1 Structured Logging avec Logback

**logback-spring.xml**
```xml
<configuration>
    <!-- Console appender with JSON format -->
    <appender name="JSON_CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <includeMdc>true</includeMdc>
            <includeContext>true</includeContext>
            <includeCallerData>false</includeCallerData>
            <customFields>{"service":"event-service","environment":"${SPRING_PROFILES_ACTIVE}"}</customFields>
            <fieldNames>
                <timestamp>timestamp</timestamp>
                <message>message</message>
                <logger>logger</logger>
                <thread>thread</thread>
                <level>level</level>
                <levelValue>[ignore]</levelValue>
            </fieldNames>
        </encoder>
    </appender>
    
    <!-- File appender with rolling policy -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>/var/log/event-service/application.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>/var/log/event-service/application.%d{yyyy-MM-dd}.%i.log.gz</fileNamePattern>
            <maxFileSize>100MB</maxFileSize>
            <maxHistory>30</maxHistory>
            <totalSizeCap>5GB</totalSizeCap>
        </rollingPolicy>
        <encoder>
            <pattern>%d{ISO8601} [%thread] %-5level %logger{36} [%X{traceId},%X{spanId}] - %msg%n</pattern>
        </encoder>
    </appender>
    
    <!-- Async appender for performance -->
    <appender name="ASYNC_FILE" class="ch.qos.logback.classic.AsyncAppender">
        <queueSize>512</queueSize>
        <discardingThreshold>0</discardingThreshold>
        <appender-ref ref="FILE"/>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="JSON_CONSOLE"/>
        <appender-ref ref="ASYNC_FILE"/>
    </root>
    
    <!-- Application loggers -->
    <logger name="com.gestion.events" level="DEBUG"/>
    
    <!-- Spring Framework -->
    <logger name="org.springframework" level="INFO"/>
    <logger name="org.springframework.web" level="DEBUG"/>
    
    <!-- Hibernate SQL (disable in prod) -->
    <logger name="org.hibernate.SQL" level="DEBUG"/>
    <logger name="org.hibernate.type.descriptor.sql.BasicBinder" level="TRACE"/>
    
    <!-- Kafka -->
    <logger name="org.apache.kafka" level="WARN"/>
</configuration>
```

### 11.2.2 MDC (Mapped Diagnostic Context)

**Correlation ID Filter**
```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {
    
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            // Get or generate correlation ID
            String correlationId = request.getHeader(CORRELATION_ID_HEADER);
            if (correlationId == null || correlationId.isEmpty()) {
                correlationId = UUID.randomUUID().toString();
            }
            
            // Add to MDC for logging
            MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
            
            // Add to response
            response.setHeader(CORRELATION_ID_HEADER, correlationId);
            
            filterChain.doFilter(request, response);
            
        } finally {
            // Clean up MDC
            MDC.clear();
        }
    }
}
```

**Usage in logs**
```java
@Slf4j
@Service
public class ReservationService {
    
    public Reservation createReservation(ReservationRequest request) {
        // correlationId automatically included in logs via MDC
        log.info("Creating reservation: eventId={}, clientId={}", 
            request.getEventId(), request.getClientId());
        
        // Output: {"timestamp":"2026-02-01T10:30:00Z","level":"INFO",
        //          "message":"Creating reservation: eventId=123...",
        //          "correlationId":"abc-def-123","service":"reservation-service"}
    }
}
```

### 11.2.3 ELK Stack Integration

**Filebeat configuration**
```yaml
filebeat.inputs:
- type: log
  enabled: true
  paths:
    - /var/log/event-service/*.log
  json.keys_under_root: true
  json.overwrite_keys: true
  fields:
    service: event-service
    environment: production

output.elasticsearch:
  hosts: ["elasticsearch:9200"]
  index: "event-system-%{+yyyy.MM.dd}"
  
setup.ilm:
  enabled: true
  rollover_alias: "event-system"
  pattern: "{now/d}-000001"
  
logging.level: info
```

**Logstash pipeline**
```conf
input {
  beats {
    port => 5044
  }
}

filter {
  # Parse JSON logs
  json {
    source => "message"
  }
  
  # Add GeoIP for client IPs
  geoip {
    source => "clientIp"
  }
  
  # Parse timestamps
  date {
    match => ["timestamp", "ISO8601"]
    target => "@timestamp"
  }
}

output {
  elasticsearch {
    hosts => ["elasticsearch:9200"]
    index => "event-system-%{+YYYY.MM.dd}"
  }
}
```

## 11.3 Metrics avec Prometheus

### 11.3.1 Spring Boot Actuator + Micrometer

**application.yaml**
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
      probes:
        enabled: true
    metrics:
      enabled: true
    prometheus:
      enabled: true
  metrics:
    export:
      prometheus:
        enabled: true
    distribution:
      percentiles-histogram:
        http.server.requests: true
    tags:
      application: ${spring.application.name}
      environment: ${SPRING_PROFILES_ACTIVE}
```

### 11.3.2 Custom Metrics

**Business Metrics**
```java
@Component
@RequiredArgsConstructor
public class ReservationMetrics {
    
    private final MeterRegistry meterRegistry;
    
    // Counter for total reservations
    private Counter reservationCreatedCounter;
    
    // Gauge for pending reservations
    private AtomicInteger pendingReservations = new AtomicInteger(0);
    
    // Timer for reservation processing time
    private Timer reservationProcessingTimer;
    
    @PostConstruct
    public void init() {
        reservationCreatedCounter = Counter.builder("reservations.created.total")
            .description("Total number of reservations created")
            .tag("service", "reservation-service")
            .register(meterRegistry);
        
        meterRegistry.gauge("reservations.pending", 
            Tags.of("service", "reservation-service"),
            pendingReservations);
        
        reservationProcessingTimer = Timer.builder("reservations.processing.time")
            .description("Time to process a reservation")
            .tag("service", "reservation-service")
            .publishPercentileHistogram()
            .register(meterRegistry);
    }
    
    public void recordReservationCreated() {
        reservationCreatedCounter.increment();
    }
    
    public void recordPendingReservation(int delta) {
        pendingReservations.addAndGet(delta);
    }
    
    public void recordProcessingTime(Runnable task) {
        reservationProcessingTimer.record(task);
    }
}

@Service
@RequiredArgsConstructor
public class ReservationService {
    
    private final ReservationMetrics metrics;
    
    public Reservation createReservation(ReservationRequest request) {
        metrics.recordProcessingTime(() -> {
            try {
                metrics.recordPendingReservation(1);
                
                // Business logic
                Reservation reservation = processReservation(request);
                
                metrics.recordReservationCreated();
                return reservation;
                
            } finally {
                metrics.recordPendingReservation(-1);
            }
        });
    }
}
```

### 11.3.3 Prometheus Configuration

**prometheus.yml**
```yaml
global:
  scrape_interval: 15s
  evaluation_interval: 15s
  external_labels:
    cluster: 'event-system-prod'

# Alertmanager configuration
alerting:
  alertmanagers:
    - static_configs:
        - targets: ['alertmanager:9093']

# Load rules
rule_files:
  - "alert_rules.yml"

# Scrape configurations
scrape_configs:
  # Discovery Server
  - job_name: 'discovery-server'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['discovery-server:8761']
  
  # API Gateway
  - job_name: 'api-gateway'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['api-gateway:8080']
  
  # Microservices (dynamic discovery via Eureka)
  - job_name: 'microservices'
    metrics_path: '/actuator/prometheus'
    eureka_sd_configs:
      - server: 'http://discovery-server:8761/eureka'
    relabel_configs:
      - source_labels: [__meta_eureka_app_name]
        target_label: application
  
  # PostgreSQL Exporter
  - job_name: 'postgres'
    static_configs:
      - targets: ['postgres-exporter:9187']
  
  # Kafka Exporter
  - job_name: 'kafka'
    static_configs:
      - targets: ['kafka-exporter:9308']
```

**alert_rules.yml**
```yaml
groups:
  - name: event-system-alerts
    interval: 30s
    rules:
      # High error rate
      - alert: HighErrorRate
        expr: |
          sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) by (application)
          /
          sum(rate(http_server_requests_seconds_count[5m])) by (application)
          > 0.01
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "High error rate on {{ $labels.application }}"
          description: "Error rate is {{ $value | humanizePercentage }} over the last 5 minutes"
      
      # High latency
      - alert: HighLatency
        expr: |
          histogram_quantile(0.95,
            sum(rate(http_server_requests_seconds_bucket[5m])) by (application, le)
          ) > 1
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "High latency on {{ $labels.application }}"
          description: "95th percentile latency is {{ $value }}s"
      
      # Service down
      - alert: ServiceDown
        expr: up{job="microservices"} == 0
        for: 2m
        labels:
          severity: critical
        annotations:
          summary: "Service {{ $labels.application }} is down"
          description: "{{ $labels.instance }} has been down for more than 2 minutes"
      
      # High CPU usage
      - alert: HighCPUUsage
        expr: |
          100 - (avg by (instance) (rate(process_cpu_usage[5m])) * 100) > 85
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "High CPU usage on {{ $labels.instance }}"
          description: "CPU usage is {{ $value }}%"
      
      # High memory usage
      - alert: HighMemoryUsage
        expr: |
          (jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100 > 90
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "High memory usage on {{ $labels.application }}"
          description: "Memory usage is {{ $value }}%"
      
      # Kafka consumer lag
      - alert: KafkaConsumerLag
        expr: kafka_consumer_lag > 1000
        for: 15m
        labels:
          severity: warning
        annotations:
          summary: "High Kafka consumer lag on {{ $labels.topic }}"
          description: "Consumer lag is {{ $value }} messages"
```

## 11.4 Distributed Tracing

### 11.4.1 Spring Cloud Sleuth + Zipkin

**Dependencies (pom.xml)**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-sleuth</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-sleuth-zipkin</artifactId>
</dependency>
```

**Configuration**
```yaml
spring:
  sleuth:
    sampler:
      probability: 1.0  # Sample 100% in dev, 0.1 (10%) in prod
    baggage:
      correlation-enabled: true
      correlation-fields:
        - correlationId
        - userId
    propagation:
      type: B3  # or W3C for W3C Trace Context
  
  zipkin:
    base-url: http://zipkin:9411
    sender:
      type: web  # or 'kafka' for async
```

### 11.4.2 Trace Example

**Request flow with trace IDs**
```
Client Request
    │
    ├─ [TraceId: abc123, SpanId: span1] API Gateway
    │       │
    │       ├─ [TraceId: abc123, SpanId: span2, ParentId: span1] Auth Service
    │       │       └─ Validate JWT
    │       │
    │       ├─ [TraceId: abc123, SpanId: span3, ParentId: span1] Event Service
    │               │
    │               ├─ [TraceId: abc123, SpanId: span4, ParentId: span3] Database Query
    │               │
    │               └─ [TraceId: abc123, SpanId: span5, ParentId: span3] Kafka Publish
    │
    └─ Response (total time: 250ms)
```

**Custom Spans**
```java
@Service
@RequiredArgsConstructor
public class ReservationService {
    
    private final Tracer tracer;
    
    public Reservation createReservation(ReservationRequest request) {
        // Create custom span
        Span span = tracer.nextSpan().name("create-reservation").start();
        
        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
            // Add tags
            span.tag("eventId", request.getEventId().toString());
            span.tag("clientId", request.getClientId().toString());
            span.tag("seats", String.valueOf(request.getNumberOfSeats()));
            
            // Business logic
            Reservation reservation = processReservation(request);
            
            // Add result tag
            span.tag("reservationId", reservation.getId().toString());
            span.tag("status", reservation.getStatus().toString());
            
            return reservation;
            
        } catch (Exception ex) {
            span.tag("error", "true");
            span.tag("error.message", ex.getMessage());
            throw ex;
            
        } finally {
            span.end();
        }
    }
}
```

### 11.4.3 Zipkin Docker

**docker-compose.yml**
```yaml
services:
  zipkin:
    image: openzipkin/zipkin:latest
    ports:
      - "9411:9411"
    environment:
      - STORAGE_TYPE=elasticsearch
      - ES_HOSTS=elasticsearch:9200
    networks:
      - event-network
```

## 11.5 Health Checks

### 11.5.1 Spring Boot Actuator Health

**Custom Health Indicator**
```java
@Component
public class KafkaHealthIndicator implements HealthIndicator {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Override
    public Health health() {
        try {
            // Try to get cluster metadata
            ListenableFuture<SendResult<String, Object>> future = 
                kafkaTemplate.send("health-check-topic", "ping");
            
            future.get(5, TimeUnit.SECONDS);
            
            return Health.up()
                .withDetail("kafka", "Available")
                .build();
                
        } catch (Exception ex) {
            return Health.down()
                .withDetail("kafka", "Unavailable")
                .withException(ex)
                .build();
        }
    }
}

@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    
    private final DataSource dataSource;
    
    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            boolean valid = connection.isValid(2);
            
            if (valid) {
                return Health.up()
                    .withDetail("database", "Available")
                    .withDetail("validationQuery", "isValid()")
                    .build();
            } else {
                return Health.down()
                    .withDetail("database", "Connection invalid")
                    .build();
            }
            
        } catch (SQLException ex) {
            return Health.down()
                .withDetail("database", "Unavailable")
                .withException(ex)
                .build();
        }
    }
}
```

### 11.5.2 Liveness and Readiness Probes

**application.yaml**
```yaml
management:
  health:
    livenessState:
      enabled: true
    readinessState:
      enabled: true
  endpoint:
    health:
      probes:
        enabled: true
      group:
        liveness:
          include: livenessState,ping
        readiness:
          include: readinessState,db,kafka
```

**Kubernetes Probes**
```yaml
livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8082
  initialDelaySeconds: 60
  periodSeconds: 10
  timeoutSeconds: 5
  failureThreshold: 3

readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8082
  initialDelaySeconds: 30
  periodSeconds: 10
  timeoutSeconds: 5
  failureThreshold: 3
```

## 11.6 Grafana Dashboards

### 11.6.1 Service Dashboard

**Event System Overview**
```json
{
  "dashboard": {
    "title": "Event System Overview",
    "panels": [
      {
        "title": "Request Rate",
        "targets": [{
          "expr": "sum(rate(http_server_requests_seconds_count[5m])) by (application)"
        }],
        "type": "graph"
      },
      {
        "title": "Error Rate",
        "targets": [{
          "expr": "sum(rate(http_server_requests_seconds_count{status=~\"5..\"}[5m])) by (application)"
        }],
        "type": "graph"
      },
      {
        "title": "Latency (p95)",
        "targets": [{
          "expr": "histogram_quantile(0.95, sum(rate(http_server_requests_seconds_bucket[5m])) by (application, le))"
        }],
        "type": "graph"
      },
      {
        "title": "Service Health",
        "targets": [{
          "expr": "up{job=\"microservices\"}"
        }],
        "type": "stat"
      }
    ]
  }
}
```

---

# 12. Annexes

## 12.1 Diagrammes UML supplémentaires

### 12.1.1 Use Case Diagram

```
┌──────────────────────────────────────────────────────────────┐
│              Event Management System - Use Cases             │
└──────────────────────────────────────────────────────────────┘

┌─────────┐
│ Client  │
└────┬────┘
     │
     │──────────► (S'inscrire)
     │
     │──────────► (Se connecter)
     │
     │──────────► (Consulter événements)
     │
     │──────────► (Rechercher événements)
     │
     │──────────► (Créer réservation) ◄────────(Vérifier disponibilité)
     │                  │
     │                  ├──────────────────────(Envoyer notification)
     │                  │
     │                  └──────────────────────(Publier événement Kafka)
     │
     │──────────► (Annuler réservation)
     │
     │──────────► (Consulter historique)
     │
     │
┌────┴────────┐
│Event Manager│
└────┬────────┘
     │
     │──────────► (Créer événement)
     │
     │──────────► (Modifier événement)
     │
     │──────────► (Publier événement)
     │
     │──────────► (Consulter réservations)
     │
     │
┌────┴────────┐
│   Admin     │
└────┬────────┘
     │
     │──────────► (Supprimer événement)
     │
     │──────────► (Gérer utilisateurs)
     │
     │──────────► (Consulter statistiques)
     │
     │──────────► (Consulter logs)


<<extend>>
(Vérifier disponibilité) extends (Créer réservation)
(Envoyer notification) extends (Créer réservation)
(Publier événement Kafka) extends (Créer réservation)
```

### 12.1.2 Sequence Diagram - Authentication

```
Client       Gateway      Auth Service    Database     Redis
  │              │              │             │           │
  │  POST        │              │             │           │
  │  /login      │              │             │           │
  ├─────────────►│              │             │           │
  │              │              │             │           │
  │              │  Forward     │             │           │
  │              ├─────────────►│             │           │
  │              │              │             │           │
  │              │              │ SELECT user │           │
  │              │              ├────────────►│           │
  │              │              │             │           │
  │              │              │ User found  │           │
  │              │              │◄────────────┤           │
  │              │              │             │           │
  │              │         Validate           │           │
  │              │         password           │           │
  │              │         (BCrypt)           │           │
  │              │              │             │           │
  │              │         Generate           │           │
  │              │         JWT token          │           │
  │              │         (HS256)            │           │
  │              │              │             │           │
  │              │              │ INSERT      │           │
  │              │              │ refresh_token           │
  │              │              ├────────────►│           │
  │              │              │             │           │
  │              │              │ Cache token │           │
  │              │              ├────────────────────────►│
  │              │              │             │           │
  │              │  200 OK      │             │           │
  │              │  + JWT       │             │           │
  │              │◄─────────────┤             │           │
  │              │              │             │           │
  │  Response    │              │             │           │
  │  {tokens}    │              │             │           │
  │◄─────────────┤              │             │           │
  │              │              │             │           │
```

### 12.1.3 Sequence Diagram - Create Reservation (Saga)

```
Client    Gateway  Reservation Svc  Event Svc   Client Svc   Kafka
  │          │            │             │            │          │
  │ POST     │            │             │            │          │
  │ /reservations        │             │            │          │
  ├─────────►│            │             │            │          │
  │          │            │             │            │          │
  │          │  Forward   │             │            │          │
  │          ├───────────►│             │            │          │
  │          │            │             │            │          │
  │          │            │ 1. Create   │            │          │
  │          │            │    (PENDING)│            │          │
  │          │            │             │            │          │
  │          │            │ 2. Reserve  │            │          │
  │          │            │    seats    │            │          │
  │          │            ├────────────►│            │          │
  │          │            │             │            │          │
  │          │            │ 3. Success  │            │          │
  │          │            │    (seats   │            │          │
  │          │            │    reserved)│            │          │
  │          │            │◄────────────┤            │          │
  │          │            │             │            │          │
  │          │       4. Update          │            │          │
  │          │          status          │            │          │
  │          │          CONFIRMED       │            │          │
  │          │            │             │            │          │
  │          │            │ 5. Publish  │            │          │
  │          │            │    ReservationConfirmed │          │
  │          │            ├─────────────────────────────────────►│
  │          │            │             │            │          │
  │          │            │             │            │ 6. Consume│
  │          │            │             │            │◄──────────┤
  │          │            │             │            │          │
  │          │            │             │     7. Add to         │
  │          │            │             │        history        │
  │          │            │             │◄───────────┤          │
  │          │            │             │            │          │
  │          │  201       │             │            │          │
  │          │  Created   │             │            │          │
  │          │◄───────────┤             │            │          │
  │          │            │             │            │          │
  │ Response │            │             │            │          │
  │ {reservation}         │             │            │          │
  │◄─────────┤            │             │            │          │
  │          │            │             │            │          │

══════════════════ COMPENSATION SCENARIO ══════════════════════

  │          │            │ 2. Reserve  │            │          │
  │          │            │    seats    │            │          │
  │          │            ├────────────►│            │          │
  │          │            │             │            │          │
  │          │            │ 3. FAILURE  │            │          │
  │          │            │    (no seats)           │          │
  │          │            │◄────────────┤            │          │
  │          │            │             │            │          │
  │          │      4. Compensation     │            │          │
  │          │         Cancel           │            │          │
  │          │         reservation      │            │          │
  │          │         (CANCELLED)      │            │          │
  │          │            │             │            │          │
  │          │            │ 5. Publish  │            │          │
  │          │            │    ReservationCancelled  │          │
  │          │            ├─────────────────────────────────────►│
  │          │            │             │            │          │
  │          │  409       │             │            │          │
  │          │  Conflict  │             │            │          │
  │          │◄───────────┤             │            │          │
  │          │            │             │            │          │
  │ Error    │            │             │            │          │
  │ {message}│            │             │            │          │
  │◄─────────┤            │             │            │          │
```

### 12.1.4 Activity Diagram - Event Publication

```
                    ┌──────────────┐
                    │  Start       │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │ Create Event │
                    │ (status:     │
                    │  DRAFT)      │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │ Fill event   │
                    │ details      │
                    └──────┬───────┘
                           │
                           ▼
                    ╔══════════════╗
                    ║ Validation   ║
                    ║ OK?          ║
                    ╚══════╤═══════╝
                           │
                    ┌──────┴───────┐
                    │              │
                 [No]            [Yes]
                    │              │
                    ▼              ▼
            ┌──────────────┐  ┌──────────────┐
            │ Show errors  │  │ Save event   │
            └──────┬───────┘  └──────┬───────┘
                   │                 │
                   │                 ▼
                   │          ╔══════════════╗
                   │          ║ Publish?     ║
                   │          ╚══════╤═══════╝
                   │                 │
                   │          ┌──────┴───────┐
                   │          │              │
                   │       [No]            [Yes]
                   │          │              │
                   │          ▼              ▼
                   │   ┌─────────────┐  ┌──────────────┐
                   │   │  End        │  │ Update status│
                   │   └─────────────┘  │ to PUBLISHED │
                   │                    └──────┬───────┘
                   │                           │
                   │                           ▼
                   │                    ┌──────────────┐
                   │                    │ Publish      │
                   │                    │ EventCreated │
                   │                    │ to Kafka     │
                   │                    └──────┬───────┘
                   │                           │
                   │                           ▼
                   │                    ╔══════════════╗
                   │                    ║ Success?     ║
                   │                    ╚══════╤═══════╝
                   │                           │
                   │                    ┌──────┴───────┐
                   │                    │              │
                   │                 [No]            [Yes]
                   │                    │              │
                   │                    ▼              ▼
                   │            ┌──────────────┐  ┌──────────────┐
                   │            │ Rollback     │  │ Notify       │
                   │            │ to DRAFT     │  │ subscribers  │
                   │            └──────┬───────┘  └──────┬───────┘
                   │                   │                 │
                   │◄──────────────────┘                 │
                   │                                     ▼
                   │                             ┌──────────────┐
                   └────────────────────────────►│  End         │
                                                 └──────────────┘
```

## 12.2 Glossaire

| Terme | Définition |
|-------|------------|
| **Aggregate** | Groupe d'objets métier traités comme une unité (DDD). Possède une root entity qui garantit la cohérence. |
| **API Gateway** | Point d'entrée unique pour tous les clients, responsable du routing, authentification, rate limiting. |
| **Bounded Context** | Limite d'un domaine métier où un modèle spécifique est applicable (DDD). |
| **Circuit Breaker** | Pattern de résilience qui détecte les défaillances et prévient les appels inutiles à un service défaillant. |
| **CQRS** | Command Query Responsibility Segregation - Séparation des modèles de lecture et d'écriture. |
| **DDD** | Domain-Driven Design - Approche de conception centrée sur le domaine métier. |
| **Eureka** | Service de découverte (Service Registry) développé par Netflix. |
| **Event Sourcing** | Stockage de tous les changements d'état comme une séquence d'événements. |
| **Idempotence** | Propriété d'une opération qui peut être exécutée plusieurs fois avec le même résultat. |
| **JWT** | JSON Web Token - Standard pour créer des tokens d'accès sécurisés. |
| **Kafka** | Plateforme de streaming distribuée pour messages asynchrones. |
| **MDC** | Mapped Diagnostic Context - Mécanisme pour associer des informations contextuelles aux logs. |
| **Microservices** | Architecture où une application est décomposée en services petits et indépendants. |
| **Optimistic Locking** | Stratégie de concurrence qui vérifie les conflits au moment du commit. |
| **RBAC** | Role-Based Access Control - Contrôle d'accès basé sur les rôles. |
| **Saga** | Pattern pour gérer les transactions distribuées à travers plusieurs services. |
| **Service Discovery** | Mécanisme permettant aux services de se trouver dynamiquement. |
| **Value Object** | Objet immutable défini par ses attributs plutôt que par son identité (DDD). |

## 12.3 Technologies utilisées

### 12.3.1 Backend

| Technologie | Version | Usage |
|------------|---------|-------|
| **Java** | 21 | Langage de programmation |
| **Spring Boot** | 3.2.5 | Framework applicatif |
| **Spring Cloud Gateway** | 4.1.3 | API Gateway |
| **Spring Cloud Netflix Eureka** | 4.1.1 | Service Discovery |
| **Spring Security** | 6.2.4 | Authentification & Autorisation |
| **Spring Data JPA** | 3.2.5 | Accès aux données |
| **Hibernate** | 6.4.4 | ORM |
| **PostgreSQL** | 16 | Base de données |
| **Apache Kafka** | 3.6.0 | Messaging asynchrone |
| **JWT (jjwt)** | 0.12.5 | JSON Web Tokens |
| **Lombok** | 1.18.30 | Réduction du boilerplate |
| **MapStruct** | 1.5.5 | Mapping d'objets |

### 12.3.2 Observabilité

| Technologie | Version | Usage |
|------------|---------|-------|
| **Micrometer** | 1.12.5 | Métriques |
| **Prometheus** | 2.48.0 | Collecte de métriques |
| **Grafana** | 10.2.0 | Visualisation |
| **Zipkin** | 2.24.3 | Distributed tracing |
| **Spring Cloud Sleuth** | 3.1.9 | Tracing integration |
| **Logback** | 1.4.14 | Logging |
| **Logstash Encoder** | 7.4 | Structured logging |

### 12.3.3 Infrastructure

| Technologie | Version | Usage |
|------------|---------|-------|
| **Docker** | 24.0 | Containerization |
| **Docker Compose** | 2.23 | Multi-container orchestration |
| **Kubernetes** | 1.28 | Container orchestration (prod) |
| **AWS ECS** | - | Container service (prod) |
| **AWS RDS** | PostgreSQL 16 | Managed database |
| **AWS MSK** | Kafka 3.6 | Managed Kafka |
| **GitLab CI/CD** | - | Continuous Integration/Deployment |

### 12.3.4 Testing

| Technologie | Version | Usage |
|------------|---------|-------|
| **JUnit 5** | 5.10.2 | Unit testing framework |
| **Mockito** | 5.11.0 | Mocking framework |
| **Spring Boot Test** | 3.2.5 | Integration testing |
| **Testcontainers** | 1.19.7 | Integration testing avec Docker |
| **AssertJ** | 3.25.3 | Fluent assertions |
| **REST Assured** | 5.4.0 | API testing |

## 12.4 Références

### 12.4.1 Documentation officielle

1. **Spring Framework**
   - Spring Boot: https://spring.io/projects/spring-boot
   - Spring Cloud: https://spring.io/projects/spring-cloud
   - Spring Security: https://spring.io/projects/spring-security
   - Spring Data JPA: https://spring.io/projects/spring-data-jpa

2. **Apache Kafka**
   - Documentation: https://kafka.apache.org/documentation/
   - Best Practices: https://kafka.apache.org/documentation/#bestpractices

3. **PostgreSQL**
   - Documentation: https://www.postgresql.org/docs/16/

4. **Prometheus & Grafana**
   - Prometheus: https://prometheus.io/docs/
   - Grafana: https://grafana.com/docs/

### 12.4.2 Livres recommandés

1. **Microservices Patterns** - Chris Richardson
   - Patterns Saga, API Gateway, Database per Service

2. **Domain-Driven Design** - Eric Evans
   - Bounded Contexts, Aggregates, Value Objects

3. **Building Microservices** - Sam Newman
   - Architecture, Déploiement, Monitoring

4. **Designing Data-Intensive Applications** - Martin Kleppmann
   - Distributed systems, Kafka, Transactions

### 12.4.3 Articles et ressources

1. **Pattern: Saga**
   - https://microservices.io/patterns/data/saga.html

2. **Event-Driven Architecture**
   - https://martinfowler.com/articles/201701-event-driven.html

3. **JWT Best Practices**
   - https://tools.ietf.org/html/rfc8725

4. **Twelve-Factor App**
   - https://12factor.net/

## 12.5 Index

**A**
- Aggregate (DDD) → 9.1.1
- API Gateway → 2.2.2, 3.2, 9.2.2
- Authentication → 3.3, 7.2
- Authorization (RBAC) → 7.3
- Avro → 6.3.3

**B**
- Bounded Context → 9.1.1
- Blue-Green Deployment → 10.4.2

**C**
- C4 Model → 2.2
- Canary Deployment → 10.4.2
- Circuit Breaker → 9.2.4
- CORS → 7.5.1
- CQRS → 9.2.5

**D**
- Database per Service → 9.2.1
- DDD (Domain-Driven Design) → 9.1.1
- Docker → 10.2
- Distributed Tracing → 11.4

**E**
- ELK Stack → 11.2.3
- Eureka → 3.1, 9.2.3
- Event Sourcing → 9.2.5

**G**
- Grafana → 11.6

**H**
- Health Checks → 11.5
- Horizontal Pod Autoscaler → 10.3.2

**I**
- Idempotence → 8.4
- Ingress (Kubernetes) → 10.3.1

**J**
- JWT → 3.3, 7.2

**K**
- Kafka → 6
- Kubernetes → 10.3

**L**
- Logging → 11.2

**M**
- MDC (Mapped Diagnostic Context) → 11.2.2
- Metrics → 11.3
- Microservices Patterns → 9.2

**O**
- Observability → 11.1
- Optimistic Locking → 4.4
- Outbox Pattern → 8.3.3

**P**
- Prometheus → 11.3
- PostgreSQL → 4

**R**
- RBAC → 7.3
- Repository Pattern → 9.1.2

**S**
- Saga Pattern → 8.1
- Security → 7
- Service Discovery → 9.2.3
- Sleuth → 11.4.1
- Strategy Pattern → 9.1.4

**V**
- Value Object → 9.1.1

**Z**
- Zipkin → 11.4

---

## Historique des révisions

| Version | Date | Auteur | Description |
|---------|------|--------|-------------|
| 1.0 | 2026-02-01 | Équipe Architecture | Version initiale complète du SDD |

## Approbations

| Rôle | Nom | Signature | Date |
|------|-----|-----------|------|
| Architecte Lead | _______________ | _______________ | __________ |
| Tech Lead | _______________ | _______________ | __________ |
| Product Owner | _______________ | _______________ | __________ |
| Responsable Sécurité | _______________ | _______________ | __________ |

---

**FIN DU DOCUMENT**

---

*Document généré le 1er février 2026*  
*Version 1.0*  
*Système de Gestion d'Événements - Architecture Microservices*  
*© 2026 Event Management System - Tous droits réservés*
