// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 3 · EJERCICIO 8 — SIMULACRO DE EXAMEN: Biblioteca XML
 *  Nivel: ★★★ (solo enunciado; solución abajo del todo)
 *  Tiempo recomendado: 45 minutos.
 * =====================================================================
 *
 *  Fichero: practica_examen/T3_xml/libros.xml   (copia de seguridad: libros_original.xml)
 *
 *      <biblioteca>
 *          <libro isbn="978-84-01" prestado="no">
 *              <titulo>Don Quijote de la Mancha</titulo>
 *              <autor>Miguel de Cervantes</autor>
 *              <anio>1605</anio>
 *              <paginas>1376</paginas>
 *          </libro> ...
 *
 *  OJO: aquí "prestado" es un ATRIBUTO, no un hijo.
 *
 *  ENUNCIADO — Menú:
 *    1. [DOM] Listar libros:  "ISBN | Título | Autor | Año | DISPONIBLE/PRESTADO"
 *    2. [DOM] Añadir libro (isbn, título, autor, año, páginas). prestado="no".
 *             Si ya existe ese ISBN, no lo añade.
 *    3. [DOM] Prestar / devolver: pide ISBN y cambia el atributo prestado (si/no).
 *    4. [DOM] Eliminar todos los libros de un autor (texto parcial, sin mayúsculas).
 *    5. [SAX] Media de páginas y el libro más largo.
 *    6. [SAX] Libros publicados ANTES de un año pedido por teclado. Si no hay, avisar.
 *    7. [XPath] Títulos de los libros prestados.
 *    0. Salir
 *
 *  CHECKLIST DE CORRECCIÓN
 *  [ ] Guardas con Transformer después de 2, 3 y 4
 *  [ ] Bucle AL REVÉS al eliminar en la opción 4
 *  [ ] Atributos con getAttribute/setAttribute (DOM) y atts.getValue (SAX)
 *  [ ] StringBuilder en characters
 *  [ ] El dato del filtro se pasa al handler ANTES del parse
 *
 *  EJECUTAR:  java practica_examen/T3_xml/Ej08_ExamenBiblioteca.java
 * =====================================================================
 */

// ✍️ Escribe aquí tu solución:





























