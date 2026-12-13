# 📚 Apuntes de estudio · Tema 3: XML (DOM, SAX y XPath)

> Material **para estudiar y entender**. Lee primero el ejercicio, intenta hacerlo, y usa esto para repasar.
> Lo importante no es saberse el código de memoria: es **entender qué hace cada pieza** para poder **modificarla**.

---

## 1. Qué hay en esta carpeta

| Ejercicio | Qué practicas | Nivel |
|---|---|---|
| [Ej01_DOM_Leer](Ej01_DOM_Leer.java) | Cargar un XML con DOM y recorrerlo | ★☆☆ |
| [Ej02_DOM_Anadir](Ej02_DOM_Anadir.java) | Crear un elemento nuevo y **guardar** el XML | ★☆☆ |
| [Ej03_DOM_Modificar](Ej03_DOM_Modificar.java) | Cambiar stock, subir precios | ★★☆ |
| [Ej04_DOM_Eliminar](Ej04_DOM_Eliminar.java) | Borrar por id y por stock (**salió en el examen**) | ★★☆ |
| [Ej05_SAX_Leer](Ej05_SAX_Leer.java) | Leer por eventos con un handler | ★☆☆ |
| [Ej06_SAX_Filtrar](Ej06_SAX_Filtrar.java) | Filtros e informes con SAX (**salió en el examen**) | ★★☆ |
| [Ej07_XPath](Ej07_XPath.java) | Buscar con "rutas" en vez de recorrer | ★☆☆ |
| [Ej08_ExamenBiblioteca](Ej08_ExamenBiblioteca.java) | Simulacro completo | ★★★ |

`productos.xml` y `libros.xml` se modifican con los ejercicios. Si los estropeas, copia encima los `_original.xml`.

---

## 2. La idea de fondo: DOM vs SAX

| | **DOM** | **SAX** |
|---|---|---|
| Cómo lee | Carga **todo** el XML en memoria como un **árbol** | Lee de arriba a abajo **una vez** y va lanzando **eventos** |
| Analogía | Te dan el libro entero y buscas lo que quieras | Alguien te lo lee en voz alta y tú tomas apuntes |
| ¿Puede modificar y guardar? | ✅ Sí | ❌ No, solo lee |
| ¿Puede volver atrás? | ✅ Sí | ❌ No |
| Gasta memoria | Mucha (todo el árbol) | Poca |
| Úsalo para | **Añadir, modificar, borrar** | **Mostrar, contar, sumar, media, filtrar, informes** |

> **Regla del examen:** si piden **cambiar** el fichero → **DOM**. Si piden **calcular/listar** y dicen "con SAX" → **SAX**.

---

## 3. DOM: las piezas que tienes que saber reconocer

### 3.1 Los 4 métodos auxiliares (los usas en todos los ejercicios DOM)

Son **métodos propios** (los nombres te los inventas tú). Escríbelos una vez y úsalos siempre.

```java
// CARGAR: fichero → árbol en memoria
private static Document cargarDocumento() throws Exception {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance(); // la fábrica
    DocumentBuilder builder = factory.newDocumentBuilder();                // el lector
    Document doc = builder.parse(new File(RUTA_XML));                      // lee el fichero
    doc.getDocumentElement().normalize();   // junta textos partidos y limpia
    return doc;
}
```
- **Entra:** nada (usa `RUTA_XML`). **Hace:** lee el XML. **Sale:** el `Document` (el árbol entero).

```java
// GUARDAR: árbol en memoria → fichero
private static void guardarDocumento(Document doc, String ruta) throws Exception {
    Transformer transformer = TransformerFactory.newInstance().newTransformer();
    transformer.setOutputProperty(OutputKeys.INDENT, "yes");      // bonito, con sangría
    transformer.transform(new DOMSource(doc), new StreamResult(new File(ruta)));
    //                    └── de dónde ──┘    └────── a dónde ────────┘
}
```
- **Entra:** el árbol y la ruta. **Hace:** lo escribe en el fichero. **Sale:** nada.

