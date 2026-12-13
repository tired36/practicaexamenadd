# 📚 Apuntes de estudio · Tema 4: JDBC con PostgreSQL

> Material **para estudiar y entender**. Intenta los ejercicios primero; usa esto para repasar y para no perderte.
> Para añadir opciones a un programa con DAO, la fórmula paso a paso está en
> [dificiles/6_bloodbowl_nueva_funcionalidad/APUNTES.md](../dificiles/6_bloodbowl_nueva_funcionalidad/APUNTES.md).

---

## 1. Qué hay en esta carpeta

| Ejercicio | Qué practicas |
|---|---|
| [Ej01_Conexion](Ej01_Conexion.java) | Conectarse y sacar información de la BBDD |
| [Ej02_CrearTablas](Ej02_CrearTablas.java) | `CREATE TABLE IF NOT EXISTS`, clave foránea, `ON DELETE SET NULL` |
| [Ej03_Insertar](Ej03_Insertar.java) | `INSERT` con `PreparedStatement`, recuperar el id generado, guardar `NULL` |
| [Ej04_Listar](Ej04_Listar.java) | `SELECT` y `ResultSet`, `IS NULL`, pasar filas a objetos |
| [Ej05_ModificarYBorrar](Ej05_ModificarYBorrar.java) | `UPDATE`/`DELETE` y saber si el id existía |
| [Ej06_DAO_Completo](Ej06_DAO_Completo.java) | Separar modelo, DAO y menú |
| [Ej07_JoinYAgrupar](Ej07_JoinYAgrupar.java) | `LEFT JOIN`, `COUNT`, `AVG`, `GROUP BY` |
| [Ej08_Transaccion](Ej08_Transaccion.java) | `setAutoCommit(false)`, `commit()`, `rollback()` |
| [Ej09_ConfigXML](Ej09_ConfigXML.java) | Leer la conexión de un `config.xml` (T3 + T4) |
| [Ej10_ExamenVideoclub](Ej10_ExamenVideoclub.java) | Simulacro completo |

Base de datos: `academia` (crear y ejecutar [academia.sql](academia.sql)). Puerto 5433, `postgres1`/`postgres1`.

---

## 2. Las piezas de JDBC (de qué va cada una)

| Pieza | Qué es | Analogía |
|---|---|---|
| **Driver** (`.jar`) | Traduce JDBC al idioma de PostgreSQL | El adaptador del enchufe |
| **`Connection`** | La conexión abierta con la BBDD | La llamada de teléfono |
| **`Statement`** | Manda un SQL **fijo**, sin datos del usuario | Decir una frase ya escrita |
| **`PreparedStatement`** | Manda un SQL con huecos `?` que rellenas con `set...` | Un formulario con huecos |
| **`ResultSet`** | Las filas que devuelve un `SELECT` | Una hoja de resultados que lees fila a fila |

```
conectar → prepareStatement(sql) → set...(n, valor) → executeUpdate() / executeQuery() → leer → close → (al final) cerrar conexión
```

---

## 3. Plantillas (lo que se repite en todos los programas)

### Conectar y cerrar
```java
Connection con = DriverManager.getConnection(url, usuario, password);   // abrir
...
con.close();                                                            // cerrar (en un finally)
```

### Cambiar datos: INSERT / UPDATE / DELETE → `executeUpdate()`
```java
String sql = "UPDATE alumno SET nota = ? WHERE id = ?";
PreparedStatement ps = con.prepareStatement(sql);
ps.setDouble(1, nuevaNota);          // 1er ? (se cuenta desde 1, de izquierda a derecha)
ps.setInt(2, id);                    // 2º ?
int filas = ps.executeUpdate();      // cuántas filas ha cambiado
ps.close();
return filas > 0;                    // 0 = ese id no existía (¡no da error!)
```

### Consultar: SELECT → `executeQuery()`
```java
ArrayList<Alumno> lista = new ArrayList<>();            // FUERA del try
PreparedStatement ps = con.prepareStatement("SELECT * FROM alumno WHERE profesor_id = ?");
ps.setInt(1, profesorId);
ResultSet rs = ps.executeQuery();
while (rs.next()) {                                      // una vuelta = una fila
    lista.add(new Alumno(rs.getInt("id"), rs.getString("nombre"), rs.getDouble("nota")));
}                                                        //  ↑ nombre de la COLUMNA de la tabla
ps.close();
return lista;
```
- **Un solo resultado** (COUNT, SUM, AVG, buscar por id): `if (rs.next())` en vez de `while`.
- `SELECT COUNT(*) AS total ...` → `rs.getInt("total")`. Ponle un nombre con `AS` para poder leerlo.

### Guardar un NULL
```java
if (profesorId == null) ps.setNull(3, Types.INTEGER);
else                    ps.setInt(3, profesorId);
```
En Java, el campo tiene que ser **`Integer`** (no `int`), porque `int` no puede ser `null`.

### Leer un NULL
`rs.getInt("profesor_id")` devuelve **0** si es NULL (¡no null!). Para tener `null` de verdad:
`rs.getObject("profesor_id", Integer.class)`.

