# 📚 Apuntes de estudio · Mi examen parcial de XML (DOM + SAX)

> Material **para estudiar**: es una copia de mi examen parcial (`examenParcial1TR`) para terminarlo y entender qué falló.
> El enunciado de los ejercicios está en [EJERCICIOS.java](EJERCICIOS.java), con mucha teoría. Esto es el **mapa del código**:
> qué método hace qué, cómo reutilizarlo y cómo añadir opciones nuevas.
> La teoría general de DOM y SAX está en [T3_xml/APUNTES.md](../../T3_xml/APUNTES.md).

---

## 1. Cómo está montado el programa

```
GestorProductosXML.java   → el MENÚ (main + switch). No toca el XML.
        │
        ├── DOMManager.java   → opciones 1, 2, 3 y 7: las que LEEN o CAMBIAN el XML (árbol en memoria)
        └── SAXManager.java   → opciones 4, 5 y 6: las que solo LEEN para calcular (eventos)
                                 └── ProductoHandler (clase dentro): el que toma apuntes
productos.xml             → los datos (si se estropea: copiar productos_original.xml encima)
```

**Ejecutar** (desde esta carpeta, porque la ruta es `"productos.xml"`):
con `F5` y la configuración **"▶ Main de la carpeta abierta"** no sirve aquí, porque el `main` está en
`GestorProductosXML`, no en `Main`. Por terminal:
```
cd practica_examen/dificiles/1_examen_xml
javac -encoding UTF-8 -d out *.java
java -cp out GestorProductosXML
```

---

## 2. Mapa de métodos

### DOMManager

| Método | Opción | Qué hace | Para reutilizarlo en... |
|---|---|---|---|
| `mostrarProductos()` | 1 | Carga, recorre y muestra cada producto | Cualquier "listar" o "mostrar los que cumplan X" (añade un `if` dentro del `for`) |
| `agregarProducto()` | 2 | Pide datos, crea `<producto id="...">` con sus hijos y guarda | Añadir cualquier elemento nuevo |
| `incrementarPreciosPorCategoria()` | 3 | Recorre, si la categoría coincide multiplica el precio × 1.10 | **Modificar** los que cumplan algo (cambiar stock, poner descuento...) |
| `eliminarProductosConStockInferior()` | 7 | Recorre y borra los de stock < mínimo | **Borrar** los que cumplan algo |
| `cargarDocumento()` | aux | fichero → `Document` | Siempre, al principio de cada opción DOM |
| `guardarDocumento(doc, ruta)` | aux | `Document` → fichero | Siempre que hayas **cambiado** algo |
| `obtenerTexto(padre, "x")` | aux | Texto del hijo `<x>` de ese padre | Leer cualquier dato hijo |
| `anadirHijo(doc, padre, "x", texto)` | aux | Crea `<x>texto</x>` dentro de padre | Crear hijos al añadir |

### SAXManager

| Método | Opción | Qué hace |
|---|---|---|
| `informeStockPorCategoria()` | 4 | Usa `leerXML()` y muestra el `Map` categoría → stock |
| `mostrarPrecioMedio()` | 5 | ✅ X0: usa `leerXML()` y divide `sumaPrecios / productosEnStock` (comprobando antes que no sea 0) |
| `buscarProductosPrecio()` | 6 | Pide el mínimo **antes**, crea el handler, le da la regla y parsea (X1, ya arreglado) |
| `leerXML()` | aux | Crea fábrica + lector + handler y parsea **de golpe**. Útil si **no** necesitas darle reglas al handler |
| `ProductoHandler` | — | Guarda `categoria`, `precio`, `stock`, `nombre` de cada producto y, al cerrar `</producto>`, suma al mapa, suma precios en stock y filtra por `preciominimo` |

> 💡 El handler **ya calculaba** `sumaPrecios` y `productosEnStock`: para el X0 no hubo que tocarlo, solo usar lo que ya apuntaba.

### ✅ Arreglos hechos (X0–X4)
| Ejercicio | Qué se ha cambiado |
|---|---|
| X0 | `mostrarPrecioMedio()` escrito; borrado el de VS Code que lanzaba `UnsupportedOperationException` |
| X1 | `buscarProductosPrecio()`: pide el mínimo **antes** del parse, el handler guarda `nombre` y filtra |
| X2 | `eliminarProductosConStockInferior()` (opción 7). Prueba: mínimo 9 → se borran 4 |
| X3 | El menú ya no peta con letras (`try/catch` → `opcion = -1`) |
| X4 | La opción 3 guarda en `productos.xml`, así la opción 1 enseña los precios subidos |
| Extra | **Un solo `Scanner`** para todo el programa: `GestorProductosXML.TECLADO`. Antes cada método creaba el suyo y se "robaban" líneas |