```java
// LEER el texto de un hijo: obtenerTexto(producto, "precio") → "650.00"
private static String obtenerTexto(Element padre, String etiqueta) {
    return padre.getElementsByTagName(etiqueta).item(0).getTextContent();
}

// CREAR un hijo con texto: <etiqueta>texto</etiqueta> dentro de padre
private static void anadirHijo(Document doc, Element padre, String etiqueta, String texto) {
    Element hijo = doc.createElement(etiqueta);
    hijo.setTextContent(texto);
    padre.appendChild(hijo);
}
```

### 3.2 El recorrido (la base de TODO en DOM)

```java
Document doc = cargarDocumento();
NodeList lista = doc.getElementsByTagName("producto");    // todos los <producto>

for (int i = 0; i < lista.getLength(); i++) {
    Element producto = (Element) lista.item(i);           // item() da Node → lo paso a Element

    String id     = producto.getAttribute("id");           // ATRIBUTO: <producto id="1">
    String nombre = obtenerTexto(producto, "nombre");      // HIJO:     <nombre>...</nombre>
    double precio = Double.parseDouble(obtenerTexto(producto, "precio"));   // texto → número
}
```

**Atributo o hijo, ¿cómo lo distingo?**
```xml
<producto id="1">              ← id es ATRIBUTO   → getAttribute("id")
    <nombre>Portátil</nombre>  ← nombre es HIJO   → obtenerTexto(producto, "nombre")
</producto>
```

### 3.3 Tabla de "qué método uso para..."

| Quiero... | Método DOM |
|---|---|
| La etiqueta raíz (`<productos>`) | `doc.getDocumentElement()` |
| Todos los `<x>` del documento | `doc.getElementsByTagName("x")` |
| Los `<x>` **solo dentro de** un elemento | `elemento.getElementsByTagName("x")` |
| Leer un atributo | `elemento.getAttribute("id")` |
| Poner/cambiar un atributo | `elemento.setAttribute("id", "8")` |
| Leer el texto | `elemento.getTextContent()` |
| Cambiar el texto | `elemento.setTextContent("nuevo")` |
| Crear un elemento | `doc.createElement("producto")` |
| Meterlo dentro de otro | `padre.appendChild(hijo)` |
| Borrar un elemento | `elemento.getParentNode().removeChild(elemento)` |
| Saber si un hijo existe | `elemento.getElementsByTagName("x").getLength() > 0` |

---

## 4. Recetas DOM: "si te piden X, haz Y"

Todas empiezan igual: **cargar → recorrer → (hacer algo) → guardar si has cambiado algo**.

### Añadir un producto
```
1. doc = cargarDocumento();   raiz = doc.getDocumentElement();
2. Pedir los datos (con nextLine).
3. producto = doc.createElement("producto");   producto.setAttribute("id", id);
4. anadirHijo(doc, producto, "nombre", nombre);   ...uno por cada campo
5. raiz.appendChild(producto);
6. guardarDocumento(doc, RUTA_XML);      ← ¡sin esto no se guarda!
```

### Modificar los que cumplan algo (subir precios de una categoría, cambiar stock de un id...)
```
1. Cargar y recorrer.
2. if (cumple la condición) {
       Element precio = (Element) producto.getElementsByTagName("precio").item(0);
       precio.setTextContent( nuevoValor );
   }
3. Guardar.
```
- Para comparar textos: `.equals(...)`, o `.equalsIgnoreCase(...)` si dan igual las mayúsculas.
- Para comparar por id: `producto.getAttribute("id").equals(idBuscado)`.

### Borrar los que cumplan algo ⚠️ (salió en el examen)
```java
NodeList lista = doc.getElementsByTagName("producto");
for (int i = lista.getLength() - 1; i >= 0; i--) {        // ← AL REVÉS
    Element producto = (Element) lista.item(i);
    if ( condición ) {
        producto.getParentNode().removeChild(producto);    // se lo pido al PADRE
    }
}
guardarDocumento(doc, RUTA_XML);
```
**¿Por qué al revés?** La `NodeList` está **viva**: si borras el elemento `i`, los de detrás **suben una posición** y, yendo hacia delante, **te saltas uno**. Yendo al revés, los que se mueven ya los has revisado. (Hacia delante también vale si haces `i--` después de borrar, pero al revés es más difícil equivocarse.)

