-- ============================================================
-- Lab 12 — Localisation GPS temps réel
-- Script SQL : création de la base de données gps_db
-- Exécuter dans phpMyAdmin ou : mysql -u root -p < gps_db.sql
-- ============================================================

-- Création de la base de données
CREATE DATABASE IF NOT EXISTS gps_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gps_db;

-- ─── Table : positions ──────────────────────────────────────
-- Stocke chaque relevé GPS envoyé par un appareil Android
CREATE TABLE IF NOT EXISTS positions (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    device_id   VARCHAR(100)  NOT NULL COMMENT 'Identifiant unique de l appareil',
    latitude    DOUBLE        NOT NULL COMMENT 'Latitude en degrés décimaux',
    longitude   DOUBLE        NOT NULL COMMENT 'Longitude en degrés décimaux',
    altitude    DOUBLE        DEFAULT 0 COMMENT 'Altitude en mètres',
    accuracy    FLOAT         DEFAULT 0 COMMENT 'Précision GPS en mètres',
    speed       FLOAT         DEFAULT 0 COMMENT 'Vitesse en m/s (0 si inconnu)',
    timestamp   DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT 'Heure du relevé',

    INDEX idx_device   (device_id),
    INDEX idx_ts       (timestamp),
    INDEX idx_device_ts (device_id, timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Table : devices (optionnel) ────────────────────────────
-- Associe un device_id à un nom lisible
CREATE TABLE IF NOT EXISTS devices (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    device_id   VARCHAR(100)  NOT NULL UNIQUE,
    name        VARCHAR(150)  DEFAULT 'Appareil inconnu',
    created_at  DATETIME      DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─── Données de test ────────────────────────────────────────
-- Marrakech, Maroc — quelques positions de démonstration

INSERT INTO devices (device_id, name) VALUES
    ('test_device_01', 'Pixel 6 — Aourik'),
    ('test_device_02', 'Samsung Galaxy — Test');

INSERT INTO positions (device_id, latitude, longitude, altitude, accuracy) VALUES
    ('test_device_01', 31.6295,  -7.9811,  466.0, 10.0),
    ('test_device_01', 31.6300,  -7.9820,  467.5,  8.5),
    ('test_device_01', 31.6310,  -7.9835,  468.0,  7.0),
    ('test_device_01', 31.6325,  -7.9850,  465.5, 12.0),
    ('test_device_02', 31.6200,  -7.9900,  470.0, 15.0);

-- ─── Vue utile : dernière position par device ────────────────
CREATE OR REPLACE VIEW v_latest_positions AS
    SELECT p.*
    FROM positions p
    INNER JOIN (
        SELECT device_id, MAX(timestamp) AS max_ts
        FROM positions
        GROUP BY device_id
    ) latest ON p.device_id = latest.device_id
           AND p.timestamp  = latest.max_ts;

-- ─── Vérification ────────────────────────────────────────────
SELECT 'Base gps_db créée avec succès ✓' AS message;
SELECT COUNT(*) AS nb_positions FROM positions;
