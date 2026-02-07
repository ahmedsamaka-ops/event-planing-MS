CREATE TABLE events (
    id BIGSERIAL PRIMARY KEY,
    titre VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    categorie VARCHAR(50) NOT NULL,
    lieu VARCHAR(255) NOT NULL,
    region VARCHAR(255),
    date_debut TIMESTAMP NOT NULL,
    date_fin TIMESTAMP NOT NULL,
    prix DOUBLE PRECISION,
    places_disponibles INTEGER,
    places_totales INTEGER,
    manager_id VARCHAR(255),
    view_count BIGINT DEFAULT 0
);

CREATE TABLE offers (
    id BIGSERIAL PRIMARY KEY,
    id_event BIGINT NOT NULL,
    prix_promo DOUBLE PRECISION,
    date_expiration TIMESTAMP
);