### Añadir un campo nuevo a TODOS
```
Recorrer → por cada producto: anadirHijo(doc, producto, "valor", ...)  → guardar
```
Ojo: si lo ejecutas dos veces, tendrás dos `<valor>`. Antes de añadirlo, comprueba si ya existe
(`producto.getElementsByTagName("valor").getLength() > 0`).

### Contar / sumar / media / máximo con DOM
Variables **antes** del `for`, acumular **dentro**, resultado **después**:
```java
double suma = 0;  int contador = 0;
for (...) { suma += precio; contador++; }
if (contador > 0) System.out.println("Media: " + suma / contador);   // ← cuidado con dividir entre 0
```

---

## 5. SAX: las piezas

### 5.1 Las 4 piezas (A, B y D son siempre iguales; C es lo que cambia)

```java
SAXParserFactory factory = SAXParserFactory.newInstance();   // A: la "agencia"
SAXParser parser = factory.newSAXParser();                   // B: el LECTOR
MiHandler handler = new MiHandler();                          // C: el que TOMA APUNTES (lo escribes tú)
handler.precioMinimo = minimo;                                // (si hace falta) le das las REGLAS ANTES
parser.parse(new File(RUTA_XML), handler);                    // D: ¡a leer!
// aquí el handler ya tiene los apuntes → los usas
```

> ⚠️ **Lo que falló en el examen:** pedir el dato (el precio mínimo) **después** del `parse`. SAX lee **una sola vez**: cuando termina, ya ha comparado con lo que tuviera el handler en ese momento (0). Las reglas, **antes**.

### 5.2 El handler: los 3 métodos que llama el lector solo

Tú **nunca** llamas a estos métodos: los llama `parser.parse(...)` por cada etiqueta.

```java
static class ProductoHandler extends DefaultHandler {
    // ── apuntes / resultados (lo que quiero tener al final) ──
    double suma = 0;
    int contador = 0;
    // ── datos del producto que se está leyendo AHORA ──
    String nombre;  double precio;
    // ── reglas que me dan desde fuera (opcional) ──
    double precioMinimo;
    // ── el texto entre <x> y </x> ──
    StringBuilder texto = new StringBuilder();

    @Override
    public void startElement(String uri, String localName, String qName, Attributes atts) {
        texto.setLength(0);                          // vacío el texto al abrir cada etiqueta
        if (qName.equals("producto")) {
            String id = atts.getValue("id");         // los ATRIBUTOS solo existen AQUÍ
        }
    }

    @Override
    public void characters(char[] ch, int start, int length) {
        texto.append(ch, start, length);             // el texto puede llegar a trozos
    }

    @Override
    public void endElement(String uri, String localName, String qName) {
        String valor = texto.toString().trim();
        switch (qName) {
            case "nombre" -> nombre = valor;                              // guardo cada dato
            case "precio" -> precio = Double.parseDouble(valor);
            case "producto" -> {                                          // ⭐ aquí tengo el producto ENTERO
                suma += precio;  contador++;                              //    → sumar, filtrar, añadir a lista...
            }
        }
    }
}
```

### 5.3 Las 4 reglas de SAX
1. **Atributos** → en `startElement` (`atts.getValue("id")`).
2. **Texto** → se usa en `endElement`, cuando ya está completo.
3. **Filtrar, sumar, añadir a una lista** → en `endElement` de `"producto"`, que es cuando tienes todos sus datos juntos.
4. Si quitas `texto.setLength(0)`, el texto **se acumula** entre etiquetas y el `parseDouble` explota.

---

## 6. Recetas SAX: "si te piden X, añade al handler Y"

| Te piden | Campos nuevos en el handler | Qué hago en `endElement("producto")` | Después del `parse` |
|---|---|---|---|
| **Media** de precios | `double suma; int contador;` | `suma += precio; contador++;` | `suma / contador` (si `contador > 0`) |
| **Total** por categoría | `Map<String,Integer> stockPorCategoria = new LinkedHashMap<>();` | `stockPorCategoria.merge(categoria, stock, Integer::sum);` | Recorrer con `entrySet()` |
| **Filtrar** (precio > X) | `double precioMinimo;` + `ArrayList<String> encontrados` | `if (precio > precioMinimo) encontrados.add(...)` | Si `isEmpty()` → mensaje; si no, mostrar |
| **Máximo / mínimo** | `double max = -1; String nombreMax;` (para el mínimo: `double min = Double.MAX_VALUE;`) | `if (precio > max) { max = precio; nombreMax = nombre; }` | Mostrar `nombreMax` |
| **Contar** los que cumplen | `int contador;` | `if (condición) contador++;` | Mostrar |

