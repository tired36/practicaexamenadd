// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 3 · EJERCICIO 1 — DOM: cargar un XML y leerlo
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Lee productos.xml con DOM y muestra:
 *    - el nombre del elemento raíz
 *    - cada producto: id, nombre, categoría, precio y stock
 *    - el stock total
 *
 *  LA IDEA CLAVE
 *  DOM carga todo el XML en memoria como un ÁRBOL de nodos:
 *
 *      <productos>                 ← raíz (Element)
 *         <producto id="1">        ← Element con un ATRIBUTO
 *            <nombre>Portátil</nombre>   ← Element cuyo TEXTO es "Portátil"
 *
 *  - Atributo → está DENTRO de la etiqueta de apertura → getAttribute("id")
 *  - Texto    → está ENTRE apertura y cierre         → getTextContent()
 *
 *  Para cargarlo hay una "receta" de 3 líneas que SIEMPRE es igual:
 *      Factory → Builder → parse(fichero) → Document
 *
 *  EJECUTAR:  java practica_examen/T3_xml/Ej01_DOM_Leer.java
 * =====================================================================
 */

// ─── PASO 1 · Imports ────────────────────────────────────────────────
// javax.xml.parsers → las clases para CARGAR el XML (factory y builder)
// org.w3c.dom       → las clases del ÁRBOL (Document, Element, NodeList)
// java.io.File      → para indicar el fichero
//
import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;


public class Ej01_DOM_Leer {


    static final String RUTA = "practica_examen/T3_xml/productos.xml";


    // ─── PASO 2 · main con try/catch(Exception) ──────────────────────
    // parse() puede lanzar varias excepciones distintas (IOException,
    // SAXException, ParserConfigurationException...). Para no poner
    // tres catch, capturamos Exception, que es la "madre" de todas.
    //
    public static void main(String[] args) {
        try {


            // ─── PASO 3 · Cargar el documento (LA RECETA) ────────────
            // 1. La fábrica: newInstance() (no se hace new).
            // 2. El constructor de documentos, sacado de la fábrica.
            // 3. parse() lee el fichero y devuelve el árbol: el Document.
            // 4. normalize() junta textos partidos y deja el árbol limpio.
            //
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(RUTA));
            doc.getDocumentElement().normalize();


            // ─── PASO 4 · La raíz ────────────────────────────────────
            // getDocumentElement() = el elemento raíz (<productos>).
            // getNodeName() = el nombre de la etiqueta.
            //
            System.out.println("Raíz: " + doc.getDocumentElement().getNodeName());


            // ─── PASO 5 · Todos los <producto> ───────────────────────
            // getElementsByTagName("producto") busca TODOS los <producto>
            // del documento, estén donde estén. Devuelve una NodeList.
            // NodeList NO es un ArrayList: se recorre con un for clásico,
            // getLength() para el tamaño e item(i) para cada elemento.
            //
            NodeList lista = doc.getElementsByTagName("producto");
            System.out.println("Hay " + lista.getLength() + " productos\n");
            int stockTotal = 0;


            // ─── PASO 6 · Recorrer ───────────────────────────────────
            // item(i) devuelve un Node (nodo genérico). Lo convertimos
            // ("cast") a Element porque Element tiene getAttribute() y
            // getElementsByTagName(), y Node no.
            //
            for (int i = 0; i < lista.getLength(); i++) {
                Element producto = (Element) lista.item(i);


                // Atributo id → getAttribute
                // Hijos de texto → con nuestro método obtenerTexto (paso 7)
                //
                    String id = producto.getAttribute("id");
                    String nombre = obtenerTexto(producto, "nombre");
                    String categoria = obtenerTexto(producto, "categoria");
                    double precio = Double.parseDouble(obtenerTexto(producto, "precio"));
                    int stock = Integer.parseInt(obtenerTexto(producto, "stock"));
                
                    System.out.printf("[%s] %-18s %-12s %8.2f €  stock: %d%n",
                            id, nombre, categoria, precio, stock);
                    stockTotal += stock;
                }
                //
                // Todo lo del XML llega como TEXTO: para operar con el
                // precio o el stock hay que convertir (parseDouble/parseInt).


            System.out.println("\nStock total: " + stockTotal + " unidades");


            } catch (Exception e) {
                e.printStackTrace();
            }
    }


    // ─── PASO 7 · Método de ayuda obtenerTexto ───────────────────────
    // Para sacar el texto de <nombre> dentro de un producto hay que hacer:
    //   producto.getElementsByTagName("nombre")  → lista de <nombre> de ESE producto
    //           .item(0)                         → el primero (solo hay uno)
    //           .getTextContent()                → su texto
    // Como lo repetimos mil veces, lo metemos en un método.
    //
    static String obtenerTexto(Element padre, String etiqueta) {
        return padre.getElementsByTagName(etiqueta).item(0).getTextContent();
    }
}


/*
 *  SALIDA ESPERADA
 *      Raíz: productos
 *      Hay 6 productos
 *
 *      [1] Portátil Lenovo    Informática    650,00 €  stock: 10
 *      [2] Ratón Logitech     Informática     25,50 €  stock: 50
 *      ...
 *      Stock total: 78 unidades
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿Por qué (Element) lista.item(i)?  → item() devuelve Node, y
 *    getAttribute/getElementsByTagName son de Element.
 *  - ¿Para qué normalize()?  → une nodos de texto partidos.
 *  - ¿doc.getElementsByTagName vs producto.getElementsByTagName?
 *    → el primero busca en todo el XML; el segundo solo dentro de ese producto.
 *
 *  RETO EXTRA (sin ayuda)
 *  Muestra solo los productos de la categoría "Hogar" y su precio medio.
 */
