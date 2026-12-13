/*
 * =====================================================================
 *  DIFÍCILES · J8 — Encuentra los 6 fallos
 *  Nivel: ★★★
 * =====================================================================
 *
 *  Un compañero ha escrito este método para devolver los jugadores SANOS
 *  de un entrenador. Tiene 6 FALLOS: unos no compilan, otros compilan pero
 *  fallan al ejecutar, y otros "funcionan" pero dan un resultado mal.
 *
 *      public ArrayList<Jugador> sanosDe(int entrenadorId) {
 *          String sql = "SELECT * FROM jugador" + "WHERE entrenador_id = ? AND herido = FALSE";
 *          ArrayList<Jugador> lista = new ArrayList<>();
 *          try {
 *              PreparedStatement st = conexion.prepareStatement(sql);
 *              ResultSet rs = st.executeUpdate();
 *              if (rs.next()) {
 *                  lista.add(new Jugador(rs.getInt("id"), rs.getString("name"),
 *                                        rs.getString("posicion"), rs.getBoolean("herido"), entrenadorId));
 *              }
 *              st.close();
 *          } catch (SQLException e) {
 *              System.out.println("Error: " + e.getMessage());
 *          }
 *      }
 *
 *  1. SIN EJECUTAR NADA, apunta los 6 fallos en un papel.
 *  2. Escribe la versión correcta en el método sanosDe() de abajo
 *     (ahora mismo devuelve una lista vacía para que el fichero compile).
 *  3. Ejecútalo: con los datos de bloodbowl.sql, el entrenador 1 debería
 *     tener varios jugadores sanos. Si solo te sale UNO, te falta un fallo.
 *
 *  Necesita la base "bloodbowl" (la de T4) con PostgreSQL arrancado.
 *  Cambia URL/USUARIO/PASSWORD si los tuyos son otros.
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/dificiles/4_jdbc_extra/J8_EncuentraFallos.java
 * =====================================================================
 */

import java.sql.*;
import java.util.ArrayList;

public class J8_EncuentraFallos {

    static final String URL = "jdbc:postgresql://localhost:5433/bloodbowl";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";

    static Connection conexion;

    public static void main(String[] args) {
        try (Connection c = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {
            conexion = c;
            ArrayList<Jugador> sanos = sanosDe(1);
            System.out.println("Jugadores sanos del entrenador 1: " + sanos.size());
            for (Jugador j : sanos) System.out.println("  " + j);
        } catch (SQLException e) {
            System.out.println("No se pudo conectar: " + e.getMessage());
        }
    }

    // ✅ RESUELTO: versión CORRECTA. Cada comentario dice qué fallo arregla (lista completa abajo).
    static ArrayList<Jugador> sanosDe(int entrenadorId) {
        // Fallo 1 arreglado: todo en un String (o con espacio entre trozos). Antes: "jugador" + "WHERE" → "jugadorWHERE"
        String sql = "SELECT * FROM jugador WHERE entrenador_id = ? AND herido = FALSE";
        ArrayList<Jugador> lista = new ArrayList<>();            // fuera del try, para poder devolverla
        try {
            PreparedStatement st = conexion.prepareStatement(sql);
            st.setInt(1, entrenadorId);                          // Fallo 2 arreglado: un set por cada ?
            ResultSet rs = st.executeQuery();                    // Fallo 3 arreglado: SELECT → executeQuery
            while (rs.next()) {                                  // Fallo 4 arreglado: while (if solo cogía el primero)
                lista.add(new Jugador(rs.getInt("id"),
                        rs.getString("nombre"),                  // Fallo 5 arreglado: la columna es "nombre", no "name"
                        rs.getString("posicion"), rs.getBoolean("herido"), entrenadorId));
            }
            st.close();
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return lista;                                            // Fallo 6 arreglado: faltaba el return
    }

    // Versión reducida de la clase Jugador de Blood Bowl
    static class Jugador {
        int id;
        String nombre, posicion;
        boolean herido;
        Integer entrenadorId;

        Jugador(int id, String nombre, String posicion, boolean herido, Integer entrenadorId) {
            this.id = id;
            this.nombre = nombre;
            this.posicion = posicion;
            this.herido = herido;
            this.entrenadorId = entrenadorId;
        }

        @Override
        public String toString() {
            return "[" + id + "] " + nombre + " | " + posicion + " | " + (herido ? "HERIDO" : "sano");
        }
    }
}

/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
 *  LOS 6 FALLOS
 *  1. "SELECT * FROM jugador" + "WHERE ..." → sin espacio: "jugadorWHERE".
 *     Error de SQL al ejecutar.
 *  2. Falta  st.setInt(1, entrenadorId);  → "No value specified for parameter 1".
 *  3. executeUpdate() en un SELECT → NO COMPILA (devuelve int, no ResultSet).
 *     Es executeQuery().
 *  4. if (rs.next()) → solo coge el PRIMERO. Para una lista: while.
 *     ⚠️ El más traicionero: compila, no da error, y parece que funciona.
 *  5. rs.getString("name") → la columna se llama "nombre". Error al ejecutar.
 *  6. Falta  return lista;  → "missing return statement". NO COMPILA.
 *
 *  CORREGIDO
 *
 *      static ArrayList<Jugador> sanosDe(int entrenadorId) {
 *          String sql = "SELECT * FROM jugador WHERE entrenador_id = ? AND herido = FALSE";
 *          ArrayList<Jugador> lista = new ArrayList<>();
 *          try {
 *              PreparedStatement st = conexion.prepareStatement(sql);
 *              st.setInt(1, entrenadorId);
 *              ResultSet rs = st.executeQuery();
 *              while (rs.next()) {
 *                  lista.add(new Jugador(rs.getInt("id"), rs.getString("nombre"),
 *                          rs.getString("posicion"), rs.getBoolean("herido"), entrenadorId));
 *              }
 *              st.close();
 *          } catch (SQLException e) {
 *              System.out.println("Error: " + e.getMessage());
 *          }
 *          return lista;
 *      }
 *
 *  CÓMO DETECTAR CADA TIPO EN EL EXAMEN
 *  - No compila (3, 6) → VS Code lo marca en rojo. Fácil.
 *  - Falla al ejecutar (1, 2, 5) → sale PSQLException con un mensaje que te
 *    dice cuál: lee la primera línea del error.
 *  - Resultado mal sin error (4) → solo lo ves PROBANDO y comparando con lo
 *    que hay en la base (en DBeaver: SELECT * FROM jugador WHERE entrenador_id = 1).
 */
