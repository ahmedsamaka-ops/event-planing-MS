# Catalogue des Événements et Stratégie Kafka - Event System

Ce document définit la stratégie complète de communication asynchrone (Event-Driven Architecture) pour le système de gestion d'événements.

---

## 1. Description du Flux d'Événements

Le système utilise **Kafka** pour découpler les microservices. Les communications critiques (réservations, offres, notifications) sont gérées via des événements métiers.

**Architecture :**
- **Broker**: Confluent Kafka 7.5.0
- **Serialization**: JSON (par défaut) ou Avro (si Schema Registry activé)
- **Producer Acknowledgement**: `all` (pour garantir la durabilité)

---

## 2. Définition des Topics Kafka

Nous utilisons une stratégie de topics par domaine métier (DDD).

| Topic Name | Partitions | Replication | Retention | Clean Policy | Usage |
| :--- | :---: | :---: | :---: | :---: | :--- |
| **`events.lifecycle`** | 3 | 1 | 7 jours | delete | Création et modification d'événements |
| **`events.inventory`** | 3 | 1 | 1 jour | delete | Mises à jour de disponibilité (places restantes) |
| **`offers.lifecycle`** | 3 | 1 | 30 jours | compact | Publication d'offres promotionnelles |
| **`reservations.lifecycle`** | 5 | 1 | 30 jours | delete | Flux complet de réservation (Pending -> Confirmed/Cancelled) |
| **`notifications.dispatch`** | 3 | 1 | 7 jours | delete | Commandes d'envoi de notifications (Email/SMS/Push) |

> **Note**: En environnement local (Docker simple), le facteur de réplication est fixé à **1**. En production, il doit être au moins de **3**.

---

## 3. Catalogue des Événements (Contrats d'interface)

### 3.1. EventCreatedEvent
*Publié par `Event Service` lorsqu'un manager crée un nouvel événement.*

*   **Topic**: `events.lifecycle`
*   **Key**: `eventId` (UUID)
*   **Trigger**: POST `/api/events` réussi.

```json
{
  "eventId": "123e4567-e89b-12d3-a456-426614174000",
  "managerId": "manager-uuid-xxxx",
  "titre": "Concert Coldplay",
  "category": "CONCERT",
  "dateDebut": "2026-06-01T20:00:00Z",
  "placesTotales": 50000,
  "timestamp": 1770000000000
}
```

### 3.2. OfferPublishedEvent
*Publié par `Event Service` lorsqu'une promotion est ajoutée.*

*   **Topic**: `offers.lifecycle`
*   **Key**: `eventId` (UUID) - *Important pour que les notifications liées à un event soient ordonnées.*
*   **Trigger**: POST `/api/events/{id}/offers`.

```json
{
  "offerId": "offer-uuid-xxxx",
  "eventId": "event-uuid-yyyy",
  "prixPromo": 45.00,
  "pourcentageReduction": 10,
  "dateExpiration": "2026-05-30T23:59:59Z",
  "timestamp": 1770000000100
}
```

### 3.3. ReservationCreatedEvent
*Publié par `Reservation Service` lors de l'initialisation (statut PENDING).*

*   **Topic**: `reservations.lifecycle`
*   **Key**: `reservationId` (UUID)
*   **Trigger**: POST `/api/reservations`.

```json
{
  "reservationId": "res-uuid-aaaa",
  "userId": "user-uuid-bbbb",
  "eventId": "event-uuid-cccc",
  "nombrePlaces": 2,
  "statut": "PENDING",
  "timestamp": 1770000000200
}
```

### 3.4. ReservationConfirmedEvent
*Publié par `Reservation Service` après paiement réussi.*

*   **Topic**: `reservations.lifecycle`
*   **Key**: `reservationId` (UUID)
*   **Trigger**: Callback paiement / Validation manuelle.

```json
{
  "reservationId": "res-uuid-aaaa",
  "userId": "user-uuid-bbbb",
  "eventId": "event-uuid-cccc",
  "ticketUrl": "https://api.events.com/tickets/res-uuid-aaaa.pdf",
  "timestamp": 1770000000300
}
```

### 3.5. ReservationCancelledEvent
*Publié par `Reservation Service` en cas d'annulation ou expiration.*

*   **Topic**: `reservations.lifecycle`
*   **Key**: `reservationId` (UUID)

```json
{
  "reservationId": "res-uuid-aaaa",
  "eventId": "event-uuid-cccc",
  "reason": "USER_REQUEST",
  "placesLiberees": 2,
  "timestamp": 1770000000400
}
```

### 3.6. AvailabilityChangedEvent
*Publié par `Event Service` (ou calculé via Streams) quand le stock change.*

*   **Topic**: `events.inventory`
*   **Key**: `eventId` (UUID)

```json
{
  "eventId": "event-uuid-cccc",
  "placesDisponibles": 120,
  "status": "AVAILABLE", // ou "SOLD_OUT"
  "timestamp": 1770000000500
}
```

### 3.7. OfferExpiredEvent
*Publié par `Event Service` (batch job) lorsqu'une offre promotionnelle expire.*

*   **Topic**: `offers.lifecycle`
*   **Key**: `eventId` (UUID)
*   **Trigger**: Batch job détectant les offres expirées.

```json
{
  "offerId": "offer-uuid-xxxx",
  "eventId": "event-uuid-yyyy",
  "dateExpiration": "2026-05-30T23:59:59Z",
  "prixPromo": 45.00,
  "timestamp": 1770000000600
}
```

