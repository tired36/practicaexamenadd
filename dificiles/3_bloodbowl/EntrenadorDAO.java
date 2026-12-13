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

    // Opción 12 (hecha por mí): UPDATE con DOS ?. El orden de los set lo marcan los ? del SQL
    // (1 = raza, 2 = id), no el orden de los parámetros del método.
    public boolean cambiarRaza(String raza, int id) {
        String sql = "UPDATE entrenador SET raza = ? WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setString(1, raza);
            statement.setInt(2, id);
            int filas = statement.executeUpdate();
            statement.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al cambiar la raza: " + e.getMessage());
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

    // ✅ J3 · Nº de jugadores por entrenador, también los que tienen 0, de más a menos.
    //  - entrenador a la IZQUIERDA del LEFT JOIN → salen todos los entrenadores.
    //  - COUNT(j.id) y no COUNT(*): un entrenador sin jugadores tiene una fila con j.id = NULL;
    //    COUNT(*) la contaría (1) y COUNT(j.id) no (0).
    //  - GROUP BY: una fila por entrenador.
    public ArrayList<String> jugadoresPorEntrenador() {
        String sql = "SELECT e.nombre, COUNT(j.id) AS total"
                + " FROM entrenador e LEFT JOIN jugador j ON j.entrenador_id = e.id"
                + " GROUP BY e.id, e.nombre"
                + " ORDER BY total DESC";
        ArrayList<String> lista = new ArrayList<>();
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                lista.add(rs.getString("nombre") + ": " + rs.getInt("total") + " jugadores");
            }
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al contar los jugadores: " + e.getMessage());
        }
        return lista;
    }

    // ✅ J7 · Jugar partido con TRANSACCIÓN: o se suma a los dos, o a ninguno.
    //  - setAutoCommit(false): a partir de aquí nada se guarda hasta commit().
    //  - Un UPDATE que cambia 0 filas NO lanza error → lo convierto yo en error (throw)
    //    para saltar al catch y deshacer con rollback().
    //  - finally: dejar la conexión como estaba (autoCommit = true) pase lo que pase.
    public boolean jugarPartido(int local, int visitante) {
        String sql = "UPDATE entrenador SET n_partidos = n_partidos + 1 WHERE id = ?";
        try {
            conexion.setAutoCommit(false);
            PreparedStatement st = conexion.prepareStatement(sql);

            st.setInt(1, local);
            if (st.executeUpdate() == 0) throw new SQLException("No existe el entrenador " + local);

            st.setInt(1, visitante);       // el mismo PreparedStatement sirve: cambio el valor y lo ejecuto otra vez
            if (st.executeUpdate() == 0) throw new SQLException("No existe el entrenador " + visitante);

            st.close();
            conexion.commit();             // todo bien → se guardan los dos cambios
            return true;
        } catch (SQLException e) {
            try { conexion.rollback(); } catch (SQLException ex) { }   // algo falló → se deshace TODO
            System.out.println("Partido cancelado: " + e.getMessage());
            return false;
        } finally {
            try { conexion.setAutoCommit(true); } catch (SQLException ex) { }
        }
    }

    // ✅ V3 (TUTORIAL) · Cuántos heridos tiene cada equipo (también los que tienen 0).
    // ⚠ La condición "j.herido = TRUE" va en el ON, NO en un WHERE:
    //   con WHERE j.herido = TRUE, los equipos sin heridos tienen j.herido = NULL → el WHERE
    //   los quita y desaparecen. En el ON solo decide qué jugadores se "pegan" a cada entrenador.
    public ArrayList<String> heridosPorEntrenador() {
        String sql = "SELECT e.nombre, COUNT(j.id) AS heridos"
                + " FROM entrenador e LEFT JOIN jugador j ON j.entrenador_id = e.id AND j.herido = TRUE"
                + " GROUP BY e.id, e.nombre"
                + " ORDER BY heridos DESC, e.nombre";
        ArrayList<String> lista = new ArrayList<>();
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                lista.add(rs.getString("nombre") + ": " + rs.getInt("heridos") + " heridos");
            }
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al contar los heridos: " + e.getMessage());
        }
        return lista;
    }

    // ✅ V4 (TUTORIAL) · Retirar a un entrenador CON todos sus jugadores.
    // ⚠ Trampa: con ON DELETE SET NULL, borrar el entrenador NO borra a sus jugadores
    //   (se quedan con entrenador_id = NULL). Hay que hacer DOS DELETE, en este ORDEN:
    //   1º los jugadores (los hijos), 2º el entrenador (el padre).
    //   Y en una transacción: si el entrenador no existe, no debe quedar nada borrado.
    // Devuelve cuántos jugadores se han borrado, o -1 si se ha cancelado.
    public int eliminarConJugadores(int id) {
        try {
            conexion.setAutoCommit(false);

            PreparedStatement borrarJugadores = conexion.prepareStatement("DELETE FROM jugador WHERE entrenador_id = ?");
            borrarJugadores.setInt(1, id);
            int jugadoresBorrados = borrarJugadores.executeUpdate();
            borrarJugadores.close();

            PreparedStatement borrarEntrenador = conexion.prepareStatement("DELETE FROM entrenador WHERE id = ?");
            borrarEntrenador.setInt(1, id);
            if (borrarEntrenador.executeUpdate() == 0) {
                throw new SQLException("No existe el entrenador " + id);   // → catch → rollback
            }
            borrarEntrenador.close();

            conexion.commit();
            return jugadoresBorrados;
        } catch (SQLException e) {
            try { conexion.rollback(); } catch (SQLException ex) { }
            System.out.println("Operación cancelada: " + e.getMessage());
            return -1;
        } finally {
            try { conexion.setAutoCommit(true); } catch (SQLException ex) { }
        }
    }
}
