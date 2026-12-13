// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 3 · EJERCICIO 4 — DOM: eliminar elementos  (¡SALIÓ EN EL EXAMEN!)
 *  Nivel: ★★☆ (explicado + pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO
 *    A) eliminarPorId: pide un id y borra ese producto.
 *    B) eliminarPorStock: pide una cantidad mínima y borra TODOS los
 *       productos cuyo stock sea INFERIOR. Di cuántos se han borrado.
 *  Guarda el XML después.
 *
 *  LA IDEA CLAVE 1: cómo se borra
 *  Un elemento no se puede borrar "a sí mismo": se le pide a su PADRE.
 *      producto.getParentNode().removeChild(producto);
 *
 *  LA IDEA CLAVE 2: ⚠️ LA TRAMPA (por esto suspende mucha gente)
 *  getElementsByTagName devuelve una lista "VIVA": si borras un
 *  elemento, la lista se encoge AL MOMENTO.
 *      Lista: [A, B, C]. i=0 → borras A → lista: [B, C].
 *      i=1 → miras C. ¡¡Te has saltado B!!
 *  SOLUCIÓN: recorrer la lista AL REVÉS (desde el final hasta 0).
 *  Al borrar del final, los de delante no se mueven.
 *
 *  EJECUTAR:  java practica_examen/T3_xml/Ej04_DOM_Eliminar.java
 *  (Restaura productos.xml desde productos_original.xml para repetir.)
 * =====================================================================
 */

// PASO 1 · Imports, clase, RUTA, Scanner, y los métodos cargar() / guardar(doc) /
//          obtenerTexto(...) (iguales que en Ej03).



// PASO 2 · main: un mini-menú  1. Eliminar por id  2. Eliminar por stock  0. Salir



// PASO 3 · eliminarPorId():
//   recorre (aquí da igual el sentido porque haces break tras borrar),
//   si p.getAttribute("id").equals(id):
//
//        p.getParentNode().removeChild(p);
//
//   encontrado = true; break;   y fuera del bucle: guardar si encontrado.



// PASO 4 · eliminarPorStock():  ← el del examen
//   int minimo = ...;  NodeList lista = doc.getElementsByTagName("producto");
//   int borrados = 0;
//   El for AL REVÉS (escríbelo despacio, es la clave del ejercicio):
//
//        for (int i = lista.getLength() - 1; i >= 0; i--) {
//
//   dentro: Element p = (Element) lista.item(i);
//           int stock = Integer.parseInt(obtenerTexto(p, "stock"));
//           si stock < minimo → removeChild y borrados++
//   fuera: guardar(doc) y "Productos eliminados: " + borrados



// PASO 5 (experimento) · Cambia el for a la forma normal (i = 0; i < ...; i++),
//   restaura el XML original y prueba con mínimo 9. Con el XML original
//   deberían irse 4 productos (ids 3, 4, 5, 6). ¿Cuántos se borran ahora? ¿Por qué?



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

public class Ej04_DOM_Eliminar {

    static final String RUTA = "practica_examen/T3_xml/productos.xml";
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int op;
        do {
            System.out.println("\n1. Eliminar por id  2. Eliminar por stock mínimo  0. Salir");
            System.out.print("Opción: ");
            try { op = Integer.parseInt(sc.nextLine().trim()); } catch (NumberFormatException e) { op = -1; }
            switch (op) {
                case 1 -> eliminarPorId();
                case 2 -> eliminarPorStock();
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

    static void eliminarPorId() {
        try {
            Document doc = cargar();
            System.out.print("Id a eliminar: ");
            String id = sc.nextLine().trim();
            NodeList lista = doc.getElementsByTagName("producto");
            boolean encontrado = false;
            for (int i = 0; i < lista.getLength(); i++) {
                Element p = (Element) lista.item(i);
                if (p.getAttribute("id").equals(id)) {
                    p.getParentNode().removeChild(p);
                    encontrado = true;
                    break;
                }
            }
            if (encontrado) {
                guardar(doc);
                System.out.println("Producto " + id + " eliminado.");
            } else {
                System.out.println("No existe el producto " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void eliminarPorStock() {
        try {
            Document doc = cargar();
            System.out.print("Stock mínimo: ");
            int minimo = Integer.parseInt(sc.nextLine().trim());
            NodeList lista = doc.getElementsByTagName("producto");
            int borrados = 0;
            for (int i = lista.getLength() - 1; i >= 0; i--) {
                Element p = (Element) lista.item(i);
                int stock = Integer.parseInt(obtenerTexto(p, "stock"));
                if (stock < minimo) {
                    System.out.println("Elimino: " + obtenerTexto(p, "nombre") + " (stock " + stock + ")");
                    p.getParentNode().removeChild(p);
                    borrados++;
                }
            }
            guardar(doc);
            System.out.println("Productos eliminados: " + borrados);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

/*
 *
 *  RESPUESTA AL EXPERIMENTO: hacia delante se borran menos de los que deberían,
 *  porque al borrar uno, el siguiente "sube" a su posición y el i++ lo salta.
 *  (Con stocks 10,50,5,3,8,2 y mínimo 9: borra el 5, el 3 se sube y se salta,
 *   borra el 8, el 2 se sube y se salta → solo 2 de 4.)
 */
