# 📚 Guía de estudio — Acceso a Datos (ADD)

Guía para repasar **todos los temas** del repo usando **tu propio código** como ejemplo.
Cada tema tiene: teoría corta → resumen de comandos → cómo funciona tu práctica → **recetas para añadir funcionalidades nuevas** (lo típico que te piden en la entrevista o el examen) → preguntas con respuesta.

> El **Tema 4 (JDBC + PostgreSQL)** está explicado más despacio y con más ejemplos, porque es el de la próxima entrevista.

## Índice

0. [Java base (prueba inicial)](#0-java-base-prueba-inicial) — lo que se usa en TODOS los temas
1. [Tema 1 — Ficheros y carpetas](#1-tema-1--ficheros-y-carpetas-file-streams-randomaccessfile)
2. [Tema 2 — Flujos (streams) especiales](#2-tema-2--flujos-streams-especiales)
3. [Tema 3 — XML con DOM, SAX y XPath](#3-tema-3--xml-con-dom-sax-y-xpath)
4. [Tema 4 — Bases de datos con JDBC (PostgreSQL)](#4-tema-4--bases-de-datos-con-jdbc-postgresql) ⭐
5. [Resumen final de todo](#5-resumen-final-de-todo)

---

# 0. Java base (prueba inicial)

Estas piezas aparecen en **todas** las prácticas. Si las dominas, añadir una opción a cualquier menú es reutilizar la misma estructura.

### 0.1 El menú (patrón que usan T1, T3 y T4)

```java
Scanner teclado = new Scanner(System.in);
int opcion;
do {
    System.out.println("1. Hacer algo");
    System.out.println("0. Salir");
    opcion = Integer.parseInt(teclado.nextLine());   // nextLine + parseInt: no deja el "enter" colgado

    switch (opcion) {
        case 1: hacerAlgo(); break;      // estilo clásico: necesita break
        case 0: System.out.println("Adiós"); break;
        default: System.out.println("Opción no válida");
    }
    // Estilo moderno (T3):  case 1 -> hacerAlgo();   (sin break)
} while (opcion != 0);
```

👉 **Añadir una opción nueva a un menú = 3 cambios**: una línea en el texto del menú, un `case` en el `switch` y un método nuevo.

### 0.2 Leer un número sin que el programa explote

```java
private static int leerEntero(String mensaje) {
    while (true) {
        try {
            System.out.print(mensaje);
            return Integer.parseInt(teclado.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Escribe un número.");
        }
    }
}
```

### 0.3 Una clase "modelo" (User, Review, Entrenador, Jugador…)

```java
public class Producto {
    private int id;              // atributos privados
    private String nombre;

    public Producto(int id, String nombre) {   // constructor
        this.id = id;                          // this.id = el atributo; id = el parámetro
        this.nombre = nombre;
    }

    public String getNombre() { return nombre; }          // getter
    public void setNombre(String nombre) { this.nombre = nombre; }  // setter

    @Override
    public String toString() {                 // lo que sale al hacer System.out.println(objeto)
        return id + " - " + nombre;
    }
}
```

### 0.4 Cosas que se olvidan

| Cosa | Correcto | Incorrecto |
|---|---|---|
| Comparar Strings | `a.equals(b)` / `a.equalsIgnoreCase(b)` | `a == b` |
| Lista que crece | `ArrayList<Jugador> lista = new ArrayList<>(); lista.add(x);` | array de tamaño fijo |
| Recorrer lista | `for (Jugador j : lista) { ... }` | |
| Texto → número | `Integer.parseInt("5")`, `Double.parseDouble("3.5")` | |
| Número con 2 decimales | `String.format("%.2f", x)` / `System.out.printf("%.2f%n", x)` | |
| Partir una línea | `String[] partes = linea.split(",");` | |
| `int` que puede ser null | `Integer` (con mayúscula) | `int` |
| Operador ternario | `String s = herido ? "HERIDO" : "sano";` | |

### 0.5 Excepciones

```java
try {
    // código que puede fallar
} catch (IOException e) {          // captura un tipo concreto
    System.out.println("Error: " + e.getMessage());
} finally {
    // se ejecuta SIEMPRE (haya error o no) → aquí se cierran cosas
}
```

- **`throws IOException`** en la cabecera del método = "no lo trato yo, que lo trate quien me llame".
- **try-with-resources** → cierra solo lo que abras entre paréntesis:

```java
try (FileReader fr = new FileReader("a.txt")) {
    ...
}   // aquí fr.close() se llama automáticamente
```

---

# 1. Tema 1 — Ficheros y carpetas (File, streams, RandomAccessFile)

📁 Código: [T1/ejercicios/](../T1/ejercicios/), [T1/ejercicio_completo/GestionBiblioteca.java](../T1/ejercicio_completo/GestionBiblioteca.java), [T1/cinema2000/](../T1/cinema2000/)

## 1.1 Teoría en 4 frases

1. **`File`** representa una **ruta**. Crear un `File` **no crea nada** en disco; hay que llamar a `mkdir()` o `createNewFile()`.
2. Hay dos formas de leer/escribir: por **bytes** (`FileInputStream` / `FileOutputStream`) o por **caracteres** (`FileReader` / `FileWriter`). Para texto, mejor caracteres.
3. **`BufferedReader` / `BufferedWriter`** van "encima" de los anteriores: son más rápidos y permiten leer **línea a línea** (`readLine()`) y escribir saltos (`newLine()`).
4. **`RandomAccessFile`** permite **saltar a una posición** (`seek`) y leer o escribir ahí sin tocar el resto (acceso aleatorio, no secuencial).

**Rutas relativas**: se calculan desde la carpeta donde **ejecutas** el programa. En T1 las rutas empiezan por `T1/...` porque se ejecuta desde la raíz del repo.

## 1.2 Resumen de `File`

| Método | Qué hace | Ejemplo en tu código |
|---|---|---|
| `new File("ruta")` | Crea el objeto ruta (no el fichero) | todos |
| `new File(carpeta, "nombre.txt")` | Ruta = carpeta + nombre | `GestionBiblioteca` |
| `mkdir()` | Crea UNA carpeta (falla si falta la carpeta padre) | ejercicio1 |
| `mkdirs()` | Crea la carpeta y **todas las padres** que falten | `GestionBiblioteca` |
| `createNewFile()` | Crea un fichero vacío (si ya existe, no hace nada). Lanza `IOException` | ejercicio7 |
| `exists()` | ¿Existe? | ejercicio4 |
| `isDirectory()` / `isFile()` | ¿Es carpeta? ¿Es fichero? | |
| `listFiles()` | Array `File[]` con lo que hay dentro (null si no es carpeta) | ejercicio6 |
| `getPath()` / `getAbsolutePath()` | Ruta como la escribiste / ruta completa `C:\...` | ejercicio5 y 6 |
| `getName()` | Solo el nombre (`sesiones.txt`) | |
| `length()` | Tamaño en bytes | |
| `delete()` | Borra (una carpeta solo si está vacía). Devuelve `true/false` | cinema2000 |
| `renameTo(otroFile)` | Renombra **o mueve** | ejercicio3, cinema2000 |

## 1.3 Las 4 formas de leer/escribir (con tu código)

**Bytes** (ejercicio8):
```java
FileOutputStream fos = new FileOutputStream(archivo);
fos.write("Spiderman(2002)".getBytes());   // String → bytes
fos.close();

FileInputStream fis = new FileInputStream(archivo);
int i;
while ((i = fis.read()) != -1) {           // -1 = fin de fichero
    System.out.print((char) i);
}
fis.close();
```

**Caracteres** (ejercicio9):
```java
FileWriter fw = new FileWriter(archivo);        // MACHACA el contenido
FileWriter fw2 = new FileWriter(archivo, true); // true = AÑADE al final (append)
fw.write("Iron Man (2008)");
fw.close();                                     // sin close() puede no guardarse
```

**Línea a línea** (cinema2000) ← el más útil:
```java
try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
    String linea;
    while ((linea = br.readLine()) != null) {   // null = fin
        System.out.println(linea);
    }
}

try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero, true))) {
    bw.write("una línea");
    bw.newLine();
}
```

**Acceso aleatorio** (ejercicio10):
```java
RandomAccessFile raf = new RandomAccessFile(archivo, "rw");   // "r" solo leer, "rw" leer+escribir, "rws" + guarda al instante
raf.writeBytes("Titanic (1998): 17:00");
raf.seek("Titanic (".length());   // mueve el puntero a la posición 9
raf.writeBytes("1997");           // sobrescribe solo esos 4 bytes
raf.seek(0);                      // vuelve al principio
System.out.println(raf.readLine());
raf.close();
```
Otros: `raf.getFilePointer()` (posición actual), `raf.length()` (tamaño).

## 1.4 Patrones de cinema2000 (para usar en cualquier fichero de texto)

**Guardar un objeto como línea CSV** → `toString()` devuelve `nombre,codigo,contraseña` y se escribe con `bw.write(...)`.
**Leerlo de vuelta** → `String[] partes = linea.split(","); new User(partes[0], partes[1], partes[2]);`

**Borrar/modificar una línea de un .txt** (no se puede editar "en medio"): copiar todo a un fichero temporal excepto (o cambiando) esa línea, borrar el original y renombrar el temporal.

```java
// esqueleto: copia el fichero cambiando lo que haga falta
try (BufferedReader br = new BufferedReader(new FileReader(original));
     BufferedWriter bw = new BufferedWriter(new FileWriter(temporal))) {
    String linea;
    while ((linea = br.readLine()) != null) {
        if (/* es la línea a borrar */) continue;      // borrar = no copiarla
        bw.write(linea);
        bw.newLine();
    }
}
original.delete();
temporal.renameTo(original);
```

## 1.5 Recetas: funcionalidades nuevas (T1)

**A) Cambiar la contraseña de un usuario** (cinema2000, opción nueva):
```java
private static void cambiarPassword(Scanner sc) {
    System.out.print("Código: ");
    String codigo = sc.nextLine();
    System.out.print("Nueva contraseña: ");
    String nueva = sc.nextLine();

    File original = new File(ARCHIVO_USERS);
    File temporal = new File(RUTA_PROYECTO + "/temp.txt");
    boolean encontrado = false;

    try (BufferedReader br = new BufferedReader(new FileReader(original));
         BufferedWriter bw = new BufferedWriter(new FileWriter(temporal))) {
        String linea;
        while ((linea = br.readLine()) != null) {
            String[] p = linea.split(",");
            if (p[1].equals(codigo)) {
                linea = p[0] + "," + p[1] + "," + nueva;   // línea modificada
                encontrado = true;
            }
            bw.write(linea);
            bw.newLine();
        }
    } catch (IOException e) {
        System.out.println("Error: " + e.getMessage());
    }

    original.delete();
    temporal.renameTo(original);
    System.out.println(encontrado ? "Contraseña cambiada." : "No existe ese usuario.");
}
```

**B) Nota media de las reviews de un usuario** (las líneas son `Película: cars | Nota: 2.5`):
```java
double suma = 0; int n = 0;
while ((linea = br.readLine()) != null) {
    String nota = linea.split("Nota: ")[1];   // "2.5"
    suma += Double.parseDouble(nota);
    n++;
}
System.out.println(n == 0 ? "Sin reviews" : "Media: " + String.format("%.2f", suma / n));
```

**C) Contar líneas / buscar una palabra en un fichero**:
```java
int lineas = 0, coincidencias = 0;
while ((linea = br.readLine()) != null) {
    lineas++;
    if (linea.toLowerCase().contains(palabra.toLowerCase())) coincidencias++;
}
```

**D) Listar recursivamente una carpeta** (mejora de `GestionBiblioteca`):
```java
static void listar(File carpeta, String sangria) {
    for (File f : carpeta.listFiles()) {
        System.out.println(sangria + f.getName() + (f.isDirectory() ? "/" : " (" + f.length() + " bytes)"));
        if (f.isDirectory()) listar(f, sangria + "  ");
    }
}
```

**E) Borrar una carpeta con contenido** (`delete()` solo borra carpetas vacías):
```java
static void borrarTodo(File f) {
    if (f.isDirectory()) for (File hijo : f.listFiles()) borrarTodo(hijo);
    f.delete();
}
```

## 1.6 Preguntas típicas (T1)

- **¿`new File("x.txt")` crea el fichero?** No, solo la ruta. Hace falta `createNewFile()`.
- **¿Diferencia entre `mkdir` y `mkdirs`?** `mkdirs` crea también las carpetas padre que falten.
- **¿Bytes o caracteres?** Bytes para cualquier fichero (imágenes, binarios); caracteres para texto (maneja bien tildes según codificación).
- **¿Qué pasa si no haces `close()`?** Puede que los datos se queden en el búfer y no lleguen al disco; además el fichero queda bloqueado.
- **¿Para qué el `true` de `new FileWriter(f, true)`?** Modo *append*: añade al final en vez de sobrescribir.
- **¿Qué ventaja tiene `RandomAccessFile`?** Ir directo a una posición (`seek`) y modificar solo esa parte.
- **¿Por qué `renameTo` en el ejercicio 3 no metía la carpeta dentro?** Porque el destino debe incluir el nombre final: `cine_granada/lunes`, no solo `cine_granada/`.

**Ejecutar** (desde la raíz del repo): `java T1/ejercicios/ejercicio8.java`

---

# 2. Tema 2 — Flujos (streams) especiales

📁 Código: [T2/](../T2/) · Explicación detallada: [T2/readme.md](../T2/readme.md)

## 2.1 Teoría

Un **flujo (stream)** es un "tubo" por el que pasan datos en orden. Se pueden **encadenar** (uno envuelve a otro) para añadir funciones:

```java
new LineNumberReader( new FileReader("texto.txt") )
//      ↑ añade: contar líneas      ↑ base: lee caracteres del fichero
```

| Familia | Trabaja con | Clases base |
|---|---|---|
| Streams | **bytes** | `InputStream` / `OutputStream` |
| Readers/Writers | **caracteres** | `Reader` / `Writer` |

## 2.2 Resumen de las clases de tu práctica

| Clase | Para qué | Métodos clave | Ojo con… |
|---|---|---|---|
| `PushbackReader` | Leer y **devolver** caracteres al flujo | `read()`, `unread(c)`, `read(char[])` | Búfer por defecto de 1 → si devuelves más: `IOException: Pushback buffer overflow`. **No modifica el fichero.** |
| `PipedInputStream` / `PipedOutputStream` | Pasar datos **entre dos hilos** | `connect()`, `write()`, `read()` | `read()` **se bloquea** hasta que haya datos. Solo 1 a 1 → `Already connected`. |
| `StreamTokenizer` | Trocear texto en **palabras y números** | `nextToken()`, `ttype`, `sval`, `nval` | `TT_WORD`, `TT_NUMBER`, `TT_EOF`, `TT_EOL` |
| `LineNumberReader` | Leer texto **contando líneas** | `readLine()`, `getLineNumber()` | |
| `DataOutputStream` / `DataInputStream` | Guardar **tipos primitivos** en binario | `writeInt/readInt`, `writeDouble/readDouble`, `writeUTF/readUTF`, `writeBoolean/readBoolean` | Leer **en el mismo orden** que se escribió. Al acabar: `EOFException`. int = 4 bytes, double = 8. |

## 2.3 Recetas (T2)

**A) Mostrar cada palabra y número del tokenizer** (no solo contarlos):
```java
while (st.nextToken() != StreamTokenizer.TT_EOF) {
    if (st.ttype == StreamTokenizer.TT_WORD)   System.out.println("Palabra: " + st.sval);
    if (st.ttype == StreamTokenizer.TT_NUMBER) System.out.println("Número: " + st.nval);  // nval es double
}
```