/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class Ej08_ExamenBiblioteca {

    static final String RUTA = "practica_examen/T3_xml/libros.xml";
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int op;
        do {
            System.out.println("\n1.Listar 2.Añadir 3.Prestar/Devolver 4.Eliminar autor "
                    + "5.Media páginas 6.Anteriores a año 7.Prestados(XPath) 0.Salir");
            System.out.print("Opción: ");
            try { op = Integer.parseInt(sc.nextLine().trim()); } catch (NumberFormatException e) { op = -1; }
            try {
                switch (op) {
                    case 1 -> listar();
                    case 2 -> anadir();
                    case 3 -> prestarDevolver();
                    case 4 -> eliminarAutor();
                    case 5 -> mediaPaginas();
                    case 6 -> anterioresA();
                    case 7 -> prestadosXPath();
                    case 0 -> System.out.println("Adiós");
                    default -> System.out.println("Opción no válida");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (op != 0);
    }

    // ---------- utilidades DOM ----------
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

    static String texto(Element padre, String etiqueta) {
        return padre.getElementsByTagName(etiqueta).item(0).getTextContent();
    }

    static void anadirHijo(Document doc, Element padre, String etiqueta, String valor) {
        Element e = doc.createElement(etiqueta);
        e.setTextContent(valor);
        padre.appendChild(e);
    }

    // ---------- 1. Listar ----------
    static void listar() throws Exception {
        NodeList libros = cargar().getElementsByTagName("libro");
        for (int i = 0; i < libros.getLength(); i++) {
            Element l = (Element) libros.item(i);
            String estado = l.getAttribute("prestado").equals("si") ? "PRESTADO" : "DISPONIBLE";
            System.out.println(l.getAttribute("isbn") + " | " + texto(l, "titulo") + " | "
                    + texto(l, "autor") + " | " + texto(l, "anio") + " | " + estado);
        }
    }

    // ---------- 2. Añadir ----------
    static void anadir() throws Exception {
        Document doc = cargar();
        System.out.print("ISBN: ");
        String isbn = sc.nextLine().trim();
        NodeList libros = doc.getElementsByTagName("libro");
        for (int i = 0; i < libros.getLength(); i++) {
            if (((Element) libros.item(i)).getAttribute("isbn").equals(isbn)) {
                System.out.println("Ya existe un libro con ese ISBN.");
                return;
            }
        }
        System.out.print("Título: ");
        String titulo = sc.nextLine().trim();
        System.out.print("Autor: ");
        String autor = sc.nextLine().trim();
        System.out.print("Año: ");
        String anio = sc.nextLine().trim();
        System.out.print("Páginas: ");
        String paginas = sc.nextLine().trim();

        Element libro = doc.createElement("libro");
        libro.setAttribute("isbn", isbn);
        libro.setAttribute("prestado", "no");
        anadirHijo(doc, libro, "titulo", titulo);
        anadirHijo(doc, libro, "autor", autor);
        anadirHijo(doc, libro, "anio", anio);
        anadirHijo(doc, libro, "paginas", paginas);
        doc.getDocumentElement().appendChild(libro);
        guardar(doc);
        System.out.println("Libro añadido.");
    }

    // ---------- 3. Prestar / devolver ----------
    static void prestarDevolver() throws Exception {
        Document doc = cargar();
        System.out.print("ISBN: ");
        String isbn = sc.nextLine().trim();
        NodeList libros = doc.getElementsByTagName("libro");
        for (int i = 0; i < libros.getLength(); i++) {
            Element l = (Element) libros.item(i);
            if (l.getAttribute("isbn").equals(isbn)) {
                boolean prestado = l.getAttribute("prestado").equals("si");
                l.setAttribute("prestado", prestado ? "no" : "si");
                guardar(doc);
                System.out.println(texto(l, "titulo") + (prestado ? " devuelto." : " prestado."));
                return;
            }
        }
        System.out.println("No existe ese ISBN.");
    }

    // ---------- 4. Eliminar por autor (al revés) ----------
    static void eliminarAutor() throws Exception {
        Document doc = cargar();
        System.out.print("Autor (o parte): ");
        String autor = sc.nextLine().trim().toLowerCase();
        NodeList libros = doc.getElementsByTagName("libro");
        int borrados = 0;
        for (int i = libros.getLength() - 1; i >= 0; i--) {
            Element l = (Element) libros.item(i);
            if (texto(l, "autor").toLowerCase().contains(autor)) {
                l.getParentNode().removeChild(l);
                borrados++;
            }
        }
        if (borrados > 0) guardar(doc);
        System.out.println("Libros eliminados: " + borrados);
    }

    // ---------- SAX ----------
    static LibroHandler parsear(int anioLimite) throws Exception {
        SAXParser parser = SAXParserFactory.newInstance().newSAXParser();
        LibroHandler h = new LibroHandler();
        h.anioLimite = anioLimite;
        parser.parse(new File(RUTA), h);
        return h;
    }

    static void mediaPaginas() throws Exception {
        LibroHandler h = parsear(0);
        if (h.contador == 0) { System.out.println("No hay libros."); return; }
        System.out.printf("Media de páginas: %.1f%n", (double) h.sumaPaginas / h.contador);
        System.out.println("Libro más largo: " + h.tituloMasLargo + " (" + h.maxPaginas + " págs.)");
    }

    static void anterioresA() throws Exception {
        System.out.print("Año: ");
        int anio = Integer.parseInt(sc.nextLine().trim());
        LibroHandler h = parsear(anio);
        if (h.anteriores.isEmpty()) {
            System.out.println("No hay libros anteriores a " + anio);
        } else {
            for (String s : h.anteriores) System.out.println(s);
        }
    }

    static class LibroHandler extends DefaultHandler {
        StringBuilder buf = new StringBuilder();
        String isbn, titulo, autor;
        int anio, paginas;

        int anioLimite;
        ArrayList<String> anteriores = new ArrayList<>();
        int contador = 0, sumaPaginas = 0, maxPaginas = -1;
        String tituloMasLargo;

        @Override
        public void startElement(String uri, String localName, String qName, Attributes atts) {
            buf.setLength(0);
            if (qName.equals("libro")) isbn = atts.getValue("isbn");
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            buf.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            String v = buf.toString().trim();
            switch (qName) {
                case "titulo" -> titulo = v;
                case "autor" -> autor = v;
                case "anio" -> anio = Integer.parseInt(v);
                case "paginas" -> paginas = Integer.parseInt(v);
                case "libro" -> {
                    contador++;
                    sumaPaginas += paginas;
                    if (paginas > maxPaginas) { maxPaginas = paginas; tituloMasLargo = titulo; }
                    if (anio < anioLimite) anteriores.add(anio + " - " + titulo + " (" + autor + ")");
                }
            }
        }
    }

    // ---------- 7. XPath ----------
    static void prestadosXPath() throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        NodeList titulos = (NodeList) xp.evaluate("//libro[@prestado='si']/titulo", cargar(), XPathConstants.NODESET);
        if (titulos.getLength() == 0) { System.out.println("No hay libros prestados."); return; }
        for (int i = 0; i < titulos.getLength(); i++) {
            System.out.println("- " + titulos.item(i).getTextContent());
        }
    }
}

/*
 */
