// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 3 · EJERCICIO 7 — XPath: buscar en el XML con "rutas"
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Sobre productos.xml, usando XPath:
 *    1. Nombres de todos los productos.
 *    2. El producto con id = 3.
 *    3. Productos con precio > 100.
 *    4. Productos de la categoría "Hogar".
 *    5. Cuántos productos hay (count).
 *
 *  LA IDEA CLAVE
 *  XPath es un "buscador" que va ENCIMA de DOM. En vez de recorrer con
 *  bucles e ifs, escribes una ruta y te devuelve lo que encaja:
 *
 *      /productos/producto            → los <producto> hijos de <productos>
 *      //producto                     → todos los <producto>, estén donde estén
 *      //producto[@id='3']            → el que tiene el ATRIBUTO id = 3   (@ = atributo)
 *      //producto[precio>100]         → los que tienen un HIJO precio > 100
 *      //producto/nombre/text()       → el TEXTO de los <nombre>
 *      count(//producto)              → un número
 *
 *  EJECUTAR:  java practica_examen/T3_xml/Ej07_XPath.java
 * =====================================================================
 */

// ─── PASO 1 · Imports ────────────────────────────────────────────────
// Los de DOM para cargar + los de javax.xml.xpath.
//
import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;


public class Ej07_XPath {


    public static void main(String[] args) {
        try {


            // ─── PASO 2 · Cargar con DOM (como siempre) ──────────────
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(new File("practica_examen/T3_xml/productos.xml"));


            // ─── PASO 3 · Crear el objeto XPath ──────────────────────
            // Misma idea de siempre: una fábrica y de ella sacamos el objeto.
            //
            XPath xpath = XPathFactory.newInstance().newXPath();


            // ─── PASO 4 · Consulta 1: nombres ────────────────────────
            // evaluate(expresión, dónde buscar, qué tipo quiero que devuelva)
            //   XPathConstants.NODESET → una lista de nodos (NodeList)
            //   XPathConstants.NUMBER  → un número (Double)
            //   XPathConstants.STRING  → un texto
            // El (NodeList) delante es un cast: evaluate devuelve Object.
            //
            NodeList nombres = (NodeList) xpath.evaluate("//producto/nombre", doc, XPathConstants.NODESET);
            System.out.println("1) Todos los nombres:");
            for (int i = 0; i < nombres.getLength(); i++) {
                System.out.println("   - " + nombres.item(i).getTextContent());
            }


            // ─── PASO 5 · Consulta 2: por atributo ───────────────────
            // @id = el atributo id. El valor va entre comillas SIMPLES
            // (porque la expresión ya está entre comillas dobles de Java).
            // Como esperamos UN resultado, cogemos item(0).
            //
            NodeList p3 = (NodeList) xpath.evaluate("//producto[@id='3']", doc, XPathConstants.NODESET);
            if (p3.getLength() > 0) {
                Element e = (Element) p3.item(0);
                System.out.println("2) Producto 3: " + e.getElementsByTagName("nombre").item(0).getTextContent());
            }


            // ─── PASO 6 · Consulta 3: condición sobre un hijo ────────
            // [precio>100] → XPath convierte el texto del <precio> en
            // número y compara. Ojo: aquí SIN @ porque precio es un hijo,
            // no un atributo.
            //
            NodeList caros = (NodeList) xpath.evaluate("//producto[precio>100]/nombre", doc, XPathConstants.NODESET);
            System.out.println("3) Precio > 100:");
            for (int i = 0; i < caros.getLength(); i++) {
                System.out.println("   - " + caros.item(i).getTextContent());
            }


            // ─── PASO 7 · Consulta 4: condición de texto ─────────────
            NodeList hogar = (NodeList) xpath.evaluate("//producto[categoria='Hogar']/nombre", doc, XPathConstants.NODESET);
            System.out.println("4) Categoría Hogar:");
            for (int i = 0; i < hogar.getLength(); i++) {
                System.out.println("   - " + hogar.item(i).getTextContent());
            }


            // ─── PASO 8 · Consulta 5: contar ─────────────────────────
            // count() devuelve un número → XPathConstants.NUMBER → Double.
            // .intValue() para quitarle los decimales.
            //
            Double total = (Double) xpath.evaluate("count(//producto)", doc, XPathConstants.NUMBER);
            System.out.println("5) Total de productos: " + total.intValue());


            } catch (Exception e) {
                e.printStackTrace();
            }
    }
}


/*
 *  SALIDA ESPERADA (con el XML original)
 *      1) Todos los nombres:
 *         - Portátil Lenovo  ... (los 6)
 *      2) Producto 3: Televisor Samsung
 *      3) Precio > 100:
 *         - Portátil Lenovo
 *         - Televisor Samsung
 *         - Silla Gaming
 *      4) Categoría Hogar:
 *         - Silla Gaming
 *         - Lámpara LED
 *      5) Total de productos: 6
 *
 *  RETO EXTRA (sin ayuda)
 *  - Suma de todo el stock:  sum(//producto/stock)       (NUMBER)
 *  - Nombre del producto 5:  //producto[@id='5']/nombre  (STRING)
 *  - Productos con stock < 5 y categoría Electrónica:
 *        //producto[stock<5 and categoria='Electrónica']
 */
