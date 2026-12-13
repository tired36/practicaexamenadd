// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 2 · EJERCICIO 4 — LineNumberReader
 *  Nivel: ★★☆ (pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO
 *  1. Muestra texto.txt con el número de línea delante:  "1: El Granada..."
 *  2. Pide una palabra por teclado y di EN QUÉ LÍNEAS aparece.
 *  3. Di cuál es la línea más larga (su número y su longitud).
 *
 *  LA IDEA CLAVE
 *  LineNumberReader es como un BufferedReader (tiene readLine()) pero
 *  además LLEVA LA CUENTA de las líneas que ha leído: getLineNumber().
 *  Es un ejemplo de "encadenar flujos para añadir funciones":
 *      new LineNumberReader( new FileReader("texto.txt") )
 *              ↑ añade contar líneas       ↑ lee caracteres
 *
 *  EJECUTAR:  java practica_examen/T2_flujos/Ej04_LineNumberReader.java
 * =====================================================================
 */

// PASO 1 · Imports: java.io.*  y  java.util.Scanner. Clase Ej04_LineNumberReader.



// PASO 2 · Constante RUTA = "practica_examen/T2_flujos/texto.txt"



// PASO 3 · Parte 1 en el main:
//   try (LineNumberReader lnr = new LineNumberReader(new FileReader(RUTA))) {
//   bucle while ((linea = lnr.readLine()) != null)
//   dentro: println(lnr.getLineNumber() + ": " + linea)
//   PIENSA: getLineNumber() después de leer la 1ª línea, ¿vale 0 o 1?



// PASO 4 · Parte 2: pide la palabra con Scanner.
//   ¡Tienes que ABRIR OTRO LineNumberReader! El anterior ya llegó al final
//   y no se puede "rebobinar" (bueno, se puede con mark/reset, pero no lo hagas).
//   Si linea.toLowerCase().contains(palabra.toLowerCase()) → guarda el número.
//   Al final: "Aparece en las líneas: 1 2" o "No aparece".
//   Pista: puedes ir concatenando los números en un String o StringBuilder.



// PASO 5 · Parte 3: en el mismo bucle de la parte 2 (o en otro),
//   guarda int lineaMax y int longitudMax; si linea.length() > longitudMax → actualiza.



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.*;
import java.util.Scanner;

public class Ej04_LineNumberReader {

    static final String RUTA = "practica_examen/T2_flujos/texto.txt";

    public static void main(String[] args) {
        // Parte 1
        try (LineNumberReader lnr = new LineNumberReader(new FileReader(RUTA))) {
            String linea;
            while ((linea = lnr.readLine()) != null) {
                System.out.println(lnr.getLineNumber() + ": " + linea);
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Parte 2 y 3
        Scanner sc = new Scanner(System.in);
        System.out.print("\nPalabra a buscar: ");
        String palabra = sc.nextLine().trim().toLowerCase();

        StringBuilder lineasEncontradas = new StringBuilder();
        int lineaMax = 0, longitudMax = 0;
        try (LineNumberReader lnr = new LineNumberReader(new FileReader(RUTA))) {
            String linea;
            while ((linea = lnr.readLine()) != null) {
                if (linea.toLowerCase().contains(palabra)) {
                    lineasEncontradas.append(lnr.getLineNumber()).append(" ");
                }
                if (linea.length() > longitudMax) {
                    longitudMax = linea.length();
                    lineaMax = lnr.getLineNumber();
                }
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }

        if (lineasEncontradas.length() == 0) {
            System.out.println("\"" + palabra + "\" no aparece.");
        } else {
            System.out.println("Aparece en las líneas: " + lineasEncontradas);
        }
        System.out.println("Línea más larga: la " + lineaMax + " (" + longitudMax + " caracteres)");
    }
}

/*
 *
 *  RESPUESTA AL "PIENSA": vale 1. Empieza en 0 y cada readLine() lo sube en 1,
 *  así que después de leer la primera línea ya marca 1.
 */
