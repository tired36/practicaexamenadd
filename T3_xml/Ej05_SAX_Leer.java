// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 3 · EJERCICIO 5 — SAX: leer el XML por eventos
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Con SAX, recorre productos.xml y muestra cada producto en una línea.
 *  Al final: cuántos productos hay y el precio medio.
 *
 *  LA IDEA CLAVE: DOM vs SAX
 *  - DOM carga todo el árbol en memoria y luego tú navegas por él.
 *  - SAX NO guarda nada. Lee el fichero de arriba a abajo y, cada vez
 *    que se encuentra algo, LLAMA a un método tuyo (un "evento"):
 *
 *      <producto id="1">     → startElement("producto", atributos)
 *        <nombre>            → startElement("nombre")
 *          Portátil          → characters("Portátil")
 *        </nombre>           → endElement("nombre")      ← aquí ya tienes el texto
 *      </producto>           → endElement("producto")    ← aquí ya tienes el producto ENTERO
 *
 *  Esos métodos los escribes en una clase "Handler" que hereda de
 *  DefaultHandler. SAX es más rápido y gasta menos memoria, pero SOLO
 *  LEE (no puede modificar) y solo hacia delante.
 *
 *  EJECUTAR:  java practica_examen/T3_xml/Ej05_SAX_Leer.java
 * =====================================================================
 */

// ─── PASO 1 · Imports ────────────────────────────────────────────────
import java.io.File;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;


public class Ej05_SAX_Leer {


    static final String RUTA = "practica_examen/T3_xml/productos.xml";


    // ─── PASO 2 · El main: muy cortito ───────────────────────────────
    // Receta: fábrica → parser → parse(fichero, handler).
    // parse() recorre todo el XML llamando a los métodos del handler.
    // Cuando parse() termina, el handler tiene los resultados guardados.
    //
    public static void main(String[] args) {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser parser = factory.newSAXParser();
            ProductoHandler handler = new ProductoHandler();
            parser.parse(new File(RUTA), handler);
    
            System.out.println("\nTotal de productos: " + handler.contador);
            if (handler.contador > 0) {
                System.out.printf("Precio medio: %.2f €%n", handler.sumaPrecios / handler.contador);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // ─── PASO 3 · La clase Handler ───────────────────────────────────
    // extends DefaultHandler = heredamos los métodos de los eventos
    // (que por defecto no hacen nada) y SOBRESCRIBIMOS los que nos
    // interesan.
    //
    // Atributos:
    //  - texto: va acumulando el texto de la etiqueta actual.
    //  - id, nombre, categoria, precio, stock: datos del producto que
    //    estamos leyendo (se van rellenando al cerrar cada etiqueta).
    //  - contador, sumaPrecios: resultados finales.
    //
    static class ProductoHandler extends DefaultHandler {
        StringBuilder texto = new StringBuilder();
        String id, nombre, categoria;
        double precio;
        int stock;
        int contador = 0;
        double sumaPrecios = 0;


        // ─── PASO 4 · startElement: se ABRE una etiqueta ─────────────
        // qName = el nombre de la etiqueta ("producto", "nombre"...).
        // atts  = sus atributos. Solo aquí puedes leerlos.
        // texto.setLength(0) → vaciamos el texto: empieza una etiqueta nueva.
        //
            @Override
            public void startElement(String uri, String localName, String qName, Attributes atts) {
                texto.setLength(0);
                if (qName.equals("producto")) {
                    id = atts.getValue("id");
                }
            }


        // ─── PASO 5 · characters: llega TEXTO ────────────────────────
        // ¿Por qué append y no "texto = ..."? Porque SAX puede mandar
        // el texto de una etiqueta EN VARIOS TROZOS. Si asignas, te
        // quedas solo con el último trozo. Pregunta de examen.
        //
            @Override
            public void characters(char[] ch, int start, int length) {
                texto.append(ch, start, length);
            }


        // ─── PASO 6 · endElement: se CIERRA una etiqueta ─────────────
        // Aquí el texto ya está completo. Según qué etiqueta se cierra,
        // lo guardamos en su variable.
        // Cuando se cierra </producto> ya tenemos TODOS sus datos →
        // es el momento de mostrar, sumar, filtrar...
        //
            @Override
            public void endElement(String uri, String localName, String qName) {
                String valor = texto.toString().trim();
                switch (qName) {
                    case "nombre" -> nombre = valor;
                    case "categoria" -> categoria = valor;
                    case "precio" -> precio = Double.parseDouble(valor);
                    case "stock" -> stock = Integer.parseInt(valor);
                    case "producto" -> {
                        contador++;
                        sumaPrecios += precio;
                        System.out.println(id + " | " + nombre + " | " + categoria
                                + " | " + precio + " € | stock " + stock);
                    }
                }
            }
        }
        //
        // trim() quita los espacios y saltos de línea que rodean al texto.
}


/*
 *  SALIDA ESPERADA
 *      1 | Portátil Lenovo | Informática | 650.0 € | stock 10
 *      ...
 *      Total de productos: 6
 *      Precio medio: 239,22 €
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿Cuándo usar SAX y cuándo DOM? → SAX para leer/contar/filtrar/medias en
 *    una pasada (rápido, poca memoria). DOM para modificar, añadir o borrar.
 *  - ¿Dónde se leen los atributos en SAX? → en startElement, con atts.getValue("id").
 *  - ¿Por qué StringBuilder en characters? → el texto puede llegar a trozos.
 *  - Otros eventos: startDocument() y endDocument() (al principio y al final).
 */
