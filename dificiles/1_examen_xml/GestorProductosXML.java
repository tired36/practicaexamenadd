import java.util.Scanner;

// Clase principal: solo muestra el menú y llama a DOMManager o SAXManager
public class GestorProductosXML {

    // UN solo Scanner para todo el programa. DOMManager y SAXManager usan este mismo.
    // Si cada método crea su propio new Scanner(System.in), se "roban" líneas entre ellos
    // (el primero que lee se guarda en su memoria más texto del que necesita).
    public static final Scanner TECLADO = new Scanner(System.in);

    public static void main(String[] args) {
        Scanner sc = TECLADO;
        int opcion;

        // do-while: el menú se muestra al menos una vez y se repite hasta pulsar 0
        do {
            mostrarMenu();
            // nextLine + parseInt en vez de nextInt para que no se quede el "enter" colgado
            // ✅ X3: antes, con letras, parseInt lanzaba NumberFormatException y el programa
            // petaba. Con el try/catch, una entrada no válida se convierte en -1 → default.
            try {
                opcion = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            // switch con flechas (->): no hace falta poner break
            // DOM = opciones que leen o modifican el XML, SAX = solo leer
            switch (opcion) {
                case 1 -> DOMManager.mostrarProductos();
                case 2 -> DOMManager.agregarProducto();
                case 3 -> DOMManager.incrementarPreciosPorCategoria();
                case 4 -> SAXManager.informeStockPorCategoria();
                case 5 -> SAXManager.mostrarPrecioMedio();
                case 6 -> SAXManager.buscarProductosPrecio();
                case 7 -> DOMManager.eliminarProductosConStockInferior();
                case 0 -> System.out.println("Saliendo del programa...");
                default -> System.out.println("Opción incorrecta. Intente de nuevo.");
            }

            System.out.println();
        } while (opcion != 0);

        sc.close();
    }

    private static void mostrarMenu() {
        System.out.println("===== GESTOR DE PRODUCTOS XML =====");
        System.out.println("1. Mostrar todos los productos (DOM)");
        System.out.println("2. Añadir un nuevo producto (DOM)");
        System.out.println("3. Incrementar precios de una categoría (DOM)");
        System.out.println("4. Generar informe de stock por categoría (SAX)");
        System.out.println("5. Mostrar precio medio global (SAX)");
        System.out.println("6. Buscar productos con precio mayor a X (SAX)");
        System.out.println("7. Eliminar productos con stock inferior a X (DOM)");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }
}
