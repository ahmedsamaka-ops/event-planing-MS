-- Créer les 4 bases de données
CREATE DATABASE auth_db;
CREATE DATABASE clients_db;
CREATE DATABASE events_db;
CREATE DATABASE reservations_db;

-- Se connecter à chaque base pour créer des extensions si nécessaire
\c auth_db;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

\c clients_db;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

\c events_db;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

\c reservations_db;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";