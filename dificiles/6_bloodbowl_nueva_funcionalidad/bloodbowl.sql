-- Script para probar desde DBeaver (Tarea 2)
-- Antes: crear la base de datos con  CREATE DATABASE bloodbowl;

-- Tabla padre
CREATE TABLE IF NOT EXISTS entrenador (
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    raza        VARCHAR(50),
    n_partidos  INT DEFAULT 0
);

-- Tabla hija: si se borra el entrenador, entrenador_id pasa a NULL
CREATE TABLE IF NOT EXISTS jugador (
    id             SERIAL PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    posicion       VARCHAR(50),
    herido         BOOLEAN DEFAULT FALSE,
    entrenador_id  INT,
    FOREIGN KEY (entrenador_id) REFERENCES entrenador (id) ON DELETE SET NULL
);

-- Datos de prueba
INSERT INTO entrenador (nombre, raza, n_partidos) VALUES
    ('Griff Oberwald', 'humano', 3),
    ('Varag Ghoul-Chewer', 'orco', 5),
    ('Jordell Freshbreeze', 'elfo', 2);

INSERT INTO jugador (nombre, posicion, entrenador_id) VALUES
    ('Hans Müller', 'Línea', 1),
    ('Karl Stein', 'Blitzer', 1),
    ('Grashnak', 'Big Guy', 2),
    ('Urgok', 'Línea', 2),
    ('Thorin Ratchet', 'Blitzer', 2),
    ('Elandril', 'Corredor', 3);