**Pasos para cualquier ejercicio SAX nuevo:**
1. ¿Qué datos de cada producto necesito? → un campo por cada uno + su `case` en `endElement`.
2. ¿Qué resultado quiero al final? → campos de "apuntes".
3. ¿Me dan alguna regla desde fuera? → un campo, y lo relleno **antes** del `parse`.
4. ¿Qué hago con cada producto? → en `case "producto"`.

---

## 7. XPath (por si lo piden)

Es un "buscador" que va **encima de DOM**: en vez de recorrer, escribes una ruta.
```java
Document doc = cargarDocumento();
XPath xpath = XPathFactory.newInstance().newXPath();
NodeList nombres = (NodeList) xpath.evaluate("//producto[precio > 100]/nombre", doc, XPathConstants.NODESET);
String uno = xpath.evaluate("//producto[@id='3']/nombre", doc);   // un solo texto
```
| Ruta | Significa |
|---|---|
| `//producto` | todos los `<producto>`, estén donde estén |
| `//producto/nombre` | los `<nombre>` hijos de `<producto>` |
| `//producto[@id='3']` | el producto con **atributo** id = 3 |
| `//producto[precio > 100]` | los productos cuyo **hijo** precio > 100 |
| `count(//producto)` | cuántos hay (con `XPathConstants.NUMBER`) |

---

## 8. Errores típicos (y qué significan)

| Lo que ves | Por qué | Arreglo |
|---|---|---|
| `NullPointerException` al usar `.item(0)` | El nombre de la etiqueta no coincide. **XML distingue mayúsculas**: `"Stock"` ≠ `<stock>` (⚠️ estaba en tu examen) | Copia el nombre exacto del XML |
| `ClassCastException` al hacer `(Element)` | Has usado `getChildNodes()`, que trae también los saltos de línea (nodos `Text`) | Usa `getElementsByTagName` |
| Cambio el XML pero el fichero no cambia | Falta `guardarDocumento(...)`, o guardas en **otro** fichero | Guarda, y mira la ruta |
| `NumberFormatException: "715,00"` | `String.format("%.2f")` en español pone **coma** | `.replace(',', '.')` antes de guardar |
| Al borrar, se queda alguno sin borrar | Recorres hacia delante con la lista viva | Recorre **al revés** |
| SAX: el filtro no filtra / compara con 0 | Das la regla **después** del `parse` | Rellena el campo del handler **antes** |
| `FileNotFoundException` | Ruta relativa: busca desde **donde ejecutas** | Ejecuta desde la carpeta correcta (o mira la ruta del ejercicio) |

---

## 9. Consejos para el examen

- **Lee el XML antes de escribir nada** y dibuja el árbol: ¿cada dato es atributo o hijo? ¿Quién es el padre de quién? Esto decide qué método usar.
- **Escribe primero los métodos auxiliares** (`cargarDocumento`, `guardarDocumento`, `obtenerTexto`, `anadirHijo`). Con ellos, cada opción del menú son 10 líneas.
- **Cada método se come sus errores** con su propio `try/catch`. No pongas `throws` en la cabecera de una opción del menú (el "arreglo rápido" de VS Code), porque pasa el error al menú y deja de compilar.
- **Lee del teclado siempre con `nextLine()`** y convierte tú (`Integer.parseInt`, `Double.parseDouble(... .replace(',', '.'))`). `nextInt()` deja el Enter pendiente y lía el menú.
- **No cierres el `Scanner`** de `System.in`: cerraría el teclado para todo el programa.
- **Lee bien el enunciado:** ¿en qué fichero hay que guardar? ¿el mismo o uno nuevo? ¿qué formato de salida piden?
- Cuando funcione, **prueba los casos raros**: nada que cumpla la condición, un id que no existe, un texto en vez de un número.
