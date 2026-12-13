import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

// DAO: todas las consultas SQL de la tabla JUGADOR están aquí
// ✅ RESUELTO: J1 (curar), J2 (heridos con entrenador), J4 (buscar por nombre),
//    J5 (cambiar de entrenador) y J6 (dorsal en insertar y en las lecturas)
public class JugadorDAO {

    private Connection conexion;

    public JugadorDAO(Connection conexion) {
        this.conexion = conexion;
    }

    // CREATE: inserta un jugador nuevo
    // ✅ J6 (sitio 4): el dorsal es un ? NUEVO en medio → TODOS los de detrás cambian de número
    public void insertar(Jugador jugador) {
        String sql = "INSERT INTO jugador (nombre, posicion, dorsal, herido, entrenador_id) VALUES (?, ?, ?, ?, ?)";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setString(1, jugador.getNombre());
            statement.setString(2, jugador.getPosicion());
            statement.setInt(3, jugador.getDorsal());          // J6
            statement.setBoolean(4, jugador.isHerido());        // antes era el 3

            // Si no tiene entrenador guardamos NULL (antes era el 4, ahora el 5)
            if (jugador.getEntrenadorId() == null) {
                statement.setNull(5, Types.INTEGER);
            } else {
                statement.setInt(5, jugador.getEntrenadorId());
            }

            statement.executeUpdate();
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al insertar el jugador: " + e.getMessage());
        }
    }

    // DELETE: borra un jugador por su id. Devuelve true si se borró alguno
    public boolean eliminar(int id) {
        String sql = "DELETE FROM jugador WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, id);
            int filas = statement.executeUpdate();
            statement.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar el jugador: " + e.getMessage());
            return false;
        }
    }

    // READ: devuelve los jugadores de un entrenador
    public ArrayList<Jugador> listarPorEntrenador(int entrenadorId) {
        String sql = "SELECT * FROM jugador WHERE entrenador_id = ? ORDER BY id";
        ArrayList<Jugador> jugadores = new ArrayList<>();
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, entrenadorId);
            ResultSet resultado = statement.executeQuery();

            while (resultado.next()) {
                Jugador jugador = new Jugador(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        resultado.getString("posicion"),
                        resultado.getInt("dorsal"),          // ✅ J6 (sitio 5): leer la columna nueva
                        resultado.getBoolean("herido"),
                        entrenadorId);                       // aquí todos tienen el mismo: uso el parámetro
                jugadores.add(jugador);
            }
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al listar los jugadores: " + e.getMessage());
        }
        return jugadores;
    }

    // UPDATE: marca a un jugador como herido. Devuelve true si existía
    public boolean lesionar(int id) {
        String sql = "UPDATE jugador SET herido = TRUE WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, id);
            int filas = statement.executeUpdate();
            statement.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al lesionar al jugador: " + e.getMessage());
            return false;
        }
    }

    // ✅ J1 · UPDATE: cura a un jugador (herido = FALSE). Es lesionar() cambiando TRUE por FALSE.
    // filas > 0: un UPDATE con un id que no existe NO da error, cambia 0 filas → así sé si existía.
    public boolean curar(int id) {
        String sql = "UPDATE jugador SET herido = FALSE WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, id);
            int filas = statement.executeUpdate();
            statement.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al curar al jugador: " + e.getMessage());
            return false;
        }
    }

    // ✅ J2 · SELECT con LEFT JOIN: los heridos con el nombre de su entrenador.
    //  - LEFT JOIN y no JOIN: con JOIN, los heridos SIN entrenador desaparecerían.
    //  - "e.nombre AS entrenador": si no, habría dos columnas "nombre" y no podría elegir.
    //  - Como mezcla dos tablas, devuelvo ArrayList<String> (ya montado para mostrar).
    public ArrayList<String> listarHeridosConEntrenador() {
        String sql = "SELECT j.nombre, j.posicion, e.nombre AS entrenador"
                + " FROM jugador j LEFT JOIN entrenador e ON j.entrenador_id = e.id"
                + " WHERE j.herido = TRUE"
                + " ORDER BY j.nombre";                  // ← ojo al espacio al principio de cada trozo
        ArrayList<String> lista = new ArrayList<>();
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                String entrenador = rs.getString("entrenador");   // getString de un NULL → null
                lista.add(rs.getString("nombre") + " (" + rs.getString("posicion") + ") - "
                        + (entrenador == null ? "sin entrenador" : "entrenador: " + entrenador));
            }
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al listar los heridos: " + e.getMessage());
        }
        return lista;
    }

    // ✅ J4 · Buscar por parte del nombre sin mirar mayúsculas: "ans" encuentra "Hans Müller".
    //  - ILIKE = LIKE sin distinguir mayúsculas. Los % van en el VALOR, no dentro del SQL:
    //    si escribes '%?%', el ? queda entre comillas y ya no es un hueco.
    //  - Aquí cada jugador puede tener un entrenador distinto (o NULL) → lo leo de cada fila con
    //    getObject(..., Integer.class), que devuelve null de verdad (getInt devolvería 0).
    public ArrayList<Jugador> buscarPorNombre(String texto) {
        String sql = "SELECT * FROM jugador WHERE nombre ILIKE ? ORDER BY nombre";
        ArrayList<Jugador> jugadores = new ArrayList<>();
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setString(1, "%" + texto + "%");
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                jugadores.add(new Jugador(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("posicion"),
                        rs.getInt("dorsal"),
                        rs.getBoolean("herido"),
                        rs.getObject("entrenador_id", Integer.class)));
            }
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al buscar jugadores: " + e.getMessage());
        }
        return jugadores;
    }

    // ✅ J5 · Fichaje: cambiar de entrenador.
    // ¡Orden de los ?! En el SQL el 1º es el SET (entrenador) y el 2º el WHERE (jugador),
    // aunque los parámetros del método vengan al revés.
    public boolean cambiarEntrenador(int idJugador, int idEntrenador) {
        String sql = "UPDATE jugador SET entrenador_id = ? WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, idEntrenador);     // 1er ? → el SET
            statement.setInt(2, idJugador);        // 2º ?  → el WHERE
            int filas = statement.executeUpdate();
            statement.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error en el fichaje: " + e.getMessage());
            return false;
        }
    }

    // ✅ V1 (TUTORIAL) · Retirar a los heridos de TODA la liga.
    // Es retirarHeridos(entrenadorId) del tutorial quitando "entrenador_id = ? AND" y el setInt.
    // Devuelve int (cuántos) y no boolean: un DELETE así puede borrar 0, 1, 2, 3... filas.
    public int retirarHeridosDeLaLiga() {
        String sql = "DELETE FROM jugador WHERE herido = TRUE";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);   // sin ? → ningún set
            int filas = statement.executeUpdate();
            statement.close();
            return filas;
        } catch (SQLException e) {
            System.out.println("Error al retirar a los heridos: " + e.getMessage());
            return 0;
        }
    }

    // ✅ V2 (TUTORIAL) · Curar a todos los heridos de un equipo → int: cuántos ha curado
    public int curarHeridosDeEquipo(int entrenadorId) {
        String sql = "UPDATE jugador SET herido = FALSE WHERE entrenador_id = ? AND herido = TRUE";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, entrenadorId);
            int filas = statement.executeUpdate();
            statement.close();
            return filas;
        } catch (SQLException e) {
            System.out.println("Error al curar a los heridos: " + e.getMessage());
            return 0;
        }
    }
}