### Recuperar el id que ha generado SERIAL
```java
PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
ps.executeUpdate();
ResultSet claves = ps.getGeneratedKeys();
int idNuevo = 0;
if (claves.next()) {
    idNuevo = claves.getInt(1);   // la columna 1 del ResultSet de claves = el id nuevo
}
```

### Transacción: o todo o nada
```java
try {
    con.setAutoCommit(false);    // a partir de aquí nada es definitivo
    ...update 1...
    ...update 2...
    con.commit();                // todo bien → se guarda todo
} catch (SQLException e) {
    con.rollback();              // algo falló → se deshace TODO
} finally {
    con.setAutoCommit(true);     // dejarlo como estaba
}
```
Si un `UPDATE` devuelve 0 filas **no salta excepción**: si eso tiene que anular la operación, compruébalo tú y haz `rollback()`.

---

## 4. SQL que hay que saber

| Para... | SQL |
|---|---|
| Crear tabla solo si no existe | `CREATE TABLE IF NOT EXISTS t ( id SERIAL PRIMARY KEY, ... )` |
| Clave foránea que pone NULL al borrar el padre | `FOREIGN KEY (profesor_id) REFERENCES profesor(id) ON DELETE SET NULL` |
| Valor por defecto | `becado BOOLEAN DEFAULT FALSE` |
| Comprobar NULL | `WHERE profesor_id IS NULL` (**nunca** `= NULL`: siempre da falso) |
| Buscar por parte del texto | `WHERE nombre ILIKE ?` + `setString(1, "%" + texto + "%")` (`ILIKE` ignora mayúsculas) |
| Ordenar | `ORDER BY nota DESC` |
| Unir dos tablas, solo las que coinciden | `INNER JOIN profesor p ON a.profesor_id = p.id` |
| Unir dos tablas, **también** las que no tienen pareja | `LEFT JOIN profesor p ON a.profesor_id = p.id` |
| Contar por grupo (incluidos los que tienen 0) | `SELECT p.nombre, COUNT(a.id) FROM profesor p LEFT JOIN alumno a ON ... GROUP BY p.id, p.nombre` |
| Sustituir un NULL por un texto | `COALESCE(p.nombre, 'Sin asignar')` |

**INNER vs LEFT JOIN:** `INNER` = solo las filas que tienen pareja en las dos tablas. `LEFT` = **todas** las de la tabla de la izquierda, y si no tienen pareja, las columnas de la otra salen `NULL`. Si piden que "salgan también los que no tienen...", es **LEFT**.

**`COUNT(*)` vs `COUNT(a.id)`:** con `LEFT JOIN`, un profesor sin alumnos tiene una fila con `a.id = NULL`. `COUNT(*)` la cuenta (1) y `COUNT(a.id)` no (0). Para "cuántos alumnos tiene", **`COUNT(a.id)`**.

---

## 5. Errores típicos

| Lo que ves | Por qué | Arreglo |
|---|---|---|
| `No suitable driver` / `ClassNotFoundException: org.postgresql.Driver` | Falta el `.jar` en el classpath | `-cp "out:ruta/postgresql.jar"` (en Windows `;`) |
| `Connection refused` | Puerto/host mal o PostgreSQL apagado | Mira el puerto (5432 / 5433) |
| `password authentication failed` | Usuario o contraseña | Revisa `config.xml` |
| `database "x" does not exist` | La BBDD no está creada | `CREATE DATABASE x;` en DBeaver |
| `column "x" does not exist` | Nombre de columna mal **o** texto con comillas dobles | Prueba el SQL en DBeaver; textos con `'simples'` |
| `syntax error at or near "WHERE"` | Al concatenar Strings falta un espacio: `"... jugador" + "WHERE ..."` | Deja un espacio al final de cada trozo |
| `No value specified for parameter 2` | Falta un `set...` | Un `set` por cada `?` |
| `The column index is out of range` | Un `set` con un número de más | Cuenta los `?` |
| Usar `executeQuery` en un UPDATE (o al revés) | Error al ejecutar | SELECT → `executeQuery`. Lo demás → `executeUpdate` |
| `ResultSet` vacío y `rs.getX` peta | No has llamado a `rs.next()` | Siempre `next()` antes de leer |

---

## 6. Consejos

- **Prueba el SQL en DBeaver antes de meterlo en Java.** Primero con valores de verdad; cuando funcione, cambia los valores por `?`.
- **Java no revisa el SQL**: un String mal escrito compila perfectamente y peta al ejecutar.
- **`PreparedStatement` siempre que haya datos del usuario.** Concatenar (`"... WHERE nombre = '" + nombre + "'"`) permite **inyección SQL**.
- **Main sin SQL, DAO sin Scanner.**
- **Cierra lo que abres**: cada `PreparedStatement` después de usarlo, y la conexión en un `finally` al terminar el programa.
- Si te piden "informa si el id no existe": **no hace falta un SELECT antes**. `executeUpdate()` devuelve 0 filas y con eso basta.
