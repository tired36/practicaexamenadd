// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  DIFÍCILES · X6 — SAX con etiquetas repetidas en distintos sitios
 *  Nivel: ★★★ (pistas; solución abajo)
 * =====================================================================
 *
 *  pedidos.xml (en esta carpeta):
 *
 *      <pedido id="P1">
 *          <cliente><nombre>Ana</nombre></cliente>                       ← <nombre> del CLIENTE
 *          <linea><nombre>Ratón</nombre><cantidad>2</cantidad></linea>   ← <nombre> del PRODUCTO
 *          <linea><nombre>Teclado</nombre><cantidad>1</cantidad></linea>
 *      </pedido>
 *
 *  ENUNCIADO (con SAX)
 *    1. Por cada pedido:   P1 - Ana - 3 unidades (2 líneas)
 *    2. Al final: el pedido con más unidades y el total de unidades de todos.
 *    3. Al final: cuántas unidades se han pedido de "Ratón" en total.
 *
 *  EL PROBLEMA
 *  En endElement("nombre") SAX solo te dice "nombre". No sabes si es el del
 *  cliente o el de una línea. Hay que acordarse de "dónde estamos".
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java practica_examen/dificiles/2_xml_extra/X6_SAX_Bandera.java
 * =====================================================================
 */

// PASO 1 · Imports de SAX + java.io.File. Clase X6_SAX_Bandera,
//   RUTA = "practica_examen/dificiles/2_xml_extra/pedidos.xml"
//   main: parser + handler + parse, y después muestra los resultados finales.



// PASO 2 · El handler. Variables:
//   StringBuilder texto
//   boolean enCliente = false;          ← la BANDERA: "estoy dentro de <cliente>"
//   String idPedido, cliente, producto;
//   int unidades, lineas;               ← "por pedido": se REINICIAN en cada <pedido>
//   int total; String pedidoMax; int maxUnidades = -1;   ← globales
//   int unidadesRaton;



// PASO 3 · startElement:
//   texto.setLength(0);
//   "pedido"  → idPedido = atts.getValue("id"); unidades = 0; lineas = 0;
//   "cliente" → enCliente = true;
//
//   REGLA: los acumuladores "por cada X" se reinician al ABRIR X.
//   Si no reinicias, el P2 arrastra las unidades del P1.



// PASO 4 · endElement (valor = texto.toString().trim()):
//   "nombre"   → if (enCliente) cliente = valor; else producto = valor;
//   "cliente"  → enCliente = false;          ← al cerrar, bajas la bandera
//   "cantidad" → int c = parseInt(valor); unidades += c; si producto es "Ratón" → unidadesRaton += c
//   "linea"    → lineas++
//   "pedido"   → println del pedido, total += unidades, comprobar el máximo
//
//   ¿Por qué en "cantidad" ya sabes el producto? Porque en el XML <nombre>
//   va ANTES que <cantidad> dentro de cada <linea>.



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.File;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class X6_SAX_Bandera {

    static final String RUTA = "practica_examen/dificiles/2_xml_extra/pedidos.xml";

    public static void main(String[] args) throws Exception {
        SAXParser parser = SAXParserFactory.newInstance().newSAXParser();
        PedidoHandler h = new PedidoHandler();
        parser.parse(new File(RUTA), h);

        System.out.println("\nPedido con más unidades: " + h.pedidoMax + " (" + h.maxUnidades + ")");
        System.out.println("Total de unidades: " + h.total);
        System.out.println("Unidades de Ratón: " + h.unidadesRaton);
    }

    static class PedidoHandler extends DefaultHandler {
        StringBuilder texto = new StringBuilder();
        boolean enCliente = false;
        String idPedido, cliente, producto;
        int unidades, lineas;
        int total = 0, maxUnidades = -1, unidadesRaton = 0;
        String pedidoMax;

        @Override
        public void startElement(String uri, String localName, String qName, Attributes atts) {
            texto.setLength(0);
            switch (qName) {
                case "pedido" -> {
                    idPedido = atts.getValue("id");
                    unidades = 0;
                    lineas = 0;
                }
                case "cliente" -> enCliente = true;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            texto.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            String valor = texto.toString().trim();
            switch (qName) {
                case "nombre" -> {
                    if (enCliente) cliente = valor;
                    else producto = valor;
                }
                case "cliente" -> enCliente = false;
                case "cantidad" -> {
                    int c = Integer.parseInt(valor);
                    unidades += c;
                    if (producto.equalsIgnoreCase("Ratón")) unidadesRaton += c;
                }
                case "linea" -> lineas++;
                case "pedido" -> {
                    System.out.println(idPedido + " - " + cliente + " - " + unidades
                            + " unidades (" + lineas + " líneas)");
                    total += unidades;
                    if (unidades > maxUnidades) {
                        maxUnidades = unidades;
                        pedidoMax = idPedido;
                    }
                }
            }
        }
    }
}

/*
 *
 *  SALIDA ESPERADA
 *      P1 - Ana - 3 unidades (2 líneas)
 *      P2 - Luis - 3 unidades (1 líneas)
 *      P3 - Marta - 7 unidades (3 líneas)
 *      Pedido con más unidades: P3 (7)
 *      Total de unidades: 13
 *      Unidades de Ratón: 3
 *
 *  EXPERIMENTO: quita  unidades = 0;  del startElement de "pedido" y ejecuta.
 *  P2 saldrá con 6 y P3 con 13: cada pedido arrastra lo de los anteriores.
 */