**B) Sumar todos los números del texto**: `if (st.ttype == TT_NUMBER) suma += st.nval;`

**C) Palabra más larga**: `if (st.ttype == TT_WORD && st.sval.length() > larga.length()) larga = st.sval;`

**D) Guardar una lista de alumnos en binario y leerla hasta el final**:
```java
try (DataOutputStream dos = new DataOutputStream(new FileOutputStream("alumnos.bin"))) {
    dos.writeUTF("Ana");  dos.writeInt(20);  dos.writeDouble(8.5);
    dos.writeUTF("Luis"); dos.writeInt(22);  dos.writeDouble(6.0);
}

try (DataInputStream dis = new DataInputStream(new FileInputStream("alumnos.bin"))) {
    while (true) {                                   // se sale por la EOFException
        String nombre = dis.readUTF();
        int edad = dis.readInt();
        double nota = dis.readDouble();
        System.out.println(nombre + " " + edad + " " + nota);
    }
} catch (EOFException e) {
    System.out.println("Fin del fichero");
}
```

**E) Mostrar el número de línea de cada línea**:
```java
String linea;
while ((linea = lnr.readLine()) != null) {
    System.out.println(lnr.getLineNumber() + ": " + linea);
}
```

**F) Pushback para "mirar el siguiente carácter sin consumirlo"** (peek):
```java
int c = pbr.read();
if (Character.isDigit(c)) System.out.println("Empieza por número");
pbr.unread(c);   // lo devolvemos: la siguiente lectura lo vuelve a dar
```

