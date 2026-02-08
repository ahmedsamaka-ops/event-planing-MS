-- Migration V2: Ajout des colonnes pour le service clients complet

-- Ajout de la colonne address si elle n'existe pas
ALTER TABLE clients ADD COLUMN IF NOT EXISTS address VARCHAR(500);

-- Ajout de la colonne role si elle n'existe pas
ALTER TABLE clients ADD COLUMN IF NOT EXISTS role VARCHAR(50) DEFAULT 'CLIENT';

-- Ajout de la colonne active si elle n'existe pas
ALTER TABLE clients ADD COLUMN IF NOT EXISTS active BOOLEAN DEFAULT TRUE;

-- Création d'un index sur l'email pour les recherches
CREATE INDEX IF NOT EXISTS idx_clients_email ON clients(email);

-- Création d'un index sur le rôle
CREATE INDEX IF NOT EXISTS idx_clients_role ON clients(role);

-- Création d'un index sur le statut actif
CREATE INDEX IF NOT EXISTS idx_clients_active ON clients(active);

-- Index composite pour la recherche par nom
CREATE INDEX IF NOT EXISTS idx_clients_names ON clients(first_name, last_name);
