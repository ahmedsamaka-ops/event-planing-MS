-- Migration pour ajouter la table reservations et les colonnes manquantes

-- Ajouter les colonnes manquantes à la table clients
ALTER TABLE clients ADD COLUMN IF NOT EXISTS address VARCHAR(500);
ALTER TABLE clients ADD COLUMN IF NOT EXISTS role VARCHAR(20) DEFAULT 'CLIENT';
ALTER TABLE clients ADD COLUMN IF NOT EXISTS active BOOLEAN DEFAULT true;
ALTER TABLE clients ADD COLUMN IF NOT EXISTS phone VARCHAR(20);

-- Créer la table reservations (miroir de reservation-service)
CREATE TABLE IF NOT EXISTS reservations (
    id UUID PRIMARY KEY,
    client_id UUID NOT NULL,
    event_id BIGINT NOT NULL,
    nombre_places INTEGER NOT NULL,
    date_reservation TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    prix_total DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservation_client FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
);

-- Créer des index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_reservations_client_id ON reservations(client_id);
CREATE INDEX IF NOT EXISTS idx_reservations_event_id ON reservations(event_id);
CREATE INDEX IF NOT EXISTS idx_reservations_status ON reservations(status);
CREATE INDEX IF NOT EXISTS idx_clients_email ON clients(email);
