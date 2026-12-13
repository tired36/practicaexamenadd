# 📚 Apuntes de estudio · JDBC extra: leer código y predecir

> Material **para estudiar**. Aquí no se escribe mucho código: se entrena **leer código ajeno y encontrar qué falla**,
> que es justo lo que necesitas cuando algo no te funciona en el examen.
> La teoría está en [T4_jdbc/APUNTES.md](../../T4_jdbc/APUNTES.md).

---

## 1. Qué hay en esta carpeta

| Ejercicio | Qué entrena |
|---|---|
| [J8_EncuentraFallos](J8_EncuentraFallos.java) | Encontrar 6 fallos en un método DAO (unos no compilan, otros petan al ejecutar, otros dan un resultado malo) |
| [J9_PrediceNull](J9_PrediceNull.java) | Qué pasa con `ON DELETE SET NULL` y por qué `= NULL` no funciona |

Usan la base de datos `bloodbowl`.

---

## 2. Cómo revisar un método DAO (lista de comprobación)

Repasa **en este orden**, línea por línea:

1. **El String SQL**
   - Si está partido en trozos con `+`, ¿hay **espacios** entre los trozos? (`"FROM jugador" + "WHERE"` → `jugadorWHERE`)
   - ¿Los nombres de **tabla y columnas** existen? (mira el `.sql`)
   - ¿Los textos van con comillas **simples**? ¿Se compara un NULL con `IS NULL`?
2. **Los `?` y los `set`**
   - ¿Hay **un `set` por cada `?`**?
   - ¿Los números van **de 1 en adelante**, en el orden de los `?`?
   - ¿El **tipo** cuadra? (`setInt` para números enteros, `setString` para textos, `setBoolean`...)
3. **La ejecución**
   - SELECT → `executeQuery()`. INSERT/UPDATE/DELETE → `executeUpdate()`.
4. **El `ResultSet`**
   - ¿Hay `rs.next()` antes de leer?
   - ¿`while` (varias filas) o `if` (una fila)?
   - ¿`rs.getX("...")` usa el nombre de la **columna** (`entrenador_id`), no el del atributo Java (`entrenadorId`)?
5. **El resultado**
   - ¿La lista se crea **fuera** del `try` y se devuelve al final?
   - ¿Hay `return` también en el `catch` (si el método devuelve algo)?
   - ¿Se cierra el `PreparedStatement`?

---

## 3. NULL en SQL (lo de J9)

| Expresión | Resultado |
|---|---|
| `entrenador_id = 1` (cuando vale NULL) | falso |
| `entrenador_id = NULL` | **siempre falso**, aunque valga NULL |
| `entrenador_id IS NULL` | ✅ verdadero si vale NULL |
| `entrenador_id IS NOT NULL` | verdadero si tiene valor |

`NULL` significa "no se sabe". Comparar algo con "no se sabe" da "no se sabe", y el `WHERE` solo deja pasar lo que es **verdadero**.

**`ON DELETE SET NULL`:** al borrar un entrenador, sus jugadores **no se borran**: su `entrenador_id` pasa a `NULL`. (Con `ON DELETE CASCADE` se borrarían; sin nada, PostgreSQL **no te dejaría** borrar el entrenador.)

---

## 4. Consejos

- En los ejercicios "predice", **apunta tu respuesta en un papel antes de ejecutar**. Si fallas, la diferencia es justo lo que te faltaba entender.
- Clasifica cada fallo: **¿no compila?, ¿peta al ejecutar?, ¿funciona pero da un resultado malo?** Los terceros son los más peligrosos, porque no avisan.
- Usa esta misma lista de comprobación con **tu propio código** cuando algo no funcione.
