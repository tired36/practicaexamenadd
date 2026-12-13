// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 2 · EJERCICIO 2 — PushbackReader: "mirar sin gastar"
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  El fichero pedido.txt tiene todo pegado:
 *      manzanas12peras3kiwis250uvas7
 *  Sepáralo en productos y cantidades:
 *      manzanas → 12
 *      peras → 3 ...
 *  y suma el total de unidades.
 *
 *  LA IDEA CLAVE
 *  Leemos letra a letra. ¿Cuándo termina "manzanas"? Cuando leemos
 *  el '1'... pero ese '1' YA lo hemos leído y es parte del número.
 *  ¡Lo hemos "gastado"! Con unread('1') lo DEVOLVEMOS al flujo, y la
 *  siguiente lectura lo vuelve a dar. Como leer con el dedo y
 *  echar el dedo una letra atrás.
 *
 *  - read()     → lee un carácter (devuelve int; -1 = fin)
 *  - unread(c)  → devuelve el carácter c al flujo
 *  ⚠️ unread NO toca el fichero: lo guarda en un búfer en memoria.
 *
 *  EJECUTAR:  java practica_examen/T2_flujos/Ej02_Pushback.java
 * =====================================================================
 */

import java.io.*;


public class Ej02_Pushback {


    public static void main(String[] args) {


        // ─── PASO 1 · Abrir el PushbackReader ────────────────────────
        // Se encadena sobre un FileReader (que es el que lee del fichero).
        try (PushbackReader pr = new PushbackReader(new FileReader("practica_examen/T2_flujos/pedido.txt"))) {


            // ─── PASO 2 · Variables ──────────────────────────────────
            // c es int (no char) porque read() devuelve -1 al acabar,
            // y -1 no cabe en un char.
            // StringBuilder: un String que se puede ir "alargando".
            //
            int c;
            int total = 0;


            // ─── PASO 3 · Bucle principal ────────────────────────────
            // Mientras no lleguemos al final del fichero...
            //
            while ((c = pr.read()) != -1) {


                // ─── PASO 4 · Saltar lo que no sea letra ni número ────
                // Saltos de línea, espacios, comas... no nos interesan.
                // Character.isLetterOrDigit(c) es true para letras y dígitos.
                // (Si no los saltáramos, un ',' se quedaría "devuelto"
                //  para siempre y el bucle no acabaría nunca.)
                //
                if (!Character.isLetterOrDigit(c)) continue;


                // ─── PASO 5 · Leer la PALABRA ────────────────────────
                // Acabamos de leer la primera letra. La DEVOLVEMOS para
                // que el bucle de letras la lea junto con las demás.
                // Luego leemos letras mientras sean letras.
                // Cuando leemos algo que NO es letra (un dígito), lo
                // devolvemos con unread: le pertenece al número.
                //
                pr.unread(c);
                StringBuilder palabra = new StringBuilder();
                while ((c = pr.read()) != -1 && Character.isLetter(c)) {
                    palabra.append((char) c);
                }
                if (c != -1) pr.unread(c);
                //
                // (char) c → convertimos el int a carácter para añadirlo.


                // ─── PASO 6 · Leer el NÚMERO ─────────────────────────
                // Mismo truco, pero con dígitos. Y el primer carácter que
                // NO es dígito (la 'p' de peras) → unread para la próxima palabra.
                //
                StringBuilder numero = new StringBuilder();
                while ((c = pr.read()) != -1 && Character.isDigit(c)) {
                    numero.append((char) c);
                }
                if (c != -1) pr.unread(c);


                // ─── PASO 7 · Mostrar y sumar ────────────────────────
                if (numero.length() > 0) {
                    int cantidad = Integer.parseInt(numero.toString());
                    System.out.println(palabra + " → " + cantidad);
                    total += cantidad;
                }
            }


            System.out.println("Total de unidades: " + total);


        // ─── PASO 8 · Cerrar el try ──────────────────────────────────
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}


/*
 *  SALIDA ESPERADA
 *      manzanas → 12
 *      peras → 3
 *      kiwis → 250
 *      uvas → 7
 *      Total de unidades: 272
 *
 *  PREGUNTAS DE EXAMEN (de tu práctica T2)
 *  - ¿read() modifica el fichero? → NO. Ni read ni unread.
 *  - ¿Se puede leer más de un carácter? → sí: read(char[] buffer) llena
 *    el array y devuelve cuántos ha leído.
 *  - ¿unread sin haber leído antes? → funciona: mete ese carácter delante.
 *  - ¿Y si haces unread 2 veces seguidas? → con el búfer por defecto (1)
 *    → IOException: Pushback buffer overflow.  Se agranda así:
 *        new PushbackReader(new FileReader(...), 5)   ← búfer de 5
 */