## 2.4 Preguntas típicas (T2)

Están respondidas con capturas en [T2/readme.md](../T2/readme.md). Resumen:
- `read` **no** modifica el archivo; `unread` guarda en un búfer en memoria.
- `read(char[])` lee varios caracteres y devuelve cuántos.
- `unread` sin leer antes **funciona** (mete el carácter delante), hasta llenar el búfer.
- Leer de una tubería vacía **bloquea**; por eso escritor y lector van en hilos distintos.
- Leer binario en otro orden → **no da error** pero salen valores basura.
- Leer más de lo que hay → `EOFException`.

**Ejecutar** (desde la raíz del repo): `java T2/Ejercicio3Tokenizer.java`

---

# 3. Tema 3 — XML con DOM, SAX y XPath

📁 Código: [T3/practica3/](../T3/practica3/), [T3/practica_guiada/PracticaGuiadaDOM.java](../T3/practica_guiada/PracticaGuiadaDOM.java), [examenParcial1TR/](../examenParcial1TR/) · Explicación: [T3/practica3/readme.md](../T3/practica3/readme.md)

## 3.1 Teoría: partes de un XML

```xml
<?xml version="1.0" encoding="UTF-8"?>      ← declaración
<productos>                                  ← elemento RAÍZ (solo uno)
    <producto id="1">                        ← elemento con un ATRIBUTO (id)
        <nombre>Portátil Lenovo</nombre>     ← elemento hijo con TEXTO
        <precio>650.00</precio>
    </producto>
</productos>
```

- **Elemento/etiqueta**: `<nombre>...</nombre>`
- **Atributo**: va dentro de la etiqueta de apertura → `getAttribute("id")`
- **Texto**: va entre apertura y cierre → `getTextContent()`

## 3.2 DOM vs SAX (pregunta fija de examen)

| | **DOM** | **SAX** |
|---|---|---|
| Cómo lee | Carga **todo el árbol en memoria** | Lee de arriba a abajo lanzando **eventos** |
| Memoria | Mucha (ficheros grandes = problema) | Poca |
| Velocidad | Más lento | Más rápido |
| ¿Modificar? | **Sí** (crear, cambiar, borrar nodos + `Transformer`) | **No**, solo leer |
| ¿Ir atrás / saltar? | Sí, a cualquier nodo | No, solo hacia delante |
| Úsalo para | Mostrar, añadir, modificar, borrar | Totales, medias, filtros, informes (un recorrido) |
| En tu práctica | Opciones 1, 2, 3 | Opciones 4, 5 |

## 3.3 DOM — resumen

```java
// CARGAR
DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
DocumentBuilder builder = factory.newDocumentBuilder();
Document doc = builder.parse(new File("productos.xml"));
doc.getDocumentElement().normalize();

// LEER
Element raiz = doc.getDocumentElement();                       // <productos>
NodeList lista = doc.getElementsByTagName("producto");          // todos los <producto>
for (int i = 0; i < lista.getLength(); i++) {
    Element p = (Element) lista.item(i);
    String id     = p.getAttribute("id");
    String nombre = p.getElementsByTagName("nombre").item(0).getTextContent();
}

// CREAR
Element nuevo = doc.createElement("producto");
nuevo.setAttribute("id", "7");
Element nombre = doc.createElement("nombre");
nombre.setTextContent("Teclado");
nuevo.appendChild(nombre);
raiz.appendChild(nuevo);

// MODIFICAR
elementoPrecio.setTextContent("99.90");
p.setAttribute("id", "8");

// BORRAR
p.getParentNode().removeChild(p);

// GUARDAR (sin esto, los cambios solo están en memoria)
Transformer t = TransformerFactory.newInstance().newTransformer();
t.setOutputProperty(OutputKeys.INDENT, "yes");
t.transform(new DOMSource(doc), new StreamResult(new File("productos.xml")));
```

## 3.4 SAX — resumen

```java
SAXParser parser = SAXParserFactory.newInstance().newSAXParser();
MiHandler handler = new MiHandler();
parser.parse(new File("productos.xml"), handler);   // va llamando a los métodos del handler

class MiHandler extends DefaultHandler {
    StringBuilder texto = new StringBuilder();

    @Override public void startElement(String uri, String localName, String qName, Attributes atts) {
        texto.setLength(0);                          // se abre <etiqueta>: vaciar texto
        if (qName.equals("producto")) { String id = atts.getValue("id"); }   // atributos aquí
    }
    @Override public void characters(char[] ch, int start, int length) {
        texto.append(ch, start, length);             // llega texto (puede venir a trozos)
    }
    @Override public void endElement(String uri, String localName, String qName) {
        String valor = texto.toString().trim();      // se cierra </etiqueta>: usar el valor
        // al cerrar </producto> ya tienes todos sus datos → sumar, filtrar, guardar…
    }
}
```

Otros eventos: `startDocument()`, `endDocument()`.

## 3.5 XPath (práctica guiada)

