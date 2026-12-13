// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 2 — Crear tablas desde Java (Statement)
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Crea desde Java las tablas profesor y alumno (si no existen), con
 *  clave foránea de alumno a profesor y ON DELETE SET NULL.
 *  Luego muestra qué tablas hay en la base de datos.
 *
 *  LA IDEA CLAVE
 *  Para mandar SQL a la base de datos se usa un Statement:
 *      Statement st = con.createStatement();
 *      st.executeUpdate("CREATE TABLE ...");   → para lo que CAMBIA cosas
 *      st.executeQuery("SELECT ...");          → para lo que DEVUELVE filas
 *  (executeUpdate: CREATE, INSERT, UPDATE, DELETE, DROP, ALTER)
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej02_CrearTablas.java
 * =====================================================================
 */

import java.sql.*;
//
// (java.sql.* = Connection, DriverManager, Statement, ResultSet, SQLException...)


public class Ej02_CrearTablas {


    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";


    public static void main(String[] args) {


        // ─── PASO 1 · El SQL de la tabla PADRE ───────────────────────
        // Escribimos el SQL en un String. Lo partimos en varias líneas con +
        // para que se lea bien. ¡OJO con los espacios! Si pegas
        // "...KEY," + "nombre" sin espacio no pasa nada aquí por la coma,
        // pero en otros sitios "FROM" + "alumno" daría "FROMalumno". Pon
        // siempre un espacio al principio de cada trozo.
        //
        // IF NOT EXISTS → si ya existe, no da error ni la borra.
        // SERIAL PRIMARY KEY → id autoincremental (1, 2, 3...).
        //
        String sqlProfesor = "CREATE TABLE IF NOT EXISTS profesor ("
                + " id SERIAL PRIMARY KEY,"
                + " nombre VARCHAR(100) NOT NULL,"
                + " especialidad VARCHAR(50),"
                + " anios_experiencia INT DEFAULT 0"
                + ")";


        // ─── PASO 2 · El SQL de la tabla HIJA ────────────────────────
        // FOREIGN KEY (profesor_id) REFERENCES profesor (id)
        //    = "profesor_id solo puede valer un id que exista en profesor (o NULL)"
        // ON DELETE SET NULL
        //    = si se borra ese profesor, aquí se pone NULL (el alumno NO se borra).
        //    (Otras opciones: ON DELETE CASCADE → borra también los alumnos;
        //     sin nada → no te deja borrar al profesor si tiene alumnos.)
        //
        String sqlAlumno = "CREATE TABLE IF NOT EXISTS alumno ("
                + " id SERIAL PRIMARY KEY,"
                + " nombre VARCHAR(100) NOT NULL,"
                + " edad INT,"
                + " nota NUMERIC(4,2),"
                + " becado BOOLEAN DEFAULT FALSE,"
                + " profesor_id INT,"
                + " FOREIGN KEY (profesor_id) REFERENCES profesor (id) ON DELETE SET NULL"
                + ")";


        // ─── PASO 3 · Conexión + Statement, los dos en el try ────────
        // Se pueden abrir varios recursos en el mismo try separados por ;
        // Se cierran solos en orden inverso (primero st, luego con).
        //
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD);
             Statement st = con.createStatement()) {


            // ─── PASO 4 · Ejecutar. PRIMERO la padre ─────────────────
            // ¿Por qué ese orden? La hija tiene una FK que APUNTA a la
            // padre: si la padre no existe aún → error "relation profesor does not exist".
            //
                st.executeUpdate(sqlProfesor);
                st.executeUpdate(sqlAlumno);
                System.out.println("Tablas creadas (o ya existían).");


            // ─── PASO 5 · Comprobar qué tablas hay ───────────────────
            // executeQuery devuelve un ResultSet: el resultado de la consulta,
            // como una tabla que se recorre fila a fila con next().
            // (Lo verás a fondo en el Ej04.)
            // information_schema.tables es una "tabla de tablas" de PostgreSQL.
            //
                ResultSet rs = st.executeQuery(
                        "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'");
                System.out.println("Tablas en la base de datos:");
                while (rs.next()) {
                    System.out.println("  - " + rs.getString("table_name"));
                }


        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}


/*
 *  SALIDA ESPERADA
 *      Tablas creadas (o ya existían).
 *      Tablas en la base de datos:
 *        - profesor
 *        - alumno
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿Para qué IF NOT EXISTS? → para poder ejecutar el programa muchas veces sin error.
 *  - ¿Por qué primero profesor? → alumno tiene una FK que la referencia.
 *  - ¿Qué hace ON DELETE SET NULL? → al borrar el profesor, sus alumnos quedan con profesor_id NULL.
 *  - ¿executeUpdate o executeQuery? → Update si cambia algo; Query si es un SELECT.
 */
