/*
 * =====================================================================
 *  EJERCICIOS DIFÍCILES · 1 — TERMINA TU EXAMEN PARCIAL (XML)
 * =====================================================================
 *
 *  Esta carpeta es una COPIA de examenParcial1TR (el original no se toca).
 *  Solo he arreglado una cosa para que compile: al final de DOMManager.java
 *  había un comentario mal cerrado (un  * /  suelto) y el proyecto entero
 *  daba error. Si en el examen ves "illegal start of type" o "reached end
 *  of file while parsing", busca llaves o comentarios mal cerrados.
 *
 *  Este fichero NO tiene código: es el "enunciado del profesor".
 *  El código lo escribes en DOMManager.java, SAXManager.java y
 *  GestorProductosXML.java (✅ ya resueltos: X0–X4 están hechos y marcados con ✅ en el código).
 *
 *  EJECUTAR (desde ESTA carpeta, porque la ruta del XML es "productos.xml"):
 *      cd practica_examen/dificiles/1_examen_xml
 *      javac -encoding UTF-8 -d out *.java
 *      java -cp out GestorProductosXML
 *
 *  Si estropeas productos.xml: copia productos_original.xml encima.
 *
 * =====================================================================
 *  TEORÍA QUE NECESITAS (léela antes de empezar)
 * =====================================================================
 *
 *  ── 1. Lo que hay de verdad dentro del árbol DOM ─────────────────────
 *
 *      <productos>
 *          <producto id="1">
 *              <nombre>Portátil</nombre>
 *          </producto>
 *      </productos>
 *
 *  en memoria es:
 *
 *      Document
 *      └── Element <productos>
 *          ├── Text "\n    "              ← ¡los saltos de línea TAMBIÉN son nodos!
 *          ├── Element <producto>  (atributo id="1")
 *          │   ├── Text "\n        "
 *          │   ├── Element <nombre>
 *          │   │   └── Text "Portátil"    ← el texto es un nodo HIJO de <nombre>
 *          │   └── Text "\n    "
 *          └── Text "\n"
 *
 *  TRAMPAS que salen de aquí:
 *  a) Todo es Node, pero solo Element tiene getAttribute() y
 *     getElementsByTagName(). Por eso:  (Element) lista.item(i)
 *  b) getChildNodes() trae también esos Text en blanco → si haces
 *     (Element) sobre uno: ClassCastException. Usa getElementsByTagName.
 *  c) doc.getElementsByTagName("nombre")      → TODOS los del documento
 *     producto.getElementsByTagName("nombre") → solo los de DENTRO de ese producto
 *  d) XML DISTINGUE MAYÚSCULAS. getElementsByTagName("Stock") NO encuentra
 *     <stock>. No da error: devuelve lista vacía, y luego .item(0) es null
 *     → NullPointerException.   ⚠️ Esto estaba en tu examen.
 *  e) Atributo (dentro de la etiqueta de apertura) → getAttribute("id")
 *     Hijo con texto (<stock>10</stock>)          → obtenerTexto(producto, "stock")
 *
 *  ── 2. Modificar NO es guardar ──────────────────────────────────────
 *  setTextContent, appendChild, removeChild... cambian el árbol EN MEMORIA.
 *  El fichero no cambia hasta guardarDocumento(doc, RUTA_XML).
 *  ⚠️ Mira incrementarPreciosPorCategoria() de tu examen: guarda en
 *  "productos_actualizados.xml". Si luego eliges "mostrar productos",
 *  salen los precios viejos (lee productos.xml).
 *
 *  ── 3. Borrar: la lista está "VIVA" ──────────────────────────────────
 *  getElementsByTagName no da una copia: la lista está conectada al
 *  árbol. Si borras un producto, desaparece de la lista AL MOMENTO y los
 *  de detrás suben una posición. Hacia delante te saltas elementos:
 *
 *      stocks [10, 3, 2, 8], borrar stock < 5:
 *      i=0 → 10 no      | i=1 → 3 SÍ → lista [10, 2, 8]
 *      i=2 → 8 no       ← ¡el 2 se ha subido a la posición 1 y nadie lo mira!
 *
 *  Al REVÉS no pasa: al borrar el i, los que se mueven son los de detrás,
 *  que ya has revisado.
 *      for (int i = lista.getLength() - 1; i >= 0; i--)
 *  Y un nodo no se borra solo: se lo pides a su padre.
 *      producto.getParentNode().removeChild(producto);
 *
 *  ── 4. SAX: el orden exacto de los eventos ───────────────────────────
 *      <producto id="1">     → startElement("producto", atts)  ← AQUÍ los atributos
 *        <nombre>            → startElement("nombre")          ← texto.setLength(0)
 *          Ratón             → characters("Ratón")             ← texto.append
 *        </nombre>           → endElement("nombre")            ← AQUÍ el texto: nombre = valor
 *        <precio>25.50</precio>  (igual)
 *      </producto>           → endElement("producto")          ← ⭐ AQUÍ tienes el producto ENTERO
 *
 *  Reglas:
 *   1. Los atributos solo existen en startElement.
 *   2. El texto se usa en endElement (ya completo).
 *   3. Filtrar, sumar, añadir a una lista... en endElement de "producto".
 *   4. Si quitas texto.setLength(0), el texto se acumula entre etiquetas y
 *      parseDouble explota.
 *
 *  ── 5. El ciclo de vida del handler (LO QUE FALLÓ EN TU EXAMEN) ───────
 *      1. new ProductoHandler()            → vacío
 *      2. handler.precioMinimo = 100;      → le das los datos ANTES
 *      3. parser.parse(fichero, handler)   → SAX recorre el XML entero
 *      4. handler.resultados               → ahora ya tiene los resultados
 *
 *  Tu intento hacía el paso 3 (leerXML()) ANTES de saber el mínimo, el
 *  handler no guardaba el "nombre", y pedía un precio con nextInt().
 *
 *  ── 6. La coma decimal ──────────────────────────────────────────────
 *  String.format("%.2f", 715.0) en un Java en español → "715,00"
 *  Double.parseDouble("715,00") → NumberFormatException.
 *  Al GUARDAR un número en el XML:  .replace(',', '.')
 *  Al LEER del teclado:  Double.parseDouble(sc.nextLine().trim().replace(',', '.'))
 *
 *  ── 7. ¿DOM o SAX? ──────────────────────────────────────────────────
 *  Añadir / modificar / borrar y guardar → DOM (SAX no puede escribir).
 *  Mostrar / contar / media / filtrar / informe → SAX (si lo piden) o DOM.
 *
 * =====================================================================
 *  LOS EJERCICIOS
 * =====================================================================
 *
 *  ── X0 · Opción 5: precio medio (SAX) ★☆☆ ─────────────────────────────
 *  Ahora mismo, si eliges la 5 el programa PETA (UnsupportedOperationException):
 *  VS Code generó un mostrarPrecioMedio() vacío al final de SAXManager.
 *  PISTAS:
 *   - Mira el handler: ¡ya calcula sumaPrecios y productosEnStock!
 *     Solo falta el método que los use.
 *   - Bórralo del final y escribe uno "public static void mostrarPrecioMedio()"
 *     en el sitio marcado. Usa leerXML() (aquí sí vale: no hay que pasar
 *     ningún dato antes del parse).
 *   - Cuidado con dividir entre 0 si no hay productos en stock.
 *
 *  ── X1 · Opción 6: productos con precio superior a un mínimo (SAX) ★★☆ ─
 *  Enunciado del examen: "solicitar al usuario un precio mínimo, procesar
 *  productos.xml mediante SAX, mostrar el nombre, categoría y precio de
 *  los productos cuyo precio sea superior. Si no existen, mostrar un mensaje."
 *  Tienes que tocar 3 sitios. PISTAS:
 *   - Handler: le falta un campo  String nombre  y su  case "nombre" -> ...
 *   - Handler: añade  double precioMinimo;  y una  ArrayList<String> encontrados.
 *     En el case "producto", si precio > precioMinimo → encontrados.add(...)
 *   - Método: PRIMERO pide el mínimo (double, con nextLine). DESPUÉS crea el
 *     parser y el handler, pon handler.precioMinimo = minimo, y parsea.
 *     No puedes usar leerXML() tal cual: crea y parsea de golpe, sin
 *     dejarte meter el mínimo en medio. (O cámbialo a leerXML(double minimo).)
 *   - Falta  import java.util.ArrayList;
 *
 *  ── X2 · Opción 7: eliminar productos con stock bajo (DOM) ★★☆ ─────────
 *  Enunciado: "solicitar una cantidad mínima de stock y eliminar los
 *  productos con stock inferior".
 *  ANTES DE ESCRIBIR, encuentra los 3 fallos de tu intento (está en el
 *  comentario de DOMManager, al final):
 *      NodeList lista = doc.getElementsByTagName("Stock");
 *      int StockSC = sc.nextInt();
 *  PISTAS:
 *   - Recorre los "producto" (lo que se borra es el producto entero).
 *   - Al revés. removeChild desde el padre. Cuenta los borrados.
 *   - guardarDocumento(doc, RUTA_XML) al final.
 *
 *  ── X3 · El menú tiene un error ★☆☆ ─────────────────────────────────────
 *  Mira GestorProductosXML: el texto de la opción 6 dice
 *  "Eliminar por falta de Stock", pero el case 6 llama a buscarProductosPrecio().
 *  Arréglalo: la 6 es "Buscar productos por precio mínimo (SAX)" y añade
 *  "7. Eliminar productos con stock bajo (DOM)" con su case.
 *  Y otra cosa: si escribes letras en el menú, peta. ¿Por qué? Arréglalo.
 *
 *  ── X4 · Que los precios subidos se vean ★☆☆ ─────────────────────────────
 *  Elige la 3 (Informática), luego la 1. ¿Han subido los precios? ¿Por qué no?
 *  Haz que guarde en productos.xml.
 *
 *  PRUEBA FINAL: con productos_original.xml, opción 7 con mínimo 9
 *  → deben borrarse 4 productos (stocks 5, 3, 8 y 2).
 *
 * =====================================================================
 *                       ⬇️  SOLUCIONES  ⬇️
 *        (no bajes hasta haberlo intentado; mira solo el que necesites)
 * =====================================================================
 *
 *  ── X0 ────────────────────────────────────────────────────────────────
 *
 *      public static void mostrarPrecioMedio() {
 *          try {
 *              ProductoHandler handler = leerXML();
 *              if (handler.productosEnStock == 0) {
 *                  System.out.println("No hay productos en stock.");
 *                  return;
 *              }
 *              System.out.printf("Precio medio de los productos en stock: %.2f €%n",
 *                      handler.sumaPrecios / handler.productosEnStock);
 *          } catch (Exception e) {
 *              e.printStackTrace();
 *          }
 *      }
 *
 *  Y borra el "public static Object mostrarPrecioMedio()" del final.
 *  (Si dejas los dos, error: "method is already defined".)
 *
 *  ── X1 ────────────────────────────────────────────────────────────────
 *
 *  Arriba:   import java.util.ArrayList;
 *
 *  En ProductoHandler, junto a los otros campos:
 *      String nombre;
 *      double precioMinimo;
 *      ArrayList<String> encontrados = new ArrayList<>();
 *
 *  En endElement, dentro del switch:
 *      case "nombre" -> nombre = valor;
 *      case "producto" -> {
 *          stockPorCategoria.merge(categoria, stock, Integer::sum);   // lo que ya había
 *          if (stock > 0) {
 *              sumaPrecios += precio;
 *              productosEnStock++;
 *          }
 *          if (precio > precioMinimo) {                             // lo nuevo
 *              encontrados.add(nombre + " | " + categoria + " | " + precio + " €");
 *          }
 *      }
 *
 *  El método:
 *      public static void buscarProductosPrecio() {
 *          try {
 *              Scanner sc = new Scanner(System.in);
 *              System.out.print("Precio mínimo: ");
 *              double minimo = Double.parseDouble(sc.nextLine().trim().replace(',', '.'));
 *
 *              SAXParser parser = SAXParserFactory.newInstance().newSAXParser();
 *              ProductoHandler handler = new ProductoHandler();
 *              handler.precioMinimo = minimo;                    // ANTES del parse
 *              parser.parse(new File(RUTA_XML), handler);
 *
 *              if (handler.encontrados.isEmpty()) {
 *                  System.out.println("No hay productos con precio superior a " + minimo);
 *              } else {
 *                  for (String p : handler.encontrados) System.out.println(p);
 *              }
 *          } catch (Exception e) {
 *              e.printStackTrace();
 *          }
 *      }
 *
 *  ¿Por qué no se rompen los otros informes? precioMinimo empieza en 0.0,
 *  y lo de stockPorCategoria/sumaPrecios sigue igual.
 *
 *  ── X2 ────────────────────────────────────────────────────────────────
 *  Los 3 fallos: "Stock" con mayúscula (no existe), recorrer los <stock>
 *  en vez de los <producto>, y nextInt() en vez de nextLine + parseInt.
 *
 *      public static void eliminarStock() {
 *          Scanner sc = new Scanner(System.in);
 *          try {
 *              Document doc = cargarDocumento();
 *              System.out.print("Stock mínimo: ");
 *              int minimo = Integer.parseInt(sc.nextLine().trim());
 *
 *              NodeList lista = doc.getElementsByTagName("producto");
 *              int borrados = 0;
 *              for (int i = lista.getLength() - 1; i >= 0; i--) {
 *                  Element producto = (Element) lista.item(i);
 *                  int stock = Integer.parseInt(obtenerTexto(producto, "stock").trim());
 *                  if (stock < minimo) {
 *                      producto.getParentNode().removeChild(producto);
 *                      borrados++;
 *                  }
 *              }
 *              guardarDocumento(doc, RUTA_XML);
 *              System.out.println("Productos eliminados: " + borrados);
 *          } catch (Exception e) {
 *              e.printStackTrace();
 *          }
 *      }
 *
 *  ── X3 ────────────────────────────────────────────────────────────────
 *  En mostrarMenu():
 *      System.out.println("6. Buscar productos por precio mínimo (SAX)");
 *      System.out.println("7. Eliminar productos con stock bajo (DOM)");
 *  En el switch:
 *      case 7 -> DOMManager.eliminarStock();
 *
 *  Peta con letras porque hace Integer.parseInt(sc.nextLine()) sin try/catch:
 *      try {
 *          opcion = Integer.parseInt(sc.nextLine().trim());
 *      } catch (NumberFormatException e) {
 *          opcion = -1;      // cae en el default: "Opción incorrecta"
 *      }
 *
 *  OTRA COSA QUE TIENE TU EXAMEN (no la tienes que arreglar, pero conviene saberla):
 *  el main y CADA método crean su propio  new Scanner(System.in).  Escribiendo
 *  a mano funciona, pero no es buena práctica: varios Scanner sobre el mismo
 *  teclado pueden "robarse" líneas entre ellos. Lo limpio es UN solo Scanner
 *  static compartido (como en Blood Bowl).
 *
 *  ── X4 ────────────────────────────────────────────────────────────────
 *  En incrementarPreciosPorCategoria() cambia
 *      guardarDocumento(doc, "productos_actualizados.xml");
 *  por
 *      guardarDocumento(doc, RUTA_XML);
 *  Ojo: si el enunciado del examen PIDE guardarlo en otro fichero, entonces
 *  lo de tu examen estaba bien. Lee siempre qué fichero piden.
 */
