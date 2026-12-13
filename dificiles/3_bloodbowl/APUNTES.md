# 📚 Apuntes de estudio · Blood Bowl (JDBC + DAO) para añadirle cosas

> Material **para estudiar**: copia de la práctica 4A (`T4/practica4`) con **todo resuelto**: opciones 7–11 (J1–J5), dorsal (J6), partido con transacción (J7), mi opción 12 y las variaciones V1–V4 (opciones 13–16).
> Los enunciados están en [EJERCICIOS.java](EJERCICIOS.java). La **fórmula** para añadir métodos está en
> [6_bloodbowl_nueva_funcionalidad/APUNTES.md](../6_bloodbowl_nueva_funcionalidad/APUNTES.md).
> Aquí tienes el **mapa del código**: qué hay, dónde está y qué reutilizar.

---

## 1. Cómo está montado

```
config.xml ──> ConfiguracionXML ──> ConexionBD ──> Connection
                (lee con DOM)        (conectar, crearTablas, cerrar)
                                            │
                     ┌──────────────────────┴───────────────────────┐
               EntrenadorDAO                                    JugadorDAO      ← TODO el SQL
                     │                                               │
               Entrenador (modelo)                             Jugador (modelo) ← una fila = un objeto
                     └──────────────────────┬───────────────────────┘
                                          Main                                  ← menú: pide, valida, llama, informa
```

**Las reglas que no se rompen:** Main **no tiene SQL**. Los DAO **no tienen Scanner** ni mensajes de menú: devuelven `true/false`, listas o números, y Main decide qué decir.

**Ejecutar:** abre cualquier `.java` de esta carpeta y pulsa **F5** con la configuración **"▶ Main de la carpeta abierta (JDBC)"**. (Base de datos `bloodbowl` en el puerto 5433; los datos de prueba están en [bloodbowl.sql](bloodbowl.sql).)

---

## 2. Mapa de métodos

### EntrenadorDAO
| Método | SQL | Devuelve | Plantilla para... |
|---|---|---|---|
| `insertar(Entrenador)` | `INSERT ... VALUES (?, ?, ?)` | nada | Insertar en cualquier tabla |
| `eliminar(int id)` | `DELETE ... WHERE id = ?` | `boolean` | Borrar por id |
| `listarTodos()` | `SELECT * FROM entrenador` | `ArrayList<Entrenador>` | Cualquier SELECT de varias filas |
| `sumarPartido(int id)` | `UPDATE ... SET n_partidos = n_partidos + 1 WHERE id = ?` | `boolean` | Sumar/restar a una columna |
| `existe(int id)` | `SELECT id ... WHERE id = ?` | `boolean` | Comprobar antes de hacer algo (`resultado.next()`) |
| `cambiarRaza(raza, id)` (opción 12, mía) | `UPDATE ... SET raza = ? WHERE id = ?` | `boolean` | UPDATE con **dos** `?` |
| `jugadoresPorEntrenador()` (J3) | `LEFT JOIN` + `COUNT(j.id)` + `GROUP BY` | `ArrayList<String>` | Contar por grupo, incluidos los 0 |
| `jugarPartido(local, visitante)` (J7) | 2 UPDATE en **transacción** | `boolean` | Varias operaciones que van juntas |
| `heridosPorEntrenador()` (V3) | `LEFT JOIN ... ON ... AND j.herido = TRUE` | `ArrayList<String>` | Filtrar en el `ON` para no perder los 0 |
| `eliminarConJugadores(id)` (V4) | 2 DELETE (hijos → padre) en transacción | `int` (-1 si se cancela) | Borrar en cascada a mano |

### JugadorDAO
| Método | Lo interesante |
|---|---|
| `insertar(Jugador)` | Si no hay entrenador: `statement.setNull(4, Types.INTEGER)`. **Así se guarda un NULL** |
| `eliminar(int id)` | Igual que el de entrenador |
| `listarPorEntrenador(int)` | SELECT con `WHERE ... = ?` → lista |
| `lesionar(int id)` | `UPDATE ... SET herido = TRUE` → `boolean` |
| `curar(int id)` (J1) | `lesionar` con `FALSE` |
| `listarHeridosConEntrenador()` (J2) | `LEFT JOIN` + alias `e.nombre AS entrenador` + `null` → "sin entrenador" |
| `buscarPorNombre(texto)` (J4) | `ILIKE ?` con `"%" + texto + "%"`; `getObject("entrenador_id", Integer.class)` para el NULL |
| `cambiarEntrenador(idJugador, idEntrenador)` (J5) | Orden de los `?`: 1 = SET, 2 = WHERE |
| `retirarHeridosDeLaLiga()` (V1) / `curarHeridosDeEquipo(id)` (V2) | Devuelven `int`: **cuántas** filas |
| `insertar` / lecturas con `dorsal` (J6) | Un `?` nuevo en medio → los de detrás cambian de número |

