-- =====================================================================
--  SecurityIncidentApp — Sujet 27 : Signalement d'incidents de sécurité
--  Script de création de la base + données de démonstration
--  SGBD : MySQL 8.0.16 ou plus (contraintes CHECK appliquées)
--  Équipe : Imane, Youssef, Hiba
-- =====================================================================

DROP DATABASE IF EXISTS securityapp;
CREATE DATABASE securityapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE securityapp;

-- ---------------------------------------------------------------------
--  Table users (module Youssef)
--  password_hash = PBKDF2WithHmacSHA256, format "iterations:sel:hash" (Base64)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'ANALYSTE',
    actif         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('ADMIN', 'ANALYSTE'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Table logs (module Imane)
--  user_id est NULL quand le nom saisi ne correspond à aucun compte
-- ---------------------------------------------------------------------
CREATE TABLE logs (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    event_type  VARCHAR(20)  NOT NULL,
    username    VARCHAR(50)  NULL,
    ip_address  VARCHAR(45)  NOT NULL,
    event_date  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(255) NULL,
    user_id     BIGINT       NULL,
    CONSTRAINT pk_logs PRIMARY KEY (id),
    CONSTRAINT fk_logs_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT ck_logs_event_type CHECK (event_type IN ('LOGIN_SUCCESS', 'LOGIN_FAILURE', 'LOGOUT'))
) ENGINE = InnoDB;

-- Accélère la requête de détection : échecs d'une IP dans une fenêtre de temps
CREATE INDEX idx_logs_detection ON logs (ip_address, event_type, event_date);

-- ---------------------------------------------------------------------
--  Table detection_rules (module Imane)
-- ---------------------------------------------------------------------
CREATE TABLE detection_rules (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    name                VARCHAR(100) NOT NULL,
    description         VARCHAR(255) NULL,
    threshold           INT          NOT NULL,
    time_window_minutes INT          NOT NULL,
    severity            VARCHAR(10)  NOT NULL,
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_detection_rules PRIMARY KEY (id),
    CONSTRAINT uq_rules_name UNIQUE (name),
    CONSTRAINT ck_rules_threshold CHECK (threshold > 0),
    CONSTRAINT ck_rules_window CHECK (time_window_minutes > 0),
    CONSTRAINT ck_rules_severity CHECK (severity IN ('FAIBLE', 'MOYENNE', 'ELEVEE', 'CRITIQUE'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Table incidents (module Hiba)
--  rule_id NULL = incident créé à la main ; assigned_user_id NULL = non affecté
-- ---------------------------------------------------------------------
CREATE TABLE incidents (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    title            VARCHAR(150) NOT NULL,
    description      TEXT         NULL,
    severity         VARCHAR(10)  NOT NULL,
    status           VARCHAR(10)  NOT NULL DEFAULT 'OUVERT',
    ip_address       VARCHAR(45)  NULL,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NULL ON UPDATE CURRENT_TIMESTAMP,
    rule_id          BIGINT       NULL,
    assigned_user_id BIGINT       NULL,
    CONSTRAINT pk_incidents PRIMARY KEY (id),
    CONSTRAINT fk_incidents_rule FOREIGN KEY (rule_id) REFERENCES detection_rules (id) ON DELETE SET NULL,
    CONSTRAINT fk_incidents_user FOREIGN KEY (assigned_user_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT ck_incidents_severity CHECK (severity IN ('FAIBLE', 'MOYENNE', 'ELEVEE', 'CRITIQUE')),
    CONSTRAINT ck_incidents_status CHECK (status IN ('OUVERT', 'EN_COURS', 'RESOLU', 'FERME'))
) ENGINE = InnoDB;

-- Accélère la règle anti-doublon : incident ouvert pour la même IP et la même règle
CREATE INDEX idx_incidents_doublon ON incidents (ip_address, rule_id, status);

-- =====================================================================
--  Données de démonstration
-- =====================================================================

-- Comptes de test
--   admin     / Admin@123     (ADMIN)
--   analyste1 / Analyste@123  (ANALYSTE)
--   analyste2 / Analyste@123  (ANALYSTE)
INSERT INTO users (id, username, email, password_hash, role, actif) VALUES
(1, 'admin',     'admin@securityapp.ma',     '65536:3NKaY52pywzke27GFjrfig==:IaKfqXycEjadSAUiJUOZ3ZfJXAh1iInuOF3PJWaQT0o=', 'ADMIN',    TRUE),
(2, 'analyste1', 'analyste1@securityapp.ma', '65536:SX5WVoywQclsVi0MOLky2w==:wzAmG8Z/zT4flz372Jlkx3HhFi9iB9WO9bD9XowVClI=', 'ANALYSTE', TRUE),
(3, 'analyste2', 'analyste2@securityapp.ma', '65536:NWPAWP9es+HDFfjRbmSefw==:RqBht75H3y0eiCtD1Rj2MluElz1vPKHr24wEGLp+euQ=', 'ANALYSTE', TRUE);

-- Règles de détection
INSERT INTO detection_rules (id, name, description, threshold, time_window_minutes, severity, active) VALUES
(1, 'Force brute',            'Echecs de connexion repetes depuis une meme IP',       5, 10, 'ELEVEE',   TRUE),
(2, 'Attaque massive',        'Tres grand nombre d''echecs depuis une meme IP',       20, 10, 'CRITIQUE', TRUE),
(3, 'Echecs sur une heure',   'Echecs repartis sur une longue periode',              10, 60, 'MOYENNE',  FALSE);

-- Connexions réussies normales
INSERT INTO logs (event_type, username, ip_address, event_date, description, user_id) VALUES
('LOGIN_SUCCESS', 'admin',     '10.0.0.5',  '2026-11-20 08:30:00', 'Connexion reussie', 1),
('LOGIN_SUCCESS', 'analyste1', '10.0.0.12', '2026-11-20 09:00:00', 'Connexion reussie', 2),
('LOGOUT',        'analyste1', '10.0.0.12', '2026-11-20 12:15:00', 'Deconnexion',       2),
('LOGIN_SUCCESS', 'analyste2', '10.0.0.14', '2026-11-21 09:10:00', 'Connexion reussie', 3);

-- Scénario de référence : 6 échecs en 4 minutes sur le compte admin -> règle 1 (incident 1)
INSERT INTO logs (event_type, username, ip_address, event_date, description, user_id) VALUES
('LOGIN_FAILURE', 'admin', '192.168.1.50', '2026-11-20 14:02:00', 'Mot de passe incorrect', 1),
('LOGIN_FAILURE', 'admin', '192.168.1.50', '2026-11-20 14:02:40', 'Mot de passe incorrect', 1),
('LOGIN_FAILURE', 'admin', '192.168.1.50', '2026-11-20 14:03:30', 'Mot de passe incorrect', 1),
('LOGIN_FAILURE', 'admin', '192.168.1.50', '2026-11-20 14:04:10', 'Mot de passe incorrect', 1),
('LOGIN_FAILURE', 'admin', '192.168.1.50', '2026-11-20 14:05:00', 'Mot de passe incorrect', 1),
('LOGIN_FAILURE', 'admin', '192.168.1.50', '2026-11-20 14:06:00', 'Mot de passe incorrect', 1);

-- 2 échecs isolés : sous le seuil, aucun incident
INSERT INTO logs (event_type, username, ip_address, event_date, description, user_id) VALUES
('LOGIN_FAILURE', 'analyste1', '172.16.0.8', '2026-11-21 10:00:00', 'Mot de passe incorrect', 2),
('LOGIN_FAILURE', 'analyste1', '172.16.0.8', '2026-11-21 10:01:00', 'Mot de passe incorrect', 2);

-- Attaque massive : 20 échecs en 5 minutes (15 s d'écart) sur un compte inexistant -> règle 2 (incident 2)
INSERT INTO logs (event_type, username, ip_address, event_date, description, user_id)
WITH RECURSIVE seq (n) AS (
    SELECT 1
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 20
)
SELECT 'LOGIN_FAILURE', 'root', '203.0.113.7',
       TIMESTAMP('2026-11-22 03:00:00') + INTERVAL (n - 1) * 15 SECOND,
       'Utilisateur inconnu', NULL
FROM seq;

-- Incidents (un par statut)
INSERT INTO incidents (id, title, description, severity, status, ip_address, created_at, updated_at, rule_id, assigned_user_id) VALUES
(1, 'Force brute sur le compte admin',
    '6 echecs de connexion en 4 minutes depuis 192.168.1.50 (seuil : 5 en 10 minutes).',
    'ELEVEE', 'EN_COURS', '192.168.1.50', '2026-11-20 14:05:00', '2026-11-20 15:00:00', 1, 2),
(2, 'Attaque massive depuis 203.0.113.7',
    '20 echecs de connexion en 5 minutes sur le compte inexistant root (seuil : 20 en 10 minutes).',
    'CRITIQUE', 'OUVERT', '203.0.113.7', '2026-11-22 03:04:45', NULL, 2, NULL),
(3, 'Phishing signale par un employe',
    'Incident saisi manuellement : email suspect demandant les identifiants.',
    'MOYENNE', 'RESOLU', NULL, '2026-11-18 11:20:00', '2026-11-19 09:00:00', NULL, 3),
(4, 'Force brute sur le compte analyste2',
    '7 echecs de connexion en 6 minutes depuis 172.16.0.20.',
    'ELEVEE', 'FERME', '172.16.0.20', '2026-11-15 16:40:00', '2026-11-16 10:00:00', 1, 3);

-- Vérification rapide
SELECT 'users' AS table_name, COUNT(*) AS lignes FROM users
UNION ALL SELECT 'logs', COUNT(*) FROM logs
UNION ALL SELECT 'detection_rules', COUNT(*) FROM detection_rules
UNION ALL SELECT 'incidents', COUNT(*) FROM incidents;
