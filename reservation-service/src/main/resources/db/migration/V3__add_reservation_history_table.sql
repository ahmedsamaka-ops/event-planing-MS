-- Migration V3: Add reservation_history table for audit trail

-- ============================================================================
-- Reservation History Table
-- ============================================================================
CREATE TABLE IF NOT EXISTS reservation_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reservation_id UUID NOT NULL,
    event_id BIGINT NOT NULL,
    user_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL, -- CREATED, CONFIRMED, CANCELLED, EXPIRED, MODIFIED
    old_status VARCHAR(20),
    new_status VARCHAR(20),
    changed_by VARCHAR(100),
    change_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- Performance Indexes
-- ============================================================================

-- Index for finding history by reservation
CREATE INDEX IF NOT EXISTS idx_history_reservation_id ON reservation_history(reservation_id);

-- Index for finding history by user
CREATE INDEX IF NOT EXISTS idx_history_user_id ON reservation_history(user_id);

-- Index for chronological queries
CREATE INDEX IF NOT EXISTS idx_history_created_at ON reservation_history(created_at DESC);

-- Composite index for common queries (reservation + date)
CREATE INDEX IF NOT EXISTS idx_history_reservation_date ON reservation_history(reservation_id, created_at DESC);
