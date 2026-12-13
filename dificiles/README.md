# 🔥 Ejercicios difíciles — entender y MODIFICAR código

Aquí no se practica escribir desde cero, sino lo que te van a pedir en el examen:
**meterte en un proyecto que ya existe, entenderlo y cambiarlo**.

Todo son copias: los originales (`examenParcial1TR`, `T4/practica4`) no se tocan.

## Orden

| Carpeta | Qué es | Cómo se trabaja |
|---|---|---|
| [1_examen_xml](1_examen_xml/) | **Tu examen parcial** (copia) para terminarlo | Lee [EJERCICIOS.java](1_examen_xml/EJERCICIOS.java) (teoría + enunciados) y escribe en `DOMManager` / `SAXManager` / el menú |
| [2_xml_extra](2_xml_extra/) | XML difícil: borrado mal hecho, otra estructura, añadir a todos, SAX con bandera | Un `.java` por ejercicio, con la solución abajo del todo |
| [3_bloodbowl](3_bloodbowl/) | **Blood Bowl** (copia) para añadirle cosas | Lee [EJERCICIOS.java](3_bloodbowl/EJERCICIOS.java) y modifica `Main`, los DAO, `Jugador`... |
| [4_jdbc_extra](4_jdbc_extra/) | Encontrar 6 fallos en un DAO · predecir qué pasa con NULL | Un `.java` por ejercicio |
| [5_ficheros](5_ficheros/) | Calcular posiciones en RandomAccessFile · leer binario desordenado | Se comprueban solos al ejecutarlos |
| [6_bloodbowl_nueva_funcionalidad](6_bloodbowl_nueva_funcionalidad/) | **Tutorial**: cómo añadir una opción nueva a Blood Bowl, resuelto paso a paso + plantillas para otras | Lee [TUTORIAL.java](6_bloodbowl_nueva_funcionalidad/TUTORIAL.java) y [APUNTES.md](6_bloodbowl_nueva_funcionalidad/APUNTES.md), y busca `★` en `Main` y `JugadorDAO` |

> 📚 Cada carpeta tiene su **`APUNTES.md`** de estudio (mapa de métodos, recetas para modificar, errores típicos y consejos):
> [1_examen_xml](1_examen_xml/APUNTES.md) · [2_xml_extra](2_xml_extra/APUNTES.md) · [3_bloodbowl](3_bloodbowl/APUNTES.md) ·
> [4_jdbc_extra](4_jdbc_extra/APUNTES.md) · [5_ficheros](5_ficheros/APUNTES.md) · [6_bloodbowl_nueva_funcionalidad](6_bloodbowl_nueva_funcionalidad/APUNTES.md)

> ✅ **Todo resuelto:** el examen de XML (X0–X4), los XML extra (X3–X6), Blood Bowl (J1–J7, la opción 12 que hice yo y las variaciones V1–V4 como opciones 13–16), J8 y F1. Todo compilado y probado.

Los `EJERCICIOS.java` solo tienen comentarios: es el "enunciado del profesor". No hace falta ejecutarlos.

## Cómo ejecutar

**1_examen_xml** (desde su carpeta, porque busca `productos.xml` ahí):
```
cd practica_examen/dificiles/1_examen_xml
javac -encoding UTF-8 -d out *.java
java -cp out GestorProductosXML
```

**3_bloodbowl** (desde su carpeta, porque busca `config.xml` ahí; PostgreSQL arrancado):
```
cd practica_examen/dificiles/3_bloodbowl
javac -encoding UTF-8 -d out *.java
java -cp "out;../../../T4/practica4/lib/postgresql-42.7.13.jar" Main
```

**El resto** (desde la raíz del repo):
```
java practica_examen/dificiles/2_xml_extra/X3_PredecirBorrado.java
java practica_examen/dificiles/5_ficheros/F1_CalcularPosiciones.java
java -cp T4/practica4/lib/postgresql-42.7.13.jar practica_examen/dificiles/4_jdbc_extra/J9_PrediceNull.java
```

Si estropeas un XML, cópiale encima su `_original.xml`.

## Leer un error sin asustarse

```
Exception in thread "main" java.lang.NumberFormatException: For input string: "12,5"
    at java.base/java.lang.Double.parseDouble(...)          ← código de Java: ignóralo
    at DOMManager.incrementarPrecios(DOMManager.java:108)    ← ⭐ TU archivo y TU línea
```

1. La **primera línea** dice qué error es y con qué dato.
2. Busca la **primera línea que sea de tu código**: ahí está el problema.

| Error | Qué significa | Arreglo típico |
|---|---|---|
| `cannot find symbol` | Algo que no existe: variable, método, import | Mayúsculas, el import, o la variable está declarada en otro bloque |
| `NullPointerException` | Usas algo que vale `null` | En XML: la etiqueta no existe o está mal escrita (`"Stock"` ≠ `"stock"`) |
| `NumberFormatException` | `parseInt`/`parseDouble` de algo que no es número | Coma en vez de punto, texto vacío, espacios → `.trim()` |
| `ClassCastException` | `(Element)` sobre algo que no es un elemento | Usaste `getChildNodes()`; usa `getElementsByTagName` |
| `missing return statement` | Falta un `return` en algún camino | `return null;` / `return false;` / `return lista;` al final |
| `unreported exception` | Excepción obligatoria sin tratar | `try/catch` o `throws` |
| `illegal start of type` / `reached end of file while parsing` | Llaves o comentarios mal cerrados | Cuenta `{` y `}`; busca `*/` sueltos |
| `method ... is already defined` | Dos métodos con el mismo nombre y parámetros | Borra uno |
| `PSQLException: column "x" does not exist` | Columna mal escrita en el SQL o en `rs.getX("x")` | Compárala con el `CREATE TABLE` |
| `PSQLException: No value specified for parameter N` | Un `?` sin su `setX` | Cuenta los `?` y los `set` |
| `violates foreign key constraint` | El id al que apuntas no existe, o borras un padre con hijos | Comprueba que existe antes |

## Antes de entregar (checklist)

**XML**: etiquetas exactas (mayúsculas) · `guardarDocumento` tras modificar, en el fichero correcto ·
borrar → bucle al revés · SAX: el filtro va al handler **antes** del `parse` · acumuladores reiniciados ·
números al XML con punto.

**JDBC**: `executeQuery` solo para SELECT · un `setX` por cada `?`, en orden, desde 1 ·
`while (rs.next())` para listas, `if` para uno · `IS NULL`, `setNull`, `Integer` · espacios al
concatenar SQL · la conexión se cierra.

**General**: lo nuevo está en el menú (texto + `case`) · mensaje si no hay resultados o el id no existe ·
compila y lo has probado.
