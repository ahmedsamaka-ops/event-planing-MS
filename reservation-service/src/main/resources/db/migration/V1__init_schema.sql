CREATE TABLE IF NOT EXISTS reservations (
    id UUID PRIMARY KEY,
    client_id UUID NOT NULL,
    event_id UUID NOT NULL,
    reservation_date TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL,
    seat_count INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
