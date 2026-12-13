// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  JAVA BASE · EJERCICIO 1 — El menú que sale en TODOS los exámenes
 *  Nivel: ★☆☆ (guiado: cada línea está explicada)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Haz un programa con este menú, que se repita hasta pulsar 0:
 *      1. Saludar           → pide tu nombre y te saluda
 *      2. Sumar             → pide dos números y muestra la suma
 *      3. Tabla             → pide un número y muestra su tabla del 1 al 10
 *      0. Salir
 *  Si el usuario escribe letras en vez de un número, NO debe petar.
 *
 *  QUÉ VAS A APRENDER
 *  - Scanner para leer del teclado.
 *  - do-while + switch: el esqueleto de cualquier menú.
 *  - Por qué usamos nextLine() + parseInt() y no nextInt().
 *  - try/catch para que el programa no explote.
 *
 *  CÓMO USAR ESTE FICHERO
 *  Lee cada PASO. Las líneas que empiezan por  // ESCRIBE:  son el código:
 *  escríbelas TÚ debajo, en el hueco, respetando la sangría.
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java practica_examen/00_java_base/Ej01_Menu.java
 * =====================================================================
 */

// ─── PASO 1 · El import ──────────────────────────────────────────────
// Scanner NO viene "de serie": vive en el paquete java.util.
// Si no lo importas, Java te dirá "cannot find symbol Scanner".
//
import java.util.Scanner;


// ─── PASO 2 · La clase ───────────────────────────────────────────────
// En Java todo va dentro de una clase. La clase pública tiene que
// llamarse EXACTAMENTE igual que el fichero (Ej01_Menu).
//
public class Ej01_Menu {


    // ─── PASO 3 · Un Scanner para todo el programa ───────────────────
    // Lo ponemos FUERA del main y como "static" para que todos los
    // métodos (saludar, sumar...) puedan usar el mismo teclado.
    // System.in = el teclado.
    //
    static Scanner teclado = new Scanner(System.in);


    // ─── PASO 4 · El main: donde empieza el programa ─────────────────
    // Siempre se escribe igual. Apréndetelo de memoria.
    //
    public static void main(String[] args) {


        // ─── PASO 5 · La variable de la opción ───────────────────────
        // La declaramos ANTES del do-while porque la usamos en la
        // condición del final (while (opcion != 0)). Si la declaras
        // dentro del do { }, al llegar al while ya no "existe".
        //
        int opcion;


        // ─── PASO 6 · El do-while ────────────────────────────────────
        // ¿Por qué do-while y no while? Porque el menú tiene que salir
        // AL MENOS UNA VEZ. do-while primero ejecuta y luego pregunta.
        //
        do {


            // ─── PASO 7 · Pintar el menú ─────────────────────────────
            // "\n" es un salto de línea, para que no salga todo pegado.
            // print (sin ln) deja el cursor en la misma línea para que
            // el usuario escriba al lado de "Elige: ".
            //
            System.out.println("\n=== MENÚ ===");
            System.out.println("1. Saludar");
            System.out.println("2. Sumar dos números");
            System.out.println("3. Tabla de multiplicar");
            System.out.println("0. Salir");
            System.out.print("Elige: ");


            // ─── PASO 8 · Leer la opción ─────────────────────────────
            // Usamos NUESTRO método leerEntero() (lo escribimos abajo),
            // que nunca peta aunque metan letras.
            //
            opcion = leerEntero();


            // ─── PASO 9 · El switch ──────────────────────────────────
            // Con flechas (->) NO hace falta poner break: solo se ejecuta
            // ese caso. "default" = cualquier otro número.
            // Cada opción llama a un método: así el main queda limpio y
            // si mañana te piden una opción nueva, solo añades:
            //   1) una línea en el menú  2) un case  3) un método.
            //
            switch (opcion) {
                case 1 -> saludar();
                case 2 -> sumar();
                case 3 -> tabla();
                case 0 -> System.out.println("¡Adiós!");
                default -> System.out.println("Opción no válida");
            }


        // ─── PASO 10 · Cerrar el do-while y el main ──────────────────
        // Mientras la opción NO sea 0, vuelve arriba.
        //
        } while (opcion != 0);
    }


    // ─── PASO 11 · Leer un número SIN que el programa pete ───────────
    // ¿Por qué no teclado.nextInt()? Porque nextInt() lee el número
    // pero deja el "Enter" pendiente, y el siguiente nextLine() lee
    // una línea vacía. Con nextLine() + Integer.parseInt() nos lo
    // quitamos de encima.
    //
    // Si escriben "hola", parseInt lanza NumberFormatException.
    // La capturamos con catch y volvemos a pedir. El while(true) se
    // repite hasta que el return se ejecuta (cuando el número es bueno).
    // trim() quita espacios de delante y detrás (" 3 " → "3").
    //
    static int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Eso no es un número. Prueba otra vez: ");
            }
        }
    }


    // ─── PASO 12 · Opción 1: saludar ─────────────────────────────────
    // void = no devuelve nada, solo hace cosas.
    // nextLine() devuelve un String con lo que se escribió.
    //
    static void saludar() {
        System.out.print("¿Cómo te llamas? ");
        String nombre = teclado.nextLine();
        System.out.println("¡Hola, " + nombre + "!");
    }


    // ─── PASO 13 · Opción 2: sumar ───────────────────────────────────
    // Reutilizamos leerEntero(): para eso lo hicimos un método aparte.
    //
    static void sumar() {
        System.out.print("Primer número: ");
        int a = leerEntero();
        System.out.print("Segundo número: ");
        int b = leerEntero();
        System.out.println(a + " + " + b + " = " + (a + b));
    }
    //
    // OJO con los paréntesis en (a + b): sin ellos, Java pegaría los
    // números como texto: "2 + 3 = 23". Con ellos primero suma: "= 5".


    // ─── PASO 14 · Opción 3: tabla de multiplicar ────────────────────
    // Un for clásico: empieza en 1, mientras i <= 10, suma 1 cada vez.
    //
    static void tabla() {
        System.out.print("¿Qué tabla? ");
        int n = leerEntero();
        for (int i = 1; i <= 10; i++) {
            System.out.println(n + " x " + i + " = " + (n * i));
        }
    }


// ─── PASO 15 · Cerrar la clase ───────────────────────────────────────
}


/*
 *  SALIDA ESPERADA (ejemplo)
 *      === MENÚ ===
 *      1. Saludar ...
 *      Elige: hola
 *      Eso no es un número. Prueba otra vez: 2
 *      Primer número: 4
 *      Segundo número: 5
 *      4 + 5 = 9
 *
 *  PARA PENSAR (preguntas típicas)
 *  - ¿Por qué do-while y no while?  → porque el menú se muestra mínimo 1 vez.
 *  - ¿Qué pasa si quitas el try/catch y escribes letras? → NumberFormatException y el programa muere.
 *  - Con el switch "clásico" (case 1: ... ) hay que poner break; si no, sigue ejecutando los de abajo.
 *
 *  RETO EXTRA (sin ayuda)
 *  Añade la opción "4. Par o impar" (pista: n % 2 == 0 significa par).
 */
