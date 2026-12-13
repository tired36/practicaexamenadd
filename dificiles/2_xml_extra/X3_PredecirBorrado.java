/*
 * =====================================================================
 *  DIFÍCILES · X3 — Predice antes de ejecutar: el borrado mal hecho
 *  Nivel: ★★☆
 * =====================================================================
 *
 *  Este programa YA ESTÁ ESCRITO y funciona... pero hace algo mal.
 *  NO LO EJECUTES TODAVÍA.
 *
 *  Tiene 5 productos con stocks [2, 4, 10, 1, 3] y quiere borrar los que
 *  tienen stock < 5 (deberían quedar solo los de stock 10).
 *
 *  1. Lee el método borrarHaciaDelante() y apunta en un papel:
 *       - ¿cuántos productos borra?
 *       - ¿qué stocks quedan?
 *     Hazte una tabla con i, la lista en ese momento y qué mira.
 *  2. Ejecútalo y comprueba.
 *  3. Escribe borrarAlReves() (está vacío abajo) para que funcione bien,
 *     y descomenta su llamada en el main.
 *
 *  No toca ningún fichero: el XML está dentro del programa (en un String)
 *  y no se guarda. Así puedes ejecutarlo todas las veces que quieras.
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java practica_examen/dificiles/2_xml_extra/X3_PredecirBorrado.java
 * =====================================================================
 */

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class X3_PredecirBorrado {

    // El XML en un String. """ ... """ es un "bloque de texto" (varias líneas).
    static final String XML = """
            <productos>
                <producto><nombre>A</nombre><stock>2</stock></producto>
                <producto><nombre>B</nombre><stock>4</stock></producto>
                <producto><nombre>C</nombre><stock>10</stock></producto>
                <producto><nombre>D</nombre><stock>1</stock></producto>
                <producto><nombre>E</nombre><stock>3</stock></producto>
            </productos>
            """;

    public static void main(String[] args) throws Exception {
        System.out.println("=== HACIA DELANTE ===");
        Document doc = cargar();
        borrarHaciaDelante(doc);
        mostrar(doc);

        // ✅ Paso 3 resuelto: ahora se ejecuta también la versión buena, para comparar
        System.out.println("\n=== AL REVÉS ===");
        Document doc2 = cargar();
        borrarAlReves(doc2);
        mostrar(doc2);
    }

    // ⚠️ Este es el que está MAL. Léelo y predice.
    static void borrarHaciaDelante(Document doc) {
        NodeList lista = doc.getElementsByTagName("producto");
        for (int i = 0; i < lista.getLength(); i++) {
            Element p = (Element) lista.item(i);
            int stock = Integer.parseInt(p.getElementsByTagName("stock").item(0).getTextContent());
            if (stock < 5) {
                System.out.println("  i=" + i + " → borro " + p.getElementsByTagName("nombre").item(0).getTextContent()
                        + " (stock " + stock + ")");
                p.getParentNode().removeChild(p);
            }
        }
    }

    // ✅ PASO 3 RESUELTO: igual que el de arriba, cambiando SOLO la línea del for.
    // Al revés: cuando borro el i, los que se mueven son los de DETRÁS (i+1, i+2...),
    // que ya he revisado. Los que me quedan por mirar (i-1, i-2...) siguen en su sitio.
    static void borrarAlReves(Document doc) {
        NodeList lista = doc.getElementsByTagName("producto");
        for (int i = lista.getLength() - 1; i >= 0; i--) {     // desde el último hasta el 0
            Element p = (Element) lista.item(i);
            int stock = Integer.parseInt(p.getElementsByTagName("stock").item(0).getTextContent());
            if (stock < 5) {
                System.out.println("  i=" + i + " → borro " + p.getElementsByTagName("nombre").item(0).getTextContent()
                        + " (stock " + stock + ")");
                p.getParentNode().removeChild(p);               // un nodo se borra pidiéndoselo a su padre
            }
        }
    }

    // Carga el XML desde el String (como builder.parse(new File(...)), pero desde texto)
    static Document cargar() throws Exception {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new ByteArrayInputStream(XML.getBytes(StandardCharsets.UTF_8)));
    }

    static void mostrar(Document doc) {
        NodeList lista = doc.getElementsByTagName("producto");
        System.out.print("Quedan: ");
        for (int i = 0; i < lista.getLength(); i++) {
            Element p = (Element) lista.item(i);
            System.out.print(p.getElementsByTagName("nombre").item(0).getTextContent() + "("
                    + p.getElementsByTagName("stock").item(0).getTextContent() + ") ");
        }
        System.out.println();
    }
}

/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
 *  PREDICCIÓN CORRECTA:
 *
 *    i | lista en ese momento        | mira | ¿borra?
 *    0 | [A2, B4, C10, D1, E3]       | A2   | sí → [B4, C10, D1, E3]
 *    1 | [B4, C10, D1, E3]           | C10  | no   ← ¡B se subió a la posición 0 y nadie lo miró!
 *    2 | [B4, C10, D1, E3]           | D1   | sí → [B4, C10, E3]
 *    3 | 3 < 3 es falso → se acaba   |      |      ← ¡E se subió a la 2 y nadie lo miró!
 *
 *  Borra 2 (A y D). Quedan B(4) C(10) E(3). Debería quedar solo C(10).
 *
 *  borrarAlReves:
 *
 *      static void borrarAlReves(Document doc) {
 *          NodeList lista = doc.getElementsByTagName("producto");
 *          for (int i = lista.getLength() - 1; i >= 0; i--) {
 *              Element p = (Element) lista.item(i);
 *              int stock = Integer.parseInt(p.getElementsByTagName("stock").item(0).getTextContent());
 *              if (stock < 5) {
 *                  p.getParentNode().removeChild(p);
 *              }
 *          }
 *      }
 *
 *  Al revés: cuando borras el i, se mueven los de DETRÁS (i+1, i+2...),
 *  que ya has mirado. Los que te quedan por mirar (i-1, i-2...) siguen en su sitio.
 */
