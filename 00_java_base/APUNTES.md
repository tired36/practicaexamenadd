# 📚 Apuntes de estudio · Java base: menú, clases y listas

> Material **para estudiar y entender**. Esto aparece en **todos** los exámenes: si lo dominas, el resto es rellenar.

---

## 1. Qué hay en esta carpeta

| Ejercicio | Qué practicas |
|---|---|
| [Ej01_Menu](Ej01_Menu.java) | El menú con `while` + `switch` que no peta si escriben letras |
| [Ej02_ClaseYLista](Ej02_ClaseYLista.java) | Una clase modelo (`Alumno`) y un `ArrayList` de objetos |
| [Ej03_GestorAlumnos](Ej03_GestorAlumnos.java) | Las dos cosas juntas |

---

## 2. Plantillas

### El menú
```java
private static Scanner teclado = new Scanner(System.in);   // UNO para todo el programa

public static void main(String[] args) {
    int opcion;
    do {
        mostrarMenu();
        opcion = leerEntero("Elige una opción: ");
        switch (opcion) {
            case 1 -> opcionUno();
            case 2 -> opcionDos();
            case 0 -> System.out.println("¡Hasta luego!");
            default -> System.out.println("Opción incorrecta.");
        }
    } while (opcion != 0);
}
```
- **Una opción = un método.** El `switch` solo llama; así el `main` se lee de un vistazo.
- Al añadir una opción: el `println` del menú **y** el `case`, siempre las dos cosas.
- `case 1 -> ...;` (sin `break`) y `case 1: ...; break;` hacen lo mismo. Si usas `:`, **no olvides el `break`**.

### Los dos métodos auxiliares para el teclado
```java
private static String leerTexto(String mensaje) {
    System.out.print(mensaje);
    return teclado.nextLine().trim();
}

private static int leerEntero(String mensaje) {
    while (true) {
        try {
            return Integer.parseInt(leerTexto(mensaje));
        } catch (NumberFormatException e) {
            System.out.println("Escribe un número.");
        }
    }
}
// leerDecimal: igual, con Double.parseDouble(leerTexto(mensaje).replace(',', '.'))
```
**Por qué siempre `nextLine()` y no `nextInt()`:** `nextInt()` deja el Enter sin leer y el siguiente `nextLine()` se lo come (lee una línea vacía). Además, con letras lanza `InputMismatchException` y deja la entrada atascada.

### La clase modelo
```java
public class Alumno {
    private String nombre;               // atributos privados
    private double nota;

    public Alumno(String nombre, double nota) {    // constructor
        this.nombre = nombre;                      // this.nombre = el atributo; nombre = el parámetro
        this.nota = nota;
    }

    public String getNombre() { return nombre; }   // getters / setters
    public void setNota(double nota) { this.nota = nota; }

    @Override
    public String toString() {                     // lo que sale al hacer println(alumno)
        return nombre + " - " + nota;
    }
}
```

### Operaciones con un `ArrayList`
| Quiero... | Código |
|---|---|
| Crear | `ArrayList<Alumno> lista = new ArrayList<>();` |
| Añadir | `lista.add(a);` |
| Recorrer | `for (Alumno a : lista) { ... }` |
| ¿Está vacía? | `lista.isEmpty()` |
| Cuántos | `lista.size()` |
| Buscar | `for` + `if (a.getNombre().equalsIgnoreCase(buscado))` |
| Máximo | variable `mejor = null` antes del `for`; `if (mejor == null \|\| a.getNota() > mejor.getNota()) mejor = a;` |
| Media | `suma` y luego `suma / lista.size()` (comprueba antes que no esté vacía) |
| Borrar mientras recorres | `lista.removeIf(a -> a.getNombre().equals(nombre));` (con un `for-each` normal salta `ConcurrentModificationException`) |

---

## 3. Errores típicos

| Lo que pasa | Por qué |
|---|---|
| El menú se salta una pregunta | `nextInt()` dejó el Enter pendiente → usa `nextLine()` |
| `InputMismatchException` | Letras en un `nextInt()` → usa `leerEntero` |
| `==` con Strings da `false` | Los textos se comparan con `.equals()`, no con `==` |
| `println(alumno)` sale `Alumno@1b6d3586` | Falta `toString()` |
| `non-static method cannot be referenced from a static context` | Llamas a un método sin `static` desde el `main` |
| `ConcurrentModificationException` | Borrar de una lista dentro de su `for-each` |
| No cerrar el `Scanner`... ¿está mal? | Al revés: **no lo cierres**. `sc.close()` cierra `System.in` para todo el programa |

---

## 4. Consejos

- **Nombres que digan lo que hacen:** métodos con verbo y en camelCase (`listarAlumnos`, `leerEntero`); clases en mayúscula (`Alumno`).
- **Valida antes de actuar:** texto vacío → mensaje y `return`; lista vacía → mensaje.
- **Primero que funcione el caso normal, luego los raros** (vacío, no existe, letras en vez de números).
