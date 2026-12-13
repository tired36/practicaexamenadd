# ✍️ Práctica para el examen

> ⭐ **[ESTUDIO_DEFINITIVO.md](ESTUDIO_DEFINITIVO.md)** → T3 (XML: DOM y SAX, con mi examen) + T4 (JDBC: Gremio y Blood Bowl) en un solo sitio, con supuestos de examen resueltos. **Empieza por aquí.**

> ✅ **Todo resuelto para repasar antes del examen.** Las líneas que antes eran `// ESCRIBE:` ahora son
> **código real que compila y funciona**, y todas las explicaciones siguen en los comentarios.
> En los ejercicios ★★/★★★ las **pistas siguen arriba** (para estudiar el porqué) y la solución está abajo.
> Las versiones "en blanco" para volver a practicar siguen en el historial de git
> (por ejemplo, `git show 33b30e2:practica_examen/T3_xml/Ej04_DOM_Eliminar.java`).

Cada fichero `.java` está lleno de **comentarios de profesor** que explican, paso a paso,
**qué hace cada línea** y **por qué**. Para estudiar: lee la explicación, tapa el código e intenta escribirlo tú.

## Cómo funciona cada fichero

```java
// ─── PASO 3 · Crear la carpeta en el disco ─────────────────────
// new File(...) NO crea nada: solo apunta a una ruta.
// Para crearla de verdad usamos mkdirs() (con s), que además crea
// las carpetas padre si faltan.
//
// ESCRIBE: boolean creada = carpeta.mkdirs();
                                         ← aquí escribes tú esa línea
```

- Las líneas que empiezan por **`// ESCRIBE:`** son el código que tienes que escribir.
- Todo lo demás es la explicación: **léela antes de escribir**, que es donde está el "porqué".
- Escribe la línea **debajo**, en el hueco en blanco, respetando la sangría.
- Al acabar, ejecútalo y comprueba que sale lo que dice el apartado **SALIDA ESPERADA**.

## Los 3 niveles (para ir apretando)

| Nivel | Qué tienes | Cómo hacerlo |
|---|---|---|
| ★☆☆ **Guiado** | Cada línea de código escrita en comentario + explicación | Lee, entiende y escríbela. |
| ★★☆ **Pistas** | Solo te digo qué hacer y qué métodos usar. La solución está **abajo del todo** | Intenta hacerlo sin bajar. Si te atascas, mira **solo** el paso que te falta. |
| ★★★ **Examen** | Solo el enunciado, como en el examen. Solución abajo del todo | Ponte un tiempo (30-45 min) y hazlo sin mirar nada. Luego corrige con la solución. |

👉 **Truco para que se te quede**: cuando termines un ★☆☆, bórralo y vuelve a hacerlo al día siguiente
**sin mirar los `// ESCRIBE:`**, solo leyendo las explicaciones.

## Orden recomendado

| Carpeta | Tema | Ejercicios | Apuntes de estudio |
|---|---|---|---|
| [00_java_base](00_java_base/) | Menú, Scanner, clases, ArrayList | 3 | [APUNTES](00_java_base/APUNTES.md) |
| [T1_ficheros](T1_ficheros/) | File, carpetas, leer/escribir texto, CSV, modificar líneas, RandomAccessFile | 7 | [APUNTES](T1_ficheros/APUNTES.md) |
| [T2_flujos](T2_flujos/) | DataInput/Output, PushbackReader, StreamTokenizer, LineNumberReader, Piped | 6 | [APUNTES](T2_flujos/APUNTES.md) |
| [T3_xml](T3_xml/) | DOM (leer, añadir, modificar, borrar), SAX, XPath | 8 | [APUNTES](T3_xml/APUNTES.md) ⭐ |
| [T4_jdbc](T4_jdbc/) | Conexión, CREATE, INSERT, SELECT, UPDATE/DELETE, DAO, JOIN, transacciones, config.xml | 10 | [APUNTES](T4_jdbc/APUNTES.md) |

> 📚 Cada carpeta tiene un **`APUNTES.md`** de estudio: qué hay en la carpeta, los métodos que ya tengo y cómo
> reutilizarlos, recetas para modificar el código ("si te piden X, haz Y"), errores típicos y consejos.
> Las carpetas de [dificiles](dificiles/) también tienen el suyo.

## Cómo ejecutar (siempre desde la carpeta raíz del repo)

```
java practica_examen/T1_ficheros/Ej01_CarpetasYFicheros.java
```

Las rutas de los ficheros dentro de los ejercicios empiezan por `practica_examen/...`
porque se calculan **desde donde ejecutas** (la raíz del repo).

> En la "SALIDA ESPERADA", los decimales con `printf`/`String.format` pueden salir con **coma o punto**
> según el idioma de tu Java (`6,40` o `6.40`). Las dos cosas están bien.

**Tema 4** necesita el driver de PostgreSQL en el classpath:

```
java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/T4_jdbc/Ej01_Conexion.java
```

Antes, crea la base de datos `academia` y ejecuta [T4_jdbc/academia.sql](T4_jdbc/academia.sql) en DBeaver
(está explicado en el propio fichero). Cambia usuario/contraseña/puerto si los tuyos son otros.

