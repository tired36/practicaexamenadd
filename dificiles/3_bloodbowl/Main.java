import java.sql.Connection;
import java.util.ArrayList;
import java.util.Scanner;

// Menú principal: une la conexión, los DAO y las clases Entrenador/Jugador
// ✅ RESUELTO: opciones 7-11 (J1-J5), dorsal al añadir (J6), partido con transacción (J7)
//    y la opción 12 (cambiar raza).
// Cada opción sigue la misma receta: PEDIR → VALIDAR → LLAMAR AL DAO → INFORMAR.
// Main NO tiene SQL; los DAO NO tienen Scanner.
public class Main {

    private static Scanner teclado = new Scanner(System.in);
    private static EntrenadorDAO entrenadorDAO;
    private static JugadorDAO jugadorDAO;

    public static void main(String[] args) {
        try {
            // 1. Conectamos y creamos las tablas si no existen
            Connection conexion = ConexionBD.conectar();
            ConexionBD.crearTablas();
            System.out.println("Conectado a la base de datos.");

            // 2. Creamos los DAO con la conexión abierta
            entrenadorDAO = new EntrenadorDAO(conexion);
            jugadorDAO = new JugadorDAO(conexion);

            // 3. Menú
            int opcion;
            do {
                mostrarMenu();
                opcion = leerEntero("Elige una opción: ");

                switch (opcion) {
                    case 1: anadir(); break;
                    case 2: eliminar(); break;
                    case 3: listarEntrenadores(); break;
                    case 4: listarJugadoresDeEntrenador(); break;
                    case 5: lesionarJugador(); break;
                    case 6: jugarPartido(); break;
                    case 7: curarJugador(); break;            // J1
                    case 8: listarHeridos(); break;           // J2
                    case 9: jugadoresPorEntrenador(); break;  // J3
                    case 10: buscarPorNombre(); break;        // J4
                    case 11: fichar(); break;                 // J5
                    case 12: cambiarRaza(); break;            // opción 12 (= V5 del tutorial)
                    case 13: retirarHeridosLiga(); break;     // V1
                    case 14: curarHeridosEquipo(); break;     // V2
                    case 15: heridosPorEquipo(); break;       // V3
                    case 16: retirarEntrenadorConJugadores(); break;   // V4
                    case 0: System.out.println("¡Hasta luego!"); break;
                    default: System.out.println("Opción no válida.");
                }
            } while (opcion != 0);

        } catch (Exception e) {
            System.out.println("No se ha podido conectar con la base de datos: " + e.getMessage());
        } finally {
            // 4. Pase lo que pase, cerramos la conexión al salir
            ConexionBD.cerrar();
        }
    }

