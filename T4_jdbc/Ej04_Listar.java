// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 4 — SELECT y ResultSet
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  1. Lista todos los profesores.
 *  2. Lista los alumnos de un profesor (id pedido por teclado),
 *     ordenados por nota de mayor a menor.
 *  3. Lista los alumnos SIN profesor.
 *  4. Guarda en un ArrayList<Alumno> todos los alumnos aprobados y muéstralos.
 *
 *  LA IDEA CLAVE: el ResultSet
 *  Un SELECT devuelve una "tabla". En Java eso es un ResultSet, que
 *  tiene un CURSOR que empieza ANTES de la primera fila.
 *      rs.next()  → baja a la siguiente fila. Devuelve false si no hay más.
 *      rs.getString("nombre"), rs.getInt("id"), rs.getDouble("nota"),
 *      rs.getBoolean("becado")  → leen columnas de la fila ACTUAL.
 *  Por eso el bucle típico es:   while (rs.next()) { ... }
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej04_Listar.java
 * =====================================================================
 */

import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;


public class Ej04_Listar {


    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";


    // ─── PASO 1 · Clase Alumno (una fila = un objeto) ────────────────
    // profesorId es Integer (con mayúscula) y no int, porque en la
    // base de datos puede ser NULL, y un int no puede valer null.
    //
    static class Alumno {
        int id;
        String nombre;
        double nota;
        Integer profesorId;
    
        Alumno(int id, String nombre, double nota, Integer profesorId) {
            this.id = id;
            this.nombre = nombre;
            this.nota = nota;
            this.profesorId = profesorId;
        }
    
        @Override
        public String toString() {
            return "[" + id + "] " + nombre + " - nota " + nota
                    + " - profesor " + (profesorId == null ? "ninguno" : profesorId);
        }
    }


    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {


            // ─── PASO 2 · Todos los profesores (sin parámetros) ──────
            // Sin ? podríamos usar Statement, pero usamos PreparedStatement
            // siempre: así no hay que pensar.
            // executeQuery() (no executeUpdate) porque es un SELECT.
            //
            System.out.println("=== PROFESORES ===");
            String sql1 = "SELECT id, nombre, especialidad, anios_experiencia FROM profesor ORDER BY id";
            try (PreparedStatement ps = con.prepareStatement(sql1);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getInt("id") + " | " + rs.getString("nombre")
                            + " | " + rs.getString("especialidad")
                            + " | " + rs.getInt("anios_experiencia") + " años");
                }
            }


            // ─── PASO 3 · Alumnos de UN profesor (con ?) ─────────────
            // WHERE profesor_id = ?  → filtro.  ORDER BY nota DESC → de mayor a menor.
            // El ResultSet se abre DESPUÉS de rellenar el ?, por eso aquí
            // va en un try aparte, dentro.
            // "hay" nos sirve para decir "no tiene alumnos" si el bucle no entra.
            //
            System.out.print("\nId del profesor: ");
            int idProf = Integer.parseInt(sc.nextLine().trim());
            String sql2 = "SELECT nombre, nota FROM alumno WHERE profesor_id = ? ORDER BY nota DESC";
            try (PreparedStatement ps = con.prepareStatement(sql2)) {
                ps.setInt(1, idProf);
                try (ResultSet rs = ps.executeQuery()) {
                    boolean hay = false;
                    while (rs.next()) {
                        hay = true;
                        System.out.println("  " + rs.getString("nombre") + " → " + rs.getDouble("nota"));
                    }
                    if (!hay) System.out.println("  Ese profesor no tiene alumnos (o no existe).");
                }
            }


            // ─── PASO 4 · Alumnos SIN profesor ───────────────────────
            // ⚠️ En SQL, NULL no se compara con = . "profesor_id = NULL" NUNCA
            // es verdad. Se escribe:  profesor_id IS NULL
            //
            System.out.println("\n=== SIN PROFESOR ===");
            try (PreparedStatement ps = con.prepareStatement("SELECT nombre FROM alumno WHERE profesor_id IS NULL");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println("  " + rs.getString("nombre"));
                }
            }


            // ─── PASO 5 · De filas a objetos (lo que hace un DAO) ────
            // Por cada fila, creamos un Alumno y lo metemos en la lista.
            // Para leer una columna que puede ser NULL como Integer:
            //    rs.getInt() devuelve 0 si es NULL (¡engaña!).
            //    rs.getObject("profesor_id", Integer.class) devuelve null de verdad.
            //
            ArrayList<Alumno> aprobados = new ArrayList<>();
            String sql4 = "SELECT id, nombre, nota, profesor_id FROM alumno WHERE nota >= ? ORDER BY nombre";
            try (PreparedStatement ps = con.prepareStatement(sql4)) {
                ps.setDouble(1, 5.0);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        aprobados.add(new Alumno(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getDouble("nota"),
                                rs.getObject("profesor_id", Integer.class)));
                    }
                }
            }
            System.out.println("\n=== APROBADOS (" + aprobados.size() + ") ===");
            for (Alumno a : aprobados) {
                System.out.println(a);
            }


            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
    }
}


/*
 *  SALIDA ESPERADA (con los datos de academia.sql, id de profesor = 2)
 *      === PROFESORES ===
 *      1 | Jairo Díaz | Programación | 8 años
 *      2 | Lucía Romero | Bases de datos | 12 años
 *      3 | Andrés Gil | Sistemas | 3 años
 *      Id del profesor: 2
 *        Marta Ruiz → 9.75
 *        Pablo Sánchez → 6.0
 *        Sara Torres → 3.5
 *      === SIN PROFESOR ===
 *        Iván Moreno
 *      === APROBADOS (4) ===
 *      [1] Ana López - nota 8.5 - profesor 1 ...
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿Dónde empieza el cursor del ResultSet? → ANTES de la primera fila; por eso next() primero.
 *  - ¿Por qué Integer y no int para profesorId? → porque puede ser NULL.
 *  - ¿= NULL o IS NULL? → IS NULL.
 */
