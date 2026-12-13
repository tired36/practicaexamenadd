import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

// DAO: todas las consultas SQL de la tabla JUGADOR están aquí
//
// ★ = código NUEVO del ejercicio (opción 7). Busca "★" para encontrarlo.
// Lo demás es igual que en T4/practica4.
public class JugadorDAO {

    private Connection conexion;

    public JugadorDAO(Connection conexion) {
        this.conexion = conexion;
    }

    // CREATE: inserta un jugador nuevo
    public void insertar(Jugador jugador) {
        String sql = "INSERT INTO jugador (nombre, posicion, herido, entrenador_id) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setString(1, jugador.getNombre());
            statement.setString(2, jugador.getPosicion());
            statement.setBoolean(3, jugador.isHerido());

            // Si no tiene entrenador guardamos NULL
            if (jugador.getEntrenadorId() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setInt(4, jugador.getEntrenadorId());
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
                        resultado.getBoolean("herido"),
                        entrenadorId);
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

    // =====================================================================
    // ★ NUEVO · PASO 2 de la receta: los métodos del DAO
    // =====================================================================
    // Antes de escribir nada aquí, el SQL se ha probado en DBeaver (PASO 1):
    //     SELECT * FROM jugador WHERE entrenador_id = 2 AND herido = TRUE;
    //     DELETE FROM jugador   WHERE entrenador_id = 2 AND herido = TRUE;
    // Cuando funciona en DBeaver, se copia aquí y los valores (el 2) se cambian por "?".
    //
    // TRUCO: no escribas el método de cero. Busca uno PARECIDO en este DAO,
    // cópialo y cambia solo lo que haga falta:
    //   - listarHeridosDeEntrenador = copia de listarPorEntrenador + "AND herido = TRUE"
    //   - retirarHeridos            = copia de eliminar + otro WHERE + devuelve int
    // =====================================================================

    // ★ READ con DOS condiciones: los jugadores heridos de un entrenador.
    // Se usa en Main para ENSEÑAR a quién se va a borrar antes de borrarlo.
    public ArrayList<Jugador> listarHeridosDeEntrenador(int entrenadorId) {
        // (1) El SQL. Solo hay UN "?" porque "herido = TRUE" es fijo:
        //     no depende de lo que escriba el usuario.
        String sql = "SELECT * FROM jugador WHERE entrenador_id = ? AND herido = TRUE ORDER BY id";

        // (2) La lista se crea FUERA del try: así, si hay un error, devolvemos
        //     una lista vacía y no null (y en Main no peta el isEmpty()).
        ArrayList<Jugador> heridos = new ArrayList<>();
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);

            // (3) Rellenamos los "?" en orden. El primero es el 1, no el 0.
            statement.setInt(1, entrenadorId);

            // (4) Es un SELECT, así que usamos executeQuery(), que devuelve un ResultSet (filas).
            ResultSet resultado = statement.executeQuery();

            // (5) Cada vuelta del while es UNA fila convertida en UN objeto Jugador.
            //     Los nombres de getInt("...") son los de las COLUMNAS de la tabla,
            //     no los de los atributos de Java (entrenador_id, no entrenadorId).
            while (resultado.next()) {
                Jugador jugador = new Jugador(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        resultado.getString("posicion"),
                        resultado.getBoolean("herido"),
                        entrenadorId);
                heridos.add(jugador);
            }
            statement.close();
        } catch (SQLException e) {
            System.out.println("Error al listar los heridos: " + e.getMessage());
        }
        return heridos;
    }

    // ★ DELETE de VARIAS filas a la vez: borra los heridos de un entrenador.
    //
    // OJO: aquí devolvemos un int y no un boolean, como en eliminar().
    //   - eliminar(id) borra 0 o 1 fila, así que con "sí/no" (boolean) basta.
    //   - retirarHeridos puede borrar 0, 1, 2, 3... y el enunciado pide decir CUÁNTOS.
    // executeUpdate() ya nos da ese número: lo devolvemos tal cual.
    public int retirarHeridos(int entrenadorId) {
        String sql = "DELETE FROM jugador WHERE entrenador_id = ? AND herido = TRUE";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setInt(1, entrenadorId);

            // INSERT / UPDATE / DELETE usan executeUpdate(): devuelve cuántas filas ha cambiado.
            int filas = statement.executeUpdate();
            statement.close();
            return filas;
        } catch (SQLException e) {
            System.out.println("Error al retirar a los heridos: " + e.getMessage());
            return 0;   // si falla, no se ha borrado ninguno
        }
    }

    // =====================================================================
    // ★ NUEVO · Opción 8 · UPDATE con DOS "?": cambiar la posición de un jugador
    // =====================================================================
    // SQL probado en DBeaver:  UPDATE jugador SET posicion = 'Blitzer' WHERE id = 1;
    // Es una COPIA de lesionar() cambiando los 4 huecos de la fórmula:
    //   ① parámetros: ahora recibe DOS cosas (id y nuevaPosicion)
    //   ② el SQL
    //   ③ dos set, en el ORDEN DE LOS "?" del SQL (no en el de los parámetros):
    //        1º ? (SET posicion) → texto  → setString(1, ...)
    //        2º ? (WHERE id)     → número → setInt(2, ...)
    //   ④ return filas > 0: un UPDATE por id cambia 0 o 1 fila → boolean
    public boolean cambiarPosicion(int id, String nuevaPosicion) {
        String sql = "UPDATE jugador SET posicion = ? WHERE id = ?";
        try {
            PreparedStatement statement = conexion.prepareStatement(sql);
            statement.setString(1, nuevaPosicion);
            statement.setInt(2, id);
            int filas = statement.executeUpdate();
            statement.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al cambiar la posición: " + e.getMessage());
            return false;
        }
    }
}