    // Siempre las DOS cosas juntas: la línea del menú y su case en el switch
    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== BLOOD BOWL - GESTIÓN DE LA LIGA =====");
        System.out.println("1. Añadir entrenador o jugador");
        System.out.println("2. Eliminar entrenador o jugador");
        System.out.println("3. Listar entrenadores");
        System.out.println("4. Listar jugadores de un entrenador");
        System.out.println("5. Lesionar a un jugador");
        System.out.println("6. Jugar un partido");
        System.out.println("7. Curar a un jugador");
        System.out.println("8. Ver heridos con su entrenador");
        System.out.println("9. Nº de jugadores por entrenador");
        System.out.println("10. Buscar jugadores por nombre");
        System.out.println("11. Fichaje (cambiar de entrenador)");
        System.out.println("12. Cambiar la raza de un entrenador");
        System.out.println("13. Retirar a los heridos de toda la liga");
        System.out.println("14. Curar a todos los heridos de un equipo");
        System.out.println("15. Nº de heridos por equipo");
        System.out.println("16. Retirar un entrenador con todos sus jugadores");
        System.out.println("0. Salir");
    }

    // Opción 1
    private static void anadir() {
        int tipo = leerEntero("¿Qué quieres añadir? (1 = Entrenador, 2 = Jugador): ");

        if (tipo == 1) {
            String nombre = leerTexto("Nombre: ");
            String raza = leerTexto("Raza (humano, orco, elfo...): ");
            entrenadorDAO.insertar(new Entrenador(nombre, raza));
            System.out.println("Entrenador añadido.");

        } else if (tipo == 2) {
            String nombre = leerTexto("Nombre: ");
            String posicion = leerTexto("Posición (Corredor, Línea, Blitzer, Big Guy...): ");
            int dorsal = leerEntero("Dorsal: ");              // ✅ J6 (sitio 6): pedir el dorsal
            listarEntrenadores();
            int entrenadorId = leerEntero("Id del entrenador: ");

            // Comprobamos que el entrenador existe antes de insertar
            if (entrenadorDAO.existe(entrenadorId)) {
                jugadorDAO.insertar(new Jugador(nombre, posicion, dorsal, entrenadorId));
                System.out.println("Jugador añadido.");
            } else {
                System.out.println("No existe ningún entrenador con ese id.");
            }

        } else {
            System.out.println("Opción no válida.");
        }
    }

    // Opción 2
    private static void eliminar() {
        int tipo = leerEntero("¿Qué quieres eliminar? (1 = Entrenador, 2 = Jugador): ");
        int id = leerEntero("Id: ");
        boolean borrado;

        if (tipo == 1) {
            // Sus jugadores NO se borran: se quedan con entrenador_id = NULL (ON DELETE SET NULL)
            borrado = entrenadorDAO.eliminar(id);
        } else if (tipo == 2) {
            borrado = jugadorDAO.eliminar(id);
        } else {
            System.out.println("Opción no válida.");
            return;
        }

        System.out.println(borrado ? "Eliminado correctamente." : "No existe ningún registro con ese id.");
    }

    // Opción 3
    private static void listarEntrenadores() {
        ArrayList<Entrenador> entrenadores = entrenadorDAO.listarTodos();

        System.out.println("--- ENTRENADORES ---");
        if (entrenadores.isEmpty()) {
            System.out.println("No hay entrenadores.");
        }
        for (Entrenador entrenador : entrenadores) {
            System.out.println(entrenador);
        }
    }

    // Opción 4
    private static void listarJugadoresDeEntrenador() {
        listarEntrenadores();
        int entrenadorId = leerEntero("Id del entrenador: ");
        ArrayList<Jugador> jugadores = jugadorDAO.listarPorEntrenador(entrenadorId);

        System.out.println("--- JUGADORES DEL ENTRENADOR " + entrenadorId + " ---");
        if (jugadores.isEmpty()) {
            System.out.println("Este entrenador no tiene jugadores.");
        }
        for (Jugador jugador : jugadores) {
            System.out.println(jugador);
        }
    }

    // Opción 5
    private static void lesionarJugador() {
        int id = leerEntero("Id del jugador a lesionar: ");

        if (jugadorDAO.lesionar(id)) {
            System.out.println("El jugador " + id + " ahora está herido.");
        } else {
            System.out.println("No existe ningún jugador con ese id.");
        }
    }

    // Opción 6: suma 1 partido a dos entrenadores
    // ✅ J7: antes hacía dos sumarPartido() separados (si el 2º fallaba, el 1º ya estaba guardado).
    // Ahora usa jugarPartido() del DAO, con transacción: o los dos o ninguno.
    // Ya no hace falta comprobar existe(): si alguno no existe, la transacción hace rollback.
    private static void jugarPartido() {
        listarEntrenadores();
        int local = leerEntero("Id del primer entrenador: ");
        int visitante = leerEntero("Id del segundo entrenador: ");

        if (local == visitante) {
            System.out.println("Un entrenador no puede jugar contra sí mismo.");
        } else if (entrenadorDAO.jugarPartido(local, visitante)) {
            System.out.println("Partido jugado. Se ha sumado 1 partido a cada entrenador.");
        }
        // si falla, el DAO ya ha dicho "Partido cancelado: ..." y no se ha guardado nada
    }

    // ✅ Opción 7 (J1): curar a un jugador. Igual que lesionarJugador() llamando a curar().
    private static void curarJugador() {
        int id = leerEntero("Id del jugador a curar: ");
        System.out.println(jugadorDAO.curar(id) ? "Jugador curado." : "No existe ningún jugador con ese id.");
    }

    // ✅ Opción 8 (J2): listado de heridos (el DAO ya devuelve cada línea montada)
    private static void listarHeridos() {
        ArrayList<String> heridos = jugadorDAO.listarHeridosConEntrenador();
        System.out.println("--- JUGADORES HERIDOS ---");
        if (heridos.isEmpty()) {
            System.out.println("No hay jugadores heridos.");
        }
        for (String h : heridos) {
            System.out.println(h);
        }
    }

    // ✅ Opción 9 (J3)
    private static void jugadoresPorEntrenador() {
        System.out.println("--- JUGADORES POR ENTRENADOR ---");
        for (String linea : entrenadorDAO.jugadoresPorEntrenador()) {
            System.out.println(linea);
        }
    }

    // ✅ Opción 10 (J4): PEDIR → VALIDAR (texto vacío) → DAO → INFORMAR
    private static void buscarPorNombre() {
        String texto = leerTexto("Texto a buscar en el nombre: ");
        if (texto.isEmpty()) {
            System.out.println("Escribe algo para buscar.");
            return;
        }
        ArrayList<Jugador> encontrados = jugadorDAO.buscarPorNombre(texto);
        if (encontrados.isEmpty()) {
            System.out.println("No hay jugadores que contengan \"" + texto + "\".");
        }
        for (Jugador j : encontrados) {
            System.out.println(j);
        }
    }

    // ✅ Opción 11 (J5): fichaje.
    // Compruebo existe() ANTES del UPDATE: si no, PostgreSQL lo rechaza por la clave foránea
    // ("violates foreign key constraint"). No peta (hay catch), pero el mensaje es feo.
    private static void fichar() {
        int idJugador = leerEntero("Id del jugador: ");
        listarEntrenadores();
        int idEntrenador = leerEntero("Id del nuevo entrenador: ");

        if (!entrenadorDAO.existe(idEntrenador)) {
            System.out.println("No existe ese entrenador.");
        } else if (jugadorDAO.cambiarEntrenador(idJugador, idEntrenador)) {
            System.out.println("Fichaje hecho.");
        } else {
            System.out.println("No existe ese jugador.");
        }
    }

    // ✅ Opción 12: cambiar la raza de un entrenador (la hice yo con pistas).
    // listarEntrenadores() primero para que el usuario vea los ids (reutilizo la opción 3).
    private static void cambiarRaza() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador: ");
        String nuevaRaza = leerTexto("Nueva raza: ");
        if (nuevaRaza.isEmpty()) {
            System.out.println("La raza no puede estar vacía.");
            return;                       // corto aquí: no llego a llamar al DAO
        }
        if (entrenadorDAO.cambiarRaza(nuevaRaza, id)) {
            System.out.println("El entrenador " + id + " ahora tiene la raza " + nuevaRaza);
        } else {
            System.out.println("No existe ningún entrenador con ese id.");
        }
    }

    // ✅ Opción 13 (V1): borra TODOS los heridos. Como borra datos, pido confirmación.
    private static void retirarHeridosLiga() {
        String respuesta = leerTexto("¿Seguro que quieres retirar a TODOS los heridos? (s/n): ");
        if (!respuesta.equalsIgnoreCase("s")) {
            System.out.println("Cancelado.");
            return;
        }
        int borrados = jugadorDAO.retirarHeridosDeLaLiga();
        System.out.println("Jugadores retirados: " + borrados);
    }

    // ✅ Opción 14 (V2): como lesionar, pero para un equipo entero y diciendo CUÁNTOS
    private static void curarHeridosEquipo() {
        listarEntrenadores();
        int entrenadorId = leerEntero("Id del entrenador: ");
        if (!entrenadorDAO.existe(entrenadorId)) {          // 0 curados podría ser "no existe" o "no hay heridos":
            System.out.println("No existe ese entrenador.");  // con existe() distingo los dos casos
            return;
        }
        int curados = jugadorDAO.curarHeridosDeEquipo(entrenadorId);
        System.out.println(curados == 0 ? "Ese equipo no tenía heridos." : "Jugadores curados: " + curados);
    }

    // ✅ Opción 15 (V3)
    private static void heridosPorEquipo() {
        System.out.println("--- HERIDOS POR EQUIPO ---");
        for (String linea : entrenadorDAO.heridosPorEntrenador()) {
            System.out.println(linea);
        }
    }

    // ✅ Opción 16 (V4): borrar entrenador + jugadores (transacción en el DAO)
    private static void retirarEntrenadorConJugadores() {
        listarEntrenadores();
        int id = leerEntero("Id del entrenador a retirar: ");
        int jugadores = entrenadorDAO.eliminarConJugadores(id);
        if (jugadores >= 0) {
            System.out.println("Entrenador retirado junto con " + jugadores + " jugadores.");
        }
        // si es -1, el DAO ya ha dicho "Operación cancelada: ..." y no se ha borrado nada
    }

    // ---------- Métodos de ayuda para leer del teclado ----------

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return teclado.nextLine().trim();
    }

    // Repite la pregunta hasta que se escriba un número válido
    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número.");
            }
        }
    }
}
