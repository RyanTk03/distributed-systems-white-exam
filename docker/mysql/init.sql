-- Exécuté une seule fois, à la création du volume MySQL.
-- Une base par micro-service (principe "database per service").
-- Ce sont les bases de LECTURE (partie Query) : l'Event Store est dans Axon Server.
CREATE DATABASE IF NOT EXISTS auth_db;
CREATE DATABASE IF NOT EXISTS customer_db;
CREATE DATABASE IF NOT EXISTS inventory_db;
CREATE DATABASE IF NOT EXISTS order_db;

GRANT ALL PRIVILEGES ON auth_db.* TO 'ecom'@'%';
GRANT ALL PRIVILEGES ON customer_db.* TO 'ecom'@'%';
GRANT ALL PRIVILEGES ON inventory_db.* TO 'ecom'@'%';
GRANT ALL PRIVILEGES ON order_db.* TO 'ecom'@'%';
FLUSH PRIVILEGES;
