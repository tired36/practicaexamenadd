// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 10 — SIMULACRO DE EXAMEN: Videoclub con JDBC
 *  Nivel: ★★★ (solo enunciado; solución abajo del todo)
 *  Tiempo recomendado: 60 minutos, sin mirar NADA.
 * =====================================================================
 *
 *  Usa la misma base de datos "academia" (las tablas son nuevas).
 *
 *  TAREA 1 — Tablas (créalas desde Java al arrancar, IF NOT EXISTS):
 *      director (id SERIAL PK, nombre VARCHAR(100) NOT NULL, nacionalidad VARCHAR(50))
 *      pelicula (id SERIAL PK, titulo VARCHAR(150) NOT NULL, anio INT,
 *                alquilada BOOLEAN DEFAULT FALSE,
 *                director_id INT → FK a director(id) con ON DELETE SET NULL)
 *
 *  TAREA 2 — Clases modelo Director y Pelicula (directorId como Integer).
 *
 *  TAREA 3 — Clases DirectorDAO y PeliculaDAO (reciben la Connection).
 *
 *  TAREA 4 — Menú:
 *    1. Añadir director
 *    2. Añadir película (pide el id del director; si dejas vacío → sin director)
 *    3. Listar películas con el NOMBRE de su director y si está alquilada
 *    4. Películas de un director (por id), ordenadas por año
 *    5. Alquilar/devolver una película (cambia alquilada a su contrario)
 *    6. Borrar un director y mostrar cuántas películas se han quedado sin director
 *    7. Número de películas por director (incluidos los que tienen 0)
 *    0. Salir
 *
 *  CHECKLIST DE CORRECCIÓN
 *  [ ] PreparedStatement con ? en todo lo que lleve datos del usuario
 *  [ ] Primero se crea director, luego pelicula
 *  [ ] setNull(…, Types.INTEGER) para la película sin director
 *  [ ] executeUpdate() > 0 para saber si existía
 *  [ ] LEFT JOIN en la 3 y la 7, GROUP BY en la 7
 *  [ ] La conexión se cierra al salir (try-with-resources o finally)
 *  [ ] El main no tiene SQL (todo en los DAO)
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej10_ExamenVideoclub.java
 * =====================================================================
 */

// ✍️ Escribe aquí tu solución:






