Buscador por rutas, encima de DOM:
```java
XPath xPath = XPathFactory.newInstance().newXPath();
NodeList alumnos = (NodeList) xPath.evaluate("/class/student", doc, XPathConstants.NODESET);
```

| Expresión | Significa |
|---|---|
| `/class/student` | los `<student>` hijos de `<class>` |
| `//student` | todos los `<student>` estén donde estén |
| `/class/student[@rollno='493']` | el student con ese atributo |
| `//student[marks>90]` | students con nota > 90 |
| `//student/firstname/text()` | el texto de los firstname |
| `count(//student)` | cuántos hay (usar `XPathConstants.NUMBER`) |

## 3.6 Recetas (T3) — incluye lo que pidieron en el examen

**A) [EXAMEN] Productos con precio superior a un mínimo (SAX).** Hay que guardar también el `nombre` en el handler:

```java
// En ProductoHandler añade:
String nombre;
double precioMinimo;                                  // se rellena antes de parsear
ArrayList<String> caros = new ArrayList<>();

// en endElement, dentro del switch:
case "nombre" -> nombre = valor;
case "producto" -> {
    // ...lo que ya había...
    if (precio > precioMinimo) {
        caros.add(nombre + " | " + categoria + " | " + precio + " €");
    }
}

// Método nuevo en SAXManager:
public static void buscarProductosPorPrecio() {
    try {
        Scanner sc = new Scanner(System.in);
        System.out.print("Precio mínimo: ");
        double minimo = Double.parseDouble(sc.nextLine());

        SAXParser parser = SAXParserFactory.newInstance().newSAXParser();
        ProductoHandler handler = new ProductoHandler();
        handler.precioMinimo = minimo;                 // ANTES de parsear
        parser.parse(new File(RUTA_XML), handler);

        if (handler.caros.isEmpty()) {
            System.out.println("No hay productos con precio superior a " + minimo);
        } else {
            for (String p : handler.caros) System.out.println(p);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
```
Y en el menú: `case 6 -> SAXManager.buscarProductosPorPrecio();`

**B) [EXAMEN] Eliminar productos con stock inferior a una cantidad (DOM).**
⚠️ `getElementsByTagName` devuelve una lista **viva**: si borras mientras recorres hacia delante, te saltas elementos. **Recorre al revés.**

```java
public static void eliminarPorStock() {
    Scanner sc = new Scanner(System.in);
    try {
        Document doc = cargarDocumento();
        System.out.print("Stock mínimo: ");
        int minimo = Integer.parseInt(sc.nextLine());

        NodeList lista = doc.getElementsByTagName("producto");
        int borrados = 0;
        for (int i = lista.getLength() - 1; i >= 0; i--) {          // AL REVÉS
            Element producto = (Element) lista.item(i);
            int stock = Integer.parseInt(obtenerTexto(producto, "stock"));
            if (stock < minimo) {
                producto.getParentNode().removeChild(producto);
                borrados++;
            }
        }
        guardarDocumento(doc, RUTA_XML);
        System.out.println("Productos eliminados: " + borrados);
    } catch (Exception e) {
        e.printStackTrace();
    }
}
```

**C) Buscar un producto por id (DOM)**:
```java
for (int i = 0; i < lista.getLength(); i++) {
    Element p = (Element) lista.item(i);
    if (p.getAttribute("id").equals(idBuscado)) {
        System.out.println(obtenerTexto(p, "nombre"));
        encontrado = true;
    }
}
```

**D) Modificar el stock de un producto por id (DOM)**: igual que C, y dentro:
```java
Element stock = (Element) p.getElementsByTagName("stock").item(0);
stock.setTextContent(nuevoStock);
// ... y al final guardarDocumento(doc, RUTA_XML);
```

**E) Eliminar un producto por id (DOM)**: igual que C con `p.getParentNode().removeChild(p); break;` y guardar.

**F) Contar productos de una categoría / producto más caro (SAX)**: en `case "producto" ->` de `endElement`:
```java
if (categoria.equalsIgnoreCase(categoriaBuscada)) contador++;
if (precio > precioMaximo) { precioMaximo = precio; nombreMasCaro = nombre; }
```

**G) Añadir un campo nuevo a todos los productos** (p. ej. `<marca>`): recorrer con DOM, `anadirHijo(doc, producto, "marca", "Sin marca")` en cada uno y guardar.

## 3.7 Preguntas típicas (T3)

- **¿Por qué DOM para añadir y SAX para la media?** DOM puede modificar y guardar; SAX solo lee, pero es más rápido y gasta menos memoria para un cálculo de una pasada.
- **¿Qué hace `Transformer`?** Convierte el `Document` de memoria (`DOMSource`) en fichero (`StreamResult`).
- **¿Para qué `normalize()`?** Junta nodos de texto partidos y deja el árbol limpio.
- **¿Por qué `(Element) lista.item(i)`?** `item()` devuelve `Node`; `Element` tiene `getAttribute` y `getElementsByTagName`.
- **¿Por qué en SAX se usa un `StringBuilder` en `characters`?** El texto puede llegar en varios trozos.
- **¿Por qué `.replace(',', '.')` al formatear el precio?** En español `%.2f` usa coma, y luego `parseDouble` fallaría.
- **¿Por qué `LinkedHashMap` y no `HashMap`?** Mantiene el orden en que aparecen las categorías.

**Ejecutar**:
```
cd T3/practica3
javac -encoding UTF-8 -d out *.java
java -cp out GestorProductosXML
```

---

# 4. Tema 4 — Bases de datos con JDBC (PostgreSQL)

📁 Código: [T4/practica4/](../T4/practica4/) (Blood Bowl), [T4/practica_guiada/](../T4/practica_guiada/)

## 4.1 La idea en una imagen

```
 Tú escribes en el menú
        │
        ▼
   Main.java  ──────────────►  EntrenadorDAO / JugadorDAO   (aquí está TODO el SQL)
  (menú, Scanner)                       │
                                        ▼
                               JDBC (Connection, PreparedStatement, ResultSet)
                                        │   usa el driver: lib/postgresql-42.7.13.jar
                                        ▼
                                PostgreSQL (base de datos "bloodbowl")
                                   tablas: entrenador, jugador

   config.xml ──► ConfiguracionXML (lo lee con DOM) ──► ConexionBD (abre/cierra la conexión, crea tablas)
```

- **JDBC** = la forma estándar de Java para hablar con una base de datos.
- **Driver** = el `.jar` que sabe hablar con PostgreSQL concretamente.
- **DAO** (Data Access Object) = clase que **guarda todo el SQL de una tabla**. Main nunca escribe SQL; solo llama a `entrenadorDAO.insertar(...)`.
- **Clase modelo** (`Entrenador`, `Jugador`) = **un objeto = una fila** de la tabla.

| Tabla | Clase Java | DAO |
|---|---|---|
| `entrenador (id, nombre, raza, n_partidos)` | `Entrenador` | `EntrenadorDAO` |
| `jugador (id, nombre, posicion, herido, entrenador_id)` | `Jugador` | `JugadorDAO` |

## 4.2 SQL mínimo que tienes que saber

