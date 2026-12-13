# 📚 ESTUDIO DEFINITIVO · T3 (XML: DOM y SAX) + T4 (JDBC)

> Material de estudio para el examen. **Todo en un solo sitio**, con el código **real** de mis prácticas:
> - **T3:** mi examen parcial de XML → [dificiles/1_examen_xml](dificiles/1_examen_xml/) (`GestorProductosXML`, `DOMManager`, `SAXManager`)
> - **T4:** la práctica 4B (Gremio) → [T4/practica4B](../T4/practica4B/) y Blood Bowl → [dificiles/3_bloodbowl](dificiles/3_bloodbowl/)
>
> Cada parte tiene: **la idea explicada desde cero**, **el código comentado línea a línea** y
> **supuestos de examen** ("te piden X → dónde tocar → código → cómo probarlo").
>
> **Cómo estudiar con esto:** lee la explicación, mira el código, **tápalo** e intenta escribirlo tú.

---

## 📑 Índice

- **PARTE 1 · XML (T3)**
  - [1.1 La idea: qué es DOM y qué es SAX](#11-la-idea-qué-es-dom-y-qué-es-sax)
  - [1.2 El XML del examen y su árbol](#12-el-xml-del-examen-y-su-árbol)
  - [1.3 Cómo está montado el programa del examen](#13-cómo-está-montado-el-programa-del-examen)
  - [1.4 DOM paso a paso (con los métodos del examen)](#14-dom-paso-a-paso-con-los-métodos-del-examen)
  - [1.5 SAX paso a paso (con el handler del examen)](#15-sax-paso-a-paso-con-el-handler-del-examen) · incluye **🔍 las dudas del handler**
  - [1.6 Las 7 opciones del examen, explicadas](#16-las-7-opciones-del-examen-explicadas)
  - [1.7 ⭐ 8 supuestos de examen XML resueltos](#17--8-supuestos-de-examen-xml-resueltos) · X-2 y X-4 con **🔍 explicación vuelta a vuelta**
  - [1.8 Errores típicos XML](#18-errores-típicos-xml)
- **PARTE 2 · JDBC (T4)**
  - [2.0 Tarea 1 a fondo: servidor, driver, config.xml, ConfiguracionXML (static), ConexionBD](#20-tarea-1-a-fondo-conectarse-servidor-driver-configxml-configuracionxml-conexionbd)
  - [2.1 La idea: las piezas de JDBC](#21-la-idea-las-piezas-de-jdbc)
  - [2.2 Las tablas del Gremio y la foreign key, dibujadas](#22-las-tablas-del-gremio-y-la-foreign-key-dibujadas)
  - [2.3 SQL para tontos: SELECT, INSERT, UPDATE, DELETE, JOIN, COUNT](#23-sql-para-tontos-select-insert-update-delete-join-count) · incluye **🔍 el UPDATE a fondo** y mis fallos
  - [2.4 Cómo está montada la 4B (y Blood Bowl, que es igual)](#24-cómo-está-montada-la-4b-y-blood-bowl-que-es-igual)
  - [2.5 Las 3 plantillas de método DAO](#25-las-3-plantillas-de-método-dao)
  - [2.6 LA FÓRMULA para añadir una opción nueva](#26-la-fórmula-para-añadir-una-opción-nueva)
  - [2.7 ⭐ 8 supuestos de examen sobre el Gremio (4B)](#27--8-supuestos-de-examen-sobre-el-gremio-4b) · G-1 con **🔍 explicación a fondo**
  - [2.8 ⭐ Supuestos sobre Blood Bowl (ya resueltos en el código)](#28--supuestos-sobre-blood-bowl-ya-resueltos-en-el-código) · incluye **🔍 mi opción 12 paso a paso**
  - [2.9 Errores típicos JDBC](#29-errores-típicos-jdbc)
  - [2.10 Ejecutar y DBeaver: los problemas que me pasaron](#210-ejecutar-y-dbeaver-los-problemas-que-me-pasaron)
- [PARTE 3 · Checklist del día del examen](#parte-3--checklist-del-día-del-examen)
- [PARTE 4 · Preguntas de teoría (todos los temas)](#parte-4--preguntas-de-teoría-todos-los-temas)

---

# PARTE 1 · XML (T3)

## 1.1 La idea: qué es DOM y qué es SAX

Las dos sirven para **leer un fichero XML desde Java**, pero de forma muy distinta:

| | **DOM** | **SAX** |
|---|---|---|
| **Cómo lee** | Carga el XML **entero** en memoria como un **árbol** | Lo lee **de arriba a abajo, una sola vez**, y va avisando ("evento") cada vez que encuentra algo |
| **Analogía** | Te dan **el libro entero** y buscas lo que quieras, vas adelante y atrás | Alguien te lo **lee en voz alta** y tú **tomas apuntes** mientras escuchas. No puedes pedirle que vuelva atrás |
| **¿Puede modificar y guardar?** | ✅ Sí | ❌ No, solo lee |
| **Memoria** | Mucha (todo el árbol) | Muy poca |
| **Cuándo usarla** | **Añadir, modificar, borrar** y guardar | **Mostrar, contar, sumar, media, filtrar, informes** (si el enunciado dice "con SAX") |

> 🧠 **Regla del examen:** ¿te piden **cambiar** el fichero? → **DOM**. ¿Solo **calcular o listar** y pone "SAX"? → **SAX**.

---

## 1.2 El XML del examen y su árbol

Este es `productos.xml` (los datos reales que usa el examen):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<productos>                                   ← la RAÍZ (solo hay una)
    <producto id="1">                         ← cada producto. id es un ATRIBUTO
        <nombre>Portátil Lenovo</nombre>      ← nombre, categoria, precio, stock son HIJOS
        <categoria>Informática</categoria>
        <precio>650.00</precio>
        <stock>10</stock>
    </producto>
    <producto id="2"> Ratón Logitech     | Informática | 25.50  | 50 </producto>
    <producto id="3"> Televisor Samsung  | Electrónica | 499.99 | 5  </producto>
    <producto id="4"> Auriculares Sony   | Electrónica | 89.90  | 3  </producto>
    <producto id="5"> Silla Gaming       | Hogar       | 150.00 | 8  </producto>
    <producto id="6"> Lámpara LED        | Hogar       | 19.95  | 2  </producto>
</productos>
```
*(los productos 2–6 están resumidos; en el fichero tienen la misma forma que el 1)*

### Atributo o hijo: la diferencia más importante

```xml
<producto id="1">               ← id es un ATRIBUTO: va DENTRO de la etiqueta de apertura
    <nombre>Portátil</nombre>   ← nombre es un HIJO: es otra etiqueta dentro, con texto
</producto>
```

| Dato | Es... | En DOM se lee con | En SAX se lee en |
|---|---|---|---|
| `id` | atributo | `producto.getAttribute("id")` | `startElement` → `atributos.getValue("id")` |
| `nombre` | hijo | `obtenerTexto(producto, "nombre")` | `endElement` → `case "nombre"` |

### El árbol que DOM tiene en memoria

```
Document
└── <productos>                    ← doc.getDocumentElement()
    ├── <producto id="1">          ← doc.getElementsByTagName("producto").item(0)
    │   ├── <nombre> → "Portátil Lenovo"
    │   ├── <categoria> → "Informática"
    │   ├── <precio> → "650.00"
    │   └── <stock> → "10"
    ├── <producto id="2">          ← .item(1)
    │   └── ...
    └── ... hasta id="6"           ← .item(5)
```

⚠️ **Todo el texto del XML es `String`**, también los números. `"650.00"` hay que convertirlo con `Double.parseDouble(...)` para hacer cuentas, y `"10"` con `Integer.parseInt(...)`.

---

## 1.3 Cómo está montado el programa del examen

```
GestorProductosXML.java   ← el MENÚ (main + switch). No toca el XML directamente.
   │                         Tiene el ÚNICO Scanner del programa: GestorProductosXML.TECLADO
   │
   ├── DOMManager.java    ← opciones 1, 2, 3, 7 (leer/cambiar con el árbol)
   │     métodos auxiliares: cargarDocumento(), guardarDocumento(doc, ruta),
   │                         obtenerTexto(padre, "etiqueta"), anadirHijo(doc, padre, "etiqueta", texto)
   │
   └── SAXManager.java    ← opciones 4, 5, 6 (solo leer y calcular)
         leerXML()               → crea lector + handler y lee todo de golpe
         ProductoHandler (dentro) → "el que toma apuntes"
```

**Ejecutar** (desde la carpeta del examen, porque la ruta es `"productos.xml"`):
```
cd practica_examen/dificiles/1_examen_xml
javac -encoding UTF-8 -d out *.java
java -cp out GestorProductosXML
```
Si estropeas `productos.xml`: copia `productos_original.xml` encima.

**Para añadir una opción nueva siempre tocas 3 sitios:**
1. El método nuevo en `DOMManager` o `SAXManager` (y si es SAX, a veces también el `ProductoHandler`).
2. En `GestorProductosXML.mostrarMenu()`: la línea `System.out.println("8. ...");`
3. En el `switch` del `main`: `case 8 -> DOMManager.loQueSea();`

---

## 1.4 DOM paso a paso (con los métodos del examen)

### Los 4 métodos auxiliares (son míos: los nombres me los invento yo)

```java
// ═══ CARGAR: fichero → árbol en memoria ═══
private static Document cargarDocumento() throws Exception {
    // 1. La "fábrica" de lectores de XML. Siempre se escribe igual.
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    // 2. La fábrica me da un lector (el que sabe construir el árbol).
    DocumentBuilder builder = factory.newDocumentBuilder();
    // 3. El lector lee el fichero y me devuelve el árbol entero (Document).
    Document doc = builder.parse(new File(RUTA_XML));
    // 4. "Limpia" el árbol: junta textos partidos y quita huecos raros. Buena costumbre.
    doc.getDocumentElement().normalize();
    return doc;                       // SALE: el árbol, listo para recorrer
}
```

```java
// ═══ GUARDAR: árbol en memoria → fichero ═══
// ⚠️ Mientras no llames a esto, los cambios SOLO están en memoria: el fichero no cambia.
private static void guardarDocumento(Document doc, String ruta) throws Exception {
    // 1. La fábrica de "transformadores" (pasan el árbol a texto). Siempre igual.
    TransformerFactory tf = TransformerFactory.newInstance();
    Transformer transformer = tf.newTransformer();
    // 2. Que lo escriba bonito, con saltos de línea y sangría.
    transformer.setOutputProperty(OutputKeys.INDENT, "yes");
    // 3. DE DÓNDE sale (el árbol) y A DÓNDE va (el fichero).
    DOMSource source = new DOMSource(doc);
    StreamResult result = new StreamResult(new File(ruta));
    // 4. ¡Escribir!
    transformer.transform(source, result);
}
```

```java
// ═══ LEER el texto de un hijo ═══
// obtenerTexto(producto, "precio")  →  "650.00"
private static String obtenerTexto(Element padre, String etiqueta) {
    return padre.getElementsByTagName(etiqueta)   // todos los <etiqueta> DENTRO de padre (una lista)
                .item(0)                          // el primero (solo hay uno)
                .getTextContent();                // su texto
}
```

```java
// ═══ CREAR un hijo con texto: <etiqueta>texto</etiqueta> dentro de padre ═══
private static void anadirHijo(Document doc, Element padre, String etiqueta, String texto) {
    Element hijo = doc.createElement(etiqueta);   // 1. creo la etiqueta (todavía "flotando", fuera del árbol)
    hijo.setTextContent(texto);                   // 2. le pongo el texto
    padre.appendChild(hijo);                      // 3. la meto DENTRO del padre
}
```

### El recorrido: la base de TODOS los métodos DOM

```java
Document doc = cargarDocumento();                          // 1. cargo el árbol
NodeList lista = doc.getElementsByTagName("producto");     // 2. todos los <producto> (6)

for (int i = 0; i < lista.getLength(); i++) {              // 3. uno por vuelta: i = 0, 1, 2, 3, 4, 5
    // item(i) devuelve un "Node" (algo genérico). Lo convierto a Element
    // porque solo Element tiene getAttribute() y getElementsByTagName().
    Element producto = (Element) lista.item(i);

    String id        = producto.getAttribute("id");                          // atributo
    String nombre    = obtenerTexto(producto, "nombre");                     // hijo (texto)
    String categoria = obtenerTexto(producto, "categoria");
    double precio    = Double.parseDouble(obtenerTexto(producto, "precio")); // texto → número decimal
    int stock        = Integer.parseInt(obtenerTexto(producto, "stock"));    // texto → número entero

    // 4. AQUÍ hago lo que pida el ejercicio con ESTE producto: mostrar, comparar, cambiar, borrar...
}
// 5. Si he cambiado algo → guardarDocumento(doc, RUTA_XML);
```

### Tabla: "¿qué método uso para...?"

| Quiero... | Código |
|---|---|
| La raíz `<productos>` | `doc.getDocumentElement()` |
| Todos los `<producto>` | `doc.getElementsByTagName("producto")` |
| Cuántos hay | `lista.getLength()` |
| El de la posición i | `(Element) lista.item(i)` |
| Leer un atributo | `producto.getAttribute("id")` |
| Poner/cambiar un atributo | `producto.setAttribute("oferta", "si")` |
| Leer el texto de un hijo | `obtenerTexto(producto, "precio")` |
| Coger el **elemento** hijo (para cambiarlo) | `(Element) producto.getElementsByTagName("precio").item(0)` |
| Cambiar el texto | `precioElemento.setTextContent("700.00")` |
| Crear y meter un hijo | `anadirHijo(doc, producto, "nombre", "Ratón")` |
| Meter un producto en la raíz | `doc.getDocumentElement().appendChild(producto)` |
| Borrar un producto | `producto.getParentNode().removeChild(producto)` (se lo pides **al padre**) |

---

## 1.5 SAX paso a paso (con el handler del examen)

### Las 4 piezas

```java
SAXParserFactory factory = SAXParserFactory.newInstance();   // A: la "agencia" de lectores
SAXParser saxParser = factory.newSAXParser();                // B: el LECTOR (lee el XML en voz alta)
ProductoHandler handler = new ProductoHandler();             // C: el que TOMA APUNTES (lo escribo yo)
handler.preciominimo = minimo;                               // (si hace falta) le doy las REGLAS ANTES
saxParser.parse(new File(RUTA_XML), handler);                // D: ¡a leer! El lector va avisando al handler
// Cuando esta línea acaba, el XML ya está leído ENTERO y el handler tiene sus apuntes
```

- **A, B y D son siempre iguales.** Lo que cambia en cada ejercicio es **C, el handler**.
- `leerXML()` hace A + B + C + D de golpe, **sin hueco para dar reglas**. Úsalo cuando no haga falta darle nada al handler (media, informe por categoría). Cuando sí haga falta (un precio mínimo, una categoría...), escribe las 4 piezas a mano.

### ¿Quién llama a los métodos del handler? EL LECTOR, solo

Tú **nunca** escribes `handler.startElement(...)`. Lo hace `saxParser.parse(...)` por dentro, cada vez que lee algo. Con el producto 1, el orden **exacto** es:

```
El lector lee...               →  y llama a...                        →  y el handler hace...
──────────────────────────────────────────────────────────────────────────────────────────────
<producto id="1">              →  startElement("producto", atributos)  →  texto vacío (aquí están los atributos)
  <nombre>                     →  startElement("nombre")               →  texto vacío
    Portátil Lenovo            →  characters("Portátil Lenovo")        →  texto = "Portátil Lenovo"
  </nombre>                    →  endElement("nombre")                 →  nombre = "Portátil Lenovo"
  <categoria>...</categoria>   →  (igual)                              →  categoria = "Informática"
  <precio>650.00</precio>      →  (igual)                              →  precio = 650.0
  <stock>10</stock>            →  (igual)                              →  stock = 10
</producto>                    →  endElement("producto")               →  ⭐ YA TENGO EL PRODUCTO ENTERO:
                                                                          sumar, filtrar, apuntar...
<producto id="2">              →  startElement("producto")             →  ...y vuelta a empezar con el 2
```

### El handler del examen, comentado entero

```java
private static class ProductoHandler extends DefaultHandler {   // extends DefaultHandler = "soy un ayudante de SAX"

    // ── 1. LOS APUNTES (resultados que quiero tener al final) ──────────────
    Map<String, Integer> stockPorCategoria = new LinkedHashMap<>(); // categoría → stock total (opción 4)
    double sumaPrecios = 0;          // suma de precios de los que tienen stock (opción 5)
    int productosEnStock = 0;        // cuántos tienen stock (opción 5)
    ArrayList<String> encontrados = new ArrayList<>();   // los que cumplen el filtro (opción 6)

    // ── 2. LOS DATOS DEL PRODUCTO QUE SE ESTÁ LEYENDO AHORA ────────────────
    // Se sobrescriben con cada producto nuevo.
    String nombre;
    String categoria;
    double precio;
    int stock;

    // ── 3. LAS REGLAS QUE ME DAN DESDE FUERA (antes del parse) ─────────────
    double preciominimo;             // empieza en 0 hasta que alguien lo cambie

    // ── 4. EL TEXTO ENTRE <x> y </x> ───────────────────────────────────────
    StringBuilder texto = new StringBuilder();

    // Al ABRIR cualquier etiqueta: vacío el texto para no mezclar con la anterior
    @Override
    public void startElement(String uri, String localName, String qName, Attributes atributos) {
        texto.setLength(0);
        // Si necesitara un ATRIBUTO, sería aquí:
        // if (qName.equals("producto")) { id = atributos.getValue("id"); }
    }

    // Con el TEXTO de dentro. Puede llegar en trozos → por eso append (añadir), no "="
    @Override
    public void characters(char[] ch, int start, int length) {
        texto.append(ch, start, length);
    }

    // Al CERRAR cada etiqueta: el texto ya está completo
    @Override
    public void endElement(String uri, String localName, String qName) {
        String valor = texto.toString().trim();        // trim = quitar espacios y saltos de línea

        switch (qName) {                               // qName = el nombre de la etiqueta que se cierra
            case "nombre"    -> nombre = valor;                        // guardo cada dato...
            case "categoria" -> categoria = valor;
            case "precio"    -> precio = Double.parseDouble(valor);    // ...convertido si es número
            case "stock"     -> stock = Integer.parseInt(valor);
            case "producto"  -> {
                // ⭐ Cierra </producto>: aquí tengo nombre, categoria, precio y stock DE ESTE producto.
                // merge: si la categoría no está, la mete con este stock; si ya está, le SUMA el stock
                stockPorCategoria.merge(categoria, stock, Integer::sum);
                if (stock > 0) {
                    sumaPrecios += precio;
                    productosEnStock++;
                }
                if (precio > preciominimo) {
                    encontrados.add(nombre + " - " + categoria + " - " + precio);
                }
            }
        }
    }
}
```

> 🧠 **Las 4 reglas de SAX:**
> 1. **Atributos** → solo en `startElement`.
> 2. **Texto** → se usa en `endElement`.
> 3. **Lo que haga falta hacer con cada producto** → en `case "producto"`, porque es el único momento en que tienes **todos** sus datos.
> 4. **Reglas** (un mínimo, una categoría...) → campo del handler, rellenado **antes** del `parse`.

### 🔍 A fondo: las dudas que tuve con el handler

#### Duda 1: "`handler` es un producto, ¿no?" → NO

La clase se llama `ProductoHandler`, pero eso **no significa "un producto"**: significa **"el que maneja los productos"** (*handler* = manejador).

```java
ProductoHandler handler = new ProductoHandler();
```
Esto crea **UNA persona que toma apuntes**, y la variable que la guarda se llama `handler`.
**Solo hay un handler para todo el XML**, no uno por producto. Ese único handler va escuchando los 6 productos uno detrás de otro.

#### Duda 2: "¿qué sentido tiene `handler.preciominimo = minimo`?"

Traducido a lenguaje normal:
> *"Oye handler, apúntate en tu casilla `preciominimo` el número que ha escrito el usuario."*

**No le cambias el precio a nada.** Le estás **dando la regla** para que sepa qué productos apuntar.

**La película entera**, si el usuario escribe **100**:

| Paso | Código | Qué pasa |
|---|---|---|
| A | `factory = SAXParserFactory.newInstance()` | Llamas a la agencia de lectores |
| B | `saxParser = factory.newSAXParser()` | La agencia te da un **lector** que lee el XML en voz alta |
| C | `handler = new ProductoHandler()` | Contratas al **que toma apuntes**. Su `preciominimo` vale **0** |
| D | `handler.preciominimo = minimo` | Le das un **pósit**: *"apunta solo los que cuesten más de 100"* |
| E | `saxParser.parse(fichero, handler)` | El lector empieza a leer y el handler va escuchando |
| F | `handler.encontrados` | Miras la libreta del handler e imprimes |

Durante el paso E, cada vez que el lector termina un `</producto>`, el handler ejecuta:
```java
if (precio > preciominimo) {     // ¿este producto cuesta más que lo que pone el pósit?
    encontrados.add(...);        // sí → lo apunto en la libreta
}
```

**¿Por qué el paso D tiene que ir ANTES del E?** Porque **SAX lee el fichero una sola vez y no vuelve atrás**. Si haces D después de E:
1. El handler lee todo con `preciominimo = 0` → apunta **todos** los productos (todos cuestan más de 0).
2. Luego le dices "era 100"... pero el lector **ya ha terminado**. Demasiado tarde.

👉 **Este fue mi fallo del examen**: pedía el número **después** de `leerXML()`.

**¿Y por qué no se usa `leerXML()` aquí?** Mira lo que hace:
```java
private static ProductoHandler leerXML() throws Exception {
    SAXParserFactory factory = SAXParserFactory.newInstance();   // A
    SAXParser saxParser = factory.newSAXParser();                // B
    ProductoHandler handler = new ProductoHandler();             // C
    saxParser.parse(new File(RUTA_XML), handler);                // E  ← ¡C y E seguidos!
    return handler;
}
```
Hace C y E **seguidos, sin hueco** para meter el paso D. Por eso, cuando hay una regla, escribes las piezas a mano.

#### Duda 3: "¿Por qué dentro del handler hay información si no lo he llamado en ningún sitio antes?"

Son **dos cosas distintas**:

**a) La clase está escrita más abajo.** El `private static class ProductoHandler ...` está más abajo en `SAXManager.java`. Es el **molde**. En Java **da igual el orden en el fichero**: puedes usar una clase en la línea 190 aunque esté escrita en la 79. Java lee el fichero entero antes de ejecutar nada.

**b) Al principio NO tiene información.** Al hacer `new ProductoHandler()`, Java fabrica un handler a partir del molde y lo deja **vacío**:

| Casilla | Valor recién creado |
|---|---|
| `nombre` | `null` (nada) |
| `precio` | `0` |
| `preciominimo` | `0` |
| `encontrados` | lista vacía `[]` |

Es como comprar una **libreta nueva**: tiene las páginas, pero están en blanco.

**¿Quién la rellena? EL LECTOR.** La clave de SAX: **tú nunca llamas** a `startElement`, `characters` ni `endElement`. Búscalo en el código: no aparecen llamados en ningún sitio. Los llama **el lector (`saxParser`) solo**, dentro de esta línea:
```java
saxParser.parse(new File(RUTA_XML), handler);
```
Al pasarle `handler`, le dices al lector: *"toma, este es tu ayudante; cada vez que leas algo, avísale"*. Y por dentro el lector va haciendo:
```
lee <producto>      → llama a handler.startElement(...)
lee <nombre>        → llama a handler.startElement(...)
lee "Teclado"       → llama a handler.characters(...)
lee </nombre>       → llama a handler.endElement(... "nombre")   → handler.nombre = "Teclado"
lee </precio>       → llama a handler.endElement(... "precio")   → handler.precio = 79.99
lee </producto>     → llama a handler.endElement(... "producto") → compara y apunta en la lista
...y así con todos
```

**La línea del tiempo de las casillas:**
```java
ProductoHandler handler = new ProductoHandler();   // libreta en blanco
handler.preciominimo = minimo;                     // TÚ escribes la regla (una casilla)
saxParser.parse(new File(RUTA_XML), handler);      // el LECTOR rellena todo lo demás
// aquí handler.encontrados ya está lleno
```
Por eso la clase pone `extends DefaultHandler`: le dices a Java *"esto es un ayudante de SAX, tiene los métodos que el lector sabe llamar"*.

> 💡 **Para verlo con tus ojos:** pon un `System.out.println("endElement de " + qName);` dentro de `endElement` y ejecuta la opción 4. Verás que se llama solo, decenas de veces, sin que tú lo llames.

---

## 1.6 Las 7 opciones del examen, explicadas

| Opción | Método | DOM/SAX | Qué hace, en una frase |
|---|---|---|---|
| 1 | `DOMManager.mostrarProductos()` | DOM | Carga, recorre y hace `println` de cada producto |
| 2 | `DOMManager.agregarProducto()` | DOM | Pide datos → `createElement("producto")` + `setAttribute("id")` + 4 × `anadirHijo` → `appendChild` a la raíz → **guardar** |
| 3 | `DOMManager.incrementarPreciosPorCategoria()` | DOM | Recorre; si la categoría coincide → precio × 1.10 con `setTextContent` → **guardar** |
| 4 | `SAXManager.informeStockPorCategoria()` | SAX | `leerXML()` y recorre el `Map` del handler |
| 5 | `SAXManager.mostrarPrecioMedio()` | SAX | `leerXML()` y divide `sumaPrecios / productosEnStock` (si no es 0) |
| 6 | `SAXManager.buscarProductosPrecio()` | SAX | Pide mínimo **antes** → handler + regla → parse → muestra `encontrados` |
| 7 | `DOMManager.eliminarProductosConStockInferior()` | DOM | Recorre; si stock < mínimo → `removeChild` → **guardar** |

### Opción 6 completa (la que falló en el examen), comentada

```java
public static void buscarProductosPrecio() {
    Scanner sc = GestorProductosXML.TECLADO;      // el ÚNICO Scanner del programa
    try {
        // 1. PRIMERO pedir el dato. nextLine (no nextDouble) + cambiar coma por punto
        System.out.print("Precio mínimo: ");
        double minimo = Double.parseDouble(sc.nextLine().replace(',', '.'));

        // 2. Lector + handler (a mano, no con leerXML(), porque necesito meter la regla en medio)
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();
        ProductoHandler handler = new ProductoHandler();

        // 3. La REGLA, ANTES de leer   ← ⚠️ en el examen esto iba DESPUÉS y comparaba con 0
        handler.preciominimo = minimo;

        // 4. Leer. Mientras lee, el handler va llenando "encontrados"
        saxParser.parse(new File(RUTA_XML), handler);

        // 5. Mirar los apuntes
        if (handler.encontrados.isEmpty()) {
            System.out.println("No hay productos con precio superior a " + minimo);
        } else {
            System.out.println("\n=== PRODUCTOS CON PRECIO > " + minimo + " ===");
            for (String p : handler.encontrados) {
                System.out.println(p);
            }
        }
    } catch (NumberFormatException e) {           // el catch más concreto PRIMERO
        System.out.println("Error: el precio mínimo debe ser un número válido.");
    } catch (Exception e) {                       // cualquier otro: fichero, XML mal formado...
        System.out.println("Error al procesar el XML: " + e.getMessage());
    }
}
```

### Opción 7 (borrar), la idea clave: la lista está VIVA

```java
NodeList lista = doc.getElementsByTagName("producto");
for (int i = lista.getLength() - 1; i >= 0; i--) {      // ← AL REVÉS: del último al primero
    Element producto = (Element) lista.item(i);
    int stockActual = Integer.parseInt(obtenerTexto(producto, "stock"));
    if (stockActual < stockMinimo) {
        producto.getParentNode().removeChild(producto);  // un nodo se borra pidiéndoselo a su PADRE
    }
}
guardarDocumento(doc, RUTA_XML);
```

**¿Por qué al revés?** Imagina stocks `[10, 3, 2, 8]` y borrar los < 5, **hacia delante**:
```
i=0 → mira 10 → no borra             lista: [10, 3, 2, 8]
i=1 → mira 3  → BORRA                lista: [10, 2, 8]   ← el 2 SUBE a la posición 1
i=2 → mira 8  → no borra             ← ¡nadie ha mirado el 2! Se queda sin borrar
```
Al revés, cuando borras el `i`, los que se mueven son los de **detrás**, que ya has revisado. (Hacia delante también funciona si haces `i--` después de borrar, que es lo que hace el código del examen.)

---

## 1.7 ⭐ 8 supuestos de examen XML resueltos

> Todos sobre el programa del examen (`1_examen_xml`). Para cada uno: **dónde va**, **el código** y **qué debería salir**
> con el `productos.xml` original. En todos, recuerda **añadir la línea al menú y el `case`** en `GestorProductosXML`.

---

### Supuesto X-1 · "Mostrar los productos de una categoría" (DOM)

**Dónde:** método nuevo en `DOMManager`. Es `mostrarProductos()` con un `if` dentro.

```java
public static void mostrarPorCategoria() {
    Scanner sc = GestorProductosXML.TECLADO;
    try {
        System.out.print("Categoría: ");
        String buscada = sc.nextLine().trim();                // PEDIR

        Document doc = cargarDocumento();                     // CARGAR
        NodeList lista = doc.getElementsByTagName("producto");
        int encontrados = 0;                                  // para saber si no hay ninguno

        for (int i = 0; i < lista.getLength(); i++) {         // RECORRER
            Element producto = (Element) lista.item(i);
            // equalsIgnoreCase: "informática" vale igual que "Informática"
            if (obtenerTexto(producto, "categoria").equalsIgnoreCase(buscada)) {
                System.out.println(obtenerTexto(producto, "nombre") + " | " + obtenerTexto(producto, "precio") + " €");
                encontrados++;
            }
        }
        if (encontrados == 0) {                               // CASO VACÍO
            System.out.println("No hay productos de la categoría " + buscada);
        }
        // No se guarda nada: solo hemos leído
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
```
**Menú:** `System.out.println("8. Mostrar productos de una categoría (DOM)");` + `case 8 -> DOMManager.mostrarPorCategoria();`
**Prueba:** `Hogar` → Silla Gaming 150.00 y Lámpara LED 19.95. `Juguetes` → "No hay productos...".

---

### Supuesto X-2 · "Modificar el stock de un producto por su id" (DOM)

**La clave:** el id es un **atributo** → `getAttribute("id")`. Para **cambiar** el stock necesito el **elemento** `<stock>`, no solo su texto.

```java
public static void cambiarStock() {
    Scanner sc = GestorProductosXML.TECLADO;
    try {
        System.out.print("Id del producto: ");
        String id = sc.nextLine().trim();                     // el id lo comparo como texto
        System.out.print("Nuevo stock: ");
        int nuevoStock = Integer.parseInt(sc.nextLine().trim());

        Document doc = cargarDocumento();
        NodeList lista = doc.getElementsByTagName("producto");
        boolean encontrado = false;

        for (int i = 0; i < lista.getLength(); i++) {
            Element producto = (Element) lista.item(i);
            if (producto.getAttribute("id").equals(id)) {     // ¿es este?
                // cojo el ELEMENTO <stock> (no su texto) para poder cambiarlo
                Element stock = (Element) producto.getElementsByTagName("stock").item(0);
                stock.setTextContent(String.valueOf(nuevoStock));   // setTextContent pide un String
                encontrado = true;
                break;                                        // ya está, no hace falta seguir
            }
        }

        if (encontrado) {
            guardarDocumento(doc, RUTA_XML);                  // ⚠️ solo guardo si he cambiado algo
            System.out.println("Stock actualizado.");
        } else {
            System.out.println("No existe ningún producto con id " + id);
        }
    } catch (NumberFormatException e) {
        System.out.println("El stock tiene que ser un número.");
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
```
**Prueba:** id `4`, stock `20` → luego la opción 1 enseña Auriculares Sony con stock 20. Id `99` → "No existe...".

#### 🔍 X-2 explicado a fondo, vuelta a vuelta

**Qué pide, con un ejemplo:** el usuario escribe id **4** y stock **20**. Hay que pasar de:
```xml
<producto id="4">
    <nombre>Auriculares Sony</nombre>
    ...
    <stock>3</stock>        ← antes
</producto>
```
a `<stock>20</stock>`.

**El plan, en español (sin código):**
1. Preguntar el id y el stock nuevo.
2. Cargar el XML en memoria (el árbol).
3. Mirar los productos **uno por uno**: *"¿tu id es el 4?"*
4. Cuando encuentre el que tiene id 4: **cambiarle el stock** a 20.
5. **Guardar** el árbol en el fichero (si no, el cambio se pierde).
6. Si no había ninguno con id 4, decir *"no existe"*.

El código solo traduce estos 6 pasos.

**Paso 1: preguntar**
```java
System.out.print("Id del producto: ");
String id = sc.nextLine().trim();                          // id = "4"   (TEXTO)
System.out.print("Nuevo stock: ");
int nuevoStock = Integer.parseInt(sc.nextLine().trim());   // nuevoStock = 20
```
¿Por qué el id como **texto** (`String`)? Porque en el XML `id="4"` es texto, y así lo comparo directamente con `.equals`.

**Paso 2: cargar**
```java
Document doc = cargarDocumento();                          // el árbol entero en memoria
NodeList lista = doc.getElementsByTagName("producto");     // los 6 productos en una lista
boolean encontrado = false;                                // "todavía no lo he encontrado"
```
`encontrado` es una **bandera**: empieza en `false` y la pongo a `true` si lo encuentro. Al final me dice si existía.

**Pasos 3 y 4: mirar uno por uno y cambiar el bueno**
```java
for (int i = 0; i < lista.getLength(); i++) {
    Element producto = (Element) lista.item(i);
    if (producto.getAttribute("id").equals(id)) {          // ¿tu id es el que busco?
        Element stock = (Element) producto.getElementsByTagName("stock").item(0);
        stock.setTextContent(String.valueOf(nuevoStock));
        encontrado = true;
        break;
    }
}
```

**Así va el bucle con id = "4":**

| Vuelta | `i` | Producto | `getAttribute("id")` | ¿`.equals("4")`? | Qué pasa |
|---|---|---|---|---|---|
| 1ª | 0 | Portátil Lenovo | `"1"` | ❌ | Nada, siguiente |
| 2ª | 1 | Ratón Logitech | `"2"` | ❌ | Nada, siguiente |
| 3ª | 2 | Televisor Samsung | `"3"` | ❌ | Nada, siguiente |
| 4ª | 3 | **Auriculares Sony** | **`"4"`** | ✅ | **Entra en el `if`** → cambia el stock → `break` |
| — | — | Silla, Lámpara | — | — | **No se miran**: el `break` ha cortado el bucle |

**La línea que más lía, dentro del `if`:**
```java
Element stock = (Element) producto.getElementsByTagName("stock").item(0);
```
Se lee de izquierda a derecha:
- `producto.getElementsByTagName("stock")` → *"dentro de **este** producto, dame las etiquetas `<stock>`"* (hay una).
- `.item(0)` → *"la primera"*.
- `(Element)` → *"trátala como etiqueta"*.
- `Element stock = ...` → la guardo en una variable llamada `stock`.

Ahora la variable `stock` **ES la etiqueta `<stock>3</stock>`** del Auriculares Sony. No una copia: **la de verdad, dentro del árbol**.

```java
stock.setTextContent(String.valueOf(nuevoStock));
```
*"Cambia el texto de esa etiqueta por `"20"`"*. `String.valueOf(20)` convierte el número 20 en el texto `"20"`, porque `setTextContent` solo acepta texto. En el árbol, `<stock>3</stock>` pasa a ser `<stock>20</stock>`.

**¿Por qué no uso `obtenerTexto` aquí? (LA CLAVE)**

| | Qué te da | Para qué sirve |
|---|---|---|
| `obtenerTexto(producto, "stock")` | El texto `"3"`: una **copia** | Solo para **leer** |
| `(Element) producto.getElementsByTagName("stock").item(0)` | **La etiqueta** `<stock>` de verdad | Para **cambiarla** con `setTextContent` |

**Analogía:** `obtenerTexto` es hacer una **foto** de una pizarra: la ves, pero si pintas en la foto la pizarra no cambia. Coger el `Element` es tener **la pizarra delante**: lo que escribas se queda escrito.

**Pasos 5 y 6: guardar o decir que no existe**
```java
if (encontrado) {
    guardarDocumento(doc, RUTA_XML);       // paso el árbol al fichero
    System.out.println("Stock actualizado.");
} else {
    System.out.println("No existe ningún producto con id " + id);
}
```
- Con id **4**: `encontrado` es `true` → **guarda**. El fichero tiene ahora `<stock>20</stock>`.
- Con id **99**: ninguna vuelta entra en el `if` → `encontrado` sigue en `false` → *"No existe..."* y **no guarda** (no hay nada que guardar).

> ⚠️ Sin `guardarDocumento`, el cambio solo estaría **en memoria**: al acabar el método se pierde y el fichero sigue con `3`.

**Preguntas para comprobar que lo has pillado:**
1. Si el usuario escribe id **6**, ¿en qué vuelta (`i`) entra en el `if`? ¿Qué producto es?
2. ¿Qué pasaría si quitara el `break`? ¿Funcionaría igual?
3. ¿Qué pasaría si en vez de coger el `Element` hiciera `String stock = obtenerTexto(producto, "stock"); stock = "20";`? ¿Cambiaría el XML?

<details>
<summary>Ver respuestas</summary>

1. En la **6ª vuelta, `i = 5`**: la Lámpara LED. Las posiciones empiezan en 0, así que el id 6 está en la posición 5.
2. **Sí, funcionaría igual**, porque solo hay un producto con cada id. Pero miraría los productos que quedan **sin necesidad**. El `break` solo ahorra vueltas.
3. **No cambiaría nada.** `stock` sería una **copia** del texto (la foto de la pizarra). Cambiar la copia no toca el árbol, y aunque guardaras, el XML seguiría con `3`.
</details>

---

### Supuesto X-3 · "Eliminar un producto por su id" (DOM)

Es la opción 7 pero comparando el **atributo** id. Como solo se borra **uno**, no hay problema con la lista viva (hago `break`).

```java
public static void eliminarPorId() {
    Scanner sc = GestorProductosXML.TECLADO;
    try {
        System.out.print("Id del producto a eliminar: ");
        String id = sc.nextLine().trim();

        Document doc = cargarDocumento();
        NodeList lista = doc.getElementsByTagName("producto");
        boolean borrado = false;

        for (int i = 0; i < lista.getLength(); i++) {
            Element producto = (Element) lista.item(i);
            if (producto.getAttribute("id").equals(id)) {
                producto.getParentNode().removeChild(producto);   // se lo pido al padre (<productos>)
                borrado = true;
                break;                                             // solo hay uno con ese id
            }
        }

        if (borrado) {
            guardarDocumento(doc, RUTA_XML);
            System.out.println("Producto " + id + " eliminado.");
        } else {
            System.out.println("No existe ningún producto con id " + id);
        }
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
```

---

### Supuesto X-4 · "Mostrar el producto más caro" (SAX)

**Dónde:** 2 campos nuevos en `ProductoHandler`, una línea en su `case "producto"` y un método en `SAXManager`.

**1. En `ProductoHandler`**, junto a los otros campos:
```java
double precioMaximo = -1;      // -1: cualquier precio real será mayor
String nombreMasCaro;          // el nombre del que tiene el precio máximo
```
**2. En `endElement`, dentro de `case "producto" -> { ... }`**, añade:
```java
if (precio > precioMaximo) {   // ¿este es más caro que el más caro que llevo?
    precioMaximo = precio;     // sí → apunto su precio...
    nombreMasCaro = nombre;    // ...y su nombre
}
```
**3. El método en `SAXManager`** (no necesita reglas → vale `leerXML()`):
```java
public static void mostrarMasCaro() {
    try {
        ProductoHandler handler = leerXML();      // lee todo: el handler ya ha ido comparando
        if (handler.nombreMasCaro == null) {      // null = no había ningún producto
            System.out.println("No hay productos.");
        } else {
            System.out.println("El más caro: " + handler.nombreMasCaro + " (" + handler.precioMaximo + " €)");
        }
    } catch (Exception e) {
        System.out.println("Error al procesar el XML: " + e.getMessage());
    }
}
```
**Prueba:** `El más caro: Portátil Lenovo (650.0 €)`.
**Variante "más barato":** `double precioMinimoVisto = Double.MAX_VALUE;` y `if (precio < precioMinimoVisto)`.

#### 🔍 X-4 explicado a fondo: cómo cambian las casillas del handler

El handler empieza con `precioMaximo = -1` y `nombreMasCaro = null`. Cada vez que el lector cierra un `</producto>`, se ejecuta el `if (precio > precioMaximo)`. Así van las casillas:

| Cierra `</producto>` de... | `precio` | ¿`precio > precioMaximo`? | `precioMaximo` después | `nombreMasCaro` después |
|---|---|---|---|---|
| (al empezar) | — | — | -1 | null |
| Portátil Lenovo | 650.00 | 650 > -1 ✅ | **650.00** | **Portátil Lenovo** |
| Ratón Logitech | 25.50 | 25.5 > 650 ❌ | 650.00 | Portátil Lenovo |
| Televisor Samsung | 499.99 | ❌ | 650.00 | Portátil Lenovo |
| Auriculares Sony | 89.90 | ❌ | 650.00 | Portátil Lenovo |
| Silla Gaming | 150.00 | ❌ | 650.00 | Portátil Lenovo |
| Lámpara LED | 19.95 | ❌ | 650.00 | Portátil Lenovo |

Cuando `parse` termina, `mostrarMasCaro()` solo **lee las casillas**: Portátil Lenovo, 650.0 €.

**¿Por qué empieza en -1?** Para que el **primer** producto, sea cual sea, ya gane (cualquier precio real es mayor que -1). Si empezara en 0 también funcionaría con estos datos, pero -1 es más seguro.
**¿Por qué el `if` va en `case "producto"` y no en `case "precio"`?** Porque en `case "precio"` todavía no sé si ya he leído el `nombre` de ese producto. En `case "producto"` tengo **todos** sus datos juntos.
**Mínimo:** empezar con `Double.MAX_VALUE` (el número más grande que existe) y comparar con `<`.

---

### Supuesto X-5 · "Productos sin stock suficiente: contar los que tienen stock menor que X" (SAX con regla)

Como **hay un dato del usuario**, no vale `leerXML()`: van las 4 piezas a mano.

**1. En `ProductoHandler`:**
```java
int stockMaximo;               // la regla (me la dan antes del parse)
int contadorPocoStock = 0;     // el apunte
```
**2. En `case "producto"`:**
```java
if (stock < stockMaximo) {
    contadorPocoStock++;
}
```
**3. En `SAXManager`:**
```java
public static void contarPocoStock() {
    Scanner sc = GestorProductosXML.TECLADO;
    try {
        System.out.print("Stock máximo: ");
        int maximo = Integer.parseInt(sc.nextLine().trim());     // 1. PRIMERO el dato

        SAXParser saxParser = SAXParserFactory.newInstance().newSAXParser();   // 2. lector
        ProductoHandler handler = new ProductoHandler();                       //    + handler
        handler.stockMaximo = maximo;                                          // 3. REGLA ANTES
        saxParser.parse(new File(RUTA_XML), handler);                          // 4. leer

        System.out.println("Productos con stock menor que " + maximo + ": " + handler.contadorPocoStock);
    } catch (NumberFormatException e) {
        System.out.println("Escribe un número entero.");
    } catch (Exception e) {
        System.out.println("Error al procesar el XML: " + e.getMessage());
    }
}
```
**Prueba:** `6` → 3 (Televisor 5, Auriculares 3, Lámpara 2).

---

### Supuesto X-6 · "Valor total del almacén (precio × stock de todos)" (SAX)

**1. Handler:** `double valorTotal = 0;`
**2. `case "producto"`:** `valorTotal += precio * stock;`
**3. Método:**
```java
public static void valorAlmacen() {
    try {
        ProductoHandler handler = leerXML();
        // %.2f = 2 decimales. %n = salto de línea
        System.out.printf("Valor total del almacén: %.2f €%n", handler.valorTotal);
    } catch (Exception e) {
        System.out.println("Error al procesar el XML: " + e.getMessage());
    }
}
```
**Prueba:** 650×10 + 25.50×50 + 499.99×5 + 89.90×3 + 150×8 + 19.95×2 = **11.784,55 €**.

---

### Supuesto X-7 · "Añadir a cada producto un atributo `oferta="si"` si cuesta menos de 50 €" (DOM)

```java
public static void marcarOfertas() {
    try {
        Document doc = cargarDocumento();
        NodeList lista = doc.getElementsByTagName("producto");

        for (int i = 0; i < lista.getLength(); i++) {
            Element producto = (Element) lista.item(i);
            double precio = Double.parseDouble(obtenerTexto(producto, "precio"));
            // operador ternario:  condición ? siVerdad : siFalso
            producto.setAttribute("oferta", precio < 50 ? "si" : "no");
            // setAttribute SOBRESCRIBE si ya existe → aunque lo ejecutes 2 veces, no se duplica
        }
        guardarDocumento(doc, RUTA_XML);
        System.out.println("Ofertas marcadas.");
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
```
**Resultado en el XML:** `<producto id="2" oferta="si">` (Ratón, 25.50) y `<producto id="6" oferta="si">` (Lámpara). El resto, `oferta="no"`.
⚠️ Si en vez de atributo pidieran **un hijo** `<oferta>`, usa `anadirHijo`, pero **comprueba antes que no exista** (`producto.getElementsByTagName("oferta").getLength() == 0`), porque `appendChild` **siempre añade otro**.

---

### Supuesto X-8 · "Buscar productos cuyo nombre contenga un texto" (SAX con regla)

**1. Handler:** `String textoBuscado = "";` (la regla) y reutiliza `encontrados`... ⚠️ pero `encontrados` ya lo usa el filtro de precio con `preciominimo = 0`: **todos** los productos pasan ese filtro. Usa una lista **nueva**:
```java
String textoBuscado = "";
ArrayList<String> coincidencias = new ArrayList<>();
```
**2. `case "producto"`:**
```java
// toLowerCase en los dos lados = sin mirar mayúsculas. contains = "¿contiene?"
if (nombre.toLowerCase().contains(textoBuscado.toLowerCase())) {
    coincidencias.add(nombre + " (" + precio + " €)");
}
```
**3. Método:** como X-5, pero `handler.textoBuscado = texto;` y al final recorre `handler.coincidencias` (con mensaje si está vacía).
**Prueba:** `sony` → Auriculares Sony. `la` → Silla Gaming (contiene "la" en "Si**lla**"). `xyz` → mensaje de "no hay".

---

### Plantilla de pensamiento para CUALQUIER supuesto XML

```
1. ¿Cambia el fichero?           → DOM (cargar → recorrer → cambiar → GUARDAR)
   ¿Solo calcula/lista + "SAX"?  → SAX
2. ¿Qué dato de cada producto necesito? ¿Es atributo o hijo?
3. SAX: ¿qué resultado quiero al final?  → campo de "apuntes" en el handler
        ¿me dan un dato desde fuera?     → campo "regla" + rellenarlo ANTES del parse (no uses leerXML)
        ¿qué hago con cada producto?     → en case "producto"
4. Menú: println + case
5. Probar: caso normal, caso "no hay ninguno", entrada no válida (letras)
```

---

## 1.8 Errores típicos XML

| Lo que ves | Por qué | Arreglo |
|---|---|---|
| `NullPointerException` en `.item(0)...` | La etiqueta no se llama así. **XML distingue mayúsculas**: `"Stock"` ≠ `<stock>` (⚠️ me pasó en el examen) | Copia el nombre exacto del XML |
| `ClassCastException` | `getChildNodes()` también trae los saltos de línea (nodos de texto) | Usa `getElementsByTagName` |
| Cambio el árbol y el fichero no cambia | No llamas a `guardarDocumento`, o guardas en **otro** fichero | Guarda, y mira la ruta |
| `NumberFormatException: "715,00"` | `String.format("%.2f")` en español pone **coma** | `.replace(',', '.')` antes de guardar o de `parseDouble` |
| Al borrar, quedan algunos | Bucle hacia delante con la lista viva | Recorre al revés |
| SAX compara con 0 / no filtra | La regla se da **después** del `parse` | Rellena el campo del handler **antes** |
| SAX: `atributos.getValue` da `null` | Lo pides en `endElement` | Los atributos solo existen en `startElement` |
| `FileNotFoundException` | Ruta relativa: busca desde **donde ejecutas** | `cd` a la carpeta del XML |
| `method ... is already defined` | Dos métodos con el mismo nombre (el que genera VS Code + el tuyo) | Borra uno |
| El menú se salta preguntas | Varios `new Scanner(System.in)` o `nextInt()` | Un solo Scanner + `nextLine()` |
| `illegal start of type` / `reached end of file while parsing` | Llaves o comentarios mal cerrados | Cuenta `{` y `}`; busca un `*/` suelto |

---

# PARTE 2 · JDBC (T4)

## 2.0 Tarea 1 a fondo: conectarse (servidor, driver, config.xml, ConfiguracionXML, ConexionBD)

> Todo esto es la **Tarea 1 de la 4B** (y es igual en Blood Bowl). Archivos: [config.xml](../T4/practica4B/config.xml),
> [ConfiguracionXML.java](../T4/practica4B/ConfiguracionXML.java), [ConexionBD.java](../T4/practica4B/ConexionBD.java).

### 2.0.1 Servidor, base de datos, tabla y fila

Piensa en PostgreSQL como un **edificio de archivos**:

| Pieza | Analogía | En la 4B |
|---|---|---|
| **Servidor** PostgreSQL | El edificio entero: un programa siempre encendido, esperando peticiones | Escucha en `localhost:5433` |
| **Base de datos** | Una sala del edificio; cada proyecto tiene la suya | `gremio` (y `bloodbowl` para la 4A) |
| **Tabla** | Un archivador de la sala | `aventurero`, `mision` |
| **Fila** | Una ficha del archivador | "Gandalf, Mago, nivel 20" |

**La base de datos la creo YO a mano; las tablas, Java.** ¿Por qué? Porque para conectarse, Java usa una URL que termina en el nombre de la base de datos:
```
jdbc:postgresql://localhost:5433/gremio
                                 └──── la sala a la que entro
```
Si `gremio` no existe, Java **no puede ni entrar**: `FATAL: database "gremio" does not exist` (una `SQLException`, en la línea del `getConnection`). Lo de dentro (las tablas) sí lo puede montar Java una vez dentro, con `CREATE TABLE IF NOT EXISTS`.

```sql
CREATE DATABASE gremio;    -- en DBeaver, conectado a la BBDD "postgres" (no dentro de gremio, que aún no existe)
```

**DBeaver NO es la base de datos.** DBeaver es el **mando** y PostgreSQL es **la tele**: sin la tele (el servidor encendido), el mando no hace nada.

### 2.0.2 El driver JDBC: el adaptador del enchufe

| Pieza | Analogía | Qué es de verdad |
|---|---|---|
| **JDBC** (`java.sql`) | La forma del enchufe: "todos los aparatos se conectan así" | **Reglas** (interfaces) que vienen con Java: `Connection`, `PreparedStatement`, `ResultSet`... |
| **Driver** (`postgresql-42.7.13.jar`) | El adaptador para un país concreto | Un `.jar` que **implementa** esas reglas para PostgreSQL |

- Un **`.jar`** es un zip lleno de clases ya compiladas. Dentro de `postgresql-42.7.13.jar` está la clase `org/postgresql/Driver.class`.
- El **classpath** es **la lista de sitios donde Java busca clases**. "Meter el driver en el proyecto" = añadir el `.jar` al classpath.
  - VS Code: el `.jar` en `lib/` + `.vscode/settings.json` (`"java.project.referencedLibraries"`).
  - NetBeans: *Libraries* → clic derecho → *Add JAR/Folder*.
  - Terminal: `java -cp "out:lib/postgresql-42.7.13.jar" Main` (Mac/Linux `:`, Windows `;`).
- **Sin driver:** `ClassNotFoundException: org.postgresql.Driver` (si el error dice **solo** `org.postgresql.Driver`, es esto) o `No suitable driver found`.

**¿Y si el gremio se cambia a MySQL?** Tu código Java **no se toca**: `Connection`, `PreparedStatement`... son iguales para cualquier base de datos. Solo cambian el `.jar` y los datos del `config.xml`:

| | PostgreSQL | MySQL |
|---|---|---|
| `.jar` | `postgresql-42.7.13.jar` | `mysql-connector-j-9.x.jar` |
| `<driver>` | `org.postgresql.Driver` | `com.mysql.cj.jdbc.Driver` |
| `<url>` | `jdbc:postgresql://localhost:5433/gremio` | `jdbc:mysql://localhost:3306/gremio` |

### 2.0.3 config.xml: los 4 datos para entrar

```xml
<config>
    <driver>org.postgresql.Driver</driver>                 <!-- qué adaptador uso (la clase del .jar) -->
    <url>jdbc:postgresql://localhost:5433/gremio</url>     <!-- la dirección: edificio, puerta y sala -->
    <user>postgres1</user>                                 <!-- mi nombre en la entrada -->
    <password>postgres1</password>                         <!-- mi contraseña -->
</config>
```

**La URL, desmontada:**
```
jdbc:postgresql://localhost:5433/gremio
└┬─┘ └───┬────┘   └───┬───┘ └┬─┘ └─┬──┘
 │       │            │      │     └── base de datos (la "sala")
 │       │            │      └──────── puerto: la "puerta" por la que escucha PostgreSQL (por defecto 5432; en clase 5433)
 │       │            └─────────────── host: en qué ordenador está ("localhost" = este mismo)
 │       └──────────────────────────── tipo de base de datos (el driver la reconoce por esto)
 └──────────────────────────────────── protocolo: "esto es una conexión JDBC"
```

**¿Por qué en un XML y no en el código?** Si cambias de ordenador, de puerto o de contraseña, **editas el XML y no recompilas**.

**Los 3 errores de conexión y qué tocar:**

| Error | Qué parte falla | Qué tocar |
|---|---|---|
| `FATAL: password authentication failed for user "postgres1"` | Usuario o contraseña | `<user>` / `<password>` |
| `Connection refused` | **Nadie contesta en esa puerta**: puerto o host mal, o el servidor **apagado** | El puerto/host de la `<url>`, o encender PostgreSQL |
| `FATAL: database "gremio" does not exist` | La sala no existe | `CREATE DATABASE gremio;` (o el nombre al final de la `<url>`) |

### 2.0.4 ConfiguracionXML: leer el XML con DOM

```java
public class ConfiguracionXML {

    // static = son de la CLASE: UNA sola copia para todo el programa. Se usan sin new.
    // private = nadie de fuera puede cambiarlos: solo leerlos con los getters.
    private static String driver;
    private static String url;
    private static String usuario;
    private static String password;

    // BLOQUE STATIC: se ejecuta SOLO, UNA VEZ, la primera vez que alguien usa la clase.
    static {
        try {
            File file = new File("config.xml");     // ruta RELATIVA (ver más abajo)
            // Plantilla DOM (la del tema 3): fábrica → constructor → árbol
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document documento = builder.parse(file);
            // El bloque static rellena él mismo las variables (no hacen falta setters)
            driver = leerEtiqueta(documento, "driver");
            url = leerEtiqueta(documento, "url");
            usuario = leerEtiqueta(documento, "user");
            password = leerEtiqueta(documento, "password");
        } catch (Exception e) {
            System.err.println("Error al leer el fichero config.xml: " + e.getMessage());
        }
    }

    // MÉTODO AUXILIAR PROPIO (el nombre me lo invento yo)
    private static String leerEtiqueta(Document documento, String etiqueta) {
        return documento.getElementsByTagName(etiqueta).item(0).getTextContent().trim();
    }

    // Solo getters, sin setters: la configuración se LEE, no se cambia desde el programa
    public static String getDriver()   { return driver; }
    public static String getUrl()      { return url; }
    public static String getUsuario()  { return usuario; }
    public static String getPassword() { return password; }
}
```

**¿Por qué DOM y no SAX?** Con SAX también se podría, pero el XML es diminuto (4 etiquetas) y con DOM pides *"dame la `<url>`"* directamente. Con SAX tendrías que montar un handler entero para 4 datos.

#### `leerEtiqueta`: un método auxiliar mío (buena práctica)

- **No es de Java: me lo invento yo.** Podría llamarse `leerPepepe` y funcionaría igual. Solo tiene que **coincidir** donde lo creo y donde lo llamo (si no: `cannot find symbol`).
- Lo que **sí** es de Java es lo de dentro: `getElementsByTagName`, `item`, `getTextContent`, `trim`.
- "Etiqueta" solo es *tag* en español: `<url>`, `<user>`...
- **¿Para qué existe?** Para **no repetir la misma cadena larga 4 veces** (DRY: *Don't Repeat Yourself*). Sin él:
  ```java
  driver   = documento.getElementsByTagName("driver").item(0).getTextContent().trim();
  url      = documento.getElementsByTagName("url").item(0).getTextContent().trim();
  usuario  = documento.getElementsByTagName("user").item(0).getTextContent().trim();
  password = documento.getElementsByTagName("password").item(0).getTextContent().trim();
  ```
  Esto **funciona exactamente igual** y es válido. Con el método, cambio por un parámetro **lo único que varía** (el nombre de la etiqueta).
- **Nombres:** verbo + camelCase (`leerEtiqueta`, `obtenerTexto`). `leerPepepe` compila, pero nadie entiende qué hace.
- Va **dentro de la clase, fuera de otros métodos**. Y si lo llamas desde algo `static` (el bloque static, el `main`), **tiene que ser `static`**.
- Es la misma idea que `obtenerTexto(producto, "nombre")` del examen de XML.

**¿Y en `Aventurero` por qué hay getters y setters y no algo como `leerEtiqueta`?** Porque son clases con trabajos distintos: `ConfiguracionXML` **lee un XML** (y tiene una cadena larga repetida); `Aventurero` **representa una fila** (una "caja" con 5 datos `private`). Los getters/setters son **la puerta controlada** para leer y cambiar esos datos. Cada getter es una línea distinta: no hay nada repetido que juntar. (Se generan solos: clic derecho → *Source Action...* → *Generate Getters and Setters*.)

#### `static` significa DOS cosas (y ninguna es "no se puede cambiar")

| Dónde aparece | Qué significa |
|---|---|
| En una **variable** o un **método** (`private static String url;`) | **De la CLASE, no de un objeto.** Una sola copia, se usa **sin `new`**: `ConfiguracionXML.getUrl()` |
| Como **bloque** `static { ... }` | **Código que se ejecuta SOLO, UNA vez**, la primera vez que alguien usa la clase (no al arrancar el programa) |

- ❌ `static` **NO** significa "no se puede cambiar". Eso es **`final`**.
- El bloque static rellena las variables **él mismo** (`url = ...;`). No hacen falta setters: está dentro de la clase.
- **¿Cuántas veces se lee `config.xml` si llamo a los 4 getters? UNA.** No porque vayan "en el mismo comando", sino porque el único código que abre el fichero está en el bloque static (que se ejecuta una vez). Dentro de `getUrl()` solo hay `return url;`: **no hay ningún `new File`, ningún `parse`**. Es imposible que un getter lea el fichero.

**Demostración real** (con un `println` dentro del bloque static):
```
1. Empieza el programa (todavía nadie ha usado ConfiguracionXML)
2. Llamo a getDriver()...
   >>> [BLOQUE STATIC] ABRIENDO Y LEYENDO config.xml <<<     ← sale UNA vez, y en el paso 2, no en el 1
      devuelve: org.postgresql.Driver
3. Llamo a getUrl()...
      devuelve: jdbc:postgresql://localhost:5433/gremio       ← ya no vuelve a leer
4. Llamo a getUsuario()...
      devuelve: postgres1
5. Llamo a getPassword()...
      devuelve: postgres1
6. Llamo OTRA VEZ a getUrl()...
      devuelve: jdbc:postgresql://localhost:5433/gremio
```
**Analogía:** el bloque static es el **primer día de trabajo**: lees el manual y apuntas en una libreta el wifi y el código de la puerta. Los getters son **mirar la libreta** después.

#### La trampa de la ruta relativa

```java
File file = new File("config.xml");   // RELATIVA
```
Una ruta relativa **no** busca "al lado del `.java`": busca **en la carpeta desde la que ejecutas el programa**. Demostración real:
```
--- ejecutando desde T4/practica4B ---          --- ejecutando desde T4 ---
driver   = org.postgresql.Driver                 Error al leer el fichero config.xml: .../T4/config.xml (No such file or directory)
url      = jdbc:postgresql://localhost:5433/...  driver = null   url = null ...
```
Si las variables se quedan a `null`, la conexión peta después (`The url cannot be null`). **Ejecuta siempre desde la carpeta donde está `config.xml`.**

### 2.0.5 ConexionBD: conectarse de verdad

Una **`Connection`** es **la llamada de teléfono abierta** con PostgreSQL:

| Momento | Código | Analogía |
|---|---|---|
| Abrir | `DriverManager.getConnection(url, usuario, password)` | Marcar el número |
| Usar | `conexion.prepareStatement("...")` + `executeUpdate()` | Hablar |
| Cerrar | `conexion.close()` | Colgar |

```java
public static Connection conectar() throws Exception {
    // 1. "Java, busca y carga la clase con este nombre" → la encuentra dentro del .jar
    //    Si falta el .jar → ClassNotFoundException
    Class.forName(ConfiguracionXML.getDriver());

    // 2. DriverManager es la "centralita": mira la URL, ve que es de PostgreSQL y usa su driver.
    //    Si va bien → devuelve una Connection ABIERTA. Si falla → SQLException.
    conexion = DriverManager.getConnection(
            ConfiguracionXML.getUrl(),
            ConfiguracionXML.getUsuario(),
            ConfiguracionXML.getPassword());
    return conexion;
}
```

**Leyendo esa línea con las 3 preguntas:**
- **¿Qué entra?** La url, el usuario y la password, sacados de los getters de `ConfiguracionXML`.
- **¿Qué hace?** `DriverManager` usa el driver que cargó la línea anterior (`Class.forName`) para conectarse. Esta línea no **carga** el driver: lo **usa**.
- **¿Qué sale?** Una **`Connection` abierta**, que se guarda en la variable **`conexion`** (lo que hay **a la izquierda del `=`**). Si falla, en vez de devolver algo lanza una `SQLException`.

**"¿Todo el SQL pasa por la conexión, sin ejecutar?"** La conexión **por sí sola no ejecuta nada**: es el **canal abierto**. Tener la llamada abierta no es hablar. Lo que ejecuta es el `executeUpdate()` / `executeQuery()`:
```java
PreparedStatement ps = conexion.prepareStatement("INSERT INTO aventurero (nombre) VALUES (?)");  // usa la conexión
ps.setString(1, "Gandalf");
ps.executeUpdate();     // ← AHORA SÍ: el SQL viaja por la conexión hasta PostgreSQL
```

**¿Por qué `throws Exception` en `conectar()`?** `throws` significa *"si aquí algo falla, no lo arreglo yo: se lo paso a quien me llamó"* (a `Main`). Si no hay conexión, el programa no puede hacer nada, y es `Main` quien decide qué hacer (mostrar un mensaje y terminar). `ConexionBD` no debería decidir eso.

**¿Por qué cerrar, y en un `finally`?** Cada conexión abierta ocupa recursos en el servidor (PostgreSQL acepta unas 100 por defecto). El `finally` se ejecuta **siempre**, vaya bien o mal:
```java
try {
    ConexionBD.conectar();
    // ... todo el programa ...
} catch (Exception e) {
    System.out.println("No se pudo conectar: " + e.getMessage());
} finally {
    ConexionBD.cerrar();     // SIEMPRE se ejecuta
}
```
Y `cerrar()` comprueba `if (conexion != null && !conexion.isClosed())`: si `conectar()` falló, `conexion` sigue siendo `null`, y sin ese `if` saltaría un `NullPointerException` dentro del `finally`.

### 2.0.6 Cómo leer cualquier línea de código: 3 preguntas

1. **¿Qué entra?** (los parámetros, las variables que usa)
2. **¿Qué hace?** (el método que llama)
3. **¿Qué sale?** (qué devuelve y **dónde se guarda**: mira **a la izquierda del `=`**)

```java
url = leerEtiqueta(documento, "url");
//    entra: el árbol del XML y el texto "url"
//    hace:  busca la etiqueta <url> y saca su texto
//    sale:  un String → se guarda en la variable url
```

**Y para escribir un método nuevo, la misma receta siempre:** ¿qué **recibe**? → ¿qué **devuelve**? → ¿qué **SQL** es? (probado en DBeaver) → rellenar la **plantilla**.

---

## 2.1 La idea: las piezas de JDBC

| Pieza | Qué es | Analogía |
|---|---|---|
| **PostgreSQL** | El servidor que **guarda** los datos | Un edificio de archivos |
| **Base de datos** (`gremio`) | Una "sala" del edificio | La sala de este proyecto |
| **Tabla** (`aventurero`) | Un archivador | Una hoja de Excel |
| **Driver** (`postgresql-42.7.13.jar`) | Traduce Java ↔ PostgreSQL | El adaptador del enchufe |
| **`Connection`** | La conexión abierta | La llamada de teléfono |
| **`PreparedStatement`** | Un SQL con huecos `?` | Un formulario con huecos |
| **`ResultSet`** | Las filas que devuelve un SELECT | La hoja de resultados, que lees fila a fila |

**El viaje de cualquier consulta:**
```
config.xml ─(ConfiguracionXML)─> datos ─(ConexionBD.conectar)─> Connection
                                                                    │
Main ──pide──> DAO ──prepareStatement(sql)──> set...(1, valor) ──> executeUpdate() / executeQuery()
                                                                    │
Main <──devuelve true/false, lista, número──  DAO  <──────────────── resultado
```

---

## 2.2 Las tablas del Gremio y la foreign key, dibujadas

### Las dos tablas son dos hojas de Excel

**Hoja `aventurero`:**

| **id** (PK) | nombre | clase | nivel | disponible |
|---|---|---|---|---|
| **1** | Gandalf | Mago | 21 | true |
| **2** | Aragorn | Guerrero | 15 | true |

**Hoja `mision`:**

| **id** (PK) | titulo | dificultad | completada | **aventurero_id** (FK) |
|---|---|---|---|---|
| 1 | Matar al dragón | 5 | true | **1** |
| 2 | Recoger hierbas | 1 | false | *NULL* |
| 3 | Escoltar al rey | 3 | false | **2** |

### La foreign key: la flecha entre las dos hojas

```
           mision                                         aventurero
 ┌────┬─────────────────┬───────────────┐          ┌────┬─────────┐
 │ id │ titulo          │ aventurero_id │          │ id │ nombre  │
 ├────┼─────────────────┼───────────────┤          ├────┼─────────┤
 │ 1  │ Matar al dragón │      1  ──────┼────────► │ 1  │ Gandalf │
 │ 2  │ Recoger hierbas │    NULL       │    ┌───► │ 2  │ Aragorn │
 │ 3  │ Escoltar al rey │      2  ──────┼────┘     └────┴─────────┘
 └────┴─────────────────┴───────────────┘
```

- **PK (Primary Key, clave primaria):** el `id` de cada tabla. Único, lo pone `SERIAL` solo (1, 2, 3...).
- **FK (Foreign Key, clave foránea):** `mision.aventurero_id`. Guarda **el id** (un número) de un aventurero, **no el nombre**:
  el id es único y no cambia; el nombre podría repetirse o cambiar.
- **La FK vigila**: solo deja poner ids que **existan** en `aventurero` (o `NULL`). Si intentas poner un 99:
  `ERROR: violates foreign key constraint ... Key (aventurero_id)=(99) is not present in table "aventurero"`.
- **1:N:** un aventurero puede tener **muchas** misiones; cada misión es de **uno** (o de ninguno).
- **`ON DELETE SET NULL`:** si borras a Aragorn, "Escoltar al rey" **no se borra**: su `aventurero_id` pasa a `NULL`.
  (Con `ON DELETE CASCADE` se borraría; sin nada, PostgreSQL **no te dejaría** borrar a Aragorn.)
- **Para ver el NOMBRE** junto a la misión → `JOIN` (sigue la flecha). Ver 2.3.

### El CREATE TABLE real (en `ConexionBD.crearTablas()`), comentado

```java
String sqlAventurero = "CREATE TABLE IF NOT EXISTS aventurero ("   // IF NOT EXISTS: si ya existe, no hace nada
        + " id SERIAL PRIMARY KEY,"          // SERIAL = número automático 1, 2, 3...  PRIMARY KEY = único
        + " nombre VARCHAR(100) NOT NULL,"   // texto de hasta 100. NOT NULL = obligatorio
        + " clase VARCHAR(50),"
        + " nivel INT,"
        + " disponible BOOLEAN DEFAULT TRUE" // DEFAULT = si no lo pongo en el INSERT, vale TRUE
        + ")";                                // ← la última columna NO lleva coma

String sqlMision = "CREATE TABLE IF NOT EXISTS mision ("
        + " id SERIAL PRIMARY KEY,"
        + " titulo VARCHAR(200) NOT NULL,"
        + " dificultad INT CHECK (dificultad BETWEEN 1 AND 5),"   // CHECK = regla que vigila PostgreSQL
        + " completada BOOLEAN DEFAULT FALSE,"
        + " aventurero_id INT DEFAULT NULL,"                       // la columna de la FK
        + " FOREIGN KEY (aventurero_id) REFERENCES aventurero (id) ON DELETE SET NULL"
        + ")";

Statement statement = conexion.createStatement();   // Statement (sin ?): el SQL no lleva datos del usuario
statement.executeUpdate(sqlAventurero);             // 1º la tabla PADRE...
statement.executeUpdate(sqlMision);                 // ...2º la HIJA, porque su FK apunta a la padre
statement.close();
```
⚠️ Fíjate en el **espacio al principio de cada trozo** (`" id SERIAL..."`): si falta, los trozos se pegan y da `syntax error`.

---

## 2.3 SQL para tontos: SELECT, INSERT, UPDATE, DELETE, JOIN, COUNT

### SELECT: "enséñame"
```sql
SELECT *        FROM mision   WHERE aventurero_id = 1   ORDER BY id;
--     └ qué columnas  └ qué tabla    └ qué filas (opcional)     └ en qué orden (opcional)
```
`*` = todas las columnas. Sin `WHERE` = todas las filas.

### INSERT: "añade una fila"
```sql
INSERT INTO aventurero (nombre, clase, nivel) VALUES ('Legolas', 'Arquero', 12);
--          └ tabla    └ columnas que relleno        └ valores, EN EL MISMO ORDEN
```
`id` (SERIAL) y `disponible` (DEFAULT) no se ponen: se rellenan solos.

### UPDATE: "cambia algo de una fila que ya existe"
```sql
UPDATE mision   SET aventurero_id = 1   WHERE id = 2;
--     └ tabla      └ columna = valor nuevo   └ en qué fila(s)
```
Se lee: *"en la hoja **mision**, en la fila de **id 2**, pon un **1** en **aventurero_id**"*.
- **Todas las columnas** del `SET` y del `WHERE` son de **la tabla que pones después de `UPDATE`**. El `id = 2` es el id **de la misión**.
- `SET` = **qué pongo**. `WHERE` = **dónde lo pongo**.
- ⚠️ **Sin `WHERE` cambia TODAS las filas.** No da error.
- Si el `WHERE` no encuentra nada → **no da error**, cambia **0 filas** (`Updated Rows 0`). Por eso `return filas > 0` dice si existía.

#### 🔍 El UPDATE a fondo, con las tablas de verdad

Un `UPDATE` siempre tiene **3 partes**, y se lee casi como una frase:
```sql
UPDATE mision   SET aventurero_id = 1   WHERE id = 2;
└─────┬─────┘   └────────┬────────┘     └────┬────┘
      1                  2                   3
```
| Parte | Qué significa | En español |
|---|---|---|
| 1. `UPDATE mision` | En qué **tabla** (la hoja entera, NO una columna) | "En la hoja de misiones..." |
| 2. `SET aventurero_id = 1` | Qué **columna** cambio y qué **valor nuevo** pongo | "...pon un 1 en la casilla aventurero_id..." |
| 3. `WHERE id = 2` | En qué **fila(s)** | "...pero solo en la misión cuyo id es 2." |

**La regla que lo resuelve todo:**
> En un `UPDATE`, **todas las columnas** que aparecen (en el `SET` y en el `WHERE`) son **de la tabla que pones después de `UPDATE`**.

Como pone `UPDATE mision`: `aventurero_id` es la columna de `mision` y `id` es **el id de la MISIÓN**. La tabla `aventurero` **ni se toca**: solo escribes un número (el 1) que *apunta* a un aventurero.
Si quisieras cambiar algo **de un aventurero**, sería `UPDATE aventurero SET nivel = 22 WHERE id = 1;` → ahí el `id` es el del aventurero.
👉 **La tabla del `UPDATE` decide de quién es el `id` del `WHERE`.**

**Paso a paso, con la hoja `mision` delante:**

ANTES:
| **id** | titulo | aventurero_id |
|---|---|---|
| 1 | Matar al dragón | 1 |
| **2** | **Recoger hierbas** | **(vacío = NULL)** ← `WHERE id = 2`: esta fila |
| 3 | Escoltar al rey | (vacío) |

1. `UPDATE mision` → abro la hoja `mision`.
2. `WHERE id = 2` → busco **en esta hoja** la fila con `id = 2`: "Recoger hierbas".
3. `SET aventurero_id = 1` → en esa fila, escribo un **1** en la casilla `aventurero_id`.

DESPUÉS:
| **id** | titulo | aventurero_id |
|---|---|---|
| 1 | Matar al dragón | 1 |
| **2** | **Recoger hierbas** | **1** ← ahora apunta a Gandalf |
| 3 | Escoltar al rey | (vacío) |

DBeaver dice `Updated Rows 1`. Eso es **"asignar una misión"**: no se mueve nada de sitio, solo se **rellena el número** de la casilla. Y eso **es trabajar con la foreign key**: cambias hacia dónde apunta la flecha de esa misión.

**Los dos números son cosas distintas:**
- `WHERE id = 2` → el **2** es **qué misión** (una fila de la hoja `mision`).
- `SET aventurero_id = 1` → el **1** es **qué aventurero** (un id de la **otra** hoja).
- Truco: **`SET` = qué pongo**, **`WHERE` = dónde lo pongo**.

**Mis fallos reales con el UPDATE (para no repetirlos):**

| Lo que escribí | Qué pasa | Bien |
|---|---|---|
| `UPDATE mision set aventurero_id where id = 3` | Falta el **valor**: `SET` siempre es `columna = valor` → error de sintaxis | `UPDATE mision SET aventurero_id = 1 WHERE id = 3;` |
| `UPDATE entrenador SET raza = "orco" WHERE id = 1;` | `ERROR: column "orco" does not exist`: con comillas **dobles** cree que es una **columna** | `'orco'` con comillas **simples** |
| `UPDATE jugador SET raza = ? WHERE id = ?` | `column "raza" of relation "jugador" does not exist`: la raza es del **entrenador**. Java compila igual (el SQL es solo texto) y peta al ejecutar | `UPDATE entrenador SET raza = ? WHERE id = ?` |
| `?` en DBeaver | DBeaver te pide los valores en una ventanita | En DBeaver, valores de verdad; los `?` son para Java |

**Comillas:** en **Java** los textos van con **dobles** (`"orco"`); en **SQL**, con **simples** (`'orco'`). Dentro de Java encajan sin pelearse: `String sql = "UPDATE entrenador SET raza = 'orco' WHERE id = 1";`. Con `PreparedStatement` y `?`, el `setString` pone las comillas solo.

**El id que no existe:** `UPDATE entrenador SET raza = 'orco' WHERE id = 99;` → **no da error**, dice **`Updated Rows 0`**. Ese 0 es lo que devuelve `executeUpdate()`, por eso `return filas > 0` ya te dice si existía **sin hacer un SELECT antes**:
```
id 99 no existe → PostgreSQL: "he buscado y no he cambiado ninguna fila" → executeUpdate() = 0
→ 0 > 0 = false → Main dice "no existe"
```

### DELETE: "borra filas"
```sql
DELETE FROM aventurero WHERE id = 2;       -- ⚠️ sin WHERE, borra TODAS
```

### Textos, números, NULL
| | En SQL | Ejemplo |
|---|---|---|
| Texto | Comillas **simples** | `'Gandalf'` (con dobles `"Gandalf"` cree que es una columna) |
| Número | Sin comillas | `5` |
| Booleano | `TRUE` / `FALSE` | `completada = TRUE` |
| ¿Es NULL? | `IS NULL` (nunca `= NULL`) | `WHERE aventurero_id IS NULL` |

### JOIN: "pega las dos hojas siguiendo la flecha"
```sql
SELECT m.titulo, a.nombre
FROM mision m LEFT JOIN aventurero a ON m.aventurero_id = a.id;
--    └ m = apodo de mision           └ la flecha: la FK de mision = el id de aventurero
```
| | Qué sale |
|---|---|
| `INNER JOIN` (o `JOIN`) | Solo las misiones que **tienen** aventurero ("Recoger hierbas" **desaparece**) |
| `LEFT JOIN` | **Todas** las de la tabla de la **izquierda** (mision); si no tienen pareja, `a.nombre` sale `NULL` |

Si el enunciado dice *"que salgan también las que no tienen..."* → **LEFT JOIN**.
`COALESCE(a.nombre, 'Sin asignar')` = "si es NULL, pon 'Sin asignar'".

### COUNT y GROUP BY: "cuenta, y por grupos"
```sql
SELECT a.nombre, COUNT(m.id) AS asignadas
FROM aventurero a LEFT JOIN mision m ON m.aventurero_id = a.id
GROUP BY a.id, a.nombre;          -- una fila POR aventurero
```
- `AS asignadas` = ponerle nombre a la columna calculada, para leerla en Java con `getInt("asignadas")`.
- `COUNT(m.id)` y **no** `COUNT(*)`: un aventurero sin misiones tiene una fila con `m.id = NULL`. `COUNT(*)` contaría 1; `COUNT(m.id)` cuenta 0.
- `COUNT(CASE WHEN m.completada THEN 1 END)` = contar solo las que cumplen la condición.
- Otras funciones: `SUM(...)`, `AVG(...)`, `MAX(...)`, `MIN(...)`.

---

## 2.4 Cómo está montada la 4B (y Blood Bowl, que es igual)

```
config.xml → ConfiguracionXML (lee con DOM, bloque static)
                   ↓
             ConexionBD: conectar() · crearTablas() · cerrar()
                   ↓ Connection
    ┌──────────────┴───────────────┐
AventureroDAO                   MisionDAO           ← TODO el SQL
    │                               │
Aventurero (modelo)            Mision (modelo)      ← una fila = un objeto
    └──────────────┬───────────────┘
                 Main                               ← menú: PEDIR → VALIDAR → DAO → INFORMAR
```

| 4B Gremio | Blood Bowl | Qué es |
|---|---|---|
| `aventurero` → `mision` | `entrenador` → `jugador` | Padre → hija (1:N, `ON DELETE SET NULL`) |
| `Mision.aventureroId` (`Integer`) | `Jugador.entrenadorId` (`Integer`) | Puede ser NULL → `Integer`, no `int` |
| `MisionDAO.insertar` con `setNull` | `JugadorDAO.insertar` con `setNull` | Guardar "sin asignar" |
| `MisionDAO.completar` (transacción) | `EntrenadorDAO.jugarPartido` (transacción) | O todo o nada |
| Menú 4B: 1–8 (siguiente libre: **9**) | Menú Blood Bowl: 1–16 | |

**Las 2 reglas:** `Main` **no tiene SQL**. Los DAO **no tienen `Scanner`** ni mensajes de menú: devuelven `true/false`, listas o números, y `Main` decide qué decir.

**Los ayudantes de `Main` (reutilízalos siempre):**
- `leerTexto("mensaje")` → muestra la pregunta y devuelve lo escrito, sin espacios.
- `leerEntero("mensaje")` → repite hasta que escriban un número (no peta con letras).
- `listarAventureros()` / `listarMisionesConAventurero()` → llámalos **antes de pedir un id**, para que el usuario vea cuáles hay.

---

## 2.5 Las 3 plantillas de método DAO

### Plantilla A · CAMBIAR datos (INSERT / UPDATE / DELETE) → `executeUpdate()`

```java
public boolean nombreMetodo(int id) {                         // ① qué recibe
    String sql = "UPDATE tabla SET columna = ? WHERE id = ?";  // ② el SQL (probado en DBeaver), con ?
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);   // preparar el "formulario"
        statement.setString(1, valor);   // ③ un set por cada ?, contando DESDE 1, en el orden de los ? del SQL
        statement.setInt(2, id);
        int filas = statement.executeUpdate();                 // enviar: devuelve cuántas filas ha cambiado
        statement.close();                                     // cerrar el statement (NO la conexión)
        return filas > 0;                                      // ④ 0 filas = ese id no existía
    } catch (SQLException e) {
        System.out.println("Error al ...: " + e.getMessage());
        return false;                                          // también hace falta return aquí
    }
}
```
- Si piden **cuántos** ha cambiado: devuelve `int` → `return filas;` y en el catch `return 0;`.
- Tipos de `set`: `setString`, `setInt`, `setDouble`, `setBoolean`, `setNull(n, Types.INTEGER)`.

### Plantilla B · CONSULTAR VARIAS filas (SELECT) → `executeQuery()` + `while`

```java
public ArrayList<Mision> nombreMetodo(int aventureroId) {
    String sql = "SELECT * FROM mision WHERE aventurero_id = ?";
    ArrayList<Mision> lista = new ArrayList<>();               // FUERA del try, para poder devolverla
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, aventureroId);
        ResultSet rs = statement.executeQuery();               // las filas que devuelve el SELECT
        while (rs.next()) {                                    // una vuelta = una fila
            lista.add(new Mision(
                    rs.getInt("id"),                           // ← nombre de la COLUMNA de la tabla
                    rs.getString("titulo"),
                    rs.getInt("dificultad"),
                    rs.getBoolean("completada"),
                    rs.getObject("aventurero_id", Integer.class)));   // así un NULL llega como null
        }                                                      //   (getInt daría 0)
        statement.close();
    } catch (SQLException e) {
        System.out.println("Error al ...: " + e.getMessage());
    }
    return lista;
}
```
Si mezcla columnas de **dos tablas** (JOIN), lo más fácil es devolver `ArrayList<String>` con cada línea ya montada.

### Plantilla C · CONSULTAR UN SOLO resultado (COUNT, buscar por id) → `if (rs.next())`

```java
public int contarPendientes() {
    String sql = "SELECT COUNT(*) AS total FROM mision WHERE completada = FALSE";
    int total = 0;
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        ResultSet rs = statement.executeQuery();
        if (rs.next()) {                       // if, no while: solo hay UNA fila
            total = rs.getInt("total");        // "total" = el nombre que puse con AS
        }
        statement.close();
    } catch (SQLException e) {
        System.out.println("Error al contar: " + e.getMessage());
    }
    return total;
}
```
Para **un objeto por id**: `Aventurero a = null; if (rs.next()) a = new Aventurero(...); return a;` → en `Main`, `if (a == null)` significa "no existe".

---

## 2.6 LA FÓRMULA para añadir una opción nueva

```
PASO 1 · SQL      → escríbelo y PRUÉBALO EN DBEAVER con valores de verdad.
                    Prueba también el caso malo (id que no existe → "Updated Rows 0").
                    Cuando funcione, cambia los valores por ?.
PASO 2 · DAO      → ¿cambia datos? Plantilla A.  ¿Lista? B.  ¿Un número/objeto? C.
                    ¿Qué tabla toca el SQL? → ese es el DAO (UPDATE mision → MisionDAO).
                    Copia el método más parecido y cambia los 4 huecos:
                    ① parámetros  ② SQL  ③ los set  ④ el return
PASO 3 · Main     → PEDIR (leerEntero/leerTexto, enseña antes la lista)
                    → VALIDAR (vacío, fuera de rango, ¿existe?) → mensaje + return
                    → LLAMAR AL DAO → INFORMAR (if/else con lo que devuelve)
PASO 4 · Menú     → println en mostrarMenu() + case en el switch. LAS DOS.
PASO 5 · Probar   → caso bueno, id que no existe, entrada vacía o letras. Y mirar en DBeaver (F5).
```

---

## 2.7 ⭐ 8 supuestos de examen sobre el Gremio (4B)

> Todos sobre [T4/practica4B](../T4/practica4B/). La siguiente opción libre es la **9**.
> En cada uno: **SQL**, **dónde va el método del DAO**, **el método de Main** y **el menú**.

---

### Supuesto G-1 · "Asignar una misión a un aventurero"

**SQL (DBeaver):** `UPDATE mision SET aventurero_id = 1 WHERE id = 2;` → con `?`: `UPDATE mision SET aventurero_id = ? WHERE id = ?`
**DAO:** el SQL toca `mision` → **`MisionDAO`**, al final. Plantilla A.

```java
// Asigna una misión a un aventurero. false = esa misión no existe
public boolean asignar(int misionId, int aventureroId) {
    String sql = "UPDATE mision SET aventurero_id = ? WHERE id = ?";
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, aventureroId);   // 1er ? → el SET   (¡al revés que los parámetros!)
        statement.setInt(2, misionId);       // 2º ?  → el WHERE
        int filas = statement.executeUpdate();
        statement.close();
        return filas > 0;
    } catch (SQLException e) {
        System.out.println("Error al asignar la misión: " + e.getMessage());
        return false;
    }
}
```
**Main** (debajo de `estadisticas()`):
```java
// 9. Asignar una misión a un aventurero
private static void asignarMision() {
    listarMisionesConAventurero();                       // PEDIR (enseño las misiones)
    int misionId = leerEntero("Id de la misión: ");
    listarAventureros();                                 // ...y los aventureros
    int aventureroId = leerEntero("Id del aventurero: ");

    // VALIDAR el aventurero: si no existe, la FOREIGN KEY daría un error feo
    if (!aventureroDAO.existe(aventureroId)) {
        System.out.println("No existe ningún aventurero con ese id.");
        return;
    }
    // La misión NO hace falta comprobarla antes: si no existe, el UPDATE cambia 0 filas → false
    if (misionDAO.asignar(misionId, aventureroId)) {
        System.out.println("Misión asignada.");
    } else {
        System.out.println("No existe ninguna misión con ese id.");
    }
}
```
**Menú:** `System.out.println("9. Asignar una misión a un aventurero");` + `case 9: asignarMision(); break;`

#### 🔍 G-1 explicado a fondo

**Las dos hojas antes** (datos reales de mi prueba):

Hoja `aventurero`:

| id | nombre |
|---|---|
| 1 | Gandalf |

Hoja `mision`:

| id | titulo | aventurero_id |
|---|---|---|
| 1 | Matar al dragón | 1 |
| 2 | Recoger hierbas | NULL |
| 3 | Escoltar al rey | NULL |

El usuario elige misión **2** y aventurero **1** → `asignar(2, 1)` → el SQL que llega a PostgreSQL es `UPDATE mision SET aventurero_id = 1 WHERE id = 2` → "Recoger hierbas" pasa a tener `aventurero_id = 1` → en la opción 7 sale `Recoger hierbas | ... | Gandalf`.

**La trampa del orden de los `?`:**
```java
public boolean asignar(int misionId, int aventureroId)     // parámetros: misión, aventurero
String sql = "UPDATE mision SET aventurero_id = ? WHERE id = ?";
//                                          ↑ 1º ?       ↑ 2º ?
statement.setInt(1, aventureroId);   // 1º ? = el del SET   → el AVENTURERO
statement.setInt(2, misionId);       // 2º ? = el del WHERE → la MISIÓN
```
Los números de los `set` significan *"el 1º `?` del SQL"*, *"el 2º `?` del SQL"*, **contando de izquierda a derecha**. **No tienen nada que ver con el orden de los parámetros.** Los parámetros son las cajas donde llegan los datos: da igual en qué orden lleguen, lo que importa es meter cada caja en su hueco.
(Si el método fuera `asignar(int aventureroId, int misionId)`, los `set` serían **exactamente los mismos**. Solo cambiaría cómo lo llamas desde `Main`.)

**¿Por qué compruebo el aventurero con `existe()` y la misión no?**
- **Misión que no existe** (99): el `UPDATE` no encuentra la fila → **0 filas, sin error** → `asignar` devuelve `false` → "No existe ninguna misión". No hace falta comprobarla antes.
- **Aventurero que no existe** (99): la **foreign key** rechaza el `UPDATE`. Error real:
  ```
  ERROR: insert or update on table "mision" violates foreign key constraint "mision_aventurero_id_fkey"
  DETAIL: Key (aventurero_id)=(99) is not present in table "aventurero".
  ```
  El `catch` lo captura (no peta), pero el mensaje es feo. Por eso `existe()` va **antes**.

**Pruebas:**
| Prueba | Debería salir |
|---|---|
| Misión 2 → aventurero 1 | "Misión asignada.", y en la opción 7, "Recoger hierbas ... Gandalf" |
| Misión 99 → aventurero 1 | "No existe ninguna misión con ese id." |
| Misión 2 → aventurero 99 | "No existe ningún aventurero con ese id." |

**Ejercicio:** ¿qué `UPDATE` haría que "Escoltar al rey" sea de Gandalf? → `UPDATE mision SET aventurero_id = 1 WHERE id = 3;` (su id en la hoja `mision` es el 3; Gandalf es el 1 en la hoja `aventurero`).

---

### Supuesto G-2 · "Quitar el aventurero de una misión (dejarla sin asignar)"

**SQL:** `UPDATE mision SET aventurero_id = NULL WHERE id = ?` (el NULL va escrito en el SQL: **no** es un `?`)

```java
// MisionDAO
public boolean desasignar(int misionId) {
    String sql = "UPDATE mision SET aventurero_id = NULL WHERE id = ?";
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, misionId);          // solo hay UN ? (el del WHERE)
        int filas = statement.executeUpdate();
        statement.close();
        return filas > 0;
    } catch (SQLException e) {
        System.out.println("Error al desasignar: " + e.getMessage());
        return false;
    }
}
```
```java
// Main
private static void desasignarMision() {
    listarMisionesConAventurero();
    int id = leerEntero("Id de la misión: ");
    System.out.println(misionDAO.desasignar(id) ? "La misión queda sin asignar." : "No existe esa misión.");
}
```

---

### Supuesto G-3 · "Listar las misiones sin asignar"

**SQL:** `SELECT * FROM mision WHERE aventurero_id IS NULL ORDER BY id` ← `IS NULL`, nunca `= NULL`
**DAO:** `MisionDAO`, plantilla B, **sin `?`** (no hay ningún set):
```java
public ArrayList<Mision> listarSinAsignar() {
    String sql = "SELECT * FROM mision WHERE aventurero_id IS NULL ORDER BY id";
    ArrayList<Mision> misiones = new ArrayList<>();
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        ResultSet rs = statement.executeQuery();
        while (rs.next()) {
            misiones.add(new Mision(rs.getInt("id"), rs.getString("titulo"),
                    rs.getInt("dificultad"), rs.getBoolean("completada"),
                    null));                              // todas son sin asignar → null
        }
        statement.close();
    } catch (SQLException e) {
        System.out.println("Error al listar: " + e.getMessage());
    }
    return misiones;
}
```
```java
// Main
private static void listarSinAsignar() {
    ArrayList<Mision> misiones = misionDAO.listarSinAsignar();
    System.out.println("--- MISIONES SIN ASIGNAR ---");
    if (misiones.isEmpty()) {
        System.out.println("Todas las misiones tienen aventurero.");
    }
    for (Mision m : misiones) {
        System.out.println(m);
    }
}
```

---

### Supuesto G-4 · "Cambiar la disponibilidad de un aventurero"

**SQL:** `UPDATE aventurero SET disponible = ? WHERE id = ?` → toca `aventurero` → **`AventureroDAO`**.
```java
// AventureroDAO
public boolean cambiarDisponible(int id, boolean disponible) {
    String sql = "UPDATE aventurero SET disponible = ? WHERE id = ?";
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setBoolean(1, disponible);    // setBoolean para un BOOLEAN
        statement.setInt(2, id);
        int filas = statement.executeUpdate();
        statement.close();
        return filas > 0;
    } catch (SQLException e) {
        System.out.println("Error: " + e.getMessage());
        return false;
    }
}
```
```java
// Main
private static void cambiarDisponibilidad() {
    listarAventureros();
    int id = leerEntero("Id del aventurero: ");
    String respuesta = leerTexto("¿Disponible? (s/n): ");
    boolean disponible = respuesta.equalsIgnoreCase("s");          // "s" → true, cualquier otra → false
    if (aventureroDAO.cambiarDisponible(id, disponible)) {
        System.out.println("Ahora está " + (disponible ? "disponible." : "no disponible."));
    } else {
        System.out.println("No existe ningún aventurero con ese id.");
    }
}
```
**Ampliación típica:** "en la opción 2, solo se puede asignar a aventureros **disponibles**". Necesitarías un `buscarPorId` (plantilla C) para mirar `isDisponible()` antes de insertar.

---

### Supuesto G-5 · "¿Cuántas misiones pendientes hay?" (un solo número)

**SQL:** `SELECT COUNT(*) AS total FROM mision WHERE completada = FALSE`
**DAO:** `MisionDAO`, **plantilla C** (es justo el ejemplo de la plantilla: `contarPendientes()`).
```java
// Main
private static void contarPendientes() {
    System.out.println("Misiones pendientes: " + misionDAO.contarPendientes());
}
```
**Variantes con la misma plantilla:**
| Te piden | SQL |
|---|---|
| Nivel medio del gremio | `SELECT AVG(nivel) AS media FROM aventurero` → `rs.getDouble("media")` |
| El nivel más alto | `SELECT MAX(nivel) AS maximo FROM aventurero` |
| Cuántas misiones tiene el aventurero X | `SELECT COUNT(*) AS total FROM mision WHERE aventurero_id = ?` |

---

### Supuesto G-6 · "Listar misiones con dificultad mayor o igual que X"

**SQL:** `SELECT * FROM mision WHERE dificultad >= ? ORDER BY dificultad DESC`
**DAO:** plantilla B con un `setInt(1, minima)` y `rs.getObject("aventurero_id", Integer.class)` (cada una puede ser de un aventurero distinto).
**Main:** pedir el número, **validar 1–5**, llamar y listar (con mensaje si está vacía).

---

### Supuesto G-7 · "Añadir una columna nueva" (p. ej. `recompensa INT` en `mision`)

Es **lo más largo** que te pueden pedir, y siempre son **los mismos 6 sitios** (como el dorsal de Blood Bowl):

| # | Archivo | Qué cambiar |
|---|---|---|
| 1 | `ConexionBD.crearTablas()` | En el `CREATE TABLE mision`: `+ " recompensa INT DEFAULT 0,"` |
| 2 | `ConexionBD.crearTablas()` | Después de los `executeUpdate`: `statement.executeUpdate("ALTER TABLE mision ADD COLUMN IF NOT EXISTS recompensa INT DEFAULT 0");` (la tabla **ya existe**: el `CREATE` no la cambia) |
| 3 | `Mision.java` | `private int recompensa;` + en **los dos** constructores + getter/setter + `toString` |
| 4 | `MisionDAO.insertar` | `"INSERT INTO mision (titulo, dificultad, recompensa, aventurero_id) VALUES (?, ?, ?, ?)"` → `setInt(3, mision.getRecompensa())` y **el aventurero pasa a ser el 4** |
| 5 | `MisionDAO` (las lecturas) | `rs.getInt("recompensa")` en cada `new Mision(...)` |
| 6 | `Main.registrarMision()` | `int recompensa = leerEntero("Recompensa (oro): ");` y pasarla al constructor |

> 💡 **Truco:** cambia primero el constructor de `Mision`. VS Code marcará **en rojo** todos los sitios que lo usan: esa es tu lista de tareas.
> ⚠️ **Lo que más falla:** al meter un `?` en medio, **todos los de detrás cambian de número**.

---

### Supuesto G-8 · "Crear una tabla `monstruo` y hacer un combate"

**8a. Solo crear la tabla** → un único sitio, `ConexionBD.crearTablas()`:
```java
String sqlMonstruo = "CREATE TABLE IF NOT EXISTS monstruo ("
        + " id SERIAL PRIMARY KEY,"
        + " nombre VARCHAR(100) NOT NULL,"
        + " nivel INT"                       // la última columna, sin coma
        + ")";
// ...
statement.executeUpdate(sqlAventurero);
statement.executeUpdate(sqlMision);
statement.executeUpdate(sqlMonstruo);        // ← nueva. Aquí el orden da igual: no tiene FK
statement.close();
```
(Si `mision` tuviera una columna `monstruo_id` con FK a `monstruo`, entonces `monstruo` tendría que crearse **antes** que `mision`.)

**8b. Usarla:** `Monstruo.java` (id, nombre, nivel; como `Aventurero`) y `MonstruoDAO.java` (copia de `AventureroDAO`: `insertar`, `listarTodos`) + en `Main`: `private static MonstruoDAO monstruoDAO;` y `monstruoDAO = new MonstruoDAO(conexion);` junto a los otros DAO.

**8c. El combate.** Enunciado posible: *"Si el nivel del aventurero es ≥ que el del monstruo, gana y sube 1 nivel. Si no, pierde y queda no disponible."*

Hacen falta **2 métodos "buscar por id"** (plantilla C), uno en cada DAO:
```java
// AventureroDAO (en MonstruoDAO es igual, con la tabla monstruo)
public Aventurero buscarPorId(int id) {
    String sql = "SELECT * FROM aventurero WHERE id = ?";
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, id);
        ResultSet rs = statement.executeQuery();
        Aventurero a = null;                                   // null = no existe
        if (rs.next()) {
            a = new Aventurero(rs.getInt("id"), rs.getString("nombre"), rs.getString("clase"),
                    rs.getInt("nivel"), rs.getBoolean("disponible"));
        }
        statement.close();
        return a;
    } catch (SQLException e) {
        System.out.println("Error: " + e.getMessage());
        return null;
    }
}

// AventureroDAO: subir nivel (plantilla A)
public boolean subirNivel(int id) {
    String sql = "UPDATE aventurero SET nivel = nivel + 1 WHERE id = ?";   // nivel + 1 = "lo que tenía, más 1"
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, id);
        int filas = statement.executeUpdate();
        statement.close();
        return filas > 0;
    } catch (SQLException e) {
        System.out.println("Error: " + e.getMessage());
        return false;
    }
}
// (y para perder: cambiarDisponible(id, false) del supuesto G-4)
```
La **lógica** (quién gana) va en **`Main`**, porque es una decisión del programa, no SQL:
```java
private static void combatir() {
    listarAventureros();
    Aventurero a = aventureroDAO.buscarPorId(leerEntero("Id del aventurero: "));
    Monstruo m = monstruoDAO.buscarPorId(leerEntero("Id del monstruo: "));

    if (a == null || m == null) {                              // VALIDAR: ¿existen?
        System.out.println("El aventurero o el monstruo no existen.");
        return;
    }
    if (!a.isDisponible()) {                                   // VALIDAR: ¿puede luchar?
        System.out.println(a.getNombre() + " no está disponible.");
        return;
    }

    System.out.println(a.getNombre() + " (nivel " + a.getNivel() + ") VS "
            + m.getNombre() + " (nivel " + m.getNivel() + ")");
    if (a.getNivel() >= m.getNivel()) {                        // LA REGLA del enunciado
        aventureroDAO.subirNivel(a.getId());
        System.out.println("¡Victoria! Sube a nivel " + (a.getNivel() + 1));
    } else {
        aventureroDAO.cambiarDisponible(a.getId(), false);
        System.out.println("Derrota... queda herido y no disponible.");
    }
}
```
- Con **azar** (*"50% de probabilidad"*): `if (Math.random() < 0.5)` (`Math.random()` da un decimal entre 0 y 1).
- Si dicen que **dos cambios van juntos** (sube de nivel **y** el monstruo se borra): eso es una **transacción**, como `MisionDAO.completar()`.

---

### Transacción explicada (está en `MisionDAO.completar()`, Reto 3)

```java
try {
    conexion.setAutoCommit(false);   // 1. "Modo borrador": desde aquí NADA se guarda de verdad
    ...UPDATE mision SET completada = TRUE...
    ...UPDATE aventurero SET nivel = nivel + 1...
    // un UPDATE que cambia 0 filas NO da error → si eso es un fallo, lo convierto yo:
    //     if (filas == 0) throw new SQLException("...");   → salta al catch
    conexion.commit();               // 2. Todo bien → GUARDA todo de golpe
} catch (SQLException e) {
    conexion.rollback();             // 3. Algo falló → DESHACE todo lo de desde el paso 1
} finally {
    conexion.setAutoCommit(true);    // 4. Dejar la conexión como estaba, pase lo que pase
}
```
**Sin transacción:** si el primer UPDATE funciona y el segundo falla, la misión queda completada y el aventurero **sin subir**: los datos quedan incoherentes. **Con transacción:** el `rollback` deshace también el primero.

---

## 2.8 ⭐ Supuestos sobre Blood Bowl (ya resueltos en el código)

> Están **hechos y comentados** en [dificiles/3_bloodbowl](dificiles/3_bloodbowl/). Ábrelos para ver el código entero.

| Opción | Supuesto | SQL clave | Método (archivo) | Lo que enseña |
|---|---|---|---|---|
| 7 | Curar a un jugador | `UPDATE jugador SET herido = FALSE WHERE id = ?` | `curar` (JugadorDAO) | Copiar `lesionar` y cambiar lo mínimo |
| 8 | Heridos con su entrenador | `LEFT JOIN` + `e.nombre AS entrenador` | `listarHeridosConEntrenador` | JOIN, alias, NULL → "sin entrenador" |
| 9 | Nº de jugadores por entrenador | `LEFT JOIN` + `COUNT(j.id)` + `GROUP BY` | `jugadoresPorEntrenador` (EntrenadorDAO) | Contar incluidos los 0 |
| 10 | Buscar por nombre | `WHERE nombre ILIKE ?` + `"%" + texto + "%"` | `buscarPorNombre` | Los `%` van en el valor, no en el SQL |
| 11 | Fichaje | `UPDATE jugador SET entrenador_id = ? WHERE id = ?` | `cambiarEntrenador` | Orden de los `?`; `existe()` antes por la FK |
| — | Columna `dorsal` | `ALTER TABLE ... ADD COLUMN IF NOT EXISTS` | `Jugador`, `insertar`, lecturas, `anadir` | Los 6 sitios |
| 6 | Partido con transacción | 2 UPDATE + `commit`/`rollback` | `jugarPartido` (EntrenadorDAO) | Transacción |
| 12 | Cambiar raza (la hice yo) | `UPDATE entrenador SET raza = ? WHERE id = ?` | `cambiarRaza` | UPDATE con 2 `?` |
| 13 | Retirar heridos de toda la liga | `DELETE FROM jugador WHERE herido = TRUE` | `retirarHeridosDeLaLiga` | Devolver `int` (cuántos) |
| 14 | Curar a los heridos de un equipo | `UPDATE ... WHERE entrenador_id = ? AND herido = TRUE` | `curarHeridosDeEquipo` | Varias filas a la vez |
| 15 | Heridos por equipo | `LEFT JOIN ... ON ... AND j.herido = TRUE` | `heridosPorEntrenador` | Filtrar en el `ON`, no en el `WHERE`, para no perder los 0 |
| 16 | Borrar entrenador con sus jugadores | 2 DELETE (hijos → padre) en transacción | `eliminarConJugadores` | La trampa del `ON DELETE SET NULL` |

### 🔍 Mi opción 12 de Blood Bowl, paso a paso (cómo se hace un método nuevo de verdad)

> *"Cambiar la raza de un entrenador. Se pide id y raza nueva; si no existe, se avisa."*

**Paso 1 · SQL en DBeaver** (sobre `bloodbowl`)
1. `UPDATE entrenador SET raza = 'orco' WHERE id = 1;` → `Updated Rows 1` ✅
2. `UPDATE entrenador SET raza = 'orco' WHERE id = 99;` → **no da error**, `Updated Rows 0`. ⭐ Esto decide el `Main`: **no hace falta `existe()`**.
3. Con `?`: `UPDATE entrenador SET raza = ? WHERE id = ?` (dos huecos).

**Paso 2 · DAO** → la tabla es `entrenador` → `EntrenadorDAO`. Modelo: `sumarPartido` (también es un UPDATE que devuelve `boolean`). Cambio los 4 huecos:
```java
public boolean cambiarRaza(String raza, int id) {         // ① dos parámetros
    String sql = "UPDATE entrenador SET raza = ? WHERE id = ?";   // ② el SQL
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setString(1, raza);                      // ③ 1º ? = raza (texto → setString)
        statement.setInt(2, id);                           //    2º ? = id   (número → setInt)
        int filas = statement.executeUpdate();             //    UPDATE → executeUpdate
        statement.close();
        return filas > 0;                                  // ④
    } catch (SQLException e) {
        System.out.println("Error al cambiar la raza: " + e.getMessage());   // ← mensaje cambiado
        return false;                                      //    return también en el catch
    }
}
```

**Paso 3 · Main** → PEDIR → VALIDAR → LLAMAR → INFORMAR. Modelo: `lesionarJugador()`.
```java
private static void cambiarRaza() {
    listarEntrenadores();                      // reutilizo la opción 3: el usuario ve los ids ANTES de elegir
    int id = leerEntero("Id del entrenador: ");              // leerEntero / leerTexto: ayudantes del final de Main
    String nuevaRaza = leerTexto("Nueva raza: ");
    if (nuevaRaza.isEmpty()) {                               // VALIDAR: Enter sin escribir nada
        System.out.println("La raza no puede estar vacía.");
        return;                                              // corta aquí: no llega al DAO
    }
    if (entrenadorDAO.cambiarRaza(nuevaRaza, id)) {          // el DAO de ENTRENADORES
        System.out.println("El entrenador " + id + " ahora tiene la raza " + nuevaRaza);
    } else {
        System.out.println("No existe ningún entrenador con ese id.");   // ← no "jugador" (nombre viejo al copiar)
    }
}
```

**Paso 4 · Menú:** `System.out.println("12. Cambiar la raza de un entrenador");` + `case 12: cambiarRaza(); break;`
Era la **12** (no la 7) porque el enunciado reservaba la 7–11 para otros ejercicios. Con dos `case 7` → `duplicate case label`.

**Los fallos que tuve (y la lección):**
| Fallo | Lección |
|---|---|
| Tabla `jugador` en vez de `entrenador` | Mira en qué tabla está la columna (el `.sql`) |
| `"orco"` con comillas dobles | En SQL, textos con comillas simples |
| Nombre `Cambiarraza` | camelCase: `cambiarRaza`. Mayúscula al principio = parece una clase. Renombrar en todos los sitios: **F2** |
| Mensaje "ningún **jugador**" | Al reutilizar un método, repasa **todos** los textos |
| Imprimir `entrenadorDAO.listarTodos()` entero | Sale `[[1] Griff..., [2] Varag...]` en una línea. Mejor reutilizar `listarEntrenadores()`, que lo hace con un `for`, uno por línea |
| La opción 7 en vez de la 12 | Respeta la numeración del enunciado |

**Pruebas:** id 1 + `enano` (éxito, mirar en DBeaver con F5), id 99 (no existe, sin excepción), Enter vacío (no cambia nada).

---

## 2.9 Errores típicos JDBC

| Lo que ves | Por qué | Arreglo |
|---|---|---|
| `No suitable driver` / `ClassNotFoundException: org.postgresql.Driver` | Falta el `.jar` en el classpath | `-cp "out:lib/postgresql-42.7.13.jar"` (Windows: `;`) |
| `Connection refused` | Puerto o host mal, o PostgreSQL apagado | Mira el puerto (5432 / 5433) |
| `password authentication failed` | Usuario o contraseña | `config.xml` |
| `database "x" does not exist` | No has creado la BBDD | `CREATE DATABASE x;` en DBeaver |
| `column "x" does not exist` | Columna mal escrita **o** texto con comillas dobles | Prueba en DBeaver; textos con `'simples'` |
| `syntax error at or near "WHERE"` | Falta un espacio entre trozos de String | `" WHERE"` con espacio delante |
| `No value specified for parameter 2` | Falta un `set` | Uno por cada `?` |
| `The column index is out of range` | Un `set` de más, o empiezas en 0 | Cuenta los `?` desde 1 |
| `violates foreign key constraint` | Pones un id que no existe en la tabla padre | `existe()` antes |
| `violates check constraint` | Un valor fuera del `CHECK` (dificultad 9) | Valida en `Main` |
| `ClassNotFoundException: Main` al darle a Run | VS Code ejecuta otra carpeta | F5 con "▶ Main de la carpeta abierta" |
| `UnsupportedClassVersionError` | Compilado con un Java más nuevo que el que ejecuta | `javac --release 17 ...` |
| `duplicate case label` | Dos `case` con el mismo número | Respeta la numeración del enunciado |
| Compila pero no hace lo esperado | Un nombre viejo al reutilizar (`jugador` en vez de `mision`) | Repasa SQL, `set` y mensajes del método copiado |

---

## 2.10 Ejecutar y DBeaver: los problemas que me pasaron

### Ejecutar en VS Code
- **F5** con la configuración **"▶ Main de la carpeta abierta (JDBC)"** (panel *Run and Debug*, `Cmd+Shift+D`, desplegable de arriba). Compila sola la carpeta del archivo que tengas abierto y ejecuta **su** `Main` desde **su** carpeta (así encuentra su `config.xml`).
- ⚠️ **No uses el "Run" pequeñito encima de `main`**: en el repo hay muchas clases `Main` y VS Code coge la primera que encuentra (la de la 4A). Síntomas:
  ```
  yy@MacBook... practica4 %  cd .../T4/practica4 ; ... java @...argfile Main     ← "practica4" sin B: otra carpeta
  Error: no se ha encontrado o cargado la clase principal Main
  Causado por: java.lang.ClassNotFoundException: Main
  ```
  Esa línea larga la escribe **VS Code**, no tú, y empieza con **su propio `cd`**: por eso deshace el tuyo.
- **Por terminal** (lo más seguro, y lo que te salva si VS Code se lía):
  ```
  cd /Users/yy/Desktop/ADD-ATL-jairo-diaz/T4/practica4B
  javac -encoding UTF-8 -d out *.java
  java -cp "out:lib/postgresql-42.7.13.jar" Main        ← en Windows: "out;lib/postgresql-42.7.13.jar"
  ```
  Línea 1: entrar en la carpeta. Línea 2: **compilar** (si hay errores de código, salen aquí; si no sale nada, ha ido bien). Línea 3: **ejecutar**. Cada vez que cambias el código, repite la línea 2.

| Error | Qué significa | Arreglo |
|---|---|---|
| `ClassNotFoundException: Main` | No hay `.class` donde busca (otra carpeta, o sin compilar) | F5 con la configuración buena, o terminal |
| `UnsupportedClassVersionError ... class file version 70.0 ... only recognizes up to 69.0` | Compilado con un Java **más nuevo** (26) que el que ejecuta (25) | `javac --release 17 ...` (la tarea de F5 ya lo hace) |
| `No se pudo conectar: org.postgresql.Driver` | Falta el `.jar` en el classpath | `-cp "out:lib/postgresql-42.7.13.jar"` |

### DBeaver
- Conexión nueva: `Cmd+Shift+N` (o *Database → New Database Connection*) → el **elefante azul, PostgreSQL**. ⚠️ No **SQLite** (la pluma): esa te pide un "Path" porque es una base de datos dentro de un fichero.
- Los datos son **los del `config.xml`**, separados en casillas:
  ```
  <url>jdbc:postgresql://localhost:5433/bloodbowl</url>
                         └ Host ──┘ └Port┘└ Database ┘
  <user> → Username      <password> → Password      (<driver> no se pone: lo da el elefante)
  ```
  Port **5433** (viene con 5432) y Username **`postgres1`** (viene con `postgres`). Marca **"Show all databases"** para ver todas.
- Ver datos: `Databases → gremio → Schemas → public → Tables → mision` (doble clic) → pestaña **Data**. Si no ves cambios: clic derecho → **Refresh (F5)**. DBeaver no se entera solo de lo que hace Java.
- Ejecutar SQL: clic derecho en la BBDD → *SQL Editor → New SQL script* → escribir → `Ctrl+Enter`. Abajo: `Updated Rows N`.
- Una BBDD recién creada (`gremio`) está **vacía hasta que Java crea las tablas** al ejecutar el `Main`.

---

# PARTE 3 · Checklist del día del examen

**Antes de escribir:**
- [ ] Leo el enunciado **entero**. ¿Qué fichero/tabla? ¿Qué número de opción? ¿Dónde guardar?
- [ ] XML: dibujo el árbol. ¿Cada dato es **atributo** o **hijo**? ¿DOM o SAX?
- [ ] JDBC: dibujo las tablas y la flecha de la FK. **Pruebo el SQL en DBeaver.**

**Mientras escribo:**
- [ ] Busco el método **más parecido** que ya tengo y lo uso de plantilla (`Cmd+Shift+O` para ver los métodos del archivo).
- [ ] Teclado: **un solo `Scanner`**, siempre `nextLine()` + `parseInt`/`parseDouble`. No cierro el Scanner.
- [ ] Cada opción con su **`try/catch`**; nunca `throws` en una opción del menú.
- [ ] XML: si cambio algo → **`guardarDocumento`**. Borrar → **al revés**.
- [ ] SAX: la regla **antes** del `parse`. Lo de cada producto, en **`case "producto"`**.
- [ ] JDBC: un `set` por cada `?`, **desde 1**, en el orden del SQL. SELECT → `executeQuery`; lo demás → `executeUpdate`.
- [ ] JDBC: `Main` sin SQL, DAO sin `Scanner`.
- [ ] Menú: **`println` + `case`**, las dos cosas.

**Antes de entregar:**
- [ ] Compila sin errores rojos.
- [ ] Pruebo: el caso bueno, un id que no existe, una entrada vacía, letras en vez de números.
- [ ] Miro el resultado **de verdad**: el XML (opción 1) o la tabla en DBeaver (F5).
- [ ] Nombres en camelCase con verbo (`cambiarStock`, no `Cambiarstock`).

---

# PARTE 4 · Preguntas de teoría (todos los temas)

> Las más típicas, con una respuesta corta, como la escribirías en el examen.

## T1 · Ficheros

**1. ¿Qué es la clase `File`? ¿Crea el fichero?**
Representa una **ruta** (de un fichero o carpeta). `new File("x.txt")` **no crea nada**: para crear hay que llamar a `createNewFile()` o `mkdir()`/`mkdirs()`.

**2. `mkdir()` vs `mkdirs()`**
`mkdir()` crea una carpeta solo si existe la de arriba. `mkdirs()` crea también **todas las carpetas padre** que falten.

**3. Ruta absoluta vs relativa**
Absoluta: desde la raíz (`/Users/yy/...` o `C:\...`). Relativa: desde la **carpeta de trabajo** (desde donde se ejecuta el programa).

**4. Fichero de texto vs binario**
Texto: guarda **caracteres** legibles (el 650 son 3 caracteres). Se lee con `Reader`/`Writer`. Binario: guarda **bytes** con el formato interno de cada tipo (un `int` = 4 bytes). Se lee con `InputStream`/`OutputStream`. No se puede leer con un editor.

**5. Acceso secuencial vs aleatorio**
Secuencial: se lee/escribe **en orden**, del principio al final (`FileReader`, `DataInputStream`). Aleatorio: se puede **saltar a cualquier posición** con `seek()` (`RandomAccessFile`).

**6. ¿Para qué sirve `RandomAccessFile`? ¿Qué modos tiene?**
Para leer/escribir en cualquier posición sin recorrer todo. Modos: `"r"` (solo leer) y `"rw"` (leer y escribir). Funciona bien con **registros de tamaño fijo**: posición = número × tamaño del registro.

**7. ¿Por qué se usa `BufferedReader`/`BufferedWriter`?**
Usan un **búfer** (memoria intermedia): leen/escriben bloques grandes en vez de carácter a carácter, así que es **más rápido**. `BufferedReader` tiene `readLine()`; `BufferedWriter` tiene `newLine()`.

**8. ¿Cómo se añade al final de un fichero sin borrarlo?**
Con el segundo parámetro a `true`: `new FileWriter(f, true)` o `new FileOutputStream(f, true)`.

**9. ¿Por qué hay que cerrar los ficheros? ¿Qué es try-with-resources?**
Para **liberar el recurso** y que **se escriba todo lo del búfer** (si no, puede quedar vacío). `try (BufferedReader br = ...) { }` cierra el recurso **solo**, al terminar, aunque haya error.

**10. ¿Se puede modificar una línea en medio de un fichero de texto?**
No directamente. Se copia todo a un **fichero temporal** (cambiando o saltando esa línea), se borra el original y se renombra el temporal.

**11. Serialización**
Guardar un **objeto** entero en un fichero binario (`ObjectOutputStream.writeObject`) y recuperarlo (`readObject`). La clase tiene que implementar `Serializable`.

## T2 · Flujos (streams)

**12. ¿Qué es un flujo (stream)?**
Una **secuencia de datos** que va de un origen a un destino (fichero, teclado, red, memoria...). Se lee/escribe en orden.

**13. Flujos de bytes vs de caracteres**
Bytes: `InputStream`/`OutputStream` (binario: imágenes, `int`, `double`...). Caracteres: `Reader`/`Writer` (texto, con codificación tipo UTF-8).

**14. ¿Qué significa "envolver" flujos?**
Poner un flujo dentro de otro para añadirle funciones: `new DataOutputStream(new FileOutputStream("x.bin"))` → el de fuera sabe escribir tipos; el de dentro, bytes en un fichero.

**15. `DataInputStream`/`DataOutputStream`**
Leen/escriben **tipos primitivos** y `String` en binario (`writeInt`, `writeDouble`, `writeUTF`...). Hay que leer **en el mismo orden y con los mismos tipos** con que se escribió. El final se detecta con **`EOFException`**.

**16. `PushbackReader`**
Permite **devolver** (`unread`) un carácter ya leído al flujo, para "mirar sin gastar": útil para separar números de letras.

**17. `StreamTokenizer`**
Trocea un texto en **tokens** (palabras y números). `ttype` dice el tipo (`TT_WORD`, `TT_NUMBER`, `TT_EOF`); `sval` es el texto y `nval` el número.

**18. `LineNumberReader`**
Un `BufferedReader` que además **cuenta las líneas**: `getLineNumber()`.

**19. `PipedInputStream`/`PipedOutputStream`**
Una **tubería** para pasar datos **entre dos hilos**: uno escribe en el `PipedOutputStream` y el otro lee del `PipedInputStream` conectado.

**20. `System.in`, `System.out`, `System.err`**
Flujos estándar: entrada (teclado), salida normal (consola) y salida de errores.

## T3 · XML

**21. ¿Qué es XML?**
Un lenguaje de **marcas** para guardar e intercambiar datos estructurados en forma de árbol, con etiquetas que inventa uno mismo. Es texto, legible por personas y programas.

**22. XML bien formado vs válido**
**Bien formado:** cumple las reglas de sintaxis (una sola raíz, todas las etiquetas cerradas y bien anidadas, distingue mayúsculas, atributos entre comillas). **Válido:** además cumple un **DTD** o **XSD** que define qué etiquetas y estructura se permiten.

**23. DTD vs XSD (XML Schema)**
Los dos definen la estructura de un XML. El **XSD** está escrito en XML, permite **tipos de datos** (int, date...) y es más potente. El **DTD** tiene sintaxis propia y es más simple.

**24. Elemento vs atributo**
**Elemento:** una etiqueta con contenido (`<nombre>Ratón</nombre>`). **Atributo:** dato dentro de la etiqueta de apertura (`<producto id="1">`). Los atributos suelen usarse para identificadores o metadatos.

**25. ⭐ Diferencias entre DOM y SAX**
| | DOM | SAX |
|---|---|---|
| Cómo lee | Carga el documento **entero en memoria** como un **árbol** | Lee **secuencialmente** y lanza **eventos** (inicio/fin de etiqueta, texto) |
| Memoria | Mucha | Muy poca |
| Navegar | Adelante y atrás, acceso a cualquier nodo | Solo hacia delante, una vez |
| Modificar | ✅ Sí (y guardar con `Transformer`) | ❌ Solo lectura |
| Velocidad | Más lento en ficheros grandes | Más rápido |
| Usar para | Ficheros pequeños/medianos que hay que **modificar** | Ficheros **grandes** o solo **leer/calcular** |

**26. ¿Qué es un nodo en DOM? Tipos**
Cada pieza del árbol: `Document` (el documento), `Element` (etiqueta), `Text` (texto), `Attr` (atributo). Ojo: los saltos de línea también son nodos `Text`.

**27. ¿Qué clases se usan para leer con DOM?**
`DocumentBuilderFactory` → `DocumentBuilder` → `parse(fichero)` → `Document`. Luego `getElementsByTagName`, `getAttribute`, `getTextContent`...

**28. ¿Cómo se guarda un DOM modificado en un fichero?**
Con `TransformerFactory` → `Transformer` → `transform(new DOMSource(doc), new StreamResult(fichero))`.

**29. ¿Qué es el handler en SAX? Sus métodos**
La clase que **recibe los eventos** (extiende `DefaultHandler`). `startDocument`/`endDocument`, `startElement` (abre etiqueta, aquí están los atributos), `characters` (texto), `endElement` (cierra etiqueta).

**30. ¿Quién llama a los métodos del handler?**
El **parser** (`SAXParser.parse(fichero, handler)`), automáticamente, mientras lee. El programador no los llama.

**31. ¿Qué es XPath?**
Un lenguaje para **seleccionar nodos** de un XML con rutas, por ejemplo `//producto[precio>100]/nombre`. Se usa encima de DOM.

**32. ¿Qué es XSLT?**
Un lenguaje para **transformar** un XML en otro formato (otro XML, HTML, texto) mediante plantillas.

**33. JAXB**
Una API para **convertir objetos Java ↔ XML automáticamente** (*marshalling* = objeto → XML; *unmarshalling* = XML → objeto), con anotaciones como `@XmlRootElement`.

## T4 · JDBC y bases de datos

**34. ¿Qué es JDBC?**
Java DataBase Connectivity: la **API estándar de Java** (`java.sql`) para conectarse a bases de datos relacionales y ejecutar SQL, sea cual sea el gestor.

**35. ¿Qué es un driver JDBC? ¿Para qué sirve `Class.forName`?**
Una librería (`.jar`) que **implementa JDBC para un gestor concreto** (PostgreSQL, MySQL...). `Class.forName("org.postgresql.Driver")` **carga** esa clase del driver. En versiones modernas se carga solo, pero se sigue usando.

**36. Pasos para acceder a una BBDD con JDBC**
1) Cargar el driver. 2) Abrir la conexión con `DriverManager.getConnection(url, user, password)`. 3) Crear un `Statement`/`PreparedStatement`. 4) Ejecutar (`executeQuery`/`executeUpdate`). 5) Procesar el `ResultSet`. 6) **Cerrar** todo.

**37. ⭐ `Statement` vs `PreparedStatement`**
`Statement`: SQL **fijo**, sin parámetros. `PreparedStatement`: SQL **precompilado con huecos `?`** que se rellenan con `setInt`, `setString`... Ventajas: **evita la inyección SQL**, es más eficiente si se repite y gestiona solo las comillas y los tipos.

**38. ¿Qué es la inyección SQL?**
Un ataque que mete código SQL dentro de un dato del usuario cuando el SQL se construye **concatenando** (`"... WHERE nombre = '" + nombre + "'"`). Se evita con `PreparedStatement`.

**39. `executeQuery` vs `executeUpdate` vs `execute`**
`executeQuery`: para **SELECT**, devuelve un `ResultSet`. `executeUpdate`: para **INSERT/UPDATE/DELETE/CREATE**, devuelve un `int` (filas afectadas). `execute`: sirve para cualquiera y devuelve `boolean` (true si hay `ResultSet`).

**40. ¿Qué es un `ResultSet`?**
El conjunto de **filas** que devuelve un SELECT. Tiene un cursor: `next()` avanza a la siguiente fila (devuelve `false` al acabar), y `getInt("col")`, `getString("col")`... leen las columnas.

**41. ¿Qué es el patrón DAO? Ventajas**
*Data Access Object*: una clase que **concentra todo el acceso a datos** (el SQL) de una tabla o entidad. **Separa** la lógica del programa de la persistencia: el resto del programa no sabe nada de SQL, y si cambia la BBDD solo se toca el DAO. Código más **ordenado, reutilizable y fácil de mantener**.

**42. ⭐ ¿Qué es una transacción? `commit` y `rollback`**
Un conjunto de operaciones que se ejecutan como **una sola**: **o todas o ninguna**. En JDBC: `setAutoCommit(false)` para empezar, `commit()` para confirmar y `rollback()` para deshacer si algo falla. Por defecto JDBC está en *autocommit* (cada sentencia se guarda sola).

**43. Propiedades ACID**
**Atomicidad** (todo o nada), **Consistencia** (la BBDD pasa de un estado válido a otro válido), **Aislamiento** (las transacciones no se interfieren) y **Durabilidad** (lo confirmado no se pierde).

**44. Clave primaria vs clave foránea**
**PK:** identifica **de forma única** cada fila (`id SERIAL PRIMARY KEY`). **FK:** columna que **apunta a la PK de otra tabla** y garantiza la **integridad referencial** (solo admite valores que existan o `NULL`).

**45. `ON DELETE SET NULL` / `CASCADE` / sin nada**
Al borrar la fila padre: **SET NULL** → las hijas se quedan con la FK a `NULL`. **CASCADE** → las hijas **se borran** también. **Sin nada** → el borrado **falla** si hay hijas.

**46. `INNER JOIN` vs `LEFT JOIN`**
`INNER`: solo las filas con **pareja** en las dos tablas. `LEFT`: **todas** las de la tabla izquierda; si no tienen pareja, las columnas de la otra salen `NULL`.

**47. ¿Para qué sirve `IF NOT EXISTS`?**
Para crear la tabla **solo si no existe**, sin error si ya está. Permite crear las tablas cada vez que arranca el programa.

**48. ¿Por qué sacar la configuración a un `config.xml`/`.properties`?**
Para no tener usuario, contraseña ni URL **en el código**: se cambian sin recompilar y es más seguro.

**49. ¿Qué es un pool de conexiones?**
Un conjunto de conexiones **ya abiertas** que se reutilizan, en vez de abrir y cerrar una cada vez. Mejora mucho el rendimiento en aplicaciones con muchos usuarios.

**50. Desfase objeto-relacional y ORM**
Java trabaja con **objetos** y las BBDD con **tablas**: hay que "traducir" (una fila → un objeto). Un **ORM** (como **Hibernate**/JPA) hace esa traducción **automáticamente** con anotaciones (`@Entity`, `@Id`...), sin escribir SQL a mano.

**51. `SQLException`**
La excepción que lanzan las operaciones JDBC cuando algo falla (conexión, SQL mal escrito, restricción violada...). Es *checked*: hay que capturarla o declararla con `throws`.
