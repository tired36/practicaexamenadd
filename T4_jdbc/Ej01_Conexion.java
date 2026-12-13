// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 1 — Conectarse a PostgreSQL con JDBC
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ANTES DE EMPEZAR
 *  - Crea la base de datos "academia" y ejecuta academia.sql (está explicado dentro).
 *  - Mira tu puerto, usuario y contraseña de PostgreSQL y cámbialos abajo
 *    si no son 5433 / postgres1 / postgres1.
 *
 *  ENUNCIADO
 *  Conéctate a la base "academia", muestra el nombre y versión de la base
 *  de datos, y cierra la conexión. Si falla, muestra un mensaje claro.
 *
 *  LA IDEA CLAVE
 *  JDBC = la "API" de Java para hablar con bases de datos.
 *  Java no sabe hablar PostgreSQL por sí solo: necesita el DRIVER
 *  (el .jar postgresql-42.x.jar). Por eso se ejecuta con -cp <jar>.
 *
 *      Tu programa ──JDBC──▶ Driver de PostgreSQL ──red──▶ Servidor PostgreSQL
 *
 *  La URL dice a quién conectarse:
 *      jdbc:postgresql://localhost:5433/academia
 *      └─┬┘ └───┬────┘   └──┬────┘ └┬┘ └──┬───┘
 *      api   qué base    máquina  puerto  nombre de la base de datos
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej01_Conexion.java
 * =====================================================================
 */

// ─── PASO 1 · Imports ────────────────────────────────────────────────
// Todo lo de JDBC está en java.sql.
//
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;


public class Ej01_Conexion {


    // ─── PASO 2 · Datos de conexión ──────────────────────────────────
    // Como constantes. (En el Ej09 los sacaremos de un config.xml,
    // que es lo que pedía la práctica de Blood Bowl.)
    //
    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";


    public static void main(String[] args) {


        // ─── PASO 3 · Abrir la conexión ──────────────────────────────
        // DriverManager.getConnection(url, usuario, contraseña) devuelve
        // un objeto Connection: el "cable" abierto con la base de datos.
        //
        // Lo abrimos en un try-with-resources → se cierra solo al acabar.
        // Una conexión abierta gasta recursos en el servidor: SIEMPRE
        // hay que cerrarla (en Blood Bowl lo hacías en un finally).
        //
        // (En apuntes antiguos verás antes:  Class.forName("org.postgresql.Driver");
        //  Sirve para cargar el driver a mano. Hoy no hace falta, pero si
        //  lo pide el profe, ponlo y añade "throws ClassNotFoundException".)
        //
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {
            System.out.println("¡Conectado!");


            // ─── PASO 4 · Información de la base de datos ────────────
            // getMetaData() da datos SOBRE la base de datos (no sus tablas).
            //
                DatabaseMetaData meta = con.getMetaData();
                System.out.println("Base de datos: " + meta.getDatabaseProductName());
                System.out.println("Versión: " + meta.getDatabaseProductVersion());
                System.out.println("Driver: " + meta.getDriverName() + " " + meta.getDriverVersion());
                System.out.println("URL: " + meta.getURL());
                System.out.println("Usuario: " + meta.getUserName());


        // ─── PASO 5 · Capturar el error ──────────────────────────────
        // todo lo de JDBC lanza SQLException. getMessage() suele decir
        // claramente qué pasa (contraseña mal, base que no existe...).
        //
        } catch (SQLException e) {
            System.out.println("No se pudo conectar: " + e.getMessage());
        }
        System.out.println("Conexión cerrada (la cerró el try-with-resources).");
    }
}


/*
 *  SALIDA ESPERADA
 *      ¡Conectado!
 *      Base de datos: PostgreSQL
 *      Versión: 16.x ...
 *      ...
 *
 *  ERRORES TÍPICOS Y QUÉ SIGNIFICAN
 *  - "No suitable driver found"       → no has puesto el .jar en el -cp.
 *  - "Connection refused"             → PostgreSQL no está arrancado o el puerto no es ese.
 *  - "password authentication failed" → usuario o contraseña mal.
 *  - "database academia does not exist" → no has hecho CREATE DATABASE academia.
 */