### 3.8. ReservationExpiredEvent
*Publié par `Reservation Service` (batch job) lorsqu'une réservation PENDING expire sans paiement.*

*   **Topic**: `reservations.lifecycle`
*   **Key**: `reservationId` (UUID)
*   **Trigger**: Batch job détectant les réservations expirées (timeout paiement).

```json
{
  "reservationId": "res-uuid-dddd",
  "userId": "user-uuid-eeee",
  "eventId": "event-uuid-ffff",
  "nombrePlaces": 2,
  "dateCreation": "2026-01-29T10:00:00Z",
  "timestamp": 1770000000700
}
```

### 3.9. ReservationModifiedEvent
*Publié par `Reservation Service` lorsqu'une réservation est modifiée (changement de places, upgrade, etc.).*

*   **Topic**: `reservations.lifecycle`
*   **Key**: `reservationId` (UUID)
*   **Trigger**: PUT `/api/reservations/{id}`.

```json
{
  "reservationId": "res-uuid-gggg",
  "userId": "user-uuid-hhhh",
  "eventId": "event-uuid-iiii",
  "ancienNombrePlaces": 2,
  "nouveauNombrePlaces": 4,
  "ancienMontant": 200.00,
  "nouveauMontant": 400.00,
  "timestamp": 1770000000800
}
```

---

## 4. Matrice Producer / Consumer

| Microservice | Produces (Output) | Consumes (Input) | Action |
| :--- | :--- | :--- | :--- |
| **Event Service** | `EventCreatedEvent`<br>`OfferPublishedEvent`<br>`OfferExpiredEvent`<br>`AvailabilityChangedEvent` | `ReservationConfirmedEvent`<br>`ReservationCancelledEvent` | Met à jour les statistiques (places vendues, revenus) |
| **Reservation Service** | `ReservationCreatedEvent`<br>`ReservationConfirmedEvent`<br>`ReservationCancelledEvent`<br>`ReservationExpiredEvent`<br>`ReservationModifiedEvent` | `AvailabilityChangedEvent` | Vérifie disponibilité avant de confirmer (Pattern Saga distribuée) |
| **Client Service** | - | `OfferPublishedEvent`<br>`ReservationConfirmedEvent`<br>`ReservationCancelledEvent` | Envoie notifications (Email/Push) aux utilisateurs "abonnés" |

---

## 5. Diagramme des Flux d'Événements

```mermaid
sequenceDiagram
    autonumber
    participant M as Manager
    participant C as Client
    participant ES as Event Service
    participant RS as Reservation Service
    participant CS as Client Service
    participant K as Kafka

    Note over M, K: Flux Création Événement
    M->>ES: POST /api/events
    ES->>K: Publishes EventCreatedEvent (Topic: events.lifecycle)
    
    Note over M, K: Flux Publication Offre
    M->>ES: POST /api/events/{id}/offers
    ES->>K: Publishes OfferPublishedEvent (Topic: offers.lifecycle)
    K->>CS: Consumes OfferPublishedEvent
    CS->>C: Envoie Notification (Email/Push)

    Note over C, K: Flux Réservation
    C->>RS: POST /api/reservations
    RS->>K: Publishes ReservationCreatedEvent (Topic: reservations.lifecycle)
    
    Note right of RS: Paiement Validé
    RS->>K: Publishes ReservationConfirmedEvent (Topic: reservations.lifecycle)
    
    par Update Stats
        K->>ES: Consumes ReservationConfirmedEvent
        ES->>ES: Incrémente compteur ventes
        ES->>K: Publishes AvailabilityChangedEvent (Topic: events.inventory)
    and User Notif
        K->>CS: Consumes ReservationConfirmedEvent
        CS->>C: Envoie Billet + Confirmation
    end

    Note over C, K: Flux Annulation
    C->>RS: DELETE /api/reservations/{id}
    RS->>K: Publishes ReservationCancelledEvent
    K->>ES: Consumes ReservationCancelledEvent (Décrémente ventes)
    ES->>K: Publishes AvailabilityChangedEvent
```

---

## 6. Stratégie de Versioning

Pour garantir l'évolution des schémas sans casser les consommateurs existants :

1.  **Format**: Utilisation de **Avro** (recommandé) ou JSON Schema.
2.  **Règle de compatibilité**: **FORWARD COMPATIBILITY** (Les consommateurs doivent ignorer les champs inconnus).
3.  **Namespace Java**: `com.gestion.events.common.events.v1`
4.  **Header**: Chaque message Kafka inclut un header personnalisé :
    *   `X-Event-Type`: Nom de la classe de l'événement (ex: `EventCreatedEvent`)
    *   `X-Schema-Version`: `1.0`

---

## 6. Schémas Avro

Les fichiers de définition `.avsc` sont disponibles dans le dossier :
`event-specs/avro/`

Ils servent de source de vérité pour générer les classes Java (POJOs) dans chaque microservice via le plugin Maven `avro-maven-plugin`.

---

## 7. Politique de Rétention (Retention Policy)

*   **Période par défaut**: 7 jours (`log.retention.hours=168`).
*   **Topics 'Inventory'**: 1 jour (`log.retention.hours=24`) car l'info de disponibilité périme vite.
*   **Topics 'Offers'**: Compacted (`cleanup.policy=compact`) pour garder toujours la dernière version active d'une offre pour un événement donné, utile pour les nouveaux services qui démarrent et reconstruisent leur cache.
