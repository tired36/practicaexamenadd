import java.io.File;
import java.util.Scanner;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

// DOM: carga el XML entero en memoria como un árbol de nodos.
// Se puede leer, cambiar y añadir cosas, y luego guardarlo con Transformer.
public class DOMManager {
    
    // ruta relativa: hay que ejecutar desde la carpeta donde está productos.xml
    private static final String RUTA_XML = "productos.xml";

    // ==========================================================
    // Método 1: Mostrar todos los productos
    // ==========================================================
    public static void mostrarProductos() {
        try {
            Document doc = cargarDocumento();
            // lista con todos los <producto> del documento
            NodeList lista = doc.getElementsByTagName("producto");

            System.out.println("\n=== LISTA DE PRODUCTOS ===");

            // Recorremos los productos y mostramos sus datos
            for (int i = 0; i < lista.getLength(); i++) {
                // item(i) devuelve un Node; lo pasamos a Element para poder usar getElementsByTagName
                Element producto = (Element) lista.item(i);

                System.out.println("Nombre: " + obtenerTexto(producto, "nombre")
                        + " | Categoría: " + obtenerTexto(producto, "categoria")
                        + " | Precio: " + obtenerTexto(producto, "precio") + " €"
                        + " | Stock: " + obtenerTexto(producto, "stock"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==========================================================
    // Método 2: Añadir nuevo producto
    // ==========================================================
    public static void agregarProducto() {
        Scanner sc = GestorProductosXML.TECLADO; // UN solo Scanner para todo el programa (ver GestorProductosXML)
        try {
            Document doc = cargarDocumento();
            Element raiz = doc.getDocumentElement(); // la etiqueta raíz: <productos>

            // Pedimos los datos del producto
            System.out.print("Id: ");
            String id = sc.nextLine();
            System.out.print("Nombre: ");
            String nombre = sc.nextLine();
            System.out.print("Categoría: ");
            String categoria = sc.nextLine();
            System.out.print("Precio: ");
            String precio = sc.nextLine();
            System.out.print("Stock: ");
            String stock = sc.nextLine();

            // Creamos <producto id="..."> con sus etiquetas hijas
            Element producto = doc.createElement("producto");
            producto.setAttribute("id", id);
            anadirHijo(doc, producto, "nombre", nombre);
            anadirHijo(doc, producto, "categoria", categoria);
            anadirHijo(doc, producto, "precio", precio);
            anadirHijo(doc, producto, "stock", stock);

            // Lo añadimos dentro de <productos>
            raiz.appendChild(producto);

            // Hasta aquí el cambio solo está en memoria; hay que guardarlo al fichero
            guardarDocumento(doc, RUTA_XML);
            System.out.println("Producto agregado correctamente.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==========================================================
    // Método 3: Incrementar precios por categoría
    // ==========================================================
    public static void incrementarPreciosPorCategoria() {
        Scanner sc = GestorProductosXML.TECLADO; // UN solo Scanner para todo el programa (ver GestorProductosXML)
        try {
            Document doc = cargarDocumento();

            // Pedimos la categoría
            System.out.print("Categoría: ");
            String categoria = sc.nextLine();

            // Subimos un 10% el precio de los productos de esa categoría
            NodeList lista = doc.getElementsByTagName("producto");
            for (int i = 0; i < lista.getLength(); i++) {
                Element producto = (Element) lista.item(i);

                // equalsIgnoreCase: compara sin importar mayúsculas
                if (obtenerTexto(producto, "categoria").equalsIgnoreCase(categoria)) {
                    Element precio = (Element) producto.getElementsByTagName("precio").item(0);
                    // el texto del XML es String, hay que pasarlo a double para multiplicar
                    double nuevoPrecio = Double.parseDouble(precio.getTextContent()) * 1.10;
                    // %.2f = 2 decimales; replace porque en español sale con coma y luego parseDouble fallaría
                    precio.setTextContent(String.format("%.2f", nuevoPrecio).replace(',', '.'));
                }
            }

            // ✅ X4: antes guardaba en "productos_actualizados.xml" y por eso la opción 1
            // (que lee productos.xml) seguía mostrando los precios viejos.
            // Ahora guarda en el mismo fichero. OJO: si un enunciado PIDE otro fichero, se hace como pida.
            guardarDocumento(doc, RUTA_XML);
            System.out.println("Precios actualizados para la categoría: " + categoria);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==========================================================
    // Métodos 4 y 5: se hacen con SAX, están en SAXManager.java
    // ==========================================================

    // ==========================================================
    // Métodos auxiliares
    // ==========================================================
    // Lee productos.xml y lo devuelve como Document (el árbol en memoria)
    private static Document cargarDocumento() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance(); // fábrica de lectores
        DocumentBuilder builder = factory.newDocumentBuilder();                // el lector
        Document doc = builder.parse(new File(RUTA_XML));                      // lee el fichero
        doc.getDocumentElement().normalize(); // junta textos partidos y quita nodos de texto vacíos
        return doc;
    }

    // Escribe el Document en un fichero (DOM -> XML)
    private static void guardarDocumento(Document doc, String ruta) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes"); // con saltos de línea y sangría

        DOMSource source = new DOMSource(doc);                   // de dónde sale: el documento
        StreamResult result = new StreamResult(new File(ruta)); // a dónde va: el fichero

        transformer.transform(source, result);
    }

    /** Devuelve el texto de una etiqueta hija. Ejemplo: obtenerTexto(producto, "nombre") */
    private static String obtenerTexto(Element padre, String etiqueta) {
        return padre.getElementsByTagName(etiqueta).item(0).getTextContent();
    }

    /** Crea <etiqueta>texto</etiqueta> dentro de padre */
    private static void anadirHijo(Document doc, Element padre, String etiqueta, String texto) {
        Element hijo = doc.createElement(etiqueta);
        hijo.setTextContent(texto);
        padre.appendChild(hijo);
    }

    // ==========================================================
    // Método 7: eliminar productos con stock inferior a un mínimo
    // ✅ EJERCICIO X2 RESUELTO (el método está aquí debajo).
    //
    // Tu intento en el examen (lo he dejado comentado bien para que compile):
    //     NodeList lista = doc.getElementsByTagName("Stock");
    //     int StockSC = sc.nextInt();
    // ==========================================================
     public static void eliminarProductosConStockInferior() {
        Scanner sc = GestorProductosXML.TECLADO; // UN solo Scanner para todo el programa (ver GestorProductosXML)
        try {
            Document doc = cargarDocumento();

            // Pedimos el stock mínimo
            System.out.print("Stock mínimo: ");
            int stockMinimo =  Integer.parseInt(sc.nextLine().replace(',', '.'));
            // Recorremos los productos y eliminamos los que tengan stock inferior al mínimo
            NodeList lista = doc.getElementsByTagName("producto");
            for (int i = 0; i < lista.getLength(); i++) {
                Element producto = (Element) lista.item(i);
                int stockActual = Integer.parseInt(obtenerTexto(producto, "stock"));
                if (stockActual < stockMinimo) {
                    producto.getParentNode().removeChild(producto);
                    i--; // Ajustamos el índice porque hemos eliminado un nodo
                }
            }
           

            // Guardar los cambios en productos.xml (borrar SÍ tiene que quedar guardado)
            guardarDocumento(doc, RUTA_XML);
            System.out.println("Productos con stock inferior a " + stockMinimo + " eliminados.");

        } catch (Exception e) {
            e.printStackTrace();
        }


}
}