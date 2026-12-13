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
                + " entrenador_id INT,"
                + " FOREIGN KEY (entrenador_id) REFERENCES entrenador (id) ON DELETE SET NULL"
                + ")";

        Statement statement = conexion.createStatement();
        statement.executeUpdate(sqlEntrenador);   // Primero la tabla padre
        statement.executeUpdate(sqlJugador);      // Después la tabla hija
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
