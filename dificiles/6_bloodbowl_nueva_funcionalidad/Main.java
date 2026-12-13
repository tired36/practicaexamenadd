import java.sql.Connection;
import java.util.ArrayList;
import java.util.Scanner;

// Menú principal: une la conexión, los DAO y las clases Entrenador/Jugador
//
// ★ = código NUEVO del ejercicio (opción 7). Busca "★" para encontrarlo.
// Lo demás es igual que en T4/practica4.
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
                    // ★ PASO 4 (b): el case que llama al método nuevo.
                    //   No olvides el "break;": sin él, se ejecutaría también el case siguiente.
                    case 7: retirarHeridos(); break;
                    case 8: cambiarPosicion(); break;   // ★ opción 8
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

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== BLOOD BOWL - GESTIÓN DE LA LIGA =====");
        System.out.println("1. Añadir entrenador o jugador");
        System.out.println("2. Eliminar entrenador o jugador");
        System.out.println("3. Listar entrenadores");
        System.out.println("4. Listar jugadores de un entrenador");
        System.out.println("5. Lesionar a un jugador");
        System.out.println("6. Jugar un partido");
        // ★ PASO 4 (a): la línea del menú. Si la pones y no pones el case,
        //   o al revés, el profesor lo nota enseguida: van SIEMPRE juntos.
        System.out.println("7. Retirar a los jugadores heridos de un equipo");
        System.out.println("8. Cambiar la posición de un jugador");   // ★ opción 8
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
            listarEntrenadores();
            int entrenadorId = leerEntero("Id del entrenador: ");

            // Comprobamos que el entrenador existe antes de insertar
            if (entrenadorDAO.existe(entrenadorId)) {
                jugadorDAO.insertar(new Jugador(nombre, posicion, entrenadorId));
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

    // Opción 6 (opcional): suma 1 partido a dos entrenadores
    private static void jugarPartido() {
        listarEntrenadores();
        int local = leerEntero("Id del primer entrenador: ");
        int visitante = leerEntero("Id del segundo entrenador: ");

        if (local == visitante) {
            System.out.println("Un entrenador no puede jugar contra sí mismo.");
        } else if (!entrenadorDAO.existe(local) || !entrenadorDAO.existe(visitante)) {
            System.out.println("Alguno de los entrenadores no existe.");
        } else {
            entrenadorDAO.sumarPartido(local);
            entrenadorDAO.sumarPartido(visitante);
            System.out.println("Partido jugado. Se ha sumado 1 partido a cada entrenador.");
        }
    }

    // =====================================================================
    // ★ NUEVO · Opción 7 · PASO 3 de la receta: el método del menú
    // =====================================================================
    // Este método NO tiene SQL: solo habla con el usuario y le pide cosas al DAO.
    // Casi todas las opciones del examen siguen este mismo esqueleto:
    //
    //   1) PEDIR    → leerEntero / leerTexto (enseña antes una lista si hay que elegir un id)
    //   2) VALIDAR  → ¿existe? ¿tiene sentido? Si no, mensaje + return
    //   3) CONSULTAR→ el DAO devuelve los datos (lista, objeto, número...)
    //   4) MOSTRAR  → for + println (y el caso "no hay nada")
    //   5) CAMBIAR  → el DAO hace el UPDATE/DELETE/INSERT
    //   6) INFORMAR → mensaje con el resultado
    //
    // Si una opción no necesita algún paso, te lo saltas.
    // Por ejemplo, "listar" no tiene 5, y "lesionar" no tiene 3 ni 4.
    // =====================================================================
    private static void retirarHeridos() {

        // ---- 1) PEDIR ------------------------------------------------------
        // Enseñamos los entrenadores para que el usuario sepa qué id escribir.
        // Reutilizamos el método de la opción 3: no hace falta escribirlo otra vez.
        listarEntrenadores();
        int entrenadorId = leerEntero("Id del entrenador: ");

        // ---- 2) VALIDAR ----------------------------------------------------
        // Si el entrenador no existe, avisamos y salimos con "return".
        // Así el resto del método no se ejecuta y no hace falta meterlo todo en un else.
        // (EntrenadorDAO.existe() ya existía: búscalo siempre antes de escribir uno nuevo.)
        if (!entrenadorDAO.existe(entrenadorId)) {
            System.out.println("No existe ningún entrenador con ese id.");
            return;
        }

        // ---- 3) CONSULTAR --------------------------------------------------
        ArrayList<Jugador> heridos = jugadorDAO.listarHeridosDeEntrenador(entrenadorId);

        // Caso "no hay nada": también se sale con return.
        // Así no preguntamos "¿retirarlos?" cuando no hay nadie que retirar.
        if (heridos.isEmpty()) {
            System.out.println("Este entrenador no tiene jugadores heridos.");
            return;
        }

        // ---- 4) MOSTRAR ----------------------------------------------------
        // println(jugador) llama solo al toString() de Jugador.
        System.out.println("--- HERIDOS DEL ENTRENADOR " + entrenadorId + " ---");
        for (Jugador jugador : heridos) {
            System.out.println(jugador);
        }

        // Pedimos confirmación porque un DELETE no se puede deshacer.
        // equalsIgnoreCase hace que valgan "s" y "S".
        String respuesta = leerTexto("¿Retirar a estos " + heridos.size() + " jugadores? (s/n): ");
        if (!respuesta.equalsIgnoreCase("s")) {
            System.out.println("Operación cancelada. No se ha borrado nadie.");
            return;
        }

        // ---- 5) CAMBIAR ----------------------------------------------------
        // El DAO hace el DELETE y nos dice cuántas filas ha borrado.
        int retirados = jugadorDAO.retirarHeridos(entrenadorId);

        // ---- 6) INFORMAR ---------------------------------------------------
        // Usamos el número que devuelve la BBDD, no heridos.size():
        // es lo que ha pasado DE VERDAD en la tabla.
        System.out.println("Se han retirado " + retirados + " jugadores heridos del equipo.");
    }

    // =====================================================================
    // ★ NUEVO · Opción 8: cambiar la posición de un jugador
    // =====================================================================
    // Esqueleto corto: PEDIR → VALIDAR → LLAMAR AL DAO → INFORMAR.
    // No hace falta comprobar antes si el jugador existe: si el id no existe,
    // el UPDATE cambia 0 filas y el DAO devuelve false. El propio boolean ya valida
    // (igual que lesionarJugador, la opción 5).
    private static void cambiarPosicion() {
        // 1) PEDIR
        int id = leerEntero("Id del jugador: ");
        String posicion = leerTexto("Nueva posición (Corredor, Línea, Blitzer, Big Guy...): ");

        // 2) VALIDAR: que no la deje vacía
        if (posicion.isEmpty()) {
            System.out.println("La posición no puede estar vacía.");
            return;
        }

        // 3) LLAMAR AL DAO
        boolean cambiado = jugadorDAO.cambiarPosicion(id, posicion);

        // 4) INFORMAR
        if (cambiado) {
            System.out.println("El jugador " + id + " ahora es " + posicion + ".");
        } else {
            System.out.println("No existe ningún jugador con ese id.");
        }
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
