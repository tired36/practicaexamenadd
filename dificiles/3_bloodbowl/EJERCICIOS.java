/*
 * =====================================================================
 *  EJERCICIOS DIFÍCILES · 3 — MODIFICAR BLOOD BOWL (JDBC)
 * =====================================================================
 *
 *  Esta carpeta es una COPIA de T4/practica4 (el original no se toca).
 *  Aquí haces lo que te van a pedir en el examen: meterte en un proyecto
 *  que ya funciona y AÑADIRLE cosas.
 *
 *  Este fichero NO tiene código: es el "enunciado del profesor".
 *  El código lo escribes en Main.java, JugadorDAO.java, EntrenadorDAO.java,
 *  Jugador.java y ConexionBD.java. Parte de averiguar DÓNDE va cada cosa
 *  es el ejercicio: para eso está la teoría de abajo.
 *
 *  ANTES: PostgreSQL arrancado, base "bloodbowl" creada y bloodbowl.sql
 *  ejecutado. Revisa usuario/contraseña/puerto en config.xml.
 *
 *  EJECUTAR (desde ESTA carpeta, porque config.xml se busca aquí):
 *      cd practica_examen/dificiles/3_bloodbowl
 *      javac -encoding UTF-8 -d out *.java
 *      java -cp "out;../../../T4/practica4/lib/postgresql-42.7.13.jar" Main
 *
 *  ✅ HECHO (encargado en clase) — y además J1–J7 y V1–V4 ya están resueltos en el código:
 *     Opción 12 · "Cambiar la raza de un entrenador" (la 9 ya es J3). Va en EntrenadorDAO.
 *     Es como la opción 8 resuelta en 6_bloodbowl_nueva_funcionalidad (cambiar
 *     posición), pero con la tabla entrenador. Hazla SIN mirar la solución,
 *     siguiendo la fórmula de 6_bloodbowl_nueva_funcionalidad/APUNTES.md.
 *
 * =====================================================================
 *  TEORÍA QUE NECESITAS
 * =====================================================================
 *
 *  ── 1. El viaje de un dato (entiende esto y entiendes todo el T4) ─────
 *
 *  Cuando eliges "5. Lesionar a un jugador":
 *
 *    Main.lesionarJugador()
 *       │  int id = leerEntero(...)                 1. el usuario escribe 7
 *       ▼
 *    jugadorDAO.lesionar(7)                         2. el menú NO sabe SQL: se lo pide al DAO
 *       │  sql = "UPDATE jugador SET herido = TRUE WHERE id = ?"
 *       │  statement.setInt(1, 7)                   3. el 7 rellena el ?
 *       │  int filas = statement.executeUpdate()    4. PostgreSQL cambia 1 fila (o 0 si no existe)
 *       │  return filas > 0                         5. el DAO lo traduce a true/false
 *       ▼
 *    Main: "ahora está herido" / "no existe"        6. el menú decide el mensaje
 *
 *  Y una consulta hace el viaje de vuelta con datos:
 *    PostgreSQL → ResultSet → while (rs.next()) → new Jugador(rs.getInt("id"), ...)
 *               → ArrayList<Jugador> → Main los imprime
 *
 *  Cada capa tiene UN trabajo:
 *    Jugador / Entrenador → una fila como objeto. Sin SQL.
 *    JugadorDAO / EntrenadorDAO → SQL y nada más. No pide datos ni hace menús.
 *    Main → pide datos, llama al DAO, muestra. Sin SQL.
 *
 *  ── 2. Receta para añadir CUALQUIER opción (4 pasos) ─────────────────
 *    1. SQL: pruébalo antes en DBeaver. Si ahí no va, en Java tampoco.
 *    2. DAO: un método con ese SQL.
 *         - si CAMBIA algo  → devuelve boolean  (return filas > 0;)
 *         - si CONSULTA     → devuelve objeto / ArrayList / número
 *    3. Main: un método que pide datos, llama al DAO y muestra.
 *    4. Menú: línea en mostrarMenu() + case en el switch.
 *
 *  ── 3. Las trampas ──────────────────────────────────────────────────
 *  a) executeUpdate() → INSERT/UPDATE/DELETE/CREATE/ALTER → devuelve int (filas)
 *     executeQuery()  → SELECT → devuelve ResultSet
 *  b) El cursor del ResultSet empieza ANTES de la primera fila.
 *     varias filas → while (rs.next())     una como mucho → if (rs.next())
 *  c) Los ? se numeran en el ORDEN DEL TEXTO, desde 1:
 *       "UPDATE jugador SET nombre = ?, posicion = ? WHERE id = ?"
 *                                   1             2            3   ← el id es el ÚLTIMO
 *     Si los cambias de orden no da error: MODIFICA OTRA FILA. Peligrosísimo.
 *  d) NULL:
 *     - guardar NULL: setNull(n, Types.INTEGER)     (setInt(n, null) no compila)
 *     - leer un número NULL: rs.getInt() devuelve 0 (¡miente!)
 *       → rs.getObject("entrenador_id", Integer.class) devuelve null de verdad
 *     - en SQL: IS NULL, nunca = NULL (no da error, simplemente no sale nada)
 *  e) Concatenar sin espacios: "SELECT * FROM jugador" + "WHERE id = ?"
 *     → "jugadorWHERE" → syntax error. Empieza cada trozo con un espacio.
 *  f) Con JOIN, si dos tablas tienen la misma columna (nombre), ponle ALIAS:
 *       SELECT j.nombre, e.nombre AS entrenador ...  → rs.getString("entrenador")
 *  g) CREATE TABLE IF NOT EXISTS NO añade columnas a una tabla que ya existe.
 *     Para eso: ALTER TABLE jugador ADD COLUMN IF NOT EXISTS ...
 *
 *  ── 4. SQL que más cuesta ───────────────────────────────────────────
 *    JOIN      → solo filas que casan en las dos tablas
 *    LEFT JOIN → TODAS las de la izquierda (la del FROM); las que no casan → NULL
 *
 *    SELECT e.nombre, COUNT(j.id) AS total
 *    FROM entrenador e LEFT JOIN jugador j ON j.entrenador_id = e.id
 *    GROUP BY e.id, e.nombre
 *
 *    - Regla GROUP BY: toda columna del SELECT que no esté dentro de
 *      COUNT/SUM/AVG/MAX/MIN tiene que ir en el GROUP BY.
 *    - COUNT(*) cuenta filas; COUNT(j.id) cuenta las que NO son NULL.
 *      Con LEFT JOIN, un entrenador sin jugadores tiene una fila con j.id NULL:
 *      COUNT(*) da 1 (mal), COUNT(j.id) da 0 (bien).
 *    - Texto parcial: WHERE nombre ILIKE ?   y   setString(1, "%" + texto + "%")
 *      (los % van en el VALOR, no dentro del SQL)
 *
 * =====================================================================
 *  LOS EJERCICIOS (hazlos en orden: cada uno es un poco más difícil)
 * =====================================================================
 *
 *  ── J1 · Opción 7: curar a un jugador ★☆☆ ────────────────────────────
 *  Pide un id y pone herido = FALSE. Si no existe, dilo.
 *  PISTA: copia lesionar() y cambia lo mínimo. Recuerda los 4 pasos.
 *
 *  ── J2 · Opción 8: heridos con el nombre de su entrenador ★★☆ ─────────
 *  "Karl Stein (Blitzer) - entrenador: Griff Oberwald"
 *  Los que no tienen entrenador: "... - sin entrenador".
 *  PISTAS: LEFT JOIN (¿por qué no JOIN?), alias para el nombre del
 *  entrenador, rs.getString de un NULL devuelve null. Como mezcla dos
 *  tablas, que el DAO devuelva ArrayList<String>.
 *
 *  ── J3 · Opción 9: nº de jugadores por entrenador ★★☆ ─────────────────
 *  Incluye a los entrenadores con 0 jugadores. De más a menos.
 *  PISTAS: entrenador a la IZQUIERDA del LEFT JOIN, COUNT(j.id), GROUP BY.
 *  Va en EntrenadorDAO.
 *
 *  ── J4 · Opción 10: buscar jugadores por nombre ★★☆ ───────────────────
 *  "ans" encuentra a "Hans Müller". Sin mirar mayúsculas.
 *  PISTAS: ILIKE + "%" en el valor. OJO al construir cada Jugador: en
 *  listarPorEntrenador() se pasa el parámetro entrenadorId porque todos
 *  tienen el mismo; aquí NO, hay que leerlo de cada fila (y puede ser NULL).
 *
 *  ── J5 · Opción 11: fichaje (cambiar de entrenador) ★★☆ ───────────────
 *  Pide id del jugador y del nuevo entrenador. Si el entrenador no existe,
 *  avísalo SIN intentar el UPDATE (ya tienes entrenadorDAO.existe()).
 *  PISTA: UPDATE jugador SET entrenador_id = ? WHERE id = ?  ← ¡orden de los ?!
 *  PIENSA: ¿qué pasaría si no compruebas existe()? (respuesta abajo)
 *
 *  ── J6 · Añadir la columna "dorsal" ★★★ ───────────────────────────────
 *  Cada jugador tiene un dorsal (int). Al añadir un jugador se pide, y al
 *  listar se ve:  [3] Karl Stein | #7 | Posición: Blitzer | sano
 *  Es la modificación más larga: hay que tocar 6 SITIOS. Intenta sacarlos tú:
 *    1. la tabla que ya existe        4. el INSERT del DAO
 *    2. el CREATE TABLE               5. la lectura del DAO
 *    3. la clase Jugador              6. el Main (pedirlo)
 *  TRUCO: cuando cambies el constructor de Jugador, VS Code marcará en rojo
 *  todos los sitios que lo usan. Úsalo como lista de tareas.
 *
 *  ── J7 · Jugar partido con transacción ★★★ ────────────────────────────
 *  jugarPartido() de Main hace dos sumarPartido() separados: si el segundo
 *  fallara, el primero ya estaría guardado. Haz en EntrenadorDAO un
 *  jugarPartido(local, visitante) con transacción: o los dos o ninguno.
 *  PISTAS:
 *    conexion.setAutoCommit(false)  → nada se guarda hasta commit()
 *    si un UPDATE devuelve 0 → throw new SQLException("...") para saltar al catch
 *    catch → conexion.rollback()     finally → conexion.setAutoCommit(true)
 *  Y cambia Main.jugarPartido() para que lo use.
 *
 * =====================================================================
 *                       ⬇️  SOLUCIONES  ⬇️
 * =====================================================================
 *
 *  ── J1 ────────────────────────────────────────────────────────────────
 *  JugadorDAO:
 *      public boolean curar(int id) {
 *          String sql = "UPDATE jugador SET herido = FALSE WHERE id = ?";
 *          try {
 *              PreparedStatement statement = conexion.prepareStatement(sql);
 *              statement.setInt(1, id);
 *              int filas = statement.executeUpdate();
 *              statement.close();
 *              return filas > 0;
 *          } catch (SQLException e) {
 *              System.out.println("Error al curar al jugador: " + e.getMessage());
 *              return false;
 *          }
 *      }
 *  Main → menú:   System.out.println("7. Curar a un jugador");
 *         switch: case 7: curarJugador(); break;
 *         método:
 *      private static void curarJugador() {
 *          int id = leerEntero("Id del jugador a curar: ");
 *          System.out.println(jugadorDAO.curar(id) ? "Jugador curado." : "No existe ningún jugador con ese id.");
 *      }
 *  Por qué filas > 0: un UPDATE con un id que no existe NO da error, cambia
 *  0 filas. Así sabes si existía sin hacer un SELECT antes.
 *
 *  ── J2 ────────────────────────────────────────────────────────────────
 *  JugadorDAO:
 *      public ArrayList<String> listarHeridosConEntrenador() {
 *          String sql = "SELECT j.nombre, j.posicion, e.nombre AS entrenador"
 *                     + " FROM jugador j LEFT JOIN entrenador e ON j.entrenador_id = e.id"
 *                     + " WHERE j.herido = TRUE"
 *                     + " ORDER BY j.nombre";
 *          ArrayList<String> lista = new ArrayList<>();
 *          try {
 *              PreparedStatement statement = conexion.prepareStatement(sql);
 *              ResultSet rs = statement.executeQuery();
 *              while (rs.next()) {
 *                  String entrenador = rs.getString("entrenador");
 *                  lista.add(rs.getString("nombre") + " (" + rs.getString("posicion") + ") - "
 *                          + (entrenador == null ? "sin entrenador" : "entrenador: " + entrenador));
 *              }
 *              statement.close();
 *          } catch (SQLException e) {
 *              System.out.println("Error: " + e.getMessage());
 *          }
 *          return lista;
 *      }
 *  Main:
 *      private static void listarHeridos() {
 *          ArrayList<String> heridos = jugadorDAO.listarHeridosConEntrenador();
 *          if (heridos.isEmpty()) System.out.println("No hay jugadores heridos.");
 *          for (String h : heridos) System.out.println(h);
 *      }
 *  - LEFT JOIN: con JOIN, los heridos sin entrenador DESAPARECERÍAN.
 *  - AS entrenador: si no, hay dos columnas "nombre" y no podrías elegir.
 *  - Para probarlo: lesiona a alguno antes (opción 5).
 *
 *  ── J3 ────────────────────────────────────────────────────────────────
 *  EntrenadorDAO:
 *      public ArrayList<String> jugadoresPorEntrenador() {
 *          String sql = "SELECT e.nombre, COUNT(j.id) AS total"
 *                     + " FROM entrenador e LEFT JOIN jugador j ON j.entrenador_id = e.id"
 *                     + " GROUP BY e.id, e.nombre"
 *                     + " ORDER BY total DESC";
 *          ArrayList<String> lista = new ArrayList<>();
 *          try {
 *              PreparedStatement statement = conexion.prepareStatement(sql);
 *              ResultSet rs = statement.executeQuery();
 *              while (rs.next()) {
 *                  lista.add(rs.getString("nombre") + ": " + rs.getInt("total") + " jugadores");
 *              }
 *              statement.close();
 *          } catch (SQLException e) {
 *              System.out.println("Error: " + e.getMessage());
 *          }
 *          return lista;
 *      }
 *  (Necesita  import java.sql.ResultSet;  — EntrenadorDAO ya lo tiene.)
 *  Prueba: crea un entrenador nuevo sin jugadores y mira que sale con 0.
 *  Cambia COUNT(j.id) por COUNT(*) y mira cómo sale con 1.
 *
 *  ── J4 ────────────────────────────────────────────────────────────────
 *  JugadorDAO:
 *      public ArrayList<Jugador> buscarPorNombre(String texto) {
 *          String sql = "SELECT * FROM jugador WHERE nombre ILIKE ? ORDER BY nombre";
 *          ArrayList<Jugador> jugadores = new ArrayList<>();
 *          try {
 *              PreparedStatement statement = conexion.prepareStatement(sql);
 *              statement.setString(1, "%" + texto + "%");
 *              ResultSet rs = statement.executeQuery();
 *              while (rs.next()) {
 *                  jugadores.add(new Jugador(
 *                          rs.getInt("id"),
 *                          rs.getString("nombre"),
 *                          rs.getString("posicion"),
 *                          rs.getBoolean("herido"),
 *                          rs.getObject("entrenador_id", Integer.class)));
 *              }
 *              statement.close();
 *          } catch (SQLException e) {
 *              System.out.println("Error: " + e.getMessage());
 *          }
 *          return jugadores;
 *      }
 *  - Si escribes ILIKE '%?%' dentro del SQL, el ? queda entre comillas: ya
 *    no es un hueco sino el carácter "?" → error al hacer setString.
 *  - Sin ILIKE (estándar): WHERE LOWER(nombre) LIKE LOWER(?)
 *
 *  ── J5 ────────────────────────────────────────────────────────────────
 *  JugadorDAO:
 *      public boolean cambiarEntrenador(int idJugador, int idEntrenador) {
 *          String sql = "UPDATE jugador SET entrenador_id = ? WHERE id = ?";
 *          try {
 *              PreparedStatement statement = conexion.prepareStatement(sql);
 *              statement.setInt(1, idEntrenador);     // 1er ? → el SET
 *              statement.setInt(2, idJugador);        // 2º ?  → el WHERE
 *              int filas = statement.executeUpdate();
 *              statement.close();
 *              return filas > 0;
 *          } catch (SQLException e) {
 *              System.out.println("Error: " + e.getMessage());
 *              return false;
 *          }
 *      }
 *  Main:
 *      private static void fichar() {
 *          int idJugador = leerEntero("Id del jugador: ");
 *          listarEntrenadores();
 *          int idEntrenador = leerEntero("Id del nuevo entrenador: ");
 *          if (!entrenadorDAO.existe(idEntrenador)) {
 *              System.out.println("No existe ese entrenador.");
 *          } else if (jugadorDAO.cambiarEntrenador(idJugador, idEntrenador)) {
 *              System.out.println("Fichaje hecho.");
 *          } else {
 *              System.out.println("No existe ese jugador.");
 *          }
 *      }
 *  Sin existe(): PostgreSQL lo rechaza por la CLAVE FORÁNEA ("violates
 *  foreign key constraint"). No se rompe (hay catch), pero el mensaje es feo.
 *
 *  ── J6 ────────────────────────────────────────────────────────────────
 *  1+2. ConexionBD.crearTablas(): en el CREATE TABLE de jugador añade
 *           + " dorsal INT,"
 *       y después de los dos executeUpdate:
 *           statement.executeUpdate("ALTER TABLE jugador ADD COLUMN IF NOT EXISTS dorsal INT");
 *       (el ALTER es para la tabla que YA existe: el CREATE no hace nada si existe)
 *
 *  3. Jugador:
 *       private int dorsal;
 *       public Jugador(String nombre, String posicion, int dorsal, Integer entrenadorId) {
 *           this.nombre = nombre;
 *           this.posicion = posicion;
 *           this.dorsal = dorsal;
 *           this.herido = false;
 *           this.entrenadorId = entrenadorId;
 *       }
 *       public Jugador(int id, String nombre, String posicion, int dorsal, boolean herido, Integer entrenadorId) {
 *           this.id = id;
 *           this.nombre = nombre;
 *           this.posicion = posicion;
 *           this.dorsal = dorsal;
 *           this.herido = herido;
 *           this.entrenadorId = entrenadorId;
 *       }
 *       public int getDorsal() { return dorsal; }
 *       toString:  return "[" + id + "] " + nombre + " | #" + dorsal + " | Posición: " + posicion + " | " + estado;
 *
 *  4. JugadorDAO.insertar:
 *       String sql = "INSERT INTO jugador (nombre, posicion, dorsal, herido, entrenador_id) VALUES (?, ?, ?, ?, ?)";
 *       statement.setString(1, jugador.getNombre());
 *       statement.setString(2, jugador.getPosicion());
 *       statement.setInt(3, jugador.getDorsal());
 *       statement.setBoolean(4, jugador.isHerido());
 *       ...y el entrenador pasa a ser el 5:  setNull(5, ...) / setInt(5, ...)
 *
 *  5. JugadorDAO.listarPorEntrenador (y buscarPorNombre si hiciste J4):
 *       new Jugador(resultado.getInt("id"), resultado.getString("nombre"),
 *                   resultado.getString("posicion"), resultado.getInt("dorsal"),
 *                   resultado.getBoolean("herido"), entrenadorId);
 *
 *  6. Main.anadir(), en el tipo 2:
 *       int dorsal = leerEntero("Dorsal: ");
 *       jugadorDAO.insertar(new Jugador(nombre, posicion, dorsal, entrenadorId));
 *
 *  Lo que más falla: al meter un ? en medio, TODOS los de detrás cambian de
 *  número. Y los jugadores antiguos tienen dorsal NULL → getInt da 0 → "#0".
 *
 *  ── J7 ────────────────────────────────────────────────────────────────
 *  EntrenadorDAO:
 *      public boolean jugarPartido(int local, int visitante) {
 *          String sql = "UPDATE entrenador SET n_partidos = n_partidos + 1 WHERE id = ?";
 *          try {
 *              conexion.setAutoCommit(false);
 *              PreparedStatement st = conexion.prepareStatement(sql);
 *
 *              st.setInt(1, local);
 *              if (st.executeUpdate() == 0) throw new SQLException("No existe el entrenador " + local);
 *
 *              st.setInt(1, visitante);
 *              if (st.executeUpdate() == 0) throw new SQLException("No existe el entrenador " + visitante);
 *
 *              st.close();
 *              conexion.commit();
 *              return true;
 *          } catch (SQLException e) {
 *              try { conexion.rollback(); } catch (SQLException ex) { }
 *              System.out.println("Partido cancelado: " + e.getMessage());
 *              return false;
 *          } finally {
 *              try { conexion.setAutoCommit(true); } catch (SQLException ex) { }
 *          }
 *      }
 *  Main.jugarPartido(): sustituye los dos sumarPartido por
 *      if (entrenadorDAO.jugarPartido(local, visitante)) {
 *          System.out.println("Partido jugado. Se ha sumado 1 partido a cada entrenador.");
 *      }
 *  (y ya no hace falta el else-if de existe(): lo controla la transacción)
 *
 *  - throw a mano: un UPDATE sin filas no lanza error; lo convertimos en
 *    error para ir al catch y hacer rollback.
 *  - rollback y setAutoCommit también lanzan SQLException → su propio try.
 *  - setAutoCommit(true) en el finally: si no, nada de lo que hagas después
 *    en el programa se guardaría nunca.
 *  - Pruébalo: jugar partido entre 1 y 99. Antes: el 1 sumaba igualmente
 *    si quitabas la comprobación de existe(). Ahora: no suma nadie.
 */
