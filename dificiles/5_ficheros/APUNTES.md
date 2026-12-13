# 📚 Apuntes de estudio · Ficheros binarios: posiciones y orden de lectura

> Material **para estudiar**. Los dos programas te dicen si lo has hecho bien al ejecutarlos.
> La base está en [T1_ficheros/APUNTES.md](../../T1_ficheros/APUNTES.md) (RandomAccessFile) y
> [T2_flujos/APUNTES.md](../../T2_flujos/APUNTES.md) (DataStreams).

---

## 1. Qué hay en esta carpeta

| Ejercicio | Qué entrena |
|---|---|
| [F1_CalcularPosiciones](F1_CalcularPosiciones.java) | Calcular el tamaño de un registro fijo y en qué byte empieza cada campo |
| [F2_LeerDesordenado](F2_LeerDesordenado.java) | Qué pasa si lees un binario en **otro orden o con otros tipos** |

---

## 2. Los tamaños (hay que sabérselos)

| Se escribe con... | Ocupa |
|---|---|
| `writeInt` | 4 bytes |
| `writeLong` | 8 |
| `writeDouble` | 8 |
| `writeFloat` | 4 |
| `writeBoolean` | 1 |
| `writeChar` | 2 |
| `writeChars("texto")` | 2 × número de letras |
| `writeUTF("texto")` | 2 + bytes del texto → **variable**: no sirve para registros de tamaño fijo |

---

## 3. Cómo se calculan las posiciones (método, no la respuesta)

**Tamaño del registro** = la suma de lo que ocupa cada campo, **en el orden en que se escriben**.

**Desplazamiento de un campo** = la suma de lo que ocupan **todos los campos que van antes** que él, dentro del registro.

**Posición en el fichero** del campo `X` del registro número `n` (contando desde 0):
```
posicion = n * TAM_REGISTRO + DESP_X
raf.seek(posicion);
```
⚠️ Si numeras desde 1 (empleado 1, 2, 3...), es `(n - 1) * TAM_REGISTRO + DESP_X`.

**Para que los textos midan siempre lo mismo**, se rellenan o se cortan a un tamaño fijo antes de escribirlos:
```java
String fijo = String.format("%-15s", nombre).substring(0, 15);   // 15 caracteres exactos
raf.writeChars(fijo);                                             // 15 × 2 = 30 bytes
```

**Modificar un campo sin tocar el resto:** `seek` a su posición y `write...` con el **mismo tipo**. Sobrescribe solo esos bytes.

---

## 4. Leer en otro orden (F2)

Un fichero binario **no guarda qué tipo es cada cosa**: son bytes seguidos. `readDouble()` coge los 8 siguientes y los interpreta como double, **sean lo que sean**.

- Mismo orden y tipos → bien.
- Otro tipo del mismo tamaño → **no da error**, pero lee **valores sin sentido**. (El más peligroso.)
- `readUTF` sobre bytes que no son un UTF → puede dar error o un texto raro.
- Leer más de lo que hay → `EOFException`.

**Regla:** se lee **exactamente en el mismo orden y con los mismos tipos** con los que se escribió.

---

## 5. Consejos

- **Haz las cuentas en papel**, con una tabla: campo | tipo | bytes | empieza en.
- Antes de ejecutar F2, **apunta qué crees que pasará** en cada prueba. Lo que falles es lo que te quedaba por entender.