```sql
-- CREAR TABLAS (IF NOT EXISTS = si ya existe, no da error)
CREATE TABLE IF NOT EXISTS entrenador (
    id          SERIAL PRIMARY KEY,        -- SERIAL = número que se autoincrementa solo
    nombre      VARCHAR(100) NOT NULL,     -- NOT NULL = obligatorio
    raza        VARCHAR(50),
    n_partidos  INT DEFAULT 0              -- DEFAULT = valor si no lo das
);

CREATE TABLE IF NOT EXISTS jugador (
    id             SERIAL PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    posicion       VARCHAR(50),
    herido         BOOLEAN DEFAULT FALSE,
    entrenador_id  INT,
    FOREIGN KEY (entrenador_id) REFERENCES entrenador (id) ON DELETE SET NULL
);

-- INSERTAR (el id NO se pone: lo pone SERIAL)
INSERT INTO entrenador (nombre, raza) VALUES ('Griff', 'humano');

-- CONSULTAR
SELECT * FROM entrenador;                                 -- todo
SELECT nombre, raza FROM entrenador WHERE id = 1;         -- filtrar
SELECT * FROM entrenador ORDER BY n_partidos DESC;        -- ordenar (DESC = de mayor a menor)
SELECT * FROM jugador WHERE herido = TRUE;
SELECT * FROM jugador WHERE entrenador_id IS NULL;        -- con NULL se usa IS NULL, no = NULL
SELECT * FROM jugador WHERE nombre ILIKE '%karl%';        -- contiene "karl" (ILIKE = sin mayúsculas)
SELECT COUNT(*) FROM jugador;                             -- cuántos hay
SELECT * FROM entrenador ORDER BY n_partidos DESC LIMIT 3;-- top 3

-- MODIFICAR (¡siempre con WHERE o cambias TODAS las filas!)
UPDATE jugador SET herido = TRUE WHERE id = 3;
UPDATE entrenador SET n_partidos = n_partidos + 1 WHERE id = 1;

-- BORRAR (¡siempre con WHERE!)
DELETE FROM jugador WHERE id = 3;

-- UNIR TABLAS (JOIN): jugadores con el nombre de su entrenador
SELECT j.nombre, j.posicion, e.nombre AS entrenador
FROM jugador j
JOIN entrenador e ON j.entrenador_id = e.id;

-- Contar jugadores de cada entrenador (LEFT JOIN = incluye entrenadores con 0 jugadores)
SELECT e.nombre, COUNT(j.id) AS total
FROM entrenador e
LEFT JOIN jugador j ON j.entrenador_id = e.id
GROUP BY e.nombre;

-- AÑADIR UNA COLUMNA a una tabla que ya existe
ALTER TABLE jugador ADD COLUMN IF NOT EXISTS dorsal INT;
```

### Claves y ON DELETE (pregunta segura)

- **PRIMARY KEY**: identifica cada fila, no se repite (`id`).
- **FOREIGN KEY**: `jugador.entrenador_id` apunta a `entrenador.id`. No puedes poner un `entrenador_id` que no exista (error de violación de clave foránea).
- Qué pasa al borrar el entrenador:

| Opción | Efecto en sus jugadores |
|---|---|
| `ON DELETE SET NULL` ✅ (la tuya) | Siguen existiendo, con `entrenador_id = NULL` |
| `ON DELETE CASCADE` | Se borran también |
| (nada) / `RESTRICT` | No te deja borrar el entrenador mientras tenga jugadores |

- Se crea **primero `entrenador`** (padre) y **luego `jugador`** (hija), porque la FK tiene que apuntar a una tabla que ya existe.

### Comandos de `psql` (terminal de PostgreSQL)

| Comando | Qué hace |
|---|---|
| `psql -U postgres1 -p 5433 bloodbowl` | Entrar (usuario, puerto, base de datos) |
| `\l` | Listar bases de datos |
| `\c bloodbowl` | Cambiar a esa base de datos |
| `\dt` | Listar tablas |
| `\d jugador` | Ver columnas de una tabla |
| `\du` | Listar usuarios |
| `\q` | Salir |
| `CREATE DATABASE bloodbowl;` | Crear la base de datos |

> En tu equipo: puerto **5433**, usuario **postgres1** (ver [T4/practica_guiada/readme.md](../T4/practica_guiada/readme.md)). En el ordenador del profe puede ser 5432 y `postgres`: solo cambias [config.xml](../T4/practica4/config.xml), **no el código** (para eso se externaliza).

## 4.3 JDBC en 5 pasos (lo que hace cualquier método DAO)

```java
// 1. Conexión (se abre UNA vez al principio, en ConexionBD.conectar())
Connection conexion = DriverManager.getConnection(url, usuario, password);

// 2. Preparar la sentencia con ? donde van los datos
PreparedStatement st = conexion.prepareStatement("SELECT * FROM jugador WHERE entrenador_id = ?");

// 3. Rellenar los ? (empiezan en 1, no en 0)
st.setInt(1, 5);

// 4. Ejecutar
ResultSet rs = st.executeQuery();      // SELECT → devuelve filas
// int filas = st.executeUpdate();     // INSERT/UPDATE/DELETE/CREATE → devuelve nº de filas cambiadas

// 5. Recorrer resultados y cerrar
while (rs.next()) {                    // next() avanza a la siguiente fila; false cuando no hay más
    String nombre = rs.getString("nombre");
}
st.close();
```

### Resumen JDBC

| Necesito… | Uso |
|---|---|
| Ejecutar un **SELECT** | `executeQuery()` → `ResultSet` |
| Ejecutar **INSERT / UPDATE / DELETE / CREATE** | `executeUpdate()` → `int` (filas afectadas) |
| Saber si el id existía al borrar/modificar | `return filas > 0;` |
| Rellenar `?` | `setString(n, ..)`, `setInt`, `setBoolean`, `setDouble`, `setNull(n, Types.INTEGER)` |
| Leer columna | `rs.getString("col")`, `getInt`, `getBoolean`, `getDouble` |
| Leer un INT que puede ser NULL | `(Integer) rs.getObject("entrenador_id")` (getInt devolvería 0) |
| Leer una sola fila | `if (rs.next()) { ... }` en vez de `while` |
| Contar (`COUNT(*)`) | `rs.next(); int n = rs.getInt(1);` |
| Info de la BD (práctica guiada) | `conexion.getMetaData()` → `getDatabaseProductName()`, `getTables(...)` |

### Statement vs PreparedStatement (pregunta segura)

| `Statement` | `PreparedStatement` ✅ |
|---|---|
| SQL fijo, sin parámetros | SQL con `?` |
| Si concatenas datos del usuario → **inyección SQL** | Los `?` se escapan solos → **seguro** |
| Lo usas en `crearTablas()` (no hay datos del usuario) | Lo usas en todos los DAO |

Ejemplo de inyección: si haces `"DELETE FROM jugador WHERE nombre = '" + nombre + "'"` y el usuario escribe `x' OR '1'='1`, se borran **todos**.

## 4.4 Tu práctica, fichero a fichero (orden en que se ejecuta)

1. **[config.xml](../T4/practica4/config.xml)** → driver, url, user, password.
2. **[ConfiguracionXML.java](../T4/practica4/ConfiguracionXML.java)** → un bloque `static { }` (se ejecuta solo una vez, la primera vez que se usa la clase) lee el XML **con DOM** (lo del Tema 3): `getElementsByTagName("url").item(0).getTextContent()`.
3. **[ConexionBD.java](../T4/practica4/ConexionBD.java)**
   - `conectar()` → `Class.forName(driver)` carga el driver y `DriverManager.getConnection(...)` abre la conexión.
   - `crearTablas()` → dos `CREATE TABLE IF NOT EXISTS` con `Statement`.
   - `cerrar()` → `conexion.close()` si está abierta.
