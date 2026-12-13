# 📚 Apuntes de estudio · Tema 1: Ficheros

> Material **para estudiar y entender**. Intenta primero los ejercicios; usa esto para repasar.

---

## 1. Qué hay en esta carpeta

| Ejercicio | Qué practicas |
|---|---|
| [Ej01_CarpetasYFicheros](Ej01_CarpetasYFicheros.java) | `File`: crear carpetas y ficheros, listar, renombrar, borrar |
| [Ej02_EscribirYLeerTexto](Ej02_EscribirYLeerTexto.java) | Escribir y leer texto línea a línea |
| [Ej03_FicheroCSV](Ej03_FicheroCSV.java) | Guardar objetos como líneas `Ana,20,8.5` y volver a leerlos |
| [Ej04_ModificarYBorrarLinea](Ej04_ModificarYBorrarLinea.java) | Cambiar o borrar **una** línea (con fichero temporal) |
| [Ej05_RandomAccess](Ej05_RandomAccess.java) | Saltar a una posición y leer/escribir ahí |
| [Ej06_Recursividad](Ej06_Recursividad.java) | Recorrer carpetas con subcarpetas |
| [Ej07_ExamenAgenda](Ej07_ExamenAgenda.java) | Simulacro completo |

Se ejecutan **desde la raíz del repo**: `java practica_examen/T1_ficheros/EjXX.java`. Por eso las rutas empiezan por `practica_examen/...`.

---

## 2. `File`: una ruta, no un fichero

`new File("ruta")` **no crea nada**: solo apunta a una ruta. Para crear o comprobar hay que llamar a sus métodos.

| Quiero... | Método | Devuelve |
|---|---|---|
| ¿Existe? | `f.exists()` | `boolean` |
| ¿Es carpeta / fichero? | `f.isDirectory()` / `f.isFile()` | `boolean` |
| Crear carpeta (y las de antes si faltan) | `f.mkdirs()` | `boolean` |
| Crear fichero vacío | `f.createNewFile()` | `boolean` (lanza `IOException`) |
| Lo que hay dentro de una carpeta | `f.listFiles()` | `File[]` (**`null`** si no es carpeta) |
| Nombre / ruta | `f.getName()` / `f.getPath()` | `String` |
| Tamaño | `f.length()` | `long` (bytes) |
| Renombrar o mover | `f.renameTo(new File("otra"))` | `boolean` |
| Borrar | `f.delete()` | `boolean` (una carpeta **solo si está vacía**) |
| Un fichero dentro de una carpeta | `new File(carpeta, "nombre.txt")` | `File` |

---

## 3. Plantillas

### Escribir texto
```java
try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero, true))) {   // true = AÑADIR al final
    bw.write("una línea");                                                       // false/sin nada = BORRA y empieza
    bw.newLine();
} catch (IOException e) {
    System.out.println("Error al escribir: " + e.getMessage());
}
```
El `try ( ... )` (**try-with-resources**) cierra el fichero solo, aunque haya error. Si no se cierra, **lo escrito puede no guardarse**.

### Leer texto línea a línea
```java
try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
    String linea;
    while ((linea = br.readLine()) != null) {       // readLine devuelve null al final
        // procesar la línea
    }
} catch (IOException e) { ... }
```

### Línea CSV ↔ objeto
```java
// objeto → línea
bw.write(a.getNombre() + "," + a.getEdad() + "," + a.getNota());

// línea → objeto
String[] partes = linea.split(",");                 // "Ana,20,8.5" → ["Ana", "20", "8.5"]
Alumno a = new Alumno(partes[0], Integer.parseInt(partes[1]), Double.parseDouble(partes[2]));
```
⚠️ Si el separador es `;` → `split(";")`. Si es `|` → `split("\\|")` (el `|` es especial y hay que escaparlo).

### Modificar o borrar UNA línea
Un fichero de texto **no se puede editar por en medio**. Se hace así:
```
1. Leer el original línea a línea y escribir en un fichero TEMPORAL:
     - la línea que hay que cambiar → escribo la versión nueva
     - la línea que hay que borrar  → no la escribo (continue)
     - el resto                     → igual
2. Cerrar los dos.
3. Borrar el original y renombrar el temporal con el nombre del original.
```
Usa un `boolean encontrado` para decir al final si existía.

### Recorrer carpetas (recursividad)
```java
static void listar(File carpeta, String sangria) {
    File[] hijos = carpeta.listFiles();
    if (hijos == null) return;                          // no es carpeta o no se puede leer
    for (File hijo : hijos) {
        System.out.println(sangria + hijo.getName());
        if (hijo.isDirectory()) listar(hijo, sangria + "  ");    // se llama a sí mismo
    }
}
```
Para **borrar** una carpeta con cosas dentro: primero borras su contenido (recursivo) y luego la carpeta.

### RandomAccessFile
```java
try (RandomAccessFile raf = new RandomAccessFile(fichero, "rw")) {   // "r" leer, "rw" leer y escribir
    raf.seek(posicion);          // salto al byte que quiero
    raf.writeInt(5);             // sobrescribe desde ahí
    raf.seek(0);                 // vuelvo al principio
    raf.length();                // tamaño del fichero → número de registros = length / TAM_REGISTRO
}
```
Registros de tamaño fijo: posición del registro `n` = `n * TAM_REGISTRO`. Más en [dificiles/5_ficheros/APUNTES.md](../dificiles/5_ficheros/APUNTES.md).

---

## 4. Errores típicos

| Lo que pasa | Por qué |
|---|---|
| `FileNotFoundException` | Ruta relativa desde **donde ejecutas**, o falta crear la carpeta antes |
| El fichero se queda vacío | No se ha cerrado el writer (usa try-with-resources) |
| Se pierde lo que había | `new FileWriter(f)` **sin** `true` borra el contenido |
| `NullPointerException` en un `for` de `listFiles()` | La carpeta no existe → `listFiles()` devuelve `null` |
| `ArrayIndexOutOfBoundsException` tras un `split` | Línea vacía o con otro separador |
| `NumberFormatException` | Espacios: usa `.trim()` antes de `parseInt` |
| `delete()` devuelve `false` en una carpeta | No está vacía |

---

## 5. Consejos

- **Comprueba antes de actuar** (`exists()`, `isDirectory()`) y mira lo que devuelven `mkdirs()`, `delete()`, `renameTo()`: son `boolean` y te dicen si ha funcionado.
- **Una línea = un objeto.** Separa la parte de "pasar línea a objeto" en un método propio (`lineaAAlumno(String)`) y la usarás en todas las opciones.
- Antes de añadir algo que no debe repetirse (un contacto con el mismo nombre), **recorre el fichero buscándolo**.
