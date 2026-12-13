// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 3 · EJERCICIO 2 — DOM: añadir un producto y GUARDAR el XML
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Pide por teclado nombre, categoría, precio y stock. Crea un nuevo
 *  <producto> con id = (id más alto + 1) y guárdalo en productos.xml.
 *
 *  LA IDEA CLAVE
 *  1. Con DOM modificas el árbol EN MEMORIA.
 *  2. Si no lo GUARDAS con un Transformer, el fichero no cambia.
 *     (Esto es lo que más se olvida en el examen.)
 *
 *  Crear un elemento son siempre 3 pasos:
 *      Element e = doc.createElement("nombre");   ← crearlo (aún suelto)
 *      e.setTextContent("Teclado");                ← darle texto
 *      padre.appendChild(e);                       ← colgarlo de su padre
 *
 *  ⚠️ Este ejercicio MODIFICA productos.xml. Para volver al original:
 *     copia productos_original.xml encima.
 *
 *  EJECUTAR:  java practica_examen/T3_xml/Ej02_DOM_Anadir.java
 * =====================================================================
 */

// ─── PASO 1 · Imports ────────────────────────────────────────────────
// Además de los de leer, ahora necesitamos los de GUARDAR (javax.xml.transform).
//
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


public class Ej02_DOM_Anadir {


    static final String RUTA = "practica_examen/T3_xml/productos.xml";


    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {


            // ─── PASO 2 · Cargar ─────────────────────────────────────
            // Ahora en UNA línea encadenada (hace lo mismo que las 3 del Ej01).
            //
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(RUTA));
            doc.getDocumentElement().normalize();


            // ─── PASO 3 · Calcular el siguiente id ───────────────────
            // Recorremos todos los productos y nos quedamos con el id
            // más alto. El nuevo será ese + 1.
            //
            NodeList lista = doc.getElementsByTagName("producto");
            int maxId = 0;
            for (int i = 0; i < lista.getLength(); i++) {
                Element p = (Element) lista.item(i);
                int id = Integer.parseInt(p.getAttribute("id"));
                if (id > maxId) maxId = id;
            }
            int nuevoId = maxId + 1;


            // ─── PASO 4 · Pedir los datos ────────────────────────────
            System.out.print("Nombre: ");
            String nombre = sc.nextLine();
            System.out.print("Categoría: ");
            String categoria = sc.nextLine();
            System.out.print("Precio: ");
            String precio = sc.nextLine().replace(',', '.');
            System.out.print("Stock: ");
            String stock = sc.nextLine();
            //
            // Los guardamos como String porque en el XML todo es texto.
            // replace(',', '.') para que "12,5" quede "12.5" en el XML.


            // ─── PASO 5 · Crear <producto id="7"> ────────────────────
            // setAttribute pone un atributo. Recibe Strings, por eso
            // String.valueOf(nuevoId) (o "" + nuevoId).
            //
            Element producto = doc.createElement("producto");
            producto.setAttribute("id", String.valueOf(nuevoId));


            // ─── PASO 6 · Crear los hijos con el método de ayuda ─────
            // anadirHijo (paso 9) hace los 3 pasos: crear, texto, colgar.
            //
            anadirHijo(doc, producto, "nombre", nombre);
            anadirHijo(doc, producto, "categoria", categoria);
            anadirHijo(doc, producto, "precio", precio);
            anadirHijo(doc, producto, "stock", stock);


            // ─── PASO 7 · Colgar el producto de la raíz ──────────────
            // Hasta aquí el producto existía pero "flotando". appendChild
            // lo engancha a <productos> (al final).
            //
            doc.getDocumentElement().appendChild(producto);


            // ─── PASO 8 · GUARDAR ────────────────────────────────────
            guardar(doc);
            System.out.println("Producto " + nuevoId + " añadido y guardado.");


            } catch (Exception e) {
                e.printStackTrace();
            }
    }


    // ─── PASO 9 · anadirHijo ─────────────────────────────────────────
    static void anadirHijo(Document doc, Element padre, String etiqueta, String texto) {
        Element hijo = doc.createElement(etiqueta);
        hijo.setTextContent(texto);
        padre.appendChild(hijo);
    }


    // ─── PASO 10 · guardar (LA OTRA RECETA FIJA) ─────────────────────
    // El Transformer "transforma" el árbol de memoria en un fichero:
    //     DOMSource(doc)      = DE dónde (el árbol en memoria)
    //     StreamResult(file)  = A dónde (el fichero)
    // INDENT "yes" = con sangría, para que se pueda leer.
    //
    static void guardar(Document doc) throws Exception {
        Transformer t = TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.transform(new DOMSource(doc), new StreamResult(new File(RUTA)));
    }
}


/*
 *  SALIDA ESPERADA
 *      Nombre: Teclado Mecánico
 *      Categoría: Informática
 *      Precio: 79,90
 *      Stock: 15
 *      Producto 7 añadido y guardado.
 *  Abre productos.xml: al final aparece <producto id="7">...
 *
 *  ¿VES LÍNEAS EN BLANCO DE MÁS EN EL XML? Es normal: el Transformer
 *  mantiene los espacios que ya había y añade los suyos. No es un error.
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿Qué pasa si no llamas a guardar()? → el XML NO cambia; solo cambió la memoria.
 *  - ¿Puedo hacer esto con SAX? → NO. SAX solo lee.
 */