/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Ej10_ExamenVideoclub {

    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";
    static Scanner sc = new Scanner(System.in);

    // ======================= MODELOS =======================
    static class Director {
        int id;
        String nombre, nacionalidad;

        Director(String nombre, String nacionalidad) {
            this.nombre = nombre;
            this.nacionalidad = nacionalidad;
        }
    }

    static class Pelicula {
        int id;
        String titulo;
        int anio;
        boolean alquilada;
        Integer directorId;

        Pelicula(String titulo, int anio, Integer directorId) {
            this.titulo = titulo;
            this.anio = anio;
            this.directorId = directorId;
        }

        Pelicula(int id, String titulo, int anio, boolean alquilada, Integer directorId) {
            this(titulo, anio, directorId);
            this.id = id;
            this.alquilada = alquilada;
        }

        @Override
        public String toString() {
            return id + " | " + titulo + " (" + anio + ")" + (alquilada ? " [ALQUILADA]" : "");
        }
    }

    // ======================= DAOs =======================
    static class DirectorDAO {
        private Connection con;

        DirectorDAO(Connection con) { this.con = con; }

        boolean insertar(Director d) throws SQLException {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO director (nombre, nacionalidad) VALUES (?, ?)")) {
                ps.setString(1, d.nombre);
                ps.setString(2, d.nacionalidad);
                return ps.executeUpdate() > 0;
            }
        }

        boolean eliminar(int id) throws SQLException {
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM director WHERE id = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }

        ArrayList<String> peliculasPorDirector() throws SQLException {
            ArrayList<String> res = new ArrayList<>();
            String sql = "SELECT d.nombre, COUNT(p.id) AS total"
                    + " FROM director d LEFT JOIN pelicula p ON p.director_id = d.id"
                    + " GROUP BY d.id, d.nombre ORDER BY total DESC";
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) res.add(rs.getString("nombre") + ": " + rs.getInt("total") + " películas");
            }
            return res;
        }
    }

    static class PeliculaDAO {
        private Connection con;

        PeliculaDAO(Connection con) { this.con = con; }

        boolean insertar(Pelicula p) throws SQLException {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO pelicula (titulo, anio, director_id) VALUES (?, ?, ?)")) {
                ps.setString(1, p.titulo);
                ps.setInt(2, p.anio);
                if (p.directorId == null) ps.setNull(3, Types.INTEGER);
                else ps.setInt(3, p.directorId);
                return ps.executeUpdate() > 0;
            }
        }

        ArrayList<String> listarConDirector() throws SQLException {
            ArrayList<String> res = new ArrayList<>();
            String sql = "SELECT p.id, p.titulo, p.anio, p.alquilada, d.nombre AS director"
                    + " FROM pelicula p LEFT JOIN director d ON p.director_id = d.id ORDER BY p.id";
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String dir = rs.getString("director");
                    res.add(rs.getInt("id") + " | " + rs.getString("titulo") + " (" + rs.getInt("anio") + ") | "
                            + (dir == null ? "sin director" : dir) + " | "
                            + (rs.getBoolean("alquilada") ? "ALQUILADA" : "disponible"));
                }
            }
            return res;
        }

        ArrayList<Pelicula> deDirector(int idDirector) throws SQLException {
            ArrayList<Pelicula> res = new ArrayList<>();
            String sql = "SELECT id, titulo, anio, alquilada, director_id FROM pelicula"
                    + " WHERE director_id = ? ORDER BY anio";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idDirector);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        res.add(new Pelicula(rs.getInt("id"), rs.getString("titulo"), rs.getInt("anio"),
                                rs.getBoolean("alquilada"), rs.getObject("director_id", Integer.class)));
                    }
                }
            }
            return res;
        }

        boolean alternarAlquiler(int id) throws SQLException {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE pelicula SET alquilada = NOT alquilada WHERE id = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }

        int contarSinDirector() throws SQLException {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM pelicula WHERE director_id IS NULL");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ======================= TABLAS =======================
    static void crearTablas(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS director ("
                    + " id SERIAL PRIMARY KEY,"
                    + " nombre VARCHAR(100) NOT NULL,"
                    + " nacionalidad VARCHAR(50))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS pelicula ("
                    + " id SERIAL PRIMARY KEY,"
                    + " titulo VARCHAR(150) NOT NULL,"
                    + " anio INT,"
                    + " alquilada BOOLEAN DEFAULT FALSE,"
                    + " director_id INT,"
                    + " FOREIGN KEY (director_id) REFERENCES director (id) ON DELETE SET NULL)");
        }
    }

    // ======================= MENÚ =======================
    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {
            crearTablas(con);
            DirectorDAO dDao = new DirectorDAO(con);
            PeliculaDAO pDao = new PeliculaDAO(con);
            int op;
            do {
                System.out.println("\n1.Añadir director 2.Añadir película 3.Listar películas 4.Películas de un director");
                System.out.println("5.Alquilar/devolver 6.Borrar director 7.Películas por director 0.Salir");
                System.out.print("Opción: ");
                op = leerInt();
                try {
                    switch (op) {
                        case 1 -> {
                            System.out.print("Nombre: ");
                            String nombre = sc.nextLine().trim();
                            System.out.print("Nacionalidad: ");
                            String nac = sc.nextLine().trim();
                            System.out.println(dDao.insertar(new Director(nombre, nac)) ? "Director añadido." : "Error.");
                        }
                        case 2 -> {
                            System.out.print("Título: ");
                            String titulo = sc.nextLine().trim();
                            System.out.print("Año: ");
                            int anio = leerInt();
                            System.out.print("Id del director (vacío = ninguno): ");
                            String txt = sc.nextLine().trim();
                            Integer idDir = txt.isEmpty() ? null : Integer.parseInt(txt);
                            System.out.println(pDao.insertar(new Pelicula(titulo, anio, idDir)) ? "Película añadida." : "Error.");
                        }
                        case 3 -> {
                            ArrayList<String> lista = pDao.listarConDirector();
                            if (lista.isEmpty()) System.out.println("No hay películas.");
                            for (String s : lista) System.out.println(s);
                        }
                        case 4 -> {
                            System.out.print("Id del director: ");
                            ArrayList<Pelicula> lista = pDao.deDirector(leerInt());
                            if (lista.isEmpty()) System.out.println("Ninguna película (o no existe el director).");
                            for (Pelicula p : lista) System.out.println(p);
                        }
                        case 5 -> {
                            System.out.print("Id de la película: ");
                            System.out.println(pDao.alternarAlquiler(leerInt()) ? "Estado cambiado." : "No existe.");
                        }
                        case 6 -> {
                            System.out.print("Id del director: ");
                            if (dDao.eliminar(leerInt())) {
                                System.out.println("Director borrado. Películas sin director: " + pDao.contarSinDirector());
                            } else {
                                System.out.println("No existe.");
                            }
                        }
                        case 7 -> {
                            for (String s : dDao.peliculasPorDirector()) System.out.println(s);
                        }
                        case 0 -> System.out.println("Adiós");
                        default -> System.out.println("Opción no válida");
                    }
                } catch (SQLException e) {
                    System.out.println("Error de base de datos: " + e.getMessage());
                } catch (NumberFormatException e) {
                    System.out.println("Número no válido.");
                }
            } while (op != 0);
        } catch (SQLException e) {
            System.out.println("No se pudo conectar: " + e.getMessage());
        }
    }

    static int leerInt() {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("Número: "); }
        }
    }
}

/*
 */
