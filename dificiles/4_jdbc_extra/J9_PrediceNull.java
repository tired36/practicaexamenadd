/*
 * =====================================================================
 *  DIFÍCILES · J9 — Predice qué pasa al borrar un entrenador
 *  Nivel: ★★☆
 * =====================================================================
 *
 *  Este programa YA ESTÁ ESCRITO. Antes de ejecutarlo, responde en un papel
 *  (con los datos de bloodbowl.sql):
 *
 *    a) Si borras el entrenador 1 (tiene jugadores y la FK es ON DELETE SET NULL),
 *       ¿qué pasa con sus jugadores?
 *    b) ¿Cuántos jugadores salen con  WHERE entrenador_id = 1  después de borrarlo?
 *    c) ¿Y con  WHERE entrenador_id = NULL ?  ¿Y con  WHERE entrenador_id IS NULL ?
 *    d) Para un jugador sin entrenador, ¿qué devuelve rs.getInt("entrenador_id")?
 *       ¿Y rs.getObject("entrenador_id", Integer.class)?
 *    e) Si la FK NO tuviera ON DELETE SET NULL, ¿qué pasaría al borrar?
 *
 *  Después ejecútalo y comprueba.
 *
 *  ¿Y SE ME BORRA EL ENTRENADOR DE VERDAD? NO.
 *  Todo va dentro de una TRANSACCIÓN que al final hace rollback(): borra,
 *  mira qué ha pasado, y deshace. Tu base de datos queda igual que estaba.
 *  (Así de paso ves para qué sirve una transacción.)
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/dificiles/4_jdbc_extra/J9_PrediceNull.java
 * =====================================================================
 */

import java.sql.*;

public class J9_PrediceNull {

    static final String URL = "jdbc:postgresql://localhost:5433/bloodbowl";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";

    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {

            con.setAutoCommit(false);   // empieza la transacción: nada es definitivo
            try {
                System.out.println("ANTES  → jugadores con entrenador_id = 1: " + contar(con, "entrenador_id = 1"));

                try (PreparedStatement ps = con.prepareStatement("DELETE FROM entrenador WHERE id = ?")) {
                    ps.setInt(1, 1);
                    System.out.println("Borro el entrenador 1 → filas borradas: " + ps.executeUpdate());
                }

                System.out.println("\n(b) entrenador_id = 1     → " + contar(con, "entrenador_id = 1"));
                System.out.println("(c) entrenador_id = NULL  → " + contar(con, "entrenador_id = NULL"));
                System.out.println("(c) entrenador_id IS NULL → " + contar(con, "entrenador_id IS NULL"));

                System.out.println("\n(d) Jugadores sin entrenador, leídos de dos formas:");
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT nombre, entrenador_id FROM jugador WHERE entrenador_id IS NULL");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        System.out.println("   " + rs.getString("nombre")
                                + " → getInt: " + rs.getInt("entrenador_id")
                                + " | getObject: " + rs.getObject("entrenador_id", Integer.class));
                    }
                }
            } finally {
                con.rollback();             // DESHACE todo lo de arriba
                con.setAutoCommit(true);
                System.out.println("\nRollback hecho: el entrenador 1 vuelve a estar como estaba.");
                System.out.println("DESPUÉS → jugadores con entrenador_id = 1: " + contar(con, "entrenador_id = 1"));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Cuenta los jugadores que cumplen una condición (solo la usamos con condiciones fijas nuestras)
    static int contar(Connection con, String condicion) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM jugador WHERE " + condicion)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}

/* =====================================================================
 *                       ⬇️  RESPUESTAS  ⬇️
 * =====================================================================
 *
 *  a) Los jugadores NO se borran: se quedan con entrenador_id = NULL.
 *     Eso es exactamente lo que significa ON DELETE SET NULL.
 *
 *  b) 0. Ya ninguno tiene el 1.
 *     Consecuencia en Blood Bowl: la opción 4 ("jugadores de un entrenador")
 *     nunca los vuelve a enseñar. Están en la tabla, pero "huérfanos".
 *
 *  c) "= NULL" → 0. SIEMPRE 0, aunque haya jugadores con NULL. En SQL, NULL
 *     significa "desconocido", y comparar algo con un desconocido con = da
 *     "desconocido" (ni verdadero ni falso) → la fila no sale.
 *     No da error: por eso es tan traicionero.
 *     "IS NULL" → los que antes eran del entrenador 1 (más los que ya no tenían).
 *
 *  d) getInt → 0   (¡miente! convierte NULL en 0)
 *     getObject(..., Integer.class) → null   (la verdad)
 *     Por eso entrenadorId es Integer en la clase Jugador: un int no puede ser null.
 *     Si usas getInt, un jugador sin entrenador parecería "del entrenador 0".
 *
 *  e) El DELETE FALLA: "update or delete on table entrenador violates foreign
 *     key constraint". Sin ON DELETE, PostgreSQL no te deja dejar jugadores
 *     apuntando a un entrenador que no existe.
 *     Con ON DELETE CASCADE, en cambio, se borrarían también los jugadores.
 *
 *  SOBRE LA TRANSACCIÓN DE ESTE PROGRAMA
 *  setAutoCommit(false) → todo queda "pendiente".
 *  rollback() → se deshace todo lo pendiente.
 *  Si en vez de rollback() hubiera un commit(), el borrado sería real.
 *
 *  ¿POR QUÉ contar() CONCATENA SQL CON + Y NO USA "?"
 *  Porque las condiciones las escribo yo en el código, no vienen del usuario.
 *  Si vinieran del teclado, eso sería inyección SQL: ahí, siempre PreparedStatement con ?.
 */
