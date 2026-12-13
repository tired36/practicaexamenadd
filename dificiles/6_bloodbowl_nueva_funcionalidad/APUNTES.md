# Apuntes de clase: cómo añadir métodos nuevos (Blood Bowl / JDBC)

Resumen de lo explicado en clase particular. El código de los ejemplos está en esta carpeta: busca `★` en [Main.java](Main.java) y [JugadorDAO.java](JugadorDAO.java).

## ✅ Hecho (antes: pendiente)

- [x] **Opción 12: "Cambiar la raza de un entrenador"** (en 3_bloodbowl las opciones 7–11 ya son J1–J5), hecho en [3_bloodbowl](../3_bloodbowl/), **sin mirar soluciones**.
  - Es igual que la opción 8 (cambiar posición), pero con la tabla `entrenador`, así que va en **EntrenadorDAO**.
  - SQL: `UPDATE entrenador SET raza = ? WHERE id = ?`. Ojo al orden de los `set`.
  - Cuando lo tenga, pasárselo al profe para corregirlo.
- [x] Opción 7 de esta carpeta → en 3_bloodbowl están V1 (opción 13) y V2 (opción 14), que son la misma receta.
- [x] Variación V4 de [TUTORIAL.java](TUTORIAL.java): la trampa del `ON DELETE SET NULL` → opción 16 de 3_bloodbowl (`EntrenadorDAO.eliminarConJugadores`, con transacción).

---

## 1. La secuencia de un método que CAMBIA datos (ejemplo: `lesionar`)

```java
public boolean lesionar(int id) {
    String sql = "UPDATE jugador SET herido = TRUE WHERE id = ?";   // la orden, con un hueco ?
    try {
        PreparedStatement statement = conexion.prepareStatement(sql); // prepararla
        statement.setInt(1, id);                                      // rellenar el 1er ? (se cuenta desde 1)
        int filas = statement.executeUpdate();                        // enviarla: devuelve cuántas filas cambió
        statement.close();                                            // cerrar el statement (NO la conexión)
        return filas > 0;                                             // 1 → true (existía) · 0 → false (no existía)
    } catch (SQLException e) {
        System.out.println("Error al lesionar al jugador: " + e.getMessage());
        return false;                                                 // también hace falta return aquí
    }
}
```

- Si el id no existe, **no da error**: simplemente cambia 0 filas.
- El DAO **no escribe mensajes de menú**. Solo devuelve `true` o `false`, y Main decide qué decir.
- Para *curar* a un jugador, solo cambia `TRUE` por `FALSE`.

```
1. sql = "... ?"                 → escribir la orden con huecos
2. prepareStatement(sql)          → prepararla
3. setInt / setString (1, valor)  → rellenar los huecos
4. executeUpdate()                → enviarla; te dice cuántas filas cambió
5. close()                        → cerrar el statement
6. return filas > 0               → decirle a Main si funcionó
```

---

## 2. LA FÓRMULA para métodos nuevos

Siempre en este orden: **SQL → DAO → Main → menú**.

### Paso 1 · El SQL, probado en DBeaver
Primero con valores de verdad. Cuando funcione, cambia los valores por `?`.

### Paso 2 · El método en el DAO
**¿El SQL cambia datos o los consulta?**

**A) Si CAMBIA datos (UPDATE / DELETE / INSERT)**
```java
public boolean nombreMetodo(int id) {                 // ① qué recibe
    String sql = "UPDATE ... WHERE id = ?";           // ② tu SQL
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, id);                      // ③ un set por cada ?
        int filas = statement.executeUpdate();
        statement.close();
        return filas > 0;                             // ④
    } catch (SQLException e) {
        System.out.println("Error al ...: " + e.getMessage());
        return false;
    }
}
```
Si piden **cuántos** ha cambiado, el método devuelve `int`, con `return filas;` y en el catch `return 0;`.

**B) Si CONSULTA datos (SELECT)**
```java
public ArrayList<Jugador> nombreMetodo(int entrenadorId) {
    String sql = "SELECT * FROM jugador WHERE ... = ?";
    ArrayList<Jugador> lista = new ArrayList<>();             // FUERA del try
    try {
        PreparedStatement statement = conexion.prepareStatement(sql);
        statement.setInt(1, entrenadorId);
        ResultSet resultado = statement.executeQuery();
        while (resultado.next()) {                            // una vuelta = una fila
            lista.add(new Jugador(resultado.getInt("id"), resultado.getString("nombre"),
                    resultado.getString("posicion"), resultado.getBoolean("herido"), entrenadorId));
        }
        statement.close();
    } catch (SQLException e) {
        System.out.println("Error al ...: " + e.getMessage());
    }
    return lista;
}
```
Si devuelve **un solo número** (COUNT, SUM, AVG...), cambia el `while` por un `if`:
```java
int total = 0;
if (resultado.next()) { total = resultado.getInt("total"); }   // SELECT COUNT(*) AS total ...
return total;
```

| Hueco | Qué pones |
|---|---|
| ① Parámetros | Lo que necesita el SQL |
| ② SQL | El probado en DBeaver, con `?` |
| ③ Los `set` | `setInt` / `setString` / `setBoolean`, desde **1**, en el orden de los `?` |
| ④ El return | `boolean`, `int`, `ArrayList` o número |

### Paso 3 · El método en Main
**PEDIR → VALIDAR (mensaje + `return`) → LLAMAR AL DAO → INFORMAR.**
Si es un listado: `for` + `println`, y un mensaje si la lista está vacía.

### Paso 4 · El menú (las dos cosas siempre juntas)
```java
System.out.println("7. Lo que hace");        // en mostrarMenu()
case 7: nombreOpcion(); break;               // en el switch
```

### Las 4 reglas
1. Los SELECT van con `executeQuery()`. Los UPDATE, DELETE e INSERT van con `executeUpdate()`.
2. Los `?` se cuentan **desde 1**.
3. En `getInt("...")` va el nombre de la **columna** (`entrenador_id`), no el del atributo de Java.
4. Main no tiene SQL y el DAO no tiene Scanner.

**Truco:** no escribas nunca un método de cero. Copia el más parecido y cambia los 4 huecos.

---

## 3. Ejemplo resuelto: opción 8, "Cambiar la posición de un jugador"

> Se pedirá el id del jugador y la nueva posición, y se actualizará en la base de datos. Si el jugador no existe, se avisará.

- **Paso 0:** "actualizar" es un UPDATE, así que se usa la plantilla A. La tabla es `jugador`, así que va en JugadorDAO.
- **Paso 1:** `UPDATE jugador SET posicion = ? WHERE id = ?` tiene **dos** huecos.
- **Paso 2:** es una copia de `lesionar()`. El orden de los `set` lo marcan **los `?`**:
  `setString(1, nuevaPosicion)` y luego `setInt(2, id)`.
- **Paso 3:** pedir id y posición → validar que no esté vacía → llamar al DAO → informar.
  No hace falta `existe()`: si el id no existe, el UPDATE devuelve 0 filas y el DAO devuelve `false`.
- **Paso 4:** `"8. Cambiar la posición de un jugador"` + `case 8: cambiarPosicion(); break;`

**Pruebas:** id 1 → `Corredor` (caso bueno) · id 99 (no existe) · Enter vacío (posición vacía).