4. **[Entrenador.java](../T4/practica4/Entrenador.java) / [Jugador.java](../T4/practica4/Jugador.java)** → dos constructores: uno **sin id** (para crear nuevos; el id lo pone SERIAL) y otro **completo** (para lo que se lee de la BD). `entrenadorId` es `Integer` porque puede ser NULL.
5. **[EntrenadorDAO.java](../T4/practica4/EntrenadorDAO.java) / [JugadorDAO.java](../T4/practica4/JugadorDAO.java)** → reciben la `Connection` en el constructor; un método por operación.
6. **[Main.java](../T4/practica4/Main.java)** → conecta, crea tablas, crea los DAO, muestra el menú; en el `finally` cierra la conexión **siempre**.

| Opción del menú | Método de Main | Método DAO | SQL |
|---|---|---|---|
| 1. Añadir | `anadir()` | `insertar(...)` | `INSERT INTO ... VALUES (?, ?, ?)` |
| 2. Eliminar | `eliminar()` | `eliminar(id)` | `DELETE FROM ... WHERE id = ?` |
| 3. Listar entrenadores | `listarEntrenadores()` | `listarTodos()` | `SELECT * FROM entrenador ORDER BY id` |
| 4. Jugadores de un entrenador | `listarJugadoresDeEntrenador()` | `listarPorEntrenador(id)` | `SELECT * FROM jugador WHERE entrenador_id = ?` |
| 5. Lesionar | `lesionarJugador()` | `lesionar(id)` | `UPDATE jugador SET herido = TRUE WHERE id = ?` |
| 6. Jugar partido | `jugarPartido()` | `existe(id)` + `sumarPartido(id)` | `UPDATE entrenador SET n_partidos = n_partidos + 1 WHERE id = ?` |

## 4.5 ⭐ RECETA: añadir cualquier funcionalidad nueva (4 pasos)

> Memoriza esto. Cualquier cosa que te pidan en directo se hace así.

1. **Escribe el SQL y pruébalo en DBeaver** con un valor fijo (`WHERE id = 1`).
2. **Copia un método parecido del DAO** y cambia: el SQL (pon `?` en los valores), los `setXxx`, y lo que devuelve.
   - ¿Modifica algo? → copia `lesionar` (devuelve `boolean`).
   - ¿Devuelve una lista? → copia `listarPorEntrenador` (devuelve `ArrayList`).
   - ¿Devuelve uno solo? → usa `if (rs.next())` y devuelve el objeto o `null`.
3. **En `Main.mostrarMenu()`** añade la línea: `System.out.println("7. Curar a un jugador");`
4. **En el `switch`** añade `case 7: curarJugador(); break;` y escribe el método en Main (pedir datos con `leerEntero`/`leerTexto`, llamar al DAO, mostrar el resultado).

**Compila y ejecuta** (desde `T4/practica4`):
```
javac -encoding UTF-8 -d out *.java
java -cp "out;lib/postgresql-42.7.13.jar" Main
```

## 4.6 Ejemplos resueltos (los más probables)

### Ejemplo 1 — Curar a un jugador (UPDATE) — el más fácil

**JugadorDAO** (copia de `lesionar` cambiando TRUE por FALSE):
```java
// UPDATE: el jugador deja de estar herido
public boolean curar(int id) {
    String sql = "UPDATE jugador SET herido = FALSE WHERE id = ?";
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, id);
        int filas = statement.executeUpdate();
        statement.close();
        return filas > 0;
    } catch (SQLException e) {
        System.out.println("Error al curar al jugador: " + e.getMessage());
        return false;
    }
}
```

**Main** (`mostrarMenu` + `switch` + método):
```java
System.out.println("7. Curar a un jugador");
...
case 7: curarJugador(); break;
...
private static void curarJugador() {
    int id = leerEntero("Id del jugador a curar: ");
    if (jugadorDAO.curar(id)) {
        System.out.println("El jugador " + id + " está curado.");
    } else {
        System.out.println("No existe ningún jugador con ese id.");
    }
}
```

### Ejemplo 2 — Listar TODOS los jugadores (con o sin entrenador)

El problema: `entrenador_id` puede ser NULL → no uses `getInt` (daría 0), usa `getObject`.

```java
// READ: todos los jugadores
public ArrayList<Jugador> listarTodos() {
    String sql = "SELECT * FROM jugador ORDER BY id";
    ArrayList<Jugador> jugadores = new ArrayList<>();
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        while (resultado.next()) {
            jugadores.add(new Jugador(
                    resultado.getInt("id"),
                    resultado.getString("nombre"),
                    resultado.getString("posicion"),
                    resultado.getBoolean("herido"),
                    (Integer) resultado.getObject("entrenador_id")));   // puede ser null
        }
        statement.close();
    } catch (SQLException e) {
        System.out.println("Error al listar los jugadores: " + e.getMessage());
    }
    return jugadores;
}
```
Main:
```java
private static void listarTodosLosJugadores() {
    for (Jugador jugador : jugadorDAO.listarTodos()) {
        System.out.println(jugador + " | Entrenador: "
                + (jugador.getEntrenadorId() == null ? "SIN ENTRENADOR" : jugador.getEntrenadorId()));
    }
}
```

### Ejemplo 3 — Jugadores sin entrenador (prueba de ON DELETE SET NULL)

Igual que el ejemplo 2 cambiando el SQL:
```java
String sql = "SELECT * FROM jugador WHERE entrenador_id IS NULL ORDER BY id";
```
Perfecto para **demostrar** en la entrevista: borras un entrenador (opción 2) → listas esto → salen sus jugadores.

### Ejemplo 4 — Listar jugadores heridos

```java
String sql = "SELECT * FROM jugador WHERE herido = TRUE ORDER BY id";
```
(Resto igual que el ejemplo 2.)

### Ejemplo 5 — Cambiar de entrenador a un jugador (fichaje)

**JugadorDAO**:
```java
// UPDATE: cambia el entrenador de un jugador
public boolean cambiarEntrenador(int jugadorId, int nuevoEntrenadorId) {
    String sql = "UPDATE jugador SET entrenador_id = ? WHERE id = ?";
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, nuevoEntrenadorId);   // ¡ojo al orden de los ?!
        statement.setInt(2, jugadorId);
        int filas = statement.executeUpdate();
        statement.close();
        return filas > 0;
    } catch (SQLException e) {
        System.out.println("Error al cambiar de entrenador: " + e.getMessage());
        return false;
    }
}
```
**Main**:
```java
private static void ficharJugador() {
    int jugadorId = leerEntero("Id del jugador: ");
    listarEntrenadores();
    int entrenadorId = leerEntero("Id del nuevo entrenador: ");

    if (!entrenadorDAO.existe(entrenadorId)) {          // si no, la FK da error
        System.out.println("No existe ese entrenador.");
    } else if (jugadorDAO.cambiarEntrenador(jugadorId, entrenadorId)) {
        System.out.println("Fichaje realizado.");
    } else {
        System.out.println("No existe ese jugador.");
    }
}
```

### Ejemplo 6 — Modificar los datos de un entrenador

**EntrenadorDAO**:
```java
public boolean modificar(int id, String nombre, String raza) {
    String sql = "UPDATE entrenador SET nombre = ?, raza = ? WHERE id = ?";
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setString(1, nombre);
        statement.setString(2, raza);
        statement.setInt(3, id);
        int filas = statement.executeUpdate();
        statement.close();
        return filas > 0;
    } catch (SQLException e) {
        System.out.println("Error al modificar el entrenador: " + e.getMessage());
        return false;
    }
}
```
**Main**: `leerEntero("Id: ")`, `leerTexto("Nuevo nombre: ")`, `leerTexto("Nueva raza: ")` → `entrenadorDAO.modificar(...)`.

