/*
 * =====================================================================
 *  6 · BLOOD BOWL — AÑADIR UNA FUNCIONALIDAD NUEVA (TUTORIAL)
 * =====================================================================
 *
 *  Esta carpeta es una COPIA de T4/practica4 con un ejercicio de examen
 *  YA RESUELTO. Este fichero solo tiene comentarios: no hace falta ejecutarlo.
 *
 *  Para ver la solución, busca "★" en:
 *    - JugadorDAO.java → los dos métodos SQL nuevos
 *    - Main.java       → la opción 7 del menú
 *
 *  CÓMO EJECUTARLO (desde ESTA carpeta, porque config.xml se busca aquí):
 *      cd practica_examen/dificiles/6_bloodbowl_nueva_funcionalidad
 *      javac -encoding UTF-8 -d out *.java
 *      java -cp "out;../../../T4/practica4/lib/postgresql-42.7.13.jar" Main
 *  (No uses el botón ▶ de VS Code: lo lanza desde otra carpeta.)
 *
 * =====================================================================
 *  EL ENUNCIADO (tal como te lo podrían poner)
 * =====================================================================
 *
 *  "Añade al menú la opción 7: Retirar a los jugadores heridos de un equipo.
 *   El programa pedirá el id de un entrenador, mostrará sus jugadores
 *   heridos y, tras pedir confirmación, los eliminará de la base de datos.
 *   Al terminar indicará cuántos jugadores se han retirado.
 *   Controla que el entrenador exista y que tenga heridos."
 *
 *  Inténtalo tú primero en 3_bloodbowl sin mirar la solución. Después compara.
 *
 * =====================================================================
 *  PASO 0 · LEER EL ENUNCIADO Y SUBRAYAR (2 minutos que ahorran 20)
 * =====================================================================
 *
 *  Subraya los VERBOS. Cada verbo es un trozo de código:
 *
 *    "pedirá el id"           → leerEntero(...)                    (Main)
 *    "mostrará sus heridos"   → SELECT ... + for/println           (DAO + Main)
 *    "tras pedir confirmación"→ leerTexto("(s/n)")                 (Main)
 *    "los eliminará"          → DELETE ...                         (DAO)
 *    "indicará cuántos"       → el DAO tiene que devolver un int   (DAO)
 *    "controla que exista"    → entrenadorDAO.existe(...)          (ya existía)
 *    "y que tenga heridos"    → if (lista.isEmpty())               (Main)
 *
 *  Y ahora la pregunta clave: ¿qué TABLA toco? → jugador. Así que el SQL va en JugadorDAO.
 *  (Si tocara entrenador → EntrenadorDAO. Si toca las dos (JOIN) → en la de la tabla
 *   que estás LISTANDO: si listas jugadores, va en JugadorDAO.)
 *
 * =====================================================================
 *  LA RECETA (sirve para CUALQUIER opción nueva). Se hace de ABAJO a ARRIBA.
 * =====================================================================
 *
 *    BBDD  ──►  DAO  ──►  Main (método)  ──►  Menú (println + case)
 *    paso 1     paso 2    paso 3              paso 4
 *
 *  ¿Por qué de abajo arriba? Porque cada paso USA el anterior. Si empiezas
 *  por el menú, no puedes probar nada hasta el final. Si empiezas por el SQL,
 *  cada paso lo puedes comprobar según lo terminas.
 *
 *  ── PASO 1 · SQL en DBeaver ──────────────────────────────────────────
 *    Escríbelo con valores de verdad y ejecútalo:
 *        SELECT * FROM jugador WHERE entrenador_id = 2 AND herido = TRUE;
 *    ¿Sale lo que esperas? Entonces el SQL está bien.
 *    Si en DBeaver no funciona, en Java TAMPOCO va a funcionar.
 *    Los DELETE/UPDATE pruébalos primero como SELECT con el MISMO WHERE:
 *    así ves qué filas vas a tocar antes de tocarlas.
 *
 *  ── PASO 2 · Método en el DAO ─────────────────────────────────────────
 *    a) Copia el método MÁS PARECIDO que ya tengas (no empieces de cero).
 *    b) Pega tu SQL y cambia cada valor por "?".
 *    c) Un setInt/setString/setBoolean por cada "?" (empiezan en 1).
 *    d) Elige qué devuelve con esta tabla:
 *
 *       Qué hace el SQL                      Método JDBC        Devuelve
 *       ─────────────────────────────────    ───────────────    ─────────────────────────
 *       Cambia 1 fila (UPDATE/DELETE por id) executeUpdate()    boolean  → return filas > 0;
 *       Cambia VARIAS y piden "cuántas"      executeUpdate()    int      → return filas;
 *       INSERT                               executeUpdate()    void (o boolean)
 *       SELECT de varias filas               executeQuery()     ArrayList<Clase>  (while)
 *       SELECT de una fila (por id)          executeQuery()     Clase o null      (if)
 *       SELECT COUNT/SUM/AVG/MAX             executeQuery()     int / double      (if)
 *       ¿Existe?                             executeQuery()     boolean → return rs.next();
 *
 *  ── PASO 3 · Método en Main ───────────────────────────────────────────
 *    Esqueleto: PEDIR → VALIDAR → CONSULTAR → MOSTRAR → CAMBIAR → INFORMAR.
 *    Cada validación que falla: println + return.
 *    Main NUNCA tiene SQL, y el DAO NUNCA tiene Scanner ni println de menú.
 *
 *  ── PASO 4 · Menú ─────────────────────────────────────────────────────
 *    Una línea en mostrarMenu() + "case 7: metodo(); break;" en el switch.
 *    Las dos cosas siempre juntas.
 *
 *  ── PASO 5 · Probar (lo que casi nadie hace y quita puntos) ───────────
 *    Prueba el caso BUENO y TODOS los casos malos que hayas controlado.
 *    Para este ejercicio, con los datos de bloodbowl.sql:
 *      1. Opción 5 → lesiona al 3 (Grashnak) y al 4 (Urgok), los dos del entrenador 2.
 *      2. Opción 7 → entrenador 99 → "No existe ningún entrenador con ese id."
 *      3. Opción 7 → entrenador 1  → "Este entrenador no tiene jugadores heridos."
 *      4. Opción 7 → entrenador 2  → salen los 2 heridos → responde "n" → "cancelada".
 *      5. Opción 7 → entrenador 2  → responde "s" → "Se han retirado 2 jugadores..."
 *      6. Opción 4 → entrenador 2  → solo queda Thorin Ratchet.
 *
 * =====================================================================
 *  PLANTILLAS · si te piden OTRA cosa, copia la que se parezca
 * =====================================================================
 *  Todas van dentro del DAO, con el try/catch de siempre:
 *
 *      try {
 *          PreparedStatement statement = conexion.prepareStatement(sql);
 *          ...lo de cada plantilla...
 *          statement.close();
 *      } catch (SQLException e) {
 *          System.out.println("Error al ...: " + e.getMessage());
 *      }
 *
 *  ── A) UPDATE de un campo (curar, cambiar raza, cambiar posición...) ──
 *      String sql = "UPDATE jugador SET herido = FALSE WHERE id = ?";
 *      statement.setInt(1, id);
 *      return statement.executeUpdate() > 0;                    // boolean
 *
 *    Con dos "?" (cambiar la posición de un jugador):
 *      String sql = "UPDATE jugador SET posicion = ? WHERE id = ?";
 *      statement.setString(1, nuevaPosicion);    // el 1º "?" es el de SET
 *      statement.setInt(2, id);                  // el 2º "?" es el de WHERE
 *
 *    Sumar a un número (como jugarPartido):
 *      String sql = "UPDATE entrenador SET n_partidos = n_partidos + 1 WHERE id = ?";
 *
 *  ── B) DELETE con condición (este ejercicio) ─────────────────────────
 *      String sql = "DELETE FROM jugador WHERE entrenador_id = ? AND herido = TRUE";
 *      statement.setInt(1, entrenadorId);
 *      return statement.executeUpdate();                        // int: cuántos
 *
 *  ── C) SELECT de una lista con filtro ────────────────────────────────
 *      String sql = "SELECT * FROM jugador WHERE posicion = ? ORDER BY nombre";
 *      statement.setString(1, posicion);
 *      ResultSet rs = statement.executeQuery();
 *      while (rs.next()) {
 *          lista.add(new Jugador(rs.getInt("id"), rs.getString("nombre"),
 *                  rs.getString("posicion"), rs.getBoolean("herido"),
 *                  (Integer) rs.getObject("entrenador_id")));   // puede ser NULL
 *      }
 *      return lista;
 *
 *  ── D) Buscar por texto que CONTENGA algo (LIKE) ─────────────────────
 *      String sql = "SELECT * FROM jugador WHERE LOWER(nombre) LIKE ?";
 *      statement.setString(1, "%" + texto.toLowerCase() + "%");   // los % van en Java, NO en el SQL
 *
 *  ── E) Un solo número (COUNT, SUM, AVG, MAX) ─────────────────────────
 *      String sql = "SELECT COUNT(*) AS total FROM jugador WHERE herido = TRUE";
 *      ResultSet rs = statement.executeQuery();
 *      int total = 0;
 *      if (rs.next()) {                 // "if", no "while": solo hay UNA fila
 *          total = rs.getInt("total");  // "total" es el alias del AS
 *      }
 *      return total;
 *
 *  ── F) Agrupar (un número POR entrenador) → GROUP BY + JOIN ──────────
 *      String sql = "SELECT e.nombre, COUNT(j.id) AS total"
 *                 + " FROM entrenador e LEFT JOIN jugador j ON j.entrenador_id = e.id"
 *                 + " GROUP BY e.id, e.nombre ORDER BY total DESC";
 *      while (rs.next()) {
 *          System.out.println(rs.getString("nombre") + ": " + rs.getInt("total"));
 *      }
 *    (Aquí, como mezcla columnas de dos tablas y no es un Jugador ni un Entrenador,
 *     es aceptable imprimir en el propio DAO o devolver un ArrayList<String>.)
 *
 *  ── G) Jugadores SIN entrenador (NULL) ───────────────────────────────
 *      String sql = "SELECT * FROM jugador WHERE entrenador_id IS NULL";
 *    ⚠ Con NULL se usa "IS NULL", nunca "= NULL" (no da error, pero no saca nada).
 *
 *  ── H) Un objeto por id (o null si no existe) ────────────────────────
 *      String sql = "SELECT * FROM entrenador WHERE id = ?";
 *      if (rs.next()) {
 *          return new Entrenador(rs.getInt("id"), rs.getString("nombre"),
 *                  rs.getString("raza"), rs.getInt("n_partidos"));
 *      }
 *      return null;          // en Main: if (entrenador == null) { "no existe"; return; }
 *
 * =====================================================================
 *  VARIACIONES DE ESTE MISMO EJERCICIO (para practicar la receta)
 * =====================================================================
 *  Hazlas en 3_bloodbowl. Fíjate en lo POCO que cambia cada una:
 *
 *   V1 · "Retirar a los heridos de TODA la liga"
 *        → quita "entrenador_id = ? AND" del SQL, quita el setInt y no pidas id.
 *
 *   V2 · "Curar a todos los heridos de un equipo"
 *        → el mismo método de Main, pero en el DAO:
 *          UPDATE jugador SET herido = FALSE WHERE entrenador_id = ? AND herido = TRUE
 *
 *   V3 · "Mostrar cuántos heridos tiene cada equipo"
 *        → plantilla F con "WHERE j.herido = TRUE" o con COUNT(CASE WHEN ...).
 *
 *   V4 · "Retirar a un entrenador con todos sus jugadores"
 *        → ⚠ trampa: con ON DELETE SET NULL, borrar el entrenador NO borra
 *          a sus jugadores. Hay que hacer DOS DELETE y en este ORDEN:
 *          primero  DELETE FROM jugador WHERE entrenador_id = ?
 *          después  DELETE FROM entrenador WHERE id = ?
 *          (Para nota: dentro de una transacción, con setAutoCommit(false) + commit/rollback.)
 *
 *   V5 · "Cambiar la raza de un entrenador"
 *        → plantilla A con dos "?". Valida con existe() antes.
 *
 * =====================================================================
 *  LAS TRAMPAS QUE MÁS PUNTOS QUITAN
 * =====================================================================
 *   ✗ executeQuery() con un UPDATE/DELETE (o executeUpdate() con un SELECT) → excepción.
 *   ✗ Contar los "?" desde 0 → setInt(0, ...) da error. Empiezan en 1.
 *   ✗ Poner los valores pegados al SQL: "... WHERE id = " + id → inyección SQL. Usa "?".
 *   ✗ getInt("entrenadorId") → la columna se llama entrenador_id (nombre de la TABLA).
 *   ✗ "while" para un COUNT, o "if" para una lista.
 *   ✗ Olvidar statement.close().
 *   ✗ SQL en Main o Scanner en el DAO → mezcla las capas.
 *   ✗ Añadir el case y no la línea del menú (o al revés).
 *   ✗ "= NULL" en vez de "IS NULL".
 *   ✗ Ejecutar desde otra carpeta → no encuentra config.xml.
 */
public class TUTORIAL {
}
