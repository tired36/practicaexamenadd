// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  DIFÍCILES · X4 — Te cambian la estructura del XML
 *  Nivel: ★★★ (pistas; solución abajo del todo)
 * =====================================================================
 *
 *  En el examen te pueden dar un XML DISTINTO al de tus apuntes. Lo que
 *  cambia es DÓNDE está cada dato. La forma de recorrer es la misma.
 *
 *  tienda.xml (en esta carpeta):
 *
 *      <tienda>
 *          <categoria nombre="Informática">                 ← la categoría es el PADRE, y su nombre un ATRIBUTO
 *              <producto id="1" precio="650.00">            ← el precio es un ATRIBUTO
 *                  <nombre>Portátil Lenovo</nombre>         ← el nombre y el stock son HIJOS
 *                  <stock>10</stock>
 *              </producto>
 *          ...
 *
 *  ENUNCIADO
 *    a) [DOM] mostrarDOM(): por cada producto →  "Portátil Lenovo | Informática | 650.00 €"
 *    b) [SAX] precioMedioSAX(): precio medio de todos los productos.
 *    c) [SAX] Añade al handler el stock total POR CATEGORÍA y muéstralo:
 *         Informática: 60    Hogar: 10
 *
 *  ANTES DE ESCRIBIR: dibuja el árbol en un papel y señala dónde está
 *  cada dato (atributo del producto, hijo del producto, atributo del padre).
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java practica_examen/dificiles/2_xml_extra/X4_OtraEstructura.java
 * =====================================================================
 */

// PASO 1 · Imports: los de DOM (DocumentBuilderFactory, Document, Element, NodeList),
//   los de SAX (SAXParser, SAXParserFactory, Attributes, DefaultHandler),
//   java.io.File y java.util.LinkedHashMap.
//   Clase X4_OtraEstructura con  RUTA = "practica_examen/dificiles/2_xml_extra/tienda.xml"



// PASO 2 · main: llama a mostrarDOM() y a precioMedioSAX(). Con throws Exception vale.



// PASO 3 · mostrarDOM():
//   - recorre doc.getElementsByTagName("producto")
//   - nombre → hijo:              p.getElementsByTagName("nombre").item(0).getTextContent()
//   - precio → atributo del producto: p.getAttribute("precio")
//   - categoría → atributo del PADRE:
//        Element cat = (Element) p.getParentNode();
//        cat.getAttribute("nombre")
//   ¿Por qué el (Element)? getParentNode() devuelve Node, y getAttribute es de Element.



// PASO 4 · El handler SAX:
//   - El precio está en un ATRIBUTO de <producto> → se lee en startElement:
//        if (qName.equals("producto")) { suma += Double.parseDouble(atts.getValue("precio")); contador++; }
//   - La categoría está en un atributo de <categoria> → también en startElement:
//        if (qName.equals("categoria")) categoriaActual = atts.getValue("nombre");
//   - El stock es un HIJO → endElement("stock"), como siempre (con el StringBuilder).
//     Ahí sumas al mapa:  stockPorCategoria.merge(categoriaActual, stock, Integer::sum);
//   OJO: aquí la categoría llega ANTES que sus productos (es el padre), así
//   que cuando cierras un <stock> ya sabes de qué categoría es.



// PASO 5 · precioMedioSAX(): crea parser + handler, parse, y muestra suma / contador
//   y el mapa (for Map.Entry... o directamente println del mapa).



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.File;
import java.util.LinkedHashMap;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class X4_OtraEstructura {

    static final String RUTA = "practica_examen/dificiles/2_xml_extra/tienda.xml";

    public static void main(String[] args) throws Exception {
        mostrarDOM();
        precioMedioSAX();
    }

    static void mostrarDOM() throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(RUTA));
        NodeList lista = doc.getElementsByTagName("producto");
        System.out.println("=== DOM ===");
        for (int i = 0; i < lista.getLength(); i++) {
            Element p = (Element) lista.item(i);
            String nombre = p.getElementsByTagName("nombre").item(0).getTextContent();
            String precio = p.getAttribute("precio");
            Element cat = (Element) p.getParentNode();
            System.out.println(nombre + " | " + cat.getAttribute("nombre") + " | " + precio + " €");
        }
    }

    static void precioMedioSAX() throws Exception {
        SAXParser parser = SAXParserFactory.newInstance().newSAXParser();
        TiendaHandler h = new TiendaHandler();
        parser.parse(new File(RUTA), h);
        System.out.println("\n=== SAX ===");
        if (h.contador > 0) {
            System.out.printf("Precio medio: %.2f €%n", h.suma / h.contador);
        }
        System.out.println("Stock por categoría: " + h.stockPorCategoria);
    }

    static class TiendaHandler extends DefaultHandler {
        StringBuilder texto = new StringBuilder();
        String categoriaActual;
        double suma = 0;
        int contador = 0;
        LinkedHashMap<String, Integer> stockPorCategoria = new LinkedHashMap<>();

        @Override
        public void startElement(String uri, String localName, String qName, Attributes atts) {
            texto.setLength(0);
            if (qName.equals("categoria")) {
                categoriaActual = atts.getValue("nombre");
            }
            if (qName.equals("producto")) {
                suma += Double.parseDouble(atts.getValue("precio"));
                contador++;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            texto.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            if (qName.equals("stock")) {
                int stock = Integer.parseInt(texto.toString().trim());
                stockPorCategoria.merge(categoriaActual, stock, Integer::sum);
            }
        }
    }
}

/*
 *
 *  SALIDA ESPERADA
 *      === DOM ===
 *      Portátil Lenovo | Informática | 650.00 €
 *      Ratón Logitech | Informática | 25.50 €
 *      Silla Gaming | Hogar | 150.00 €
 *      Lámpara LED | Hogar | 19.95 €
 *      === SAX ===
 *      Precio medio: 211,36 €
 *      Stock por categoría: {Informática=60, Hogar=10}
 *
 *  LA LECCIÓN: antes de reutilizar código de tus apuntes, mira el XML que te dan y
 *  pregúntate de cada dato: ¿es atributo o hijo? ¿de quién?
 *     atributo del elemento → DOM: getAttribute     SAX: startElement + atts.getValue
 *     hijo con texto        → DOM: getElementsByTagName(...).item(0).getTextContent()
 *                             SAX: endElement + el StringBuilder
 *     dato del padre        → DOM: getParentNode()  SAX: guárdalo en una variable al abrir el padre
 */
