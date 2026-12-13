// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  DIFÍCILES · X5 — DOM: añadir un campo nuevo a TODOS los productos
 *  Nivel: ★★☆ (pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO (sobre productos.xml de ESTA carpeta)
 *  1. Añade a cada <producto> un hijo <valor> con precio × stock
 *     (2 decimales y con PUNTO, ej: 6500.00) y guarda.
 *  2. Añade a cada <producto> un ATRIBUTO  oferta="si"  si el precio
 *     es menor de 50, y oferta="no" si no.
 *  3. Si ejecutas el programa DOS veces, no puede haber dos <valor>
 *     en el mismo producto.
 *  4. Al final muestra cada producto: "Portátil Lenovo | valor 6500.00 | oferta no"
 *
 *  Para volver a empezar: copia productos_original.xml encima de productos.xml.
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java practica_examen/dificiles/2_xml_extra/X5_AnadirCampoATodos.java
 * =====================================================================
 */

// PASO 1 · Imports: los de DOM y los del Transformer (como en T3_xml/Ej02_DOM_Anadir).
//   RUTA = "practica_examen/dificiles/2_xml_extra/productos.xml"
//   Copia también tus métodos de ayuda: cargar(), guardar(doc), obtenerTexto(...), anadirHijo(...)



// PASO 2 · Recorre los productos. Para cada uno:
//   - precio y stock → con obtenerTexto + parseDouble / parseInt
//   - String valor = String.format("%.2f", precio * stock).replace(',', '.');
//     ¿Por qué el replace? Si no, en español se guarda "6500,00" y el próximo
//     parseDouble explota.



// PASO 3 · El "no duplicar":
//   p.getElementsByTagName("valor").getLength() == 0  → todavía no tiene <valor>
//   Solo entonces llamas a anadirHijo(doc, p, "valor", valor).
//   (Alternativa: si ya existe, actualizar su texto con setTextContent.)



// PASO 4 · El atributo: p.setAttribute("oferta", precio < 50 ? "si" : "no");
//   setAttribute, si el atributo ya existe, lo CAMBIA (no lo duplica). Por eso
//   aquí no hace falta comprobar nada.



// PASO 5 · guardar(doc) y luego mostrar.
//   ¿Hace falta recorrer al revés en este ejercicio? Piénsalo antes de mirar.



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class X5_AnadirCampoATodos {

    static final String RUTA = "practica_examen/dificiles/2_xml_extra/productos.xml";

    public static void main(String[] args) throws Exception {
        Document doc = cargar();
        NodeList lista = doc.getElementsByTagName("producto");

        for (int i = 0; i < lista.getLength(); i++) {
            Element p = (Element) lista.item(i);
            double precio = Double.parseDouble(obtenerTexto(p, "precio"));
            int stock = Integer.parseInt(obtenerTexto(p, "stock"));
            String valor = String.format("%.2f", precio * stock).replace(',', '.');

            if (p.getElementsByTagName("valor").getLength() == 0) {
                anadirHijo(doc, p, "valor", valor);
            } else {
                p.getElementsByTagName("valor").item(0).setTextContent(valor);
            }
            p.setAttribute("oferta", precio < 50 ? "si" : "no");
        }
        guardar(doc);

        for (int i = 0; i < lista.getLength(); i++) {
            Element p = (Element) lista.item(i);
            System.out.println(obtenerTexto(p, "nombre") + " | valor " + obtenerTexto(p, "valor")
                    + " | oferta " + p.getAttribute("oferta"));
        }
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

    static void anadirHijo(Document doc, Element padre, String etiqueta, String texto) {
        Element hijo = doc.createElement(etiqueta);
        hijo.setTextContent(texto);
        padre.appendChild(hijo);
    }
}

/*
 *
 *  ¿AL REVÉS? No hace falta. No borras ningún <producto>: añades cosas DENTRO
 *  de cada uno, y la lista de productos no cambia de tamaño. El "al revés"
 *  solo es necesario cuando quitas elementos de la misma lista que recorres.
 *
 *  SALIDA ESPERADA (primera vez, desde el original)
 *      Portátil Lenovo | valor 6500.00 | oferta no
 *      Ratón Logitech | valor 1275.00 | oferta si
 *      Televisor Samsung | valor 2499.95 | oferta no
 *      Auriculares Sony | valor 269.70 | oferta no
 *      Silla Gaming | valor 1200.00 | oferta no
 *      Lámpara LED | valor 39.90 | oferta si
 */