### Ejemplo 7 — Buscar UN entrenador por id (devuelve objeto o null)

```java
public Entrenador buscarPorId(int id) {
    String sql = "SELECT * FROM entrenador WHERE id = ?";
    Entrenador entrenador = null;
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, id);
        ResultSet resultado = statement.executeQuery();
        if (resultado.next()) {                          // if, no while: solo hay una
            entrenador = new Entrenador(
                    resultado.getInt("id"),
                    resultado.getString("nombre"),
                    resultado.getString("raza"),
                    resultado.getInt("n_partidos"));
        }
        statement.close();
    } catch (SQLException e) {
        System.out.println("Error al buscar el entrenador: " + e.getMessage());
    }
    return entrenador;
}
```
Main: `Entrenador e = entrenadorDAO.buscarPorId(id); System.out.println(e == null ? "No existe" : e);`

### Ejemplo 8 — Buscar jugadores por nombre (texto parcial)

```java
String sql = "SELECT * FROM jugador WHERE nombre ILIKE ? ORDER BY id";
...
statement.setString(1, "%" + texto + "%");   // los % van en el VALOR, no en el SQL
```

### Ejemplo 9 — Ranking de entrenadores por partidos

En `EntrenadorDAO`, copia `listarTodos()` y cambia el SQL:
```java
String sql = "SELECT * FROM entrenador ORDER BY n_partidos DESC";
// top 3:  ... ORDER BY n_partidos DESC LIMIT 3
```

### Ejemplo 10 — Contar jugadores de un entrenador (COUNT)

```java
public int contarJugadores(int entrenadorId) {
    String sql = "SELECT COUNT(*) FROM jugador WHERE entrenador_id = ?";
    int total = 0;
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, entrenadorId);
        ResultSet resultado = statement.executeQuery();
        if (resultado.next()) {
            total = resultado.getInt(1);   // columna 1 (no tiene nombre)
        }
        statement.close();
    } catch (SQLException e) {
        System.out.println("Error al contar: " + e.getMessage());
    }
    return total;
}
```
Variante: mostrar el nº de jugadores en `listarEntrenadores()` → `System.out.println(entrenador + " | Jugadores: " + jugadorDAO.contarJugadores(entrenador.getId()));`

### Ejemplo 11 — Jugadores con el NOMBRE de su entrenador (JOIN)

Como el resultado mezcla dos tablas, lo más sencillo es imprimir directamente desde el DAO (o devolver `ArrayList<String>`):
```java
public ArrayList<String> listarConEntrenador() {
    String sql = "SELECT j.id, j.nombre, j.posicion, e.nombre AS entrenador "
               + "FROM jugador j LEFT JOIN entrenador e ON j.entrenador_id = e.id ORDER BY j.id";
    ArrayList<String> lineas = new ArrayList<>();
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        while (resultado.next()) {
            String entrenador = resultado.getString("entrenador");   // null si no tiene
            lineas.add("[" + resultado.getInt("id") + "] " + resultado.getString("nombre")
                    + " (" + resultado.getString("posicion") + ") → "
                    + (entrenador == null ? "sin entrenador" : entrenador));
        }
        statement.close();
    } catch (SQLException e) {
        System.out.println("Error: " + e.getMessage());
    }
    return lineas;
}
```

### Ejemplo 12 — Añadir una COLUMNA nueva (p. ej. `dorsal` en jugador) — el más largo

Hay que tocar **4 sitios**. Ve en este orden:

1. **SQL / tablas** — en [ConexionBD.java](../T4/practica4/ConexionBD.java):
   - En el `CREATE TABLE jugador` añade `+ " dorsal INT,"` (para BDs nuevas).
   - Como tu tabla **ya existe**, `IF NOT EXISTS` no la cambia → añade también al final de `crearTablas()`:
     ```java
     statement.executeUpdate("ALTER TABLE jugador ADD COLUMN IF NOT EXISTS dorsal INT");
     ```
2. **Clase `Jugador`** → atributo `private int dorsal;`, añadirlo a los **dos constructores**, getter/setter y al `toString()`.
3. **`JugadorDAO`**:
   - `insertar`: `"INSERT INTO jugador (nombre, posicion, herido, entrenador_id, dorsal) VALUES (?, ?, ?, ?, ?)"` + `statement.setInt(5, jugador.getDorsal());`
   - Lecturas (`listarPorEntrenador`, etc.): añadir `resultado.getInt("dorsal")` al constructor.
4. **`Main.anadir()`** → `int dorsal = leerEntero("Dorsal: ");` y pasarlo al `new Jugador(...)`.

Si te sale `Column index out of range` → tienes más `setXxx` que `?` (o al revés). Cuenta los `?`.

### Ejemplo 13 — Jugar partido con TRANSACCIÓN (nivel extra)

Si falla el segundo UPDATE, el primero no debería quedarse hecho. Con una transacción: o se hacen los dos, o ninguno.
```java
private static void jugarPartido() {
    ...
    Connection conexion = ConexionBD.getConexion();   // añade un getter en ConexionBD: return conexion;
    try {
        conexion.setAutoCommit(false);    // a partir de aquí nada se guarda hasta commit()
        // sumarPartido captura sus propios errores y devuelve false → lo convertimos en excepción
        if (!entrenadorDAO.sumarPartido(local) || !entrenadorDAO.sumarPartido(visitante)) {
            throw new SQLException("No se pudo sumar el partido");
        }
        conexion.commit();                // se guardan los dos
        System.out.println("Partido jugado.");
    } catch (SQLException e) {
        try { conexion.rollback(); } catch (SQLException ex) { }   // se deshace todo
        System.out.println("Error, partido anulado.");
    } finally {
        try { conexion.setAutoCommit(true); } catch (SQLException ex) { }
    }
}
```
(Por defecto JDBC está en *autocommit*: cada sentencia se guarda sola al ejecutarse.)

### Ejemplo 14 — Añadir un campo al config.xml (p. ej. el nombre de la app)

1. `config.xml`: `<app>Liga Blood Bowl</app>`
2. `ConfiguracionXML`: `private static String app;` → en el `static {}`: `app = leerEtiqueta(documento, "app");` → `public static String getApp() { return app; }`
3. `Main.mostrarMenu()`: `System.out.println("===== " + ConfiguracionXML.getApp() + " =====");`

## 4.7 Errores típicos y cómo arreglarlos

| Error | Causa | Solución |
|---|---|---|
| `ClassNotFoundException: org.postgresql.Driver` / `No suitable driver found` | El `.jar` no está en el classpath | Ejecuta con `-cp "out;lib/postgresql-42.7.13.jar"` |
| `Connection refused` | PostgreSQL apagado o puerto mal | Arranca el servicio / revisa el puerto (5432 vs 5433) en `config.xml` |
| `password authentication failed` | Usuario/contraseña mal | Corrige `config.xml` |
| `database "bloodbowl" does not exist` | No has creado la BD | `CREATE DATABASE bloodbowl;` |
| `Error al leer el fichero config.xml` / `NullPointerException` en la URL | Ejecutas desde otra carpeta (ruta relativa) | Ejecuta desde `T4/practica4` |
| `relation "jugador" does not exist` | Tabla no creada / BD equivocada | Revisa la URL y que se llame a `crearTablas()` |
| `violates foreign key constraint` | `entrenador_id` que no existe | Comprobar antes con `entrenadorDAO.existe(id)` |
| `Column index out of range` / `No value specified for parameter 2` | Nº de `?` ≠ nº de `setXxx` | Cuéntalos; empiezan en 1 |
| `column "xxx" does not exist` | Nombre de columna mal escrito en SQL o en `getString("xxx")` | Compara con `\d jugador` |
| Un INT nulo sale como `0` | Usaste `getInt` | `(Integer) rs.getObject("col")` |
| Tildes rotas al compilar | Codificación | `javac -encoding UTF-8 ...` |

