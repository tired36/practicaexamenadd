import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// DAO: todas las consultas SQL de la tabla ENTRENADOR están aquí
public class EntrenadorDAO {

    private Connection conexion;

    public EntrenadorDAO(Connection conexion) {
        this.conexion = conexion;
    }

    // CREATE: inserta un entrenador nuevo
    public void insertar(Entrenador entrenador) {
        String sql = "INSERT INTO entrenador (nombre, raza, n_partidos) VALUES (?, ?, ?)";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setString(1, entrenador.getNombre());
            statement.setString(2, entrenador.getRaza());
            statement.setInt(3, entrenador.getPartidos());
            statement.executeUpdate();
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al insertar el entrenador: " + e.getMessage());
        }
    }

    // DELETE: borra un entrenador por su id. Devuelve true si se borró alguno
    public boolean eliminar(int id) {
        String sql = "DELETE FROM entrenador WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, id);
            int filas = statement.executeUpdate();   // Nº de filas afectadas
            statement.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar el entrenador: " + e.getMessage());
            return false;
        }
    }

    // READ: devuelve todos los entrenadores
    public ArrayList<Entrenador> listarTodos() {
        String sql = "SELECT * FROM entrenador ORDER BY id";
        ArrayList<Entrenador> entrenadores = new ArrayList<>();
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            ResultSet resultado = statement.executeQuery();

            // Recorremos cada fila y la convertimos en un objeto Entrenador
            while (resultado.next()) {
                Entrenador entrenador = new Entrenador(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        resultado.getString("raza"),
                        resultado.getInt("n_partidos"));
                entrenadores.add(entrenador);
            }
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al listar los entrenadores: " + e.getMessage());
        }
        return entrenadores;
    }

    // UPDATE: suma 1 partido a un entrenador. Devuelve true si existía
    public boolean sumarPartido(int id) {
        String sql = "UPDATE entrenador SET n_partidos = n_partidos + 1 WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, id);
            int filas = statement.executeUpdate();
            statement.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al sumar el partido: " + e.getMessage());
            return false;
        }
    }

    // Comprueba si existe un entrenador con ese id
    public boolean existe(int id) {
        String sql = "SELECT id FROM entrenador WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, id);
            ResultSet resultado = statement.executeQuery();
            boolean existe = resultado.next();   // true si hay al menos una fila
            statement.close();
            return existe;
        } catch (SQLException e) {
            System.out.println("Error al buscar el entrenador: " + e.getMessage());
            return false;
        }
    }
}
