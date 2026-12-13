// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 5 — UPDATE y DELETE (y comprobar si existía)
 *  Nivel: ★★☆ (pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO — menú:
 *    1. Cambiar la nota de un alumno (por id)
 *    2. Becar a un alumno (becado = TRUE)        ← como "lesionar jugador" en Blood Bowl
 *    3. Subir +0.5 la nota a TODOS los alumnos de un profesor (sin pasar de 10)
 *    4. Borrar un alumno (por id)
 *    5. Borrar un profesor (y comprobar que sus alumnos se quedan con NULL)
 *    0. Salir
 *  Cada opción tiene que decir si el id existía o no.
 *
 *  LA IDEA CLAVE
 *  executeUpdate() DEVUELVE un int: cuántas filas ha cambiado/borrado.
 *      0  → el WHERE no encontró nada → "no existe ese id"
 *      >0 → hecho
 *  Así no necesitas hacer un SELECT antes para comprobar si existe.
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej05_ModificarYBorrar.java
 * =====================================================================
 */

// PASO 1 · Imports (java.sql.*, Scanner), clase, constantes URL/USUARIO/PASSWORD,
//   un Scanner static y un  static Connection con;  (una conexión para todo el programa).



// PASO 2 · main:
//   try (Connection c = DriverManager.getConnection(...)) { con = c;  ...menú... }
//   catch (SQLException e)
//   Así la conexión se abre UNA vez y se cierra al salir del menú.



// PASO 3 · cambiarNota():
//   SQL:  "UPDATE alumno SET nota = ? WHERE id = ?"
//   ps.setDouble(1, nota); ps.setInt(2, id);   ← ¡ojo al orden de los ?!
//   int filas = ps.executeUpdate();
//   println(filas > 0 ? "Nota cambiada" : "No existe el alumno " + id)



// PASO 4 · becar():  "UPDATE alumno SET becado = TRUE WHERE id = ?"



// PASO 5 · subirNotas():
//   "UPDATE alumno SET nota = LEAST(nota + 0.5, 10) WHERE profesor_id = ?"
//   LEAST(a, b) = el menor de los dos → así nunca pasa de 10.
//   Muestra cuántos alumnos se han actualizado (el número que devuelve executeUpdate).



// PASO 6 · borrarAlumno():  "DELETE FROM alumno WHERE id = ?"



// PASO 7 · borrarProfesor():
//   "DELETE FROM profesor WHERE id = ?"
//   Después, para comprobar el ON DELETE SET NULL:
//     "SELECT COUNT(*) FROM alumno WHERE profesor_id IS NULL"
//     rs.next(); rs.getInt(1)  → cuántos alumnos sin profesor hay ahora



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.sql.*;
import java.util.Scanner;

public class Ej05_ModificarYBorrar {

    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";
    static Scanner sc = new Scanner(System.in);
    static Connection con;

    public static void main(String[] args) {
        try (Connection c = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {
            con = c;
            int op;
            do {
                System.out.println("\n1.Cambiar nota 2.Becar 3.Subir notas profesor 4.Borrar alumno 5.Borrar profesor 0.Salir");
                System.out.print("Opción: ");
                op = leerInt();
                switch (op) {
                    case 1 -> cambiarNota();
                    case 2 -> becar();
                    case 3 -> subirNotas();
                    case 4 -> borrarAlumno();
                    case 5 -> borrarProfesor();
                    case 0 -> System.out.println("Adiós");
                    default -> System.out.println("Opción no válida");
                }
            } while (op != 0);
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }

    static int leerInt() {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("Número: "); }
        }
    }

    static void cambiarNota() {
        System.out.print("Id del alumno: ");
        int id = leerInt();
        System.out.print("Nueva nota: ");
        double nota = Double.parseDouble(sc.nextLine().trim().replace(',', '.'));
        try (PreparedStatement ps = con.prepareStatement("UPDATE alumno SET nota = ? WHERE id = ?")) {
            ps.setDouble(1, nota);
            ps.setInt(2, id);
            int filas = ps.executeUpdate();
            System.out.println(filas > 0 ? "Nota cambiada." : "No existe el alumno " + id);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void becar() {
        System.out.print("Id del alumno: ");
        int id = leerInt();
        try (PreparedStatement ps = con.prepareStatement("UPDATE alumno SET becado = TRUE WHERE id = ?")) {
            ps.setInt(1, id);
            System.out.println(ps.executeUpdate() > 0 ? "Alumno becado." : "No existe el alumno " + id);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void subirNotas() {
        System.out.print("Id del profesor: ");
        int id = leerInt();
        String sql = "UPDATE alumno SET nota = LEAST(nota + 0.5, 10) WHERE profesor_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            System.out.println("Alumnos actualizados: " + filas);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void borrarAlumno() {
        System.out.print("Id del alumno: ");
        int id = leerInt();
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM alumno WHERE id = ?")) {
            ps.setInt(1, id);
            System.out.println(ps.executeUpdate() > 0 ? "Alumno borrado." : "No existe el alumno " + id);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void borrarProfesor() {
        System.out.print("Id del profesor: ");
        int id = leerInt();
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM profesor WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                System.out.println("No existe el profesor " + id);
                return;
            }
            System.out.println("Profesor borrado.");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM alumno WHERE profesor_id IS NULL");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            System.out.println("Alumnos sin profesor ahora: " + rs.getInt(1) + " (ON DELETE SET NULL)");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

/*
 */
