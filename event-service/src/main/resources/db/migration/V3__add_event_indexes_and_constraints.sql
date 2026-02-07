-- Migration V3: Add performance indexes and data integrity constraints

-- ============================================================================
-- Performance Indexes for Search Queries
-- ============================================================================

-- Index on date_debut for date range queries
CREATE INDEX IF NOT EXISTS idx_events_date_debut ON events(date_debut);

-- Index on categorie for category filtering
CREATE INDEX IF NOT EXISTS idx_events_categorie ON events(categorie);

-- Index on lieu for location-based searches
CREATE INDEX IF NOT EXISTS idx_events_lieu ON events(lieu);

-- Index on region for regional filtering
CREATE INDEX IF NOT EXISTS idx_events_region ON events(region);

-- Composite index for common search patterns (category + date + location)
CREATE INDEX IF NOT EXISTS idx_events_search ON events(categorie, date_debut, lieu);

-- ============================================================================
-- Foreign Key Constraints
-- ============================================================================

-- Add FK constraint for offers table
ALTER TABLE offers DROP CONSTRAINT IF EXISTS fk_offers_event;
ALTER TABLE offers ADD CONSTRAINT fk_offers_event 
    FOREIGN KEY (id_event) REFERENCES events(id) ON DELETE CASCADE;

-- ============================================================================
-- CHECK Constraints for Data Integrity
-- ============================================================================

-- Ensure places_disponibles is non-negative
ALTER TABLE events DROP CONSTRAINT IF EXISTS chk_places_disponibles_positive;
ALTER TABLE events ADD CONSTRAINT chk_places_disponibles_positive 
    CHECK (places_disponibles >= 0);

-- Ensure available seats don't exceed total capacity
ALTER TABLE events DROP CONSTRAINT IF EXISTS chk_places_capacity;
ALTER TABLE events ADD CONSTRAINT chk_places_capacity 
    CHECK (places_disponibles <= places_totales);

-- Ensure total seats is positive
ALTER TABLE events DROP CONSTRAINT IF EXISTS chk_places_totales_positive;
ALTER TABLE events ADD CONSTRAINT chk_places_totales_positive 
    CHECK (places_totales > 0);

-- Ensure price is non-negative
ALTER TABLE events DROP CONSTRAINT IF EXISTS chk_prix_non_negative;
ALTER TABLE events ADD CONSTRAINT chk_prix_non_negative 
    CHECK (prix >= 0);
