-- =====================================================================
--  BASE DE DATOS DE PRÁCTICA PARA EL TEMA 4: "academia"
-- =====================================================================
--  Cómo prepararla en DBeaver:
--   1. Conéctate a PostgreSQL (la base "postgres") y ejecuta:
--          CREATE DATABASE academia;
--   2. Crea una conexión nueva a la base "academia" (o cámbiala en el desplegable).
--   3. Abre este fichero y ejecútalo entero (Alt + X = ejecutar script).
--
--  Si quieres EMPEZAR DE CERO (por ejemplo para ver cómo Ej02 crea las tablas):
--          DROP TABLE IF EXISTS alumno;
--          DROP TABLE IF EXISTS profesor;
--  (primero alumno, que es la hija; si no, la clave foránea no te deja)
--
--  Es la misma estructura que Blood Bowl (entrenador ↔ jugador):
--      profesor (padre)  1 ──── N  alumno (hija)
-- =====================================================================

-- Tabla PADRE
CREATE TABLE IF NOT EXISTS profesor (
    id                 SERIAL PRIMARY KEY,         -- SERIAL = autoincremental: no lo das tú
    nombre             VARCHAR(100) NOT NULL,       -- NOT NULL = obligatorio
    especialidad       VARCHAR(50),
    anios_experiencia  INT DEFAULT 0                -- si no lo das, vale 0
);

-- Tabla HIJA: cada alumno tiene (o no) un profesor tutor
CREATE TABLE IF NOT EXISTS alumno (
    id           SERIAL PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    edad         INT,
    nota         NUMERIC(4,2),                      -- hasta 99.99
    becado       BOOLEAN DEFAULT FALSE,
    profesor_id  INT,                               -- puede ser NULL (sin tutor)
    FOREIGN KEY (profesor_id) REFERENCES profesor (id) ON DELETE SET NULL
    -- ON DELETE SET NULL: si borras al profesor, sus alumnos NO se borran,
    -- se quedan con profesor_id = NULL.
);

-- Datos de prueba
INSERT INTO profesor (nombre, especialidad, anios_experiencia) VALUES
    ('Jairo Díaz',   'Programación',   8),
    ('Lucía Romero', 'Bases de datos', 12),
    ('Andrés Gil',   'Sistemas',       3);

INSERT INTO alumno (nombre, edad, nota, becado, profesor_id) VALUES
    ('Ana López',     20, 8.50, TRUE,  1),
    ('Luis Martín',   22, 4.25, FALSE, 1),
    ('Marta Ruiz',    19, 9.75, TRUE,  2),
    ('Pablo Sánchez', 21, 6.00, FALSE, 2),
    ('Sara Torres',   20, 3.50, FALSE, 2),
    ('Iván Moreno',   23, 7.25, FALSE, NULL);

-- Comprobar
SELECT * FROM profesor;
SELECT * FROM alumno;
