// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 9 — Leer la conexión de un config.xml (T3 + T4)
 *  Nivel: ★★☆ (pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO (es la Tarea 1 de Blood Bowl)
 *  No queremos el usuario y la contraseña escritos en el código.
 *  Haz una clase Configuracion que lea config.xml con DOM:
 *      <config>
 *          <driver>org.postgresql.Driver</driver>
 *          <url>jdbc:postgresql://localhost:5433/academia</url>
 *          <user>postgres1</user>
 *          <password>postgres1</password>
 *      </config>
 *  y una clase ConexionBD con conectar() y cerrar().
 *  El main se conecta, cuenta cuántos alumnos hay y cierra en un finally.
 *
 *  ¿POR QUÉ? Si cambias de ordenador o de contraseña, tocas el XML y no
 *  hay que recompilar. Y no subes contraseñas al código.
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej09_ConfigXML.java
 * =====================================================================
 */

// PASO 1 · Imports: java.io.File, java.sql.*, javax.xml.parsers.DocumentBuilderFactory,
//          org.w3c.dom.Document.  Clase pública Ej09_ConfigXML.



// PASO 2 · static class Configuracion:
//   - atributos static: driver, url, usuario, password
//   - un BLOQUE STATIC:   static { try { ...cargar el XML y leer... } catch (Exception e) {...} }
//     Un bloque static se ejecuta UNA sola vez, la primera vez que alguien usa la clase.
//     Perfecto para cargar la configuración.
//   - dentro: Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
//                 .parse(new File("practica_examen/T4_jdbc/config.xml"));
//             url = doc.getElementsByTagName("url").item(0).getTextContent().trim();
//             (lo mismo con driver, user, password)
//   💡 TRUCO: para no repetir esa cadena larga 4 veces, créate un método
//      auxiliar TUYO (el nombre te lo inventas; es buena práctica):
//          private static String leer(Document doc, String etiqueta) {
//              return doc.getElementsByTagName(etiqueta).item(0).getTextContent().trim();
//          }
//      y luego:  url = leer(doc, "url");   driver = leer(doc, "driver"); ...
//      Tiene que ser static porque lo llamas desde el bloque static.
//      (Más en el README: "Apuntes: tus propios métodos auxiliares")
//   - getters static: getUrl(), getUsuario()...



// PASO 3 · static class ConexionBD:
//   - private static Connection conexion;
//   - static Connection conectar() throws Exception:
//         Class.forName(Configuracion.getDriver());     ← carga el driver con el nombre del XML
//         conexion = DriverManager.getConnection(Configuracion.getUrl(), ...);
//         return conexion;
//   - static void cerrar(): si conexion != null && !conexion.isClosed() → close()



// PASO 4 · main:
//   try {
//       Connection con = ConexionBD.conectar();
//       SELECT COUNT(*) FROM alumno → muestra el número
//   } catch (Exception e) { ... }
//   finally { ConexionBD.cerrar(); }      ← SIEMPRE se cierra, aunque haya error



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.File;
import java.sql.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;

public class Ej09_ConfigXML {

    static class Configuracion {
        private static String driver, url, usuario, password;

        static {
            try {
                Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                        .parse(new File("practica_examen/T4_jdbc/config.xml"));
                driver = leer(doc, "driver");
                url = leer(doc, "url");
                usuario = leer(doc, "user");
                password = leer(doc, "password");
            } catch (Exception e) {
                System.out.println("Error leyendo config.xml: " + e.getMessage());
            }
        }

        private static String leer(Document doc, String etiqueta) {
            return doc.getElementsByTagName(etiqueta).item(0).getTextContent().trim();
        }

        static String getDriver() { return driver; }
        static String getUrl() { return url; }
        static String getUsuario() { return usuario; }
        static String getPassword() { return password; }
    }

    static class ConexionBD {
        private static Connection conexion;

        static Connection conectar() throws Exception {
            Class.forName(Configuracion.getDriver());
            conexion = DriverManager.getConnection(
                    Configuracion.getUrl(), Configuracion.getUsuario(), Configuracion.getPassword());
            System.out.println("Conectado a " + Configuracion.getUrl());
            return conexion;
        }

        static void cerrar() {
            try {
                if (conexion != null && !conexion.isClosed()) {
                    conexion.close();
                    System.out.println("Conexión cerrada.");
                }
            } catch (SQLException e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        try {
            Connection con = ConexionBD.conectar();
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM alumno")) {
                rs.next();
                System.out.println("Hay " + rs.getInt(1) + " alumnos.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            ConexionBD.cerrar();
        }
    }
}

/*
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿Qué es un bloque static? → código que se ejecuta una vez al cargar la clase.
 *  - ¿Para qué Class.forName(driver)? → carga la clase del driver en memoria
 *    (en JDBC moderno es opcional, pero en clase se pone).
 *  - ¿Por qué cerrar en finally? → finally se ejecuta SIEMPRE, haya error o no.
 */
