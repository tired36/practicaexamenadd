// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 3 · EJERCICIO 6 — SAX: filtros e informes  (¡SALIÓ EN EL EXAMEN!)
 *  Nivel: ★★☆ (pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Menú:
 *    1. Productos con precio SUPERIOR a uno dado (pedido por teclado).
 *       Mostrar nombre, categoría y precio. Si no hay, decirlo.   ← el del examen
 *    2. Producto más caro y más barato.
 *    3. Stock total por categoría  (Informática: 60, Electrónica: 8...)
 *    0. Salir
 *
 *  LA IDEA CLAVE
 *  El handler es "tonto": solo lee. Para que filtre, le pasamos el dato
 *  ANTES de parsear (handler.precioMinimo = 100;) y él va guardando en
 *  una lista los que cumplen. Cuando parse() acaba, el main muestra la lista.
 *
 *  EJECUTAR:  java practica_examen/T3_xml/Ej06_SAX_Filtrar.java
 * =====================================================================
 */

// PASO 1 · Imports: los de Ej05 + java.util.ArrayList, java.util.LinkedHashMap,
//          java.util.Map, java.util.Scanner.



// PASO 2 · Un handler con todo lo del Ej05 (texto, nombre, categoria, precio, stock)
//   y ADEMÁS:
//     double precioMinimo;                              ← se rellena desde fuera
//     ArrayList<String> caros = new ArrayList<>();      ← resultado opción 1
//     String nombreMasCaro, nombreMasBarato;            ← opción 2
//     double precioMax = -1, precioMin = Double.MAX_VALUE;
//     LinkedHashMap<String, Integer> stockPorCategoria = new LinkedHashMap<>();  ← opción 3
//
//   ¿Por qué LinkedHashMap y no HashMap? Porque mantiene el ORDEN en que
//   metes las claves (las categorías salen en el orden del XML).



// PASO 3 · En endElement, en el case "producto" -> { ... }:
//   - if (precio > precioMinimo) caros.add(nombre + " | " + categoria + " | " + precio + " €");
//   - if (precio > precioMax) { precioMax = precio; nombreMasCaro = nombre; }
//   - igual con el mínimo
//   - stockPorCategoria.put(categoria, stockPorCategoria.getOrDefault(categoria, 0) + stock);
//       getOrDefault(clave, 0) = "dame lo que lleve esa categoría, o 0 si es la primera vez"



// PASO 4 · Un método parsear(double minimo) que crea el parser, crea el handler,
//   le pone handler.precioMinimo = minimo  (¡ANTES del parse!), parsea y lo DEVUELVE.
//   Así cada opción del menú hace:  ProductoHandler h = parsear(...);  y usa sus datos.



// PASO 5 · Opción 1: pide el mínimo, h = parsear(min); si h.caros.isEmpty() → mensaje;
//   si no, recorre y muestra.
//   Opción 2: h = parsear(0); muestra h.nombreMasCaro/h.precioMax y el más barato.
//   Opción 3: h = parsear(0); recorre el mapa:
//        for (Map.Entry<String, Integer> e : h.stockPorCategoria.entrySet())
//            println(e.getKey() + ": " + e.getValue());



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class Ej06_SAX_Filtrar {

    static final String RUTA = "practica_examen/T3_xml/productos.xml";
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int op;
        do {
            System.out.println("\n1. Precio superior a...  2. Más caro/barato  3. Stock por categoría  0. Salir");
            System.out.print("Opción: ");
            try { op = Integer.parseInt(sc.nextLine().trim()); } catch (NumberFormatException e) { op = -1; }
            switch (op) {
                case 1 -> buscarPorPrecio();
                case 2 -> masCaroYBarato();
                case 3 -> stockPorCategoria();
                case 0 -> System.out.println("Adiós");
                default -> System.out.println("Opción no válida");
            }
        } while (op != 0);
    }

    static ProductoHandler parsear(double minimo) throws Exception {
        SAXParser parser = SAXParserFactory.newInstance().newSAXParser();
        ProductoHandler h = new ProductoHandler();
        h.precioMinimo = minimo;
        parser.parse(new File(RUTA), h);
        return h;
    }

    static void buscarPorPrecio() {
        try {
            System.out.print("Precio mínimo: ");
            double minimo = Double.parseDouble(sc.nextLine().trim().replace(',', '.'));
            ProductoHandler h = parsear(minimo);
            if (h.caros.isEmpty()) {
                System.out.println("No hay productos con precio superior a " + minimo);
            } else {
                for (String p : h.caros) System.out.println(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void masCaroYBarato() {
        try {
            ProductoHandler h = parsear(0);
            System.out.println("Más caro: " + h.nombreMasCaro + " (" + h.precioMax + " €)");
            System.out.println("Más barato: " + h.nombreMasBarato + " (" + h.precioMin + " €)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void stockPorCategoria() {
        try {
            ProductoHandler h = parsear(0);
            for (Map.Entry<String, Integer> e : h.stockPorCategoria.entrySet()) {
                System.out.println(e.getKey() + ": " + e.getValue() + " unidades");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class ProductoHandler extends DefaultHandler {
        StringBuilder texto = new StringBuilder();
        String nombre, categoria;
        double precio;
        int stock;

        double precioMinimo;
        ArrayList<String> caros = new ArrayList<>();
        String nombreMasCaro, nombreMasBarato;
        double precioMax = -1, precioMin = Double.MAX_VALUE;
        LinkedHashMap<String, Integer> stockPorCategoria = new LinkedHashMap<>();

        @Override
        public void startElement(String uri, String localName, String qName, Attributes atts) {
            texto.setLength(0);
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            texto.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            String valor = texto.toString().trim();
            switch (qName) {
                case "nombre" -> nombre = valor;
                case "categoria" -> categoria = valor;
                case "precio" -> precio = Double.parseDouble(valor);
                case "stock" -> stock = Integer.parseInt(valor);
                case "producto" -> {
                    if (precio > precioMinimo) {
                        caros.add(nombre + " | " + categoria + " | " + precio + " €");
                    }
                    if (precio > precioMax) { precioMax = precio; nombreMasCaro = nombre; }
                    if (precio < precioMin) { precioMin = precio; nombreMasBarato = nombre; }
                    stockPorCategoria.put(categoria, stockPorCategoria.getOrDefault(categoria, 0) + stock);
                }
            }
        }
    }
}

/*
 */
