-- Migration V2: Mise à jour du schéma des réservations
-- Ajout des nouvelles colonnes pour supporter le pattern Saga et l'idempotence

-- Ajout de la colonne user_id si elle n'existe pas (renommage de client_id)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'reservations' AND column_name = 'client_id') THEN
        ALTER TABLE reservations RENAME COLUMN client_id TO user_id;
    END IF;
END $$;

-- Ajout de la colonne nombre_places si elle n'existe pas (renommage de seat_count)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'reservations' AND column_name = 'seat_count') THEN
        ALTER TABLE reservations RENAME COLUMN seat_count TO nombre_places;
    END IF;
END $$;

-- Ajout de la colonne date_reservation si elle n'existe pas (renommage de reservation_date)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'reservations' AND column_name = 'reservation_date') THEN
        ALTER TABLE reservations RENAME COLUMN reservation_date TO date_reservation;
    END IF;
END $$;

-- Ajout de la colonne prix_total
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS prix_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00;

-- Ajout de la colonne idempotency_key pour l'idempotence
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(100) UNIQUE;

-- Ajout de la colonne version pour la gestion optimiste
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- Ajout des colonnes pour le pattern Saga
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS saga_id VARCHAR(50);
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS saga_status VARCHAR(20);

-- Création des index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_reservation_user_id ON reservations(user_id);
CREATE INDEX IF NOT EXISTS idx_reservation_event_id ON reservations(event_id);
CREATE INDEX IF NOT EXISTS idx_reservation_status ON reservations(status);
CREATE INDEX IF NOT EXISTS idx_reservation_created_at ON reservations(created_at);
CREATE INDEX IF NOT EXISTS idx_reservation_saga_id ON reservations(saga_id);

-- Ajout de la contrainte de vérification pour le nombre de places
ALTER TABLE reservations DROP CONSTRAINT IF EXISTS chk_nombre_places_positive;
ALTER TABLE reservations ADD CONSTRAINT chk_nombre_places_positive CHECK (nombre_places > 0);

-- Ajout de la contrainte de vérification pour le prix total
ALTER TABLE reservations DROP CONSTRAINT IF EXISTS chk_prix_total_non_negative;
ALTER TABLE reservations ADD CONSTRAINT chk_prix_total_non_negative CHECK (prix_total >= 0);

-- Ajout de la contrainte de vérification pour le statut
ALTER TABLE reservations DROP CONSTRAINT IF EXISTS chk_status_valid;
ALTER TABLE reservations ADD CONSTRAINT chk_status_valid CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'EXPIRED'));
