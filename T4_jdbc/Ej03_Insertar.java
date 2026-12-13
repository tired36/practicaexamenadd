// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 3 — INSERT con PreparedStatement
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  1. Inserta un profesor pidiendo los datos por teclado y muestra el
 *     id que le ha dado la base de datos.
 *  2. Inserta un alumno asignado a ese profesor.
 *  3. Inserta un alumno SIN profesor (profesor_id = NULL).
 *
 *  LA IDEA CLAVE: PreparedStatement y los "?"
 *  MAL (nunca hagas esto):
 *      "INSERT INTO profesor (nombre) VALUES ('" + nombre + "')"
 *      Si alguien escribe como nombre:   x'); DROP TABLE alumno; --
 *      ¡te borra la tabla! Eso es INYECCIÓN SQL.
 *  BIEN:
 *      "INSERT INTO profesor (nombre) VALUES (?)"
 *      y luego ps.setString(1, nombre);
 *  Los ? son huecos. Java mete el valor de forma segura (escapa comillas)
 *  y además no tienes que pelearte con las comillas tú.
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej03_Insertar.java
 * =====================================================================
 */

import java.sql.*;
import java.util.Scanner;


public class Ej03_Insertar {


    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";


    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {


            // ─── PASO 1 · Pedir los datos del profesor ───────────────
            System.out.print("Nombre del profesor: ");
            String nombre = sc.nextLine();
            System.out.print("Especialidad: ");
            String especialidad = sc.nextLine();
            System.out.print("Años de experiencia: ");
            int anios = Integer.parseInt(sc.nextLine().trim());


            // ─── PASO 2 · El SQL con huecos ──────────────────────────
            // No ponemos el id: es SERIAL, lo pone la base de datos.
            //
            String sql = "INSERT INTO profesor (nombre, especialidad, anios_experiencia) VALUES (?, ?, ?)";


            // ─── PASO 3 · Preparar, rellenar y ejecutar ──────────────
            // prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
            //    → el segundo parámetro pide que nos devuelva el id generado.
            // setString(1, ...) → el PRIMER ? (se cuenta desde 1, no desde 0!)
            // setInt(3, ...)    → el TERCER ?
            // El tipo del set tiene que cuadrar con la columna:
            //    VARCHAR → setString   INT → setInt   NUMERIC → setDouble   BOOLEAN → setBoolean
            // executeUpdate() devuelve cuántas filas ha insertado (aquí 1).
            //
            int idProfesor = -1;
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nombre);
                ps.setString(2, especialidad);
                ps.setInt(3, anios);
                int filas = ps.executeUpdate();
                System.out.println("Filas insertadas: " + filas);


                // ─── PASO 4 · Recuperar el id generado ───────────────
                // getGeneratedKeys() devuelve un ResultSet con el id nuevo.
                // next() se mueve a la primera fila; getInt(1) = primera columna.
                //
                    ResultSet claves = ps.getGeneratedKeys();
                    if (claves.next()) {
                        idProfesor = claves.getInt(1);
                        System.out.println("Profesor creado con id " + idProfesor);
                    }
                }


            // ─── PASO 5 · Alumno CON profesor ────────────────────────
            // Reutilizamos el patrón. NUMERIC → setDouble. BOOLEAN → setBoolean.
            //
            String sqlAlumno = "INSERT INTO alumno (nombre, edad, nota, becado, profesor_id) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlAlumno)) {
                ps.setString(1, "Nuevo Alumno");
                ps.setInt(2, 18);
                ps.setDouble(3, 7.5);
                ps.setBoolean(4, false);
                ps.setInt(5, idProfesor);
                ps.executeUpdate();
                System.out.println("Alumno insertado con el profesor " + idProfesor);


                // ─── PASO 6 · Alumno SIN profesor (NULL) ─────────────
                // ¡No se puede hacer setInt(5, null)! setInt pide un int.
                // Para un NULL hay que usar setNull(posición, tipo SQL).
                // Reutilizamos el MISMO PreparedStatement: solo cambian los valores.
                //
                    ps.setString(1, "Alumno Sin Tutor");
                    ps.setInt(2, 25);
                    ps.setDouble(3, 5.0);
                    ps.setBoolean(4, true);
                    ps.setNull(5, Types.INTEGER);
                    ps.executeUpdate();
                    System.out.println("Alumno insertado sin profesor");
                }


            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Los años tienen que ser un número.");
            }
    }
}


/*
 *  SALIDA ESPERADA
 *      Nombre del profesor: Elena Vidal
 *      Especialidad: Redes
 *      Años de experiencia: 5
 *      Filas insertadas: 1
 *      Profesor creado con id 4
 *      Alumno insertado con el profesor 4
 *      Alumno insertado sin profesor
 *  Compruébalo en DBeaver con SELECT * FROM alumno;
 *
 *  PREGUNTAS DE EXAMEN
 *  - Statement vs PreparedStatement → PreparedStatement usa ? : evita la
 *    inyección SQL, se encarga de las comillas y es más rápido si se repite.
 *  - ¿Desde qué número se cuentan los ? → desde 1.
 *  - ¿Cómo meto un NULL? → ps.setNull(n, Types.INTEGER) (o el tipo que sea).
 *  - ¿Qué pasa si pongo profesor_id = 999 y no existe? → error de clave foránea:
 *    "violates foreign key constraint". La FK protege los datos.
 */
