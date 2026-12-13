// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 8 — Transacciones: o todo, o nada
 *  Nivel: ★★☆ (explicado + guiado a medias; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO
 *  "Cambio de tutor": pasar un alumno del profesor A al profesor B y,
 *  a la vez, sumar 1 año de experiencia al profesor B (se lo ha ganado).
 *  Son DOS UPDATE. Si el segundo falla (por ejemplo, el profesor B no
 *  existe), el primero NO puede quedarse hecho.
 *
 *  LA IDEA CLAVE
 *  Por defecto JDBC está en "autoCommit": cada executeUpdate se guarda
 *  al momento y para siempre. Para agrupar varias sentencias:
 *
 *      con.setAutoCommit(false);   ← empiezo transacción: nada es definitivo
 *      ...update 1...
 *      ...update 2...
 *      con.commit();               ← todo bien: GUARDA todo de golpe
 *    y si algo falla:
 *      con.rollback();             ← DESHACE todo lo de desde setAutoCommit(false)
 *    y al final, siempre:
 *      con.setAutoCommit(true);    ← dejar la conexión como estaba
 *
 *  Ejemplo de la vida real: una transferencia bancaria. Quitar dinero
 *  de una cuenta y ponerlo en otra: o las dos, o ninguna.
 *  (En Blood Bowl: "jugar partido" suma 1 partido a DOS entrenadores.)
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej08_Transaccion.java
 *  Pruébalo con un profesor destino que exista (2) y con uno que NO (99).
 * =====================================================================
 */

// PASO 1 · Imports (java.sql.*, Scanner), clase, constantes, main con la conexión
//          en try-with-resources. Pide id del alumno y id del profesor destino.



// PASO 2 · Escribe el método:
//     static void cambiarTutor(Connection con, int idAlumno, int idProfesor) throws SQLException
//
//   Estructura (esto es lo que hay que saberse):
//
//        con.setAutoCommit(false);
//        try (PreparedStatement ps1 = con.prepareStatement("UPDATE alumno SET profesor_id = ? WHERE id = ?");
//             PreparedStatement ps2 = con.prepareStatement(
//                 "UPDATE profesor SET anios_experiencia = anios_experiencia + 1 WHERE id = ?")) {
//
//            ...rellenar ps1 y ejecutarlo; si devuelve 0 → throw new SQLException("No existe el alumno");
//            ...rellenar ps2 y ejecutarlo; si devuelve 0 → throw new SQLException("No existe el profesor");
//
//            con.commit();
//            println("Cambio hecho");
//        } catch (SQLException e) {
//            con.rollback();
//            println("Algo falló, se deshace todo: " + e.getMessage());
//        } finally {
//            con.setAutoCommit(true);
//        }
//
//   ¿Por qué el "throw new SQLException" a mano? Porque un UPDATE que no
//   encuentra filas NO da error (devuelve 0). Nosotros decidimos que eso
//   SÍ es un fallo y lanzamos la excepción para saltar al catch → rollback.
//
//   OJO: si idProfesor = 99, el PRIMER update ya fallaría solo, por la clave
//   foránea (profesor 99 no existe). Pruébalo y mira el mensaje.



// PASO 3 · Antes y después de llamar a cambiarTutor, muestra el alumno con su
//   profesor_id para comprobar que, cuando falla, NO ha cambiado nada.



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.sql.*;
import java.util.Scanner;

public class Ej08_Transaccion {

    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {
            System.out.print("Id del alumno: ");
            int idAlumno = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Id del nuevo profesor: ");
            int idProfesor = Integer.parseInt(sc.nextLine().trim());

            System.out.println("ANTES:   " + verAlumno(con, idAlumno));
            cambiarTutor(con, idAlumno, idProfesor);
            System.out.println("DESPUÉS: " + verAlumno(con, idAlumno));
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void cambiarTutor(Connection con, int idAlumno, int idProfesor) throws SQLException {
        con.setAutoCommit(false);
        try (PreparedStatement ps1 = con.prepareStatement("UPDATE alumno SET profesor_id = ? WHERE id = ?");
             PreparedStatement ps2 = con.prepareStatement(
                     "UPDATE profesor SET anios_experiencia = anios_experiencia + 1 WHERE id = ?")) {

            ps1.setInt(1, idProfesor);
            ps1.setInt(2, idAlumno);
            if (ps1.executeUpdate() == 0) throw new SQLException("No existe el alumno " + idAlumno);

            ps2.setInt(1, idProfesor);
            if (ps2.executeUpdate() == 0) throw new SQLException("No existe el profesor " + idProfesor);

            con.commit();
            System.out.println("Cambio de tutor hecho (commit).");
        } catch (SQLException e) {
            con.rollback();
            System.out.println("Algo falló, se deshace todo (rollback): " + e.getMessage());
        } finally {
            con.setAutoCommit(true);
        }
    }

    static String verAlumno(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT nombre, profesor_id FROM alumno WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("nombre") + " (profesor_id = " + rs.getObject("profesor_id") + ")";
            }
        }
        return "no existe";
    }
}

/*
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿Qué es una transacción? → un grupo de operaciones que se hacen todas o ninguna.
 *  - ¿Qué hace setAutoCommit(false)? → que nada se guarde hasta commit().
 *  - ¿Y rollback()? → deshace todo lo pendiente desde el último commit.
 *  - ¿Por qué setAutoCommit(true) en el finally? → para no dejar la conexión
 *    "a medias": las siguientes operaciones no se guardarían nunca.
 */
