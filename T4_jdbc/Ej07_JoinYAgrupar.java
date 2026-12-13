// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 7 — JOIN, COUNT, AVG, GROUP BY
 *  Nivel: ★★☆ (SQL explicado; el Java lo escribes tú; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO — muestra estos 4 informes:
 *    1. Cada alumno con el NOMBRE de su profesor (no el id).
 *       Los que no tienen profesor también salen, con "(sin profesor)".
 *    2. Cuántos alumnos tiene cada profesor (también los que tienen 0).
 *    3. Nota media de los alumnos de cada profesor, de mayor a menor.
 *    4. Cuántos alumnos hay en total, cuántos aprobados y la nota máxima.
 *
 *  EL SQL, EXPLICADO (pruébalo PRIMERO en DBeaver, luego en Java)
 *
 *  1) JOIN = juntar dos tablas por la columna que las une.
 *     SELECT a.nombre, p.nombre AS profesor
 *     FROM alumno a LEFT JOIN profesor p ON a.profesor_id = p.id
 *     ORDER BY a.nombre
 *       - "alumno a" → le pones un alias corto (a) para no escribir alumno.xxx
 *       - "AS profesor" → renombra la columna (las dos se llaman "nombre"!)
 *       - INNER JOIN (o JOIN) → solo filas que casan en las dos tablas
 *         LEFT JOIN → TODAS las de la izquierda (alumno), casen o no.
 *         Los sin profesor salen con p.nombre = NULL.
 *
 *  2) COUNT + GROUP BY = contar por grupos.
 *     SELECT p.nombre, COUNT(a.id) AS total
 *     FROM profesor p LEFT JOIN alumno a ON a.profesor_id = p.id
 *     GROUP BY p.id, p.nombre
 *     ORDER BY total DESC
 *       - GROUP BY junta las filas del mismo profesor en una.
 *       - COUNT(a.id) cuenta los alumnos (COUNT de NULL = 0, por eso no COUNT(*)).
 *
 *  3) AVG = media.  ROUND(x, 2) = redondear a 2 decimales.
 *     SELECT p.nombre, ROUND(AVG(a.nota), 2) AS media
 *     FROM profesor p JOIN alumno a ON a.profesor_id = p.id
 *     GROUP BY p.id, p.nombre
 *     ORDER BY media DESC
 *
 *  4) Varias funciones a la vez, sin GROUP BY → UNA sola fila.
 *     SELECT COUNT(*) AS total,
 *            COUNT(*) FILTER (WHERE nota >= 5) AS aprobados,
 *            MAX(nota) AS maxima
 *     FROM alumno
 *     (FILTER es de PostgreSQL. Alternativa estándar:
 *      SUM(CASE WHEN nota >= 5 THEN 1 ELSE 0 END))
 *
 *  EN JAVA
 *  - Las columnas se leen por su ALIAS: rs.getString("profesor"), rs.getInt("total").
 *  - Si una columna puede ser NULL (el profesor en el 1), rs.getString devuelve null:
 *        String prof = rs.getString("profesor");
 *        if (prof == null) prof = "(sin profesor)";
 *  - En el 4 solo hay una fila: if (rs.next()) en vez de while.
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej07_JoinYAgrupar.java
 * =====================================================================
 */

// ✍️ PASO 1 · Imports, clase, constantes y main con la conexión en un try-with-resources.



// ✍️ PASO 2 · Informe 1 (JOIN). Usa el SQL de arriba.



// ✍️ PASO 3 · Informe 2 (COUNT + GROUP BY).



// ✍️ PASO 4 · Informe 3 (AVG). La media léela con rs.getDouble("media").



// ✍️ PASO 5 · Informe 4 (una sola fila).



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.sql.*;

public class Ej07_JoinYAgrupar {

    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";

    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {

            System.out.println("=== 1. ALUMNOS Y SU PROFESOR ===");
            String sql1 = "SELECT a.nombre, p.nombre AS profesor"
                    + " FROM alumno a LEFT JOIN profesor p ON a.profesor_id = p.id"
                    + " ORDER BY a.nombre";
            try (PreparedStatement ps = con.prepareStatement(sql1);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String prof = rs.getString("profesor");
                    if (prof == null) prof = "(sin profesor)";
                    System.out.println(rs.getString("nombre") + " → " + prof);
                }
            }

            System.out.println("\n=== 2. ALUMNOS POR PROFESOR ===");
            String sql2 = "SELECT p.nombre, COUNT(a.id) AS total"
                    + " FROM profesor p LEFT JOIN alumno a ON a.profesor_id = p.id"
                    + " GROUP BY p.id, p.nombre"
                    + " ORDER BY total DESC";
            try (PreparedStatement ps = con.prepareStatement(sql2);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getString("nombre") + ": " + rs.getInt("total") + " alumnos");
                }
            }

            System.out.println("\n=== 3. NOTA MEDIA POR PROFESOR ===");
            String sql3 = "SELECT p.nombre, ROUND(AVG(a.nota), 2) AS media"
                    + " FROM profesor p JOIN alumno a ON a.profesor_id = p.id"
                    + " GROUP BY p.id, p.nombre"
                    + " ORDER BY media DESC";
            try (PreparedStatement ps = con.prepareStatement(sql3);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getString("nombre") + ": " + rs.getDouble("media"));
                }
            }

            System.out.println("\n=== 4. RESUMEN ===");
            String sql4 = "SELECT COUNT(*) AS total,"
                    + " COUNT(*) FILTER (WHERE nota >= 5) AS aprobados,"
                    + " MAX(nota) AS maxima"
                    + " FROM alumno";
            try (PreparedStatement ps = con.prepareStatement(sql4);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Total: " + rs.getInt("total")
                            + " | Aprobados: " + rs.getInt("aprobados")
                            + " | Nota máxima: " + rs.getDouble("maxima"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

/*
 *
 *  SALIDA ESPERADA (datos iniciales de academia.sql)
 *      === 1 ===  Ana López → Jairo Díaz ... Iván Moreno → (sin profesor)
 *      === 2 ===  Lucía Romero: 3 · Jairo Díaz: 2 · Andrés Gil: 0
 *      === 3 ===  Lucía Romero: 6.42 · Jairo Díaz: 6.38   (Andrés no sale: JOIN normal y no tiene alumnos)
 *      === 4 ===  Total: 6 | Aprobados: 4 | Nota máxima: 9.75
 */
