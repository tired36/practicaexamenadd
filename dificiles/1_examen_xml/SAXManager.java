import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.util.ArrayList;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

// SAX: lee el XML de arriba a abajo y va lanzando "eventos" (abre etiqueta, texto, cierra etiqueta).
// No guarda el árbol en memoria, así que gasta menos, pero solo sirve para leer, no para modificar.
public class SAXManager {

    private static final String RUTA_XML = "productos.xml";

    // ==========================================================
    // Método 4: Informe de stock por categoría
    // ==========================================================
    public static void informeStockPorCategoria() {
        try {
            ProductoHandler handler = leerXML();

            System.out.println("\n=== STOCK POR CATEGORÍA ===");
            // entrySet() da cada pareja clave-valor del mapa (categoría -> stock)
            for (Map.Entry<String, Integer> entrada : handler.stockPorCategoria.entrySet()) {
                System.out.println(entrada.getKey() + ": " + entrada.getValue() + " unidades");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==========================================================
    // Método 5: Precio medio de los productos en stock
    // ✅ EJERCICIO X0 RESUELTO
    // El handler YA calcula sumaPrecios y productosEnStock mientras lee
    // (mira su case "producto"). Aquí solo hay que leer el XML y dividir.
    // Uso leerXML() porque NO hay que darle ninguna regla al handler antes del parse.
    // ==========================================================
    public static void mostrarPrecioMedio() {
        try {
            ProductoHandler handler = leerXML();   // lee el XML entero: el handler ya tiene los totales

            // Evitar dividir entre 0 si no hay ningún producto con stock
            if (handler.productosEnStock == 0) {
                System.out.println("No hay productos en stock.");
                return;
            }

            double media = handler.sumaPrecios / handler.productosEnStock;
            // printf con %.2f = 2 decimales; %n = salto de línea
            System.out.printf("Precio medio de los productos en stock: %.2f €%n", media);

        } catch (Exception e) {
            System.out.println("Error al procesar el XML: " + e.getMessage());
        }
    }

    // ==========================================================
    // Métodos auxiliares
    // ==========================================================
    // Lee el XML entero pasándole el handler; al acabar, el handler tiene los totales
    private static ProductoHandler leerXML() throws Exception {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();

        ProductoHandler handler = new ProductoHandler();
        saxParser.parse(new File(RUTA_XML), handler); // aquí se van llamando los métodos del handler
        return handler;
    }

    /**
     * Recibe los eventos de SAX mientras se lee el fichero.
     * Guarda los datos de cada producto y, al cerrar </producto>, los suma a los totales.
     */
    private static class ProductoHandler extends DefaultHandler {

        // Resultados
        // LinkedHashMap mantiene el orden en que aparecen las categorías (HashMap las desordena)
        Map<String, Integer> stockPorCategoria = new LinkedHashMap<>();
        double sumaPrecios = 0;
        int productosEnStock = 0;

        // Datos del producto que se está leyendo
        String categoria;
        double precio;
        int stock;

        // ---- AÑADIDO PARA X1 ----
        // El handler es "el que toma apuntes" mientras el lector (SAXParser) lee el XML.
        // Todo lo que necesite para decidir o guardar tiene que estar AQUÍ, como campo.
        String nombre;          // no se guardaba y el enunciado pide mostrarlo
        double preciominimo;    // la "regla": se rellena desde fuera ANTES del parse
        ArrayList<String> encontrados = new ArrayList<>(); // los "apuntes": productos que cumplen
                                                           // (vacía al final = no había ninguno)

        // Texto entre <etiqueta> y </etiqueta>
        StringBuilder texto = new StringBuilder();

        // Se llama al abrir cada etiqueta: vaciamos el texto para empezar de cero
        @Override
        public void startElement(String uri, String localName, String qName, Attributes atributos) {
            texto.setLength(0);
        }

        // Se llama con el texto de dentro; puede venir en trozos, por eso se va añadiendo
        @Override
        public void characters(char[] ch, int start, int length) {
            texto.append(ch, start, length);
        }

        // Se llama al cerrar cada etiqueta; qName es el nombre de la etiqueta
        @Override
        public void endElement(String uri, String localName, String qName) {
            String valor = texto.toString().trim(); // trim quita espacios y saltos de línea

            switch (qName) {
                case "categoria" -> categoria = valor;
                case "precio" -> precio = Double.parseDouble(valor);
                case "stock" -> stock = Integer.parseInt(valor);
                case "nombre" -> nombre = valor; // X1: al cerrar </nombre> guardo su texto
                                                 // (el orden de los case da igual)
                // al cerrar </producto> ya tenemos todos sus datos y los sumamos
                case "producto" -> {
                    // merge: si la categoría no está la mete con ese stock, si ya está le suma
                    stockPorCategoria.merge(categoria, stock, Integer::sum);
                    if (stock > 0) {
                        sumaPrecios += precio;
                        productosEnStock++;
                    }

                    // X1: el filtro va AQUÍ, en el cierre de </producto>, porque es el único
                    // momento en que ya tengo nombre, categoría y precio de ESTE producto juntos.
                    // (Si lo pusiera en case "precio", el nombre podría no haberse leído aún.)
                    if (precio > preciominimo) {
                        encontrados.add(nombre + " - " + categoria + " - " + precio);
                    }
                }
            }
        }
    }

    // ✅ EJERCICIO X1 RESUELTO (era mi intento del examen; ya está arreglado).
    // solicitar al usuario un precio minimo
    //procesar el fichero productos.xml mediante sax
    // mostrar el nmbre, categoria y precio de los productos cuyo precio sea superior
    // si no existen productos que cumplan la condicion mostrar un mensaje 
    //
    // ===== RESUMEN X1 (para acordarme) =====
    // Con SAX NO hay árbol: el fichero se lee UNA vez de arriba a abajo y el handler
    // va reaccionando. Por eso el filtro vive DENTRO del handler y la regla
    // (preciominimo) se le da ANTES de leer. Fallo de mi examen: pedía el número
    // DESPUÉS de leerXML() -> el handler ya había comparado con 0.
    //
    // OJO: NO poner "throws ..." en la cabecera (el arreglo rápido de VS Code).
    // Eso solo pasa el error rojo al menú (case 6) y el menú no compila.
    // Cada método se come sus errores con su propio try/catch.
    public static void buscarProductosPrecio() {
        Scanner sc = GestorProductosXML.TECLADO; // UN solo Scanner compartido. No hacer sc.close(): cerraría System.in
        try {
            System.out.print("Precio mínimo: ");

            // Se lee DE DENTRO HACIA FUERA:
            //  1º sc.nextLine()       -> lo que escribe el usuario, SIEMPRE como texto (String): "99,5"
            //  2º .replace(',', '.')  -> cambia comas por puntos: "99.5"
            //                            (Java solo entiende decimales con PUNTO; en España se pone coma)
            //  3º Double.parseDouble  -> "interpreta este texto como double": 99.5 (ya es número)
            //                            Si es "hola" -> lanza NumberFormatException (ver catch)
            //  (hermano para enteros: Integer.parseInt)
            //
            // ¿Por qué NO sc.nextDouble()?
            //  - deja el Enter pendiente y el siguiente nextLine() del menú se lo come -> el menú se lía
            //  - depende del idioma de Windows (en español espera coma, en inglés punto)
            //  - con letras lanza otra excepción (InputMismatchException) y deja "hola" atascado
            // REGLA: leer SIEMPRE con nextLine() y convertir yo.
            double minimo = Double.parseDouble(sc.nextLine().replace(',', '.'));

            // ---- SAX: "contratar a un lector y darle a alguien para tomar apuntes" ----
            // A y B: PLANTILLA, siempre iguales (aprendérsela de memoria):
            SAXParserFactory factory = SAXParserFactory.newInstance(); // A: la "agencia" (fábrica)
            SAXParser saxParser = factory.newSAXParser();              // B: el lector que sabe leer XML
            // C: el que toma apuntes -> ESTO es lo que cambia en cada ejercicio
            ProductoHandler handler = new ProductoHandler();
            // D: le doy las REGLAS antes de empezar. No uso leerXML() porque ese crea
            //    y parsea de golpe, sin dejarme meter el mínimo en medio.
            handler.preciominimo = minimo;
            // E: ¡a leer! Por cada etiqueta llama a startElement / characters / endElement.
            //    Cuando esta línea termina, el XML ya está leído entero y los apuntes rellenos.
            //    (también PLANTILLA, siempre igual)
            saxParser.parse(new File(RUTA_XML), handler);

            // Después del parse: miro los apuntes del handler
            if (handler.encontrados.isEmpty()) {           // vacía = ningún producto cumple
                System.out.println("No hay productos con precio superior a " + minimo);
            } else {
                System.out.println("\n=== PRODUCTOS CON PRECIO > " + minimo + " ===");
                for (String p : handler.encontrados) {
                    System.out.println(p);
                }                                           // cierra el for
            }                                               // cierra el else
        } catch (NumberFormatException e) {                 // esta } cierra el try
            // Va ANTES que Exception: el catch más concreto primero
            // (si Exception fuera primero se lo comería todo y Java ni compila)
            System.out.println("Error: el precio mínimo debe ser un número válido.");
        } catch (Exception e) {
            // Cualquier otro fallo: no encuentra el fichero, XML mal formado...
            System.out.println("Error al procesar el XML: " + e.getMessage());
        }                                                   // cierra el último catch
    }                                                       // cierra el MÉTODO
    // Truco llaves: cada } en su línea, a la altura de la línea donde abrí su {

    // (X0) Aquí estaba el "public static Object mostrarPrecioMedio()" que generó VS Code
    // y lanzaba UnsupportedOperationException. Se borra: si hay dos métodos con el
    // mismo nombre y parámetros → error "method is already defined".
}

    