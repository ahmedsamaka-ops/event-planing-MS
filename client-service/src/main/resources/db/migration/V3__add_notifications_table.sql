-- Migration V3: Add user_notifications table

-- ============================================================================
-- User Notifications Table
-- ============================================================================
CREATE TABLE IF NOT EXISTS user_notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL, -- INFO, WARNING, SUCCESS, ERROR
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP
);

-- ============================================================================
-- Performance Indexes
-- ============================================================================

-- Index for finding notifications by user
CREATE INDEX IF NOT EXISTS idx_notifications_user_id ON user_notifications(user_id);

-- Index for filtering by read status
CREATE INDEX IF NOT EXISTS idx_notifications_is_read ON user_notifications(is_read);

-- Index for chronological queries (most recent first)
CREATE INDEX IF NOT EXISTS idx_notifications_created_at ON user_notifications(created_at DESC);

-- Composite index for common queries (user + unread + date)
CREATE INDEX IF NOT EXISTS idx_notifications_user_unread ON user_notifications(user_id, is_read, created_at DESC);
