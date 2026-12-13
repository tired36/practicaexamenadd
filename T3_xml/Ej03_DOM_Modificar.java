// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 3 · EJERCICIO 3 — DOM: modificar datos
 *  Nivel: ★★☆ (pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Menú con:
 *    1. Subir precios de una categoría un X %   (ej: Hogar, 10 → precio × 1.10)
 *    2. Cambiar el stock de un producto por id
 *    3. Mostrar productos (para comprobar)
 *    0. Salir
 *  Cada cambio se guarda en productos.xml.
 *
 *  LA IDEA CLAVE
 *  Para cambiar el texto de un elemento: localizarlo y setTextContent(nuevo).
 *      Element precio = (Element) producto.getElementsByTagName("precio").item(0);
 *      precio.setTextContent("99.90");
 *  Y para un atributo: producto.setAttribute("id", "8");
 *
 *  EJECUTAR:  java practica_examen/T3_xml/Ej03_DOM_Modificar.java
 * =====================================================================
 */

// PASO 1 · Imports: los mismos que Ej02 (parsers, transform, dom, File, Scanner).
//          Clase Ej03_DOM_Modificar, RUTA y un Scanner static.



// PASO 2 · Métodos de ayuda (cópialos de Ej01/Ej02, que para eso están):
//   cargar() → devuelve el Document      guardar(doc)      obtenerTexto(elemento, etiqueta)



// PASO 3 · main con el menú do-while/switch.



// PASO 4 · subirPrecios():
//   - pide categoría y porcentaje (double)
//   - recorre los productos; si obtenerTexto(p,"categoria").equalsIgnoreCase(cat):
//         Element precioEl = (Element) p.getElementsByTagName("precio").item(0);
//         double nuevo = Double.parseDouble(precioEl.getTextContent()) * (1 + porcentaje / 100);
//         precioEl.setTextContent(String.format("%.2f", nuevo).replace(',', '.'));
//         contador++
//   - si contador > 0 → guardar; si no → "no hay productos de esa categoría"
//
//   ¿Por qué el replace(',', '.')? En España, String.format("%.2f") escribe "12,50".
//   Si guardas eso, el siguiente parseDouble("12,50") EXPLOTA. En el XML siempre punto.



// PASO 5 · cambiarStock():
//   - pide id (String) y nuevo stock
//   - recorre; si p.getAttribute("id").equals(id) → setTextContent del <stock>,
//     encontrado = true, break (ya no hace falta seguir)
//   - guardar solo si se encontró



// PASO 6 · mostrar(): como Ej01 (id, nombre, categoría, precio, stock).



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.File;
import java.util.Scanner;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class Ej03_DOM_Modificar {

    static final String RUTA = "practica_examen/T3_xml/productos.xml";
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int op;
        do {
            System.out.println("\n1. Subir precios por categoría  2. Cambiar stock  3. Mostrar  0. Salir");
            System.out.print("Opción: ");
            try { op = Integer.parseInt(sc.nextLine().trim()); } catch (NumberFormatException e) { op = -1; }
            switch (op) {
                case 1 -> subirPrecios();
                case 2 -> cambiarStock();
                case 3 -> mostrar();
                case 0 -> System.out.println("Adiós");
                default -> System.out.println("Opción no válida");
            }
        } while (op != 0);
    }

    static Document cargar() throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(RUTA));
        doc.getDocumentElement().normalize();
        return doc;
    }

    static void guardar(Document doc) throws Exception {
        Transformer t = TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.transform(new DOMSource(doc), new StreamResult(new File(RUTA)));
    }

    static String obtenerTexto(Element padre, String etiqueta) {
        return padre.getElementsByTagName(etiqueta).item(0).getTextContent();
    }

    static void subirPrecios() {
        try {
            Document doc = cargar();
            System.out.print("Categoría: ");
            String categoria = sc.nextLine().trim();
            System.out.print("Porcentaje de subida: ");
            double porcentaje = Double.parseDouble(sc.nextLine().trim().replace(',', '.'));

            NodeList lista = doc.getElementsByTagName("producto");
            int contador = 0;
            for (int i = 0; i < lista.getLength(); i++) {
                Element p = (Element) lista.item(i);
                if (obtenerTexto(p, "categoria").equalsIgnoreCase(categoria)) {
                    Element precioEl = (Element) p.getElementsByTagName("precio").item(0);
                    double nuevo = Double.parseDouble(precioEl.getTextContent()) * (1 + porcentaje / 100);
                    precioEl.setTextContent(String.format("%.2f", nuevo).replace(',', '.'));
                    contador++;
                }
            }
            if (contador > 0) {
                guardar(doc);
                System.out.println("Actualizados " + contador + " productos.");
            } else {
                System.out.println("No hay productos de la categoría " + categoria);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void cambiarStock() {
        try {
            Document doc = cargar();
            System.out.print("Id del producto: ");
            String id = sc.nextLine().trim();
            System.out.print("Nuevo stock: ");
            int nuevoStock = Integer.parseInt(sc.nextLine().trim());

            NodeList lista = doc.getElementsByTagName("producto");
            boolean encontrado = false;
            for (int i = 0; i < lista.getLength(); i++) {
                Element p = (Element) lista.item(i);
                if (p.getAttribute("id").equals(id)) {
                    p.getElementsByTagName("stock").item(0).setTextContent(String.valueOf(nuevoStock));
                    encontrado = true;
                    break;
                }
            }
            if (encontrado) {
                guardar(doc);
                System.out.println("Stock actualizado.");
            } else {
                System.out.println("No existe el producto " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void mostrar() {
        try {
            NodeList lista = cargar().getElementsByTagName("producto");
            for (int i = 0; i < lista.getLength(); i++) {
                Element p = (Element) lista.item(i);
                System.out.println("[" + p.getAttribute("id") + "] " + obtenerTexto(p, "nombre")
                        + " | " + obtenerTexto(p, "categoria") + " | " + obtenerTexto(p, "precio")
                        + " € | stock " + obtenerTexto(p, "stock"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

/*
 *
 *  NOTA: fíjate en que .item(0).setTextContent(...) funciona directamente sobre
 *  el Node, sin cast: setTextContent es de Node. El cast a Element solo hace falta
 *  para getAttribute / getElementsByTagName.
 */
