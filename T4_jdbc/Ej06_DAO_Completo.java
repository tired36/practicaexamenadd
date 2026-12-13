// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 4 · EJERCICIO 6 — El patrón DAO completo (como Blood Bowl)
 *  Nivel: ★★☆ (estructura explicada, métodos con pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Organiza el código en 3 piezas, como en la práctica 4:
 *    - Profesor          → clase modelo (una fila = un objeto)
 *    - ProfesorDAO       → todo el SQL de la tabla profesor
 *    - main              → el menú; NO tiene ni una línea de SQL
 *  Métodos del DAO:
 *    insertar(Profesor)            → boolean
 *    listarTodos()                 → ArrayList<Profesor>
 *    buscarPorId(int)              → Profesor, o null si no existe
 *    actualizar(Profesor)          → boolean   (cambia nombre, especialidad y años)
 *    eliminar(int)                 → boolean
 *
 *  LA IDEA CLAVE: ¿POR QUÉ DAO?
 *  DAO = Data Access Object. Separa "qué hace el programa" (menú) de
 *  "cómo se guarda" (SQL). Si mañana cambias PostgreSQL por un fichero,
 *  solo tocas el DAO; el menú ni se entera.
 *  El DAO recibe la Connection en el constructor y la usa en todos sus métodos.
 *
 *  RECETA PARA AÑADIR CUALQUIER COSA NUEVA (examen):
 *    1. Método en el DAO con su SQL.   2. Línea en el menú.
 *    3. case en el switch.             4. Método en el main que pide datos y llama al DAO.
 *
 *  EJECUTAR:
 *      java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej06_DAO_Completo.java
 * =====================================================================
 */

// PASO 1 · Imports: java.sql.*, java.util.ArrayList, java.util.Scanner.
//          Clase pública Ej06_DAO_Completo con URL/USUARIO/PASSWORD y un Scanner static.



// PASO 2 · static class Profesor:
//   atributos: int id; String nombre; String especialidad; int anios;
//   DOS constructores:
//     - Profesor(nombre, especialidad, anios)       → para crear uno NUEVO (aún sin id: lo da SERIAL)
//     - Profesor(id, nombre, especialidad, anios)   → para cuando lo LEES de la base de datos
//   getters, setters de nombre/especialidad/anios, y toString().



// PASO 3 · static class ProfesorDAO:
//   private Connection con;
//   public ProfesorDAO(Connection con) { this.con = con; }



// PASO 4 · insertar(Profesor p):
//   "INSERT INTO profesor (nombre, especialidad, anios_experiencia) VALUES (?, ?, ?)"
//   return ps.executeUpdate() > 0;



// PASO 5 · listarTodos():
//   ArrayList<Profesor> lista;  SELECT ... ORDER BY id;
//   while (rs.next()) lista.add(new Profesor(rs.getInt("id"), rs.getString("nombre"), ...));
//   return lista;



// PASO 6 · buscarPorId(int id):
//   SELECT ... WHERE id = ?
//   if (rs.next()) return new Profesor(...);   ← como mucho hay UNA fila: if, no while
//   return null;                               ← no existe



// PASO 7 · actualizar(Profesor p):
//   "UPDATE profesor SET nombre = ?, especialidad = ?, anios_experiencia = ? WHERE id = ?"
//   (4 huecos; el id es el ÚLTIMO)



// PASO 8 · eliminar(int id):  "DELETE FROM profesor WHERE id = ?"



// PASO 9 · main:
//   try (Connection con = DriverManager.getConnection(...)) {
//       ProfesorDAO dao = new ProfesorDAO(con);
//       menú: 1.Añadir 2.Listar 3.Buscar 4.Modificar 5.Eliminar 0.Salir
//   Los métodos del DAO lanzan SQLException → ponles "throws SQLException"
//   y captúrala en el main, alrededor del switch.
//
//   Para MODIFICAR (el más completo):
//     Profesor p = dao.buscarPorId(id);
//     if (p == null) → "no existe" y fuera
//     pide los datos nuevos; si el usuario deja algo VACÍO, se queda el valor antiguo:
//        String nombre = sc.nextLine();  if (!nombre.isBlank()) p.setNombre(nombre);
//     dao.actualizar(p);



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Ej06_DAO_Completo {

    static final String URL = "jdbc:postgresql://localhost:5433/academia";
    static final String USUARIO = "postgres1";
    static final String PASSWORD = "postgres1";
    static Scanner sc = new Scanner(System.in);

    // ======================= MODELO =======================
    static class Profesor {
        private int id;
        private String nombre;
        private String especialidad;
        private int anios;

        public Profesor(String nombre, String especialidad, int anios) {
            this.nombre = nombre;
            this.especialidad = especialidad;
            this.anios = anios;
        }

        public Profesor(int id, String nombre, String especialidad, int anios) {
            this(nombre, especialidad, anios);
            this.id = id;
        }

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public String getEspecialidad() { return especialidad; }
        public int getAnios() { return anios; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
        public void setAnios(int anios) { this.anios = anios; }

        @Override
        public String toString() {
            return id + " | " + nombre + " | " + especialidad + " | " + anios + " años";
        }
    }

    // ======================= DAO =======================
    static class ProfesorDAO {
        private Connection con;

        public ProfesorDAO(Connection con) {
            this.con = con;
        }

        public boolean insertar(Profesor p) throws SQLException {
            String sql = "INSERT INTO profesor (nombre, especialidad, anios_experiencia) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getNombre());
                ps.setString(2, p.getEspecialidad());
                ps.setInt(3, p.getAnios());
                return ps.executeUpdate() > 0;
            }
        }

        public ArrayList<Profesor> listarTodos() throws SQLException {
            ArrayList<Profesor> lista = new ArrayList<>();
            String sql = "SELECT id, nombre, especialidad, anios_experiencia FROM profesor ORDER BY id";
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Profesor(rs.getInt("id"), rs.getString("nombre"),
                            rs.getString("especialidad"), rs.getInt("anios_experiencia")));
                }
            }
            return lista;
        }

        public Profesor buscarPorId(int id) throws SQLException {
            String sql = "SELECT id, nombre, especialidad, anios_experiencia FROM profesor WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Profesor(rs.getInt("id"), rs.getString("nombre"),
                                rs.getString("especialidad"), rs.getInt("anios_experiencia"));
                    }
                }
            }
            return null;
        }

        public boolean actualizar(Profesor p) throws SQLException {
            String sql = "UPDATE profesor SET nombre = ?, especialidad = ?, anios_experiencia = ? WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getNombre());
                ps.setString(2, p.getEspecialidad());
                ps.setInt(3, p.getAnios());
                ps.setInt(4, p.getId());
                return ps.executeUpdate() > 0;
            }
        }

        public boolean eliminar(int id) throws SQLException {
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM profesor WHERE id = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    // ======================= MENÚ =======================
    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {
            ProfesorDAO dao = new ProfesorDAO(con);
            int op;
            do {
                System.out.println("\n1.Añadir 2.Listar 3.Buscar 4.Modificar 5.Eliminar 0.Salir");
                System.out.print("Opción: ");
                op = leerInt();
                try {
                    switch (op) {
                        case 1 -> anadir(dao);
                        case 2 -> listar(dao);
                        case 3 -> buscar(dao);
                        case 4 -> modificar(dao);
                        case 5 -> eliminar(dao);
                        case 0 -> System.out.println("Adiós");
                        default -> System.out.println("Opción no válida");
                    }
                } catch (SQLException e) {
                    System.out.println("Error de base de datos: " + e.getMessage());
                }
            } while (op != 0);
        } catch (SQLException e) {
            System.out.println("No se pudo conectar: " + e.getMessage());
        }
    }

    static int leerInt() {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("Número: "); }
        }
    }

    static void anadir(ProfesorDAO dao) throws SQLException {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Especialidad: ");
        String esp = sc.nextLine().trim();
        System.out.print("Años de experiencia: ");
        int anios = leerInt();
        System.out.println(dao.insertar(new Profesor(nombre, esp, anios)) ? "Añadido." : "No se pudo añadir.");
    }

    static void listar(ProfesorDAO dao) throws SQLException {
        ArrayList<Profesor> lista = dao.listarTodos();
        if (lista.isEmpty()) System.out.println("No hay profesores.");
        for (Profesor p : lista) System.out.println(p);
    }

    static void buscar(ProfesorDAO dao) throws SQLException {
        System.out.print("Id: ");
        Profesor p = dao.buscarPorId(leerInt());
        System.out.println(p == null ? "No existe." : p);
    }

    static void modificar(ProfesorDAO dao) throws SQLException {
        System.out.print("Id: ");
        Profesor p = dao.buscarPorId(leerInt());
        if (p == null) {
            System.out.println("No existe.");
            return;
        }
        System.out.println("Actual: " + p + "   (deja vacío para no cambiar)");
        System.out.print("Nuevo nombre: ");
        String nombre = sc.nextLine().trim();
        if (!nombre.isBlank()) p.setNombre(nombre);
        System.out.print("Nueva especialidad: ");
        String esp = sc.nextLine().trim();
        if (!esp.isBlank()) p.setEspecialidad(esp);
        System.out.print("Nuevos años: ");
        String anios = sc.nextLine().trim();
        if (!anios.isBlank()) p.setAnios(Integer.parseInt(anios));
        System.out.println(dao.actualizar(p) ? "Modificado: " + p : "No se pudo modificar.");
    }

    static void eliminar(ProfesorDAO dao) throws SQLException {
        System.out.print("Id: ");
        System.out.println(dao.eliminar(leerInt()) ? "Eliminado (sus alumnos quedan sin profesor)." : "No existe.");
    }
}

/*
 */