---

## 3. Lo que falló en el examen (y la lección)

| Fallo | Por qué está mal | Lección |
|---|---|---|
| `getElementsByTagName("Stock")` | En el XML es `<stock>`. XML **distingue mayúsculas**: lista vacía → `.item(0)` es `null` → `NullPointerException` | Copia los nombres **exactos** del XML |
| Pedir el precio mínimo **después** de `leerXML()` | SAX ya había leído todo comparando con 0 | Las **reglas** se le dan al handler **antes** del `parse` |
| El handler no guardaba `nombre` | El enunciado pedía mostrarlo | Todo lo que vayas a mostrar o usar tiene que ser un **campo** del handler y tener su `case` |
| `sc.nextInt()` para un precio | No lee decimales con punto/coma según el idioma, y deja el Enter pendiente | `Double.parseDouble(sc.nextLine().trim().replace(',', '.'))` |
| Poner `throws` en la cabecera (arreglo rápido de VS Code) | Pasa el error al menú y el menú deja de compilar | Cada opción con su `try/catch` |
| Un `*/` suelto al final de `DOMManager` | Comentario mal cerrado → no compila nada | Si ves `illegal start of type` o `reached end of file while parsing`: busca llaves o comentarios mal cerrados |

---

## 4. Cómo añadir una opción nueva (la fórmula)

**1. ¿DOM o SAX?** ¿Cambia el fichero? → DOM. ¿Solo calcula o lista y piden SAX? → SAX.

**2. Busca el método más parecido** en la tabla de arriba y úsalo de plantilla:

| Me piden... | Plantilla |
|---|---|
| Mostrar los que cumplan algo | `mostrarProductos()` + un `if` en el `for` |
| Cambiar un dato | `incrementarPreciosPorCategoria()` |
| Borrar | `eliminarProductosConStockInferior()` |
| Añadir | `agregarProducto()` |
| Calcular con SAX sin reglas | `informeStockPorCategoria()` (usa `leerXML()`) |
| Calcular con SAX con un dato del usuario | `buscarProductosPrecio()` (pide → handler → regla → parse) |

**3. En SAX**, si necesitas un dato nuevo del producto: campo en el handler + `case` en `endElement`.
Si necesitas un resultado nuevo: campo de "apuntes" + lo que haga falta en `case "producto"`.

**4. El menú**: en `GestorProductosXML`, **las dos cosas juntas**: el `println` en el menú y el `case` en el `switch`.

**5. Prueba** el caso normal, el caso en que nada cumple la condición y una entrada no válida (letras).

---

## 5. Detalles de este código que conviene saber

- `incrementarPreciosPorCategoria()` guarda en **`productos_actualizados.xml`**, no en `productos.xml`. Si luego eliges "mostrar", salen los precios **viejos**. Lee siempre en qué fichero piden guardar (ejercicio X4).
- En `eliminarProductosConStockInferior()` se recorre **hacia delante** con `i--` después de borrar. Funciona, pero recorrer **al revés** (`for (int i = lista.getLength() - 1; i >= 0; i--)`) es más difícil de equivocar.
- Ese mismo método hace `.replace(',', '.')` antes de `Integer.parseInt`. Para un **entero** no hace falta (un entero no tiene decimales); para un `double` sí.
- `String.format("%.2f", x)` pone **coma** en un Java en español. Antes de guardarlo en el XML: `.replace(',', '.')`.
- El `Scanner` no se cierra nunca (`sc.close()` cerraría `System.in` y mataría el menú).

---

## 6. Para repasar en voz alta (si sabes contestarlo, lo has entendido)

1. ¿Por qué `(Element) lista.item(i)` y no solo `lista.item(i)`?
2. ¿Qué diferencia hay entre `doc.getElementsByTagName("nombre")` y `producto.getElementsByTagName("nombre")`?
3. En SAX, ¿por qué el filtro va en `case "producto"` y no en `case "precio"`?
4. ¿Quién llama a `startElement`, `characters` y `endElement`?
5. Si modifico el árbol con `setTextContent` y no llamo a `guardarDocumento`, ¿qué pasa con el fichero?
