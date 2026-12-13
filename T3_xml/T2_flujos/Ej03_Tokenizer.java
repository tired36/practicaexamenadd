// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 2 · EJERCICIO 3 — StreamTokenizer: trocear texto
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Lee texto.txt y saca:
 *    - cuántas palabras y cuántos números hay
 *    - la suma de todos los números
 *    - la palabra más larga
 *    - cuántas líneas tiene
 *
 *  LA IDEA CLAVE
 *  StreamTokenizer corta el texto en "tokens" (trozos) y te dice de
 *  qué TIPO es cada uno. Tú vas pidiendo el siguiente con nextToken()
 *  y miras:
 *      st.ttype  → el tipo del token:
 *          StreamTokenizer.TT_WORD    → palabra   (el texto está en st.sval)
 *          StreamTokenizer.TT_NUMBER  → número    (el valor está en st.nval, ¡double!)
 *          StreamTokenizer.TT_EOL     → fin de línea (solo si lo activas)
 *          StreamTokenizer.TT_EOF     → fin del fichero
 *
 *  Truco para acordarte: sval = String value, nval = Number value.
 *
 *  EJECUTAR:  java practica_examen/T2_flujos/Ej03_Tokenizer.java
 * =====================================================================
 */

import java.io.*;


public class Ej03_Tokenizer {


    public static void main(String[] args) {


        // ─── PASO 1 · Crear el tokenizer ─────────────────────────────
        // Se encadena: StreamTokenizer( FileReader( ruta ) ).
        // (También vale con un BufferedReader en medio.)
        //
        try (FileReader fr = new FileReader("practica_examen/T2_flujos/texto.txt")) {
            StreamTokenizer st = new StreamTokenizer(fr);


            // ─── PASO 2 · Que nos avise de los saltos de línea ───────
            // Por defecto los ignora. Con esto devuelve TT_EOL en cada uno.
            //
                st.eolIsSignificant(true);


            // ─── PASO 3 · Contadores ─────────────────────────────────
                int palabras = 0, numeros = 0, lineas = 0;
                double suma = 0;
                String masLarga = "";


            // ─── PASO 4 · El bucle ───────────────────────────────────
            // nextToken() avanza al siguiente token y DEVUELVE su tipo.
            // Repetimos hasta que el tipo sea TT_EOF (se acabó el fichero).
            // Dentro, un switch sobre st.ttype para saber qué es.
            //
                while (st.nextToken() != StreamTokenizer.TT_EOF) {
                    switch (st.ttype) {
                        case StreamTokenizer.TT_WORD -> {
                            palabras++;
                            if (st.sval.length() > masLarga.length()) {
                                masLarga = st.sval;
                            }
                        }
                        case StreamTokenizer.TT_NUMBER -> {
                            numeros++;
                            suma += st.nval;
                        }
                        case StreamTokenizer.TT_EOL -> lineas++;
                    }
                }
            //
            // Las llaves { } en un case con flecha son para poder poner
            // VARIAS instrucciones. Si es solo una (como lineas++), no hacen falta.


            // ─── PASO 5 · Resultados ─────────────────────────────────
            // %.0f = double sin decimales (nval siempre es double).
            //
                System.out.println("Palabras: " + palabras);
                System.out.println("Números: " + numeros);
                System.out.printf("Suma de los números: %.0f%n", suma);
                System.out.println("Palabra más larga: " + masLarga);
                System.out.println("Líneas: " + lineas);


        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}


/*
 *  SALIDA ESPERADA
 *      Palabras: 26
 *      Números: 6
 *      Suma de los números: 36514
 *      Palabra más larga: temporada
 *      Líneas: 4
 *
 *  OJO / CURIOSIDADES (preguntas trampa)
 *  - nval SIEMPRE es double: 38 llega como 38.0.
 *  - "79." lo lee como el número 79 (el punto lo toma como decimal).
 *  - Las tildes y la ñ cuentan como letras → "Carmenes" bien, "días" también.
 *  - Si no pones eolIsSignificant(true), nunca verás TT_EOL.
 *  - st.lineno() te dice en qué línea va, otra forma de contarlas.
 *
 *  RETO EXTRA (sin ayuda)
 *  Muestra cada número junto con la línea en la que aparece (usa st.lineno()).
 */
