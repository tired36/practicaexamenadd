/*
 * =====================================================================
 *  DIFÍCILES · F1 — RandomAccessFile: calcular posiciones
 *  Nivel: ★★☆ (el programa te dice si lo has calculado bien)
 * =====================================================================
 *
 *  Fichero de empleados con registros de TAMAÑO FIJO:
 *      int codigo   +   nombre de 15 caracteres (writeChars)   +   int edad   +   double sueldo
 *
 *  Tamaños que tienes que saber:
 *      int 4 · long 8 · double 8 · char 2 (writeChar/writeChars) · boolean 1
 *      writeUTF → 2 + longitud del texto (VARIABLE: no sirve para tamaño fijo)
 *
 *  ENUNCIADO
 *  1. Calcula en un papel y rellena las 3 constantes de abajo (ahora valen 0):
 *       TAM_REGISTRO       → cuántos bytes mide cada empleado
 *       DESP_EDAD          → dentro de un registro, en qué byte empieza la edad
 *       DESP_SUELDO        → dentro de un registro, en qué byte empieza el sueldo
 *  2. Ejecuta: el programa escribe 5 empleados y lee el sueldo y la edad del
 *     empleado 4 usando TUS constantes. Te dice si has acertado.
 *  3. Escribe subirSueldo(raf, numero, porcentaje): sube el sueldo de un
 *     empleado SIN tocar nada más del registro. Descomenta su llamada en el main.
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java practica_examen/dificiles/5_ficheros/F1_CalcularPosiciones.java
 * =====================================================================
 */

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class F1_CalcularPosiciones {

    static final int TAM_NOMBRE = 15;

    // ✅ PASO 1 RESUELTO. Cuentas (en el orden en que se escriben):
    //     codigo (int) 4  +  nombre 15 chars × 2 = 30  +  edad (int) 4  +  sueldo (double) 8
    //     byte:  0      4                        34      38        46
    //            |codigo|        nombre          | edad  | sueldo  |
    static final int TAM_REGISTRO = 4 + TAM_NOMBRE * 2 + 4 + 8;   // = 46: la suma de todos los campos
    static final int DESP_EDAD = 4 + TAM_NOMBRE * 2;              // = 34: lo que ocupa lo que va ANTES de la edad
    static final int DESP_SUELDO = 4 + TAM_NOMBRE * 2 + 4;        // = 38: lo que va antes del sueldo

    static final String RUTA = "practica_examen/dificiles/5_ficheros/empleados.dat";

    public static void main(String[] args) throws IOException {
        new File(RUTA).delete();   // empezar limpio cada vez

        try (RandomAccessFile raf = new RandomAccessFile(RUTA, "rw")) {
            // Escribe 5 empleados SEGUIDOS (sin seek: el puntero avanza solo)
            escribir(raf, 1, "Ana", 25, 1800.0);
            escribir(raf, 2, "Luis", 31, 2100.0);
            escribir(raf, 3, "Marta", 45, 3200.0);
            escribir(raf, 4, "Pablo", 28, 2400.0);
            escribir(raf, 5, "Sara", 39, 2750.0);

            long tamReal = raf.length() / 5;
            System.out.println("Cada registro mide de verdad: " + tamReal + " bytes");
            System.out.println("Tú has puesto TAM_REGISTRO = " + TAM_REGISTRO
                    + (TAM_REGISTRO == tamReal ? "  ✔ BIEN" : "  ✘ revisa la cuenta"));

            if (TAM_REGISTRO == 0) {
                System.out.println("\nRellena primero las constantes del PASO 1.");
                return;
            }

            // Lee la edad y el sueldo del empleado 4 saltando directamente
            int numero = 4;
            raf.seek((long) (numero - 1) * TAM_REGISTRO + DESP_EDAD);
            int edad = raf.readInt();
            raf.seek((long) (numero - 1) * TAM_REGISTRO + DESP_SUELDO);
            double sueldo = raf.readDouble();

            System.out.println("\nEmpleado 4 leído con tus constantes → edad " + edad + ", sueldo " + sueldo);
            System.out.println(edad == 28 && sueldo == 2400.0
                    ? "✔ ¡Perfecto! Has calculado bien las posiciones."
                    : "✘ Debería ser edad 28 y sueldo 2400.0. Revisa DESP_EDAD y DESP_SUELDO.");

            // ✅ PASO 3 resuelto: subir un 10% el sueldo del empleado 4 y comprobarlo
            subirSueldo(raf, 4, 10);
            raf.seek((long) (4 - 1) * TAM_REGISTRO + DESP_SUELDO);
            System.out.println("\nSueldo del 4 tras subir un 10%: " + raf.readDouble() + "  (debería ser 2640.0)");
        }
    }

    static void escribir(RandomAccessFile raf, int codigo, String nombre, int edad, double sueldo) throws IOException {
        raf.writeInt(codigo);
        StringBuilder sb = new StringBuilder(nombre);
        sb.setLength(TAM_NOMBRE);            // siempre 15 caracteres (rellena o corta)
        raf.writeChars(sb.toString());
        raf.writeInt(edad);
        raf.writeDouble(sueldo);
    }

    // ✅ PASO 3 RESUELTO: sube el sueldo de un empleado SIN tocar nada más del registro
    //   1. seek a la posición del sueldo de ese empleado
    //   2. readDouble()  → ¡OJO! leer MUEVE el puntero 8 bytes hacia delante
    //   3. vuelve a hacer seek a la MISMA posición antes de escribir
    //   4. writeDouble(nuevo)
    // Fallo típico: olvidar el 2º seek → writeDouble escribe DESPUÉS del sueldo, encima del
    // siguiente empleado. No da error: destroza el registro de al lado.
    static void subirSueldo(RandomAccessFile raf, int numero, double porcentaje) throws IOException {
        long pos = (long) (numero - 1) * TAM_REGISTRO + DESP_SUELDO;   // numero empieza en 1 → (numero - 1)
        raf.seek(pos);
        double actual = raf.readDouble();             // ahora el puntero está en pos + 8
        raf.seek(pos);                                // ¡volver a la misma posición!
        raf.writeDouble(actual * (1 + porcentaje / 100));
    }

}

/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
 *  CUENTAS
 *      codigo 4  +  nombre 15 × 2 = 30  +  edad 4  +  sueldo 8   =  46 bytes
 *
 *      byte:  0      4                        34      38        46
 *             |codigo|        nombre          | edad  | sueldo  |
 *
 *      TAM_REGISTRO = 46
 *      DESP_EDAD    = 4 + 30      = 34
 *      DESP_SUELDO  = 4 + 30 + 4  = 38
 *
 *      Empleado 4 empieza en (4 - 1) × 46 = 138 → su sueldo está en 138 + 38 = 176.
 *
 *  subirSueldo
 *
 *      static void subirSueldo(RandomAccessFile raf, int numero, double porcentaje) throws IOException {
 *          long pos = (long) (numero - 1) * TAM_REGISTRO + DESP_SUELDO;
 *          raf.seek(pos);
 *          double actual = raf.readDouble();      // el puntero ahora está en pos + 8
 *          raf.seek(pos);                         // ¡volver! si no, escribes en el siguiente registro
 *          raf.writeDouble(actual * (1 + porcentaje / 100));
 *      }
 *
 *  EL FALLO TÍPICO: olvidar el segundo seek. Entonces writeDouble escribe
 *  justo DESPUÉS del sueldo, es decir, encima del código y el principio del
 *  nombre del empleado 5. No da error: destroza el siguiente registro.
 */