## 4.8 Preguntas de entrevista (con respuesta corta)

1. **¿Qué es JDBC?** La API de Java para conectarse a bases de datos relacionales y ejecutar SQL.
2. **¿Qué es el driver y para qué el `.jar`?** La implementación de JDBC para PostgreSQL; sin él Java no sabe hablar con ese gestor.
3. **¿Qué hace `Class.forName(...)`?** Carga la clase del driver en memoria (en versiones nuevas es opcional, pero el enunciado lo pide).
4. **¿Formato de la URL?** `jdbc:postgresql://servidor:puerto/basededatos`.
5. **¿Por qué externalizar la conexión en `config.xml`?** Para cambiar servidor/usuario/contraseña sin tocar ni recompilar el código.
6. **¿Cómo lees el `config.xml`?** Con DOM (`DocumentBuilder`, `getElementsByTagName`), en un bloque `static` que se ejecuta una sola vez.
7. **¿Dónde cierras la conexión y por qué en el `finally`?** En `Main`, en el `finally`, para que se cierre aunque haya un error.
8. **¿Qué es un DAO y qué ventaja tiene?** Una clase que encapsula el SQL de una tabla. Si cambia la BD, solo tocas el DAO; Main no sabe nada de SQL.
9. **¿`executeQuery` o `executeUpdate`?** Query para SELECT (devuelve `ResultSet`); Update para INSERT/UPDATE/DELETE/CREATE (devuelve nº de filas).
10. **¿Por qué `PreparedStatement`?** Evita la inyección SQL y es más cómodo con parámetros.
11. **¿Qué hace `rs.next()`?** Avanza a la siguiente fila y devuelve `false` cuando no quedan.
12. **¿Qué hace `IF NOT EXISTS`?** Crea la tabla solo si no existe; así se puede ejecutar en cada arranque sin error.
13. **¿Qué es `SERIAL`?** Un entero autoincremental; por eso el id no se pone en el INSERT.
14. **¿Qué pasa con los jugadores al borrar su entrenador?** Por `ON DELETE SET NULL`, se quedan con `entrenador_id = NULL`. Con `CASCADE` se borrarían.
15. **¿Por qué `Integer` y no `int` en `entrenadorId`?** Porque puede ser `NULL` y un `int` no puede ser null.
16. **¿Por qué los métodos eliminar/lesionar devuelven `boolean`?** `executeUpdate` devuelve las filas afectadas; si es 0, el id no existía y el menú lo avisa.
17. **¿Por qué dos constructores en `Entrenador`?** Uno sin id para crear nuevos (lo pone la BD) y otro completo para lo que se lee de la BD.
18. **¿Por qué se crea antes `entrenador` que `jugador`?** La FK de jugador apunta a entrenador, que tiene que existir.
19. **¿Qué es una transacción?** Un grupo de sentencias que se guardan todas (`commit`) o ninguna (`rollback`).
20. **¿Para qué sirve `getMetaData()` (práctica guiada)?** Para obtener información *sobre* la BD: gestor, versión, driver, tablas…

## 4.9 Práctica guiada (resumen)

- [ConexionPostgres.java](../T4/practica_guiada/conexion-jdbc/src/main/java/ConexionPostgres.java): abre la conexión con try-with-resources y dice si funciona.
- [InfoBaseDatos.java](../T4/practica_guiada/conexion-jdbc/src/main/java/InfoBaseDatos.java): `DatabaseMetaData` → nombre/versión del gestor, driver y lista de tablas con `getTables(null, "public", "%", new String[]{"TABLE"})`.
- Usa **Maven**: el driver se pone como dependencia en [pom.xml](../T4/practica_guiada/conexion-jdbc/pom.xml) y se descarga solo. En la práctica 4 se usa el `.jar` a mano en `lib/`.

| Driver a mano (práctica 4) | Maven (práctica guiada) |
|---|---|
| Copias el `.jar` en `lib/` y lo pasas con `-cp` | Lo declaras en `pom.xml` y Maven lo descarga |

---

# 5. Resumen final de todo

| Tema | Qué guarda | Clases clave | Leer | Escribir/modificar |
|---|---|---|---|---|
| T1 | Ficheros y carpetas | `File`, `FileReader/Writer`, `BufferedReader/Writer`, `RandomAccessFile` | `readLine()` hasta `null` | `write` + `close`, `true` = añadir |
| T2 | Flujos especiales | `PushbackReader`, `Piped*`, `StreamTokenizer`, `LineNumberReader`, `Data*Stream` | `read`, `nextToken`, `readInt` | `unread`, `write`, `writeInt` |
| T3 | XML | DOM (`Document`, `Element`, `NodeList`), SAX (`DefaultHandler`), XPath | `getElementsByTagName`, eventos SAX | `createElement`, `appendChild`, `removeChild`, `Transformer` |
| T4 | Base de datos | `Connection`, `PreparedStatement`, `ResultSet`, DAO | `executeQuery` + `while (rs.next())` | `executeUpdate` |

**Bucle de lectura en cada tema** (mismo patrón, distinto "fin"):
```java
while ((linea = br.readLine()) != null)            // T1: null = fin
while ((c = fis.read()) != -1)                     // T1: -1 = fin
while (st.nextToken() != StreamTokenizer.TT_EOF)   // T2: TT_EOF = fin
for (int i = 0; i < lista.getLength(); i++)        // T3 DOM
while (rs.next())                                  // T4: false = no hay más filas
```

**Cómo ejecutar cada tema**

| Tema | Desde | Comando |
|---|---|---|
| T1 | raíz del repo | `java T1/ejercicios/ejercicio9.java` |
| T2 | raíz del repo | `java T2/Ejercicio1Pushback.java` |
| T3 | `T3/practica3` | `javac -encoding UTF-8 -d out *.java` → `java -cp out GestorProductosXML` |
| T4 | `T4/practica4` | `javac -encoding UTF-8 -d out *.java` → `java -cp "out;lib/postgresql-42.7.13.jar" Main` |

(En Linux/Mac el separador del classpath es `:` en vez de `;`.)

**Checklist antes de la entrevista del T4**
- [ ] PostgreSQL arrancado y `bloodbowl` creada.
- [ ] `config.xml` con el puerto/usuario correctos.
- [ ] Sé explicar el recorrido: `config.xml` → `ConfiguracionXML` → `ConexionBD` → DAO → `Main`.
- [ ] Sé añadir una opción nueva con la receta de 4 pasos (prueba a hacer el **Ejemplo 1** sin mirar).
- [ ] Sé demostrar `ON DELETE SET NULL` (borrar entrenador → mirar sus jugadores en DBeaver).
- [ ] Sé la diferencia `executeQuery` / `executeUpdate` y `Statement` / `PreparedStatement`.