### Main
| Método | Qué hace | Reutilízalo para... |
|---|---|---|
| `leerTexto(mensaje)` | Muestra la pregunta y devuelve lo escrito sin espacios | Pedir cualquier texto |
| `leerEntero(mensaje)` | Repite hasta que escriban un número | Pedir ids, cantidades... sin que pete con letras |
| `listarEntrenadores()` | Opción 3: muestra todos, uno por línea | **Llámalo antes de pedir un id** para que el usuario vea cuáles hay |
| `lesionarJugador()` | Opción 5: pide id → DAO → `if/else` | Plantilla de cualquier opción que cambia algo por id |
| `listarJugadoresDeEntrenador()` | Opción 4: lista + `isEmpty()` | Plantilla de cualquier listado |
| `jugarPartido()` | Opción 6: dos ids, dos llamadas al DAO | Operaciones con dos registros |

> 💡 En VS Code, **`Cmd+Shift+O`** te enseña la lista de métodos del archivo abierto. Antes de escribir algo, mira si ya existe.

---

## 3. Recetas rápidas: "si te piden X..."

| Te piden | SQL | Plantilla (método del DAO) | Devuelve |
|---|---|---|---|
| Cambiar un dato por id | `UPDATE t SET col = ? WHERE id = ?` | `sumarPartido` / `lesionar` | `boolean` |
| Poner algo a TRUE/FALSE | `UPDATE t SET col = TRUE WHERE id = ?` | `lesionar` | `boolean` |
| Listar con una condición | `SELECT * FROM t WHERE col = ?` | `listarPorEntrenador` | `ArrayList<...>` |
| Buscar por parte del nombre | `... WHERE nombre ILIKE ?` y `setString(1, "%" + texto + "%")` | `listarPorEntrenador` | `ArrayList<...>` |
| Contar / sumar / media | `SELECT COUNT(*) AS total ...` | `existe` (un `if (resultado.next())`) | `int` / `double` |
| Datos de **dos tablas** | `... LEFT JOIN entrenador e ON j.entrenador_id = e.id` | `listarPorEntrenador` | lista de `String` o de objetos |
| Por cada entrenador, cuántos... | `LEFT JOIN` + `COUNT(j.id)` + `GROUP BY e.id, e.nombre` | `listarTodos` | lista |
| Dos cambios que van juntos | `setAutoCommit(false)` ... `commit()` / `rollback()` | ver [T4_jdbc/Ej08_Transaccion](../../T4_jdbc/Ej08_Transaccion.java) | `boolean` |
| Guardar un NULL | — | `insertar` de `JugadorDAO` (`setNull`) | — |

**Los `?` se cuentan de izquierda a derecha en el SQL, empezando por 1.** El orden de los parámetros del método no importa.

---

## 4. Errores típicos (los que me han pasado)

| Lo que pasa | Por qué | Arreglo |
|---|---|---|
| Compila pero peta con `column "x" does not exist` | Error **dentro del String SQL**: Java no lo revisa | Prueba el SQL en DBeaver antes de meterlo en Java |
| `column "orco" does not exist` | Texto con comillas **dobles** en SQL | En SQL los textos van con comillas **simples**: `'orco'` |
| Se ha dejado un nombre viejo (`jugador` en vez de `entrenador`) | Al reutilizar un método parecido | Repasa **todo** el método nuevo: SQL, `set`, mensajes |
| `duplicate case label` | Dos `case` con el mismo número | Respeta la numeración del enunciado |
| La opción no aparece o dice "opción incorrecta" | Falta el `println` o el `case` | **Las dos cosas siempre juntas** |
| `ClassNotFoundException: Main` al darle a Run | VS Code ejecuta otra carpeta | Usa F5 con "▶ Main de la carpeta abierta" |
| `UnsupportedClassVersionError` | Compilado con un Java más nuevo que el que ejecuta | Compilar con `--release 17` (la tarea de F5 ya lo hace) |

---

## 5. Consejos

- **El orden de trabajo:** SQL en DBeaver → método del DAO → método en Main → menú → pruebas.
- **Prueba en DBeaver también el caso malo:** un `UPDATE` con un id que no existe **no da error**, dice `Updated Rows 0`. Por eso `return filas > 0` ya te dice si existía, sin llamar a `existe()`.
- **Nombres en camelCase** con verbo: `cambiarRaza`, no `Cambiarraza`. Lo que empieza en mayúscula parece una clase. Para renombrar en todos los sitios: cursor encima + **F2**.
- **Las 3 pruebas de siempre:** el caso bueno, un id que no existe y una entrada vacía o no válida. Y comprueba en DBeaver (F5 en la tabla) que el cambio está de verdad.
