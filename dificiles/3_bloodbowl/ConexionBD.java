import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Abre y cierra la conexión con la BBDD y crea las tablas si no existen
public class ConexionBD {

    private static Connection conexion;

    // Abre la conexión usando los datos leídos de config.xml
    public static Connection conectar() throws Exception {
        Class.forName(ConfiguracionXML.getDriver());   // Carga el driver de PostgreSQL

        conexion = DriverManager.getConnection(
                ConfiguracionXML.getUrl(),
                ConfiguracionXML.getUsuario(),
                ConfiguracionXML.getPassword());

        return conexion;
    }

    // Crea las tablas solo si todavía no existen (IF NOT EXISTS)
    public static void crearTablas() throws SQLException {
        String sqlEntrenador = "CREATE TABLE IF NOT EXISTS entrenador ("
                + " id SERIAL PRIMARY KEY,"
                + " nombre VARCHAR(100) NOT NULL,"
                + " raza VARCHAR(50),"
                + " n_partidos INT DEFAULT 0"
                + ")";

        // entrenador_id es clave foránea: si se borra el entrenador, se pone a NULL
        String sqlJugador = "CREATE TABLE IF NOT EXISTS jugador ("
                + " id SERIAL PRIMARY KEY,"
                + " nombre VARCHAR(100) NOT NULL,"
                + " posicion VARCHAR(50),"
                + " herido BOOLEAN DEFAULT FALSE,"
                + " dorsal INT,"                          // ✅ J6 (sitio 2): la columna nueva en el CREATE
                + " entrenador_id INT,"
                + " FOREIGN KEY (entrenador_id) REFERENCES entrenador (id) ON DELETE SET NULL"
                + ")";

        Statement statement = conexion.createStatement();
        statement.executeUpdate(sqlEntrenador);   // Primero la tabla padre
        statement.executeUpdate(sqlJugador);      // Después la tabla hija

        // ✅ J6 (sitio 1): la tabla que YA existe no cambia con el CREATE (IF NOT EXISTS no hace
        // nada si existe), así que hay que añadirle la columna con un ALTER.
        // IF NOT EXISTS → si ya la tiene, no da error al arrancar otra vez.
        statement.executeUpdate("ALTER TABLE jugador ADD COLUMN IF NOT EXISTS dorsal INT");
        statement.close();
    }

    // Cierra la conexión al terminar el programa
    public static void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("Conexión cerrada.");
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }
}