**Tema 3**: los ejercicios de DOM **modifican** `productos.xml`. Si lo destrozas, cópialo de nuevo desde
`productos_original.xml` (ese no lo toca nadie).

## 💡 Apuntes: tus propios métodos auxiliares (buena práctica)

Si una línea larga se repite varias veces, métela en **un método tuyo** y cambia por un parámetro
lo único que varía. Se llama **DRY** (*Don't Repeat Yourself*).

```java
// SIN método auxiliar: la misma cadena 4 veces
driver   = doc.getElementsByTagName("driver").item(0).getTextContent().trim();
url      = doc.getElementsByTagName("url").item(0).getTextContent().trim();
usuario  = doc.getElementsByTagName("user").item(0).getTextContent().trim();
password = doc.getElementsByTagName("password").item(0).getTextContent().trim();

// CON método auxiliar: lo escribo una vez...
private static String leerEtiqueta(Document doc, String etiqueta) {
    return doc.getElementsByTagName(etiqueta).item(0).getTextContent().trim();
}
// ...y lo uso cuantas veces quiera
driver = leerEtiqueta(doc, "driver");
url    = leerEtiqueta(doc, "url");
```

- **El nombre me lo invento yo.** `leerEtiqueta` no es de Java: podría ser `leerPepepe` y funcionaría igual.
  Lo que sí es de Java es lo de dentro (`getElementsByTagName`, `item`, `getTextContent`, `trim`).
- **El nombre tiene que coincidir** donde lo creo y donde lo llamo; si no, `cannot find symbol`.
- **Pon nombres que digan qué hace**: verbo + camelCase (`leerEtiqueta`, `obtenerTexto`, `calcularMedia`).
  `leerPepepe` compila, pero queda fatal: nadie entiende qué hace.
- Va **dentro de la clase**, pero **fuera de otros métodos**.
- Si lo llamas desde algo `static` (el `main`, un bloque `static { }`...), el auxiliar también tiene que ser **`static`**.
- "Etiqueta" solo es *tag* en español: `<url>`, `<user>`... (`getElementsByTagName` = "dame elementos por nombre de etiqueta").
- Ejemplos que ya tienes: `obtenerTexto(...)` en [T3_xml/Ej01_DOM_Leer.java](T3_xml/Ej01_DOM_Leer.java)
  y `leer(...)` en [T4_jdbc/Ej09_ConfigXML.java](T4_jdbc/Ej09_ConfigXML.java).

## 💡 Apuntes: `static` (la palabra significa DOS cosas)

| Dónde aparece | Qué significa | Ejemplo |
|---|---|---|
| En una **variable** o un **método** | **De la CLASE, no de un objeto.** Hay **una sola copia** para todo el programa y se usa **sin `new`** | `private static String url;`<br>`ConfiguracionXML.getUrl()` |
| Como **bloque** `static { ... }` | **Código que se ejecuta SOLO, UNA vez**, la primera vez que alguien usa la clase (no al arrancar el programa) | Leer `config.xml` y rellenar las variables |

- ❌ `static` **NO** significa "no se puede cambiar". Eso es **`final`**.
- El bloque static rellena las variables **él mismo** (`url = ...;`): **no hacen falta setters**, porque está dentro de la clase.
- Los getters solo hacen `return url;`: **no leen el fichero**. Por eso `config.xml` se lee **una sola vez**,
  aunque llames a los getters 100 veces.
- Analogía: el bloque static es el **primer día de trabajo** (lees el manual y lo apuntas en una libreta);
  los getters son **mirar la libreta** después.

### Errores típicos con `static`

| Error | Por qué pasa | Arreglo |
|---|---|---|
| `non-static method ... cannot be referenced from a static context` | Desde algo `static` (`main`, bloque `static`) llamas a un método **sin** `static` | Pon `static` al método auxiliar |
| `url` / `driver` valen `null` y la conexión peta | El bloque static **no encontró** `config.xml` (ruta relativa: busca desde **donde ejecutas**) y el `catch` se lo tragó | Ejecuta desde la carpeta donde está `config.xml`. Mira si salió "Error al leer el fichero config.xml" |

### ¿Por qué entenderlo, si la estructura es casi siempre igual?

Porque **saberse la estructura te da el código, pero entenderla te saca de los errores.** Por ejemplo:

- Si sale `non-static method leerEtiqueta(...) cannot be referenced from a static context`:
  *"lo llamo desde el bloque static → el método tiene que ser static"*. Arreglado en 5 segundos.
- Si el programa arranca pero peta con `The url cannot be null`:
  *"url es null → el bloque static no rellenó las variables → no encontró `config.xml` →
  lo estoy ejecutando desde otra carpeta"*.

Sin entender qué hace cada parte, estos errores no se saben leer.

## Las clases "de apoyo" van dentro

Para que cada ejercicio sea un solo fichero, las clases como `Alumno` o el `Handler` de SAX
se escriben **dentro** de la clase principal como `static class Alumno { ... }`.
En el examen irían en su propio fichero `Alumno.java` (y sin `static`), pero el código de dentro es **idéntico**.
