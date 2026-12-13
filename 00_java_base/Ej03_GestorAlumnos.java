// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  JAVA BASE · EJERCICIO 3 — Juntarlo todo: menú + clase + lista
 *  Nivel: ★★☆ (pistas; la solución está ABAJO DEL todo, no bajes aún)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Gestor de alumnos en memoria con este menú:
 *      1. Añadir alumno      (pide nombre y nota)
 *      2. Listar alumnos
 *      3. Buscar por nombre
 *      4. Mejor nota
 *      5. Borrar por nombre
 *      0. Salir
 *
 *  CÓMO HACERLO
 *  Ahora ya NO te doy las líneas. Te digo qué hacer y qué usar.
 *  Escribe tú el código en cada hueco. Si te atascas en un paso,
 *  baja a la SOLUCIÓN y mira SOLO ese trocito.
 *
 *  EJECUTAR:  java practica_examen/00_java_base/Ej03_GestorAlumnos.java
 * =====================================================================
 */

// PASO 1 · Imports: necesitas Scanner y ArrayList (los dos en java.util).



// PASO 2 · Clase pública Ej03_GestorAlumnos.
//   Dentro, como atributos static:
//   - un Scanner "teclado"
//   - un ArrayList<Alumno> "alumnos"
//   ¿Por qué static y fuera del main? Para que TODOS los métodos los vean.



// PASO 3 · static class Alumno con nombre (String) y nota (double).
//   Constructor, getNombre(), getNota() y toString() → "Ana - 8.5"



// PASO 4 · main con el do-while + switch (copia el esqueleto del Ej01).
//   case 1 -> anadir();  case 2 -> listar();  case 3 -> buscar();
//   case 4 -> mejorNota();  case 5 -> borrar();  case 0 -> adiós



// PASO 5 · leerEntero() y leerDouble().
//   Igual que en Ej01, pero leerDouble usa Double.parseDouble(...).
//   Truco: .replace(',', '.') antes de parsear, para que "7,5" también valga.



// PASO 6 · anadir(): pide nombre y nota, crea new Alumno(...) y alumnos.add(...).



// PASO 7 · listar(): si alumnos.isEmpty() → "No hay alumnos" y return;
//   si no, for-each y println de cada uno.



// PASO 8 · buscar(): pide un nombre, recorre, compara con equalsIgnoreCase.
//   Usa un boolean encontrado para decir "no existe" al final.



// PASO 9 · mejorNota(): si está vacía, aviso y return.
//   Alumno mejor = alumnos.get(0);  luego recorre y si a.getNota() > mejor.getNota()
//   entonces mejor = a.  Al final muestra "mejor".



// PASO 10 · borrar(): pide nombre. La forma más corta:
//   boolean borrado = alumnos.removeIf(a -> a.getNombre().equalsIgnoreCase(nombre));
//   removeIf devuelve true si ha borrado alguno.
//   (¿Por qué no borrar dentro de un for-each? Porque lanza
//    ConcurrentModificationException: no se puede cambiar una lista mientras la recorres así.)



// PASO 11 · Cierra la clase.



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 *        (solo para corregir o desatascarte en un paso concreto)
 * =====================================================================
 *
*/

import java.util.ArrayList;
import java.util.Scanner;

public class Ej03_GestorAlumnos {

    static Scanner teclado = new Scanner(System.in);
    static ArrayList<Alumno> alumnos = new ArrayList<>();

    static class Alumno {
        private String nombre;
        private double nota;

        public Alumno(String nombre, double nota) {
            this.nombre = nombre;
            this.nota = nota;
        }
        public String getNombre() { return nombre; }
        public double getNota() { return nota; }

        @Override
        public String toString() { return nombre + " - " + nota; }
    }

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n1. Añadir  2. Listar  3. Buscar  4. Mejor nota  5. Borrar  0. Salir");
            System.out.print("Elige: ");
            opcion = leerEntero();
            switch (opcion) {
                case 1 -> anadir();
                case 2 -> listar();
                case 3 -> buscar();
                case 4 -> mejorNota();
                case 5 -> borrar();
                case 0 -> System.out.println("Adiós");
                default -> System.out.println("Opción no válida");
            }
        } while (opcion != 0);
    }

    static int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Número no válido, otra vez: ");
            }
        }
    }

    static double leerDouble() {
        while (true) {
            try {
                return Double.parseDouble(teclado.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.print("Número no válido, otra vez: ");
            }
        }
    }

    static void anadir() {
        System.out.print("Nombre: ");
        String nombre = teclado.nextLine();
        System.out.print("Nota: ");
        double nota = leerDouble();
        alumnos.add(new Alumno(nombre, nota));
        System.out.println("Alumno añadido.");
    }

    static void listar() {
        if (alumnos.isEmpty()) {
            System.out.println("No hay alumnos.");
            return;
        }
        for (Alumno a : alumnos) {
            System.out.println(a);
        }
    }

    static void buscar() {
        System.out.print("Nombre a buscar: ");
        String nombre = teclado.nextLine();
        boolean encontrado = false;
        for (Alumno a : alumnos) {
            if (a.getNombre().equalsIgnoreCase(nombre)) {
                System.out.println(a);
                encontrado = true;
            }
        }
        if (!encontrado) System.out.println("No existe.");
    }

    static void mejorNota() {
        if (alumnos.isEmpty()) {
            System.out.println("No hay alumnos.");
            return;
        }
        Alumno mejor = alumnos.get(0);
        for (Alumno a : alumnos) {
            if (a.getNota() > mejor.getNota()) mejor = a;
        }
        System.out.println("Mejor nota: " + mejor);
    }

    static void borrar() {
        System.out.print("Nombre a borrar: ");
        String nombre = teclado.nextLine();
        boolean borrado = alumnos.removeIf(a -> a.getNombre().equalsIgnoreCase(nombre));
        System.out.println(borrado ? "Borrado." : "No existe.");
    }
}

/*
 */
