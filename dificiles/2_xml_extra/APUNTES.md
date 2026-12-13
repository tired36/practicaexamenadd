# 📚 Apuntes de estudio · XML extra: cuando el XML no es como en mis apuntes

> Material **para estudiar**. Intenta cada ejercicio antes de leer las recetas de abajo.
> La base de DOM y SAX está en [T3_xml/APUNTES.md](../../T3_xml/APUNTES.md).

---

## 1. Qué hay en esta carpeta

| Ejercicio | La trampa que entrena | XML |
|---|---|---|
| [X3_PredecirBorrado](X3_PredecirBorrado.java) | Borrar hacia delante con una `NodeList` **viva** se salta elementos | (dentro del programa) |
| [X4_OtraEstructura](X4_OtraEstructura.java) | Los datos están en **otro sitio**: atributos y padre | [tienda.xml](tienda.xml) |
| [X5_AnadirCampoATodos](X5_AnadirCampoATodos.java) | Añadir un hijo y un atributo a todos, **sin duplicar** | [productos.xml](productos.xml) |
| [X6_SAX_Bandera](X6_SAX_Bandera.java) | La misma etiqueta (`<nombre>`) en **dos sitios distintos** | [pedidos.xml](pedidos.xml) |

**La lección general:** en el examen te pueden dar un XML distinto. **Lo que cambia es dónde está cada dato; la forma de recorrer es la misma.**

---

## 2. Antes de escribir código: dibuja el árbol

Para cada dato que te piden, pregúntate **dónde está**:

| ¿Dónde está el dato? | Ejemplo | En DOM | En SAX |
|---|---|---|---|
| **Hijo** del producto | `<stock>10</stock>` | `obtenerTexto(producto, "stock")` | `endElement("stock")` → `stock = valor` |
| **Atributo** del producto | `<producto precio="650.00">` | `producto.getAttribute("precio")` | `startElement("producto")` → `atts.getValue("precio")` |
| **Atributo del padre** | `<categoria nombre="Hogar">` envolviendo productos | `((Element) producto.getParentNode()).getAttribute("nombre")` | `startElement("categoria")` → guardo `categoriaActual`, y la uso en cada producto |

---

## 3. Recetas

### Borrar sin saltarse ninguno (X3)
Hacia delante, al borrar el `i` los de detrás **suben** y el siguiente se queda sin revisar. Haz una tabla en papel con `i`, la lista en ese momento y qué mira: lo verás claro.
```java
for (int i = lista.getLength() - 1; i >= 0; i--) {   // al revés
    Element p = (Element) lista.item(i);
    if (condición) p.getParentNode().removeChild(p);
}
```

### Dato en el padre (X4, en DOM)
`getParentNode()` devuelve un `Node`; para leer su atributo hay que pasarlo a `Element`:
```java
Element categoria = (Element) producto.getParentNode();
String nombreCategoria = categoria.getAttribute("nombre");
```
También vale recorrer **dos niveles**: primero las `<categoria>`, y dentro de cada una `categoria.getElementsByTagName("producto")`.

### Dato en el padre (X4, en SAX)
SAX no puede "mirar hacia arriba". Hay que **acordarse** del padre mientras estás dentro:
```java
String categoriaActual;   // campo del handler

startElement:  if (qName.equals("categoria")) categoriaActual = atts.getValue("nombre");
endElement("producto"):   usar categoriaActual
```

### Etiqueta repetida en sitios distintos: la "bandera" (X6)
En `endElement("nombre")` SAX solo te dice `"nombre"`: no sabes si es el del cliente o el de una línea. Solución: un `boolean` que diga **dónde estoy**.
```java
boolean dentroDeCliente = false;   // campo del handler

startElement("cliente") → dentroDeCliente = true;
endElement("cliente")   → dentroDeCliente = false;
endElement("nombre")    → if (dentroDeCliente) cliente = valor; else producto = valor;
```
Y los totales por pedido se **reinician** en `startElement("pedido")` y se usan en `endElement("pedido")`.

### Añadir a todos sin duplicar (X5)
```java
if (producto.getElementsByTagName("valor").getLength() == 0) {     // ¿ya existe?
    anadirHijo(doc, producto, "valor", String.format("%.2f", precio * stock).replace(',', '.'));
}
producto.setAttribute("oferta", precio < 50 ? "si" : "no");        // setAttribute no duplica: sobrescribe
```
- `setAttribute` **sobrescribe** si ya existe; `appendChild` **siempre añade otro**. Por eso solo hay que comprobar el hijo.
- `condición ? siVerdad : siFalso` es un `if/else` en una línea (operador ternario).

---

## 4. Errores típicos

| Síntoma | Causa |
|---|---|
| Se quedan elementos sin borrar | Recorrido hacia delante con la lista viva |
| `ClassCastException` con `getParentNode()` o `getChildNodes()` | No todo nodo es `Element` (los saltos de línea son nodos `Text`) |
| En SAX el nombre del cliente sale como el de un producto | Falta la bandera |
| Al ejecutar dos veces hay dos `<valor>` | No compruebas si ya existe |
| `atts.getValue("precio")` da `null` | Lo pides en `endElement`: los atributos **solo** están en `startElement` |

---

## 5. Consejos

- **Primero en papel**: el árbol, dónde está cada dato y en qué evento lo tienes (SAX).
- **Los ejercicios "predice"** (X3) se hacen **antes** de ejecutar. Si aciertas la predicción, lo entiendes; si no, la diferencia te enseña dónde estaba tu error.
- Para volver a empezar con `productos.xml`, copia `productos_original.xml` encima.
