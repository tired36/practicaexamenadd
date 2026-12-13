// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 1 · EJERCICIO 5 — RandomAccessFile (acceso aleatorio)
 *  Nivel: ★☆☆ (guiado) — parte A fácil, parte B la "de examen"
 * =====================================================================
 *
 *  ENUNCIADO
 *  PARTE A: escribe "Titanic (1998)" y corrige el año a 1997 SIN
 *           reescribir el resto (saltando a la posición exacta).
 *  PARTE B: guarda alumnos como REGISTROS DE TAMAÑO FIJO
 *           (id, nombre, nota) y:
 *             - lee directamente el alumno nº 3 sin leer los anteriores
 *             - cambia la nota del alumno nº 2
 *
 *  LA IDEA CLAVE
 *  Con BufferedReader lees de principio a fin (acceso SECUENCIAL),
 *  como una cinta de casete. RandomAccessFile tiene un "puntero" que
 *  puedes mover donde quieras con seek(posicion), como un CD: saltas
 *  a la canción 3 directamente.
 *
 *  ¿Cómo sé dónde empieza el alumno 3? Si TODOS los registros miden lo
 *  mismo (ej: 52 bytes), el alumno n empieza en (n - 1) * 52.
 *
 *  EJECUTAR:  java practica_examen/T1_ficheros/Ej05_RandomAccess.java
 * =====================================================================
 */

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;


public class Ej05_RandomAccess {


    // ─── PASO 1 · Constantes de tamaño ───────────────────────────────
    // Cada registro =  int id      → 4 bytes
    //                  nombre      → 20 caracteres × 2 bytes cada char = 40
    //                  double nota → 8 bytes
    //                  TOTAL       → 52 bytes
    // (Tamaños que tienes que saber: int 4, long 8, double 8, char 2, boolean 1)
    //
    static final String CARPETA = "practica_examen/T1_ficheros/salida";
    static final int TAM_NOMBRE = 20;
    static final int TAM_REGISTRO = 4 + TAM_NOMBRE * 2 + 8;


    public static void main(String[] args) throws IOException {
        new File(CARPETA).mkdirs();


        // ═══════════════════ PARTE A ═══════════════════════════════
        // Modos de apertura:  "r" = solo leer   "rw" = leer y escribir
        //
        // writeBytes(texto) escribe cada letra como 1 byte.
        // "Titanic (".length() = 9 → el año empieza en la posición 9.
        // seek(9) mueve el puntero ahí y writeBytes("1997") SOBRESCRIBE
        // solo esos 4 bytes. El resto del fichero no se toca.
        //
        File peli = new File(CARPETA, "titanic.txt");
        peli.delete();
        try (RandomAccessFile raf = new RandomAccessFile(peli, "rw")) {
            raf.writeBytes("Titanic (1998): 17:00");
            raf.seek("Titanic (".length());
            raf.writeBytes("1997");
            raf.seek(0);
            System.out.println("PARTE A → " + raf.readLine());
        }
        //
        // seek(0) vuelve al principio para poder leerlo entero.
        // peli.delete() al inicio: para empezar limpio cada vez que ejecutas.


        // ═══════════════════ PARTE B ═══════════════════════════════
        File datos = new File(CARPETA, "notas.dat");
        datos.delete();
        try (RandomAccessFile raf = new RandomAccessFile(datos, "rw")) {


            // ─── PASO 2 · Escribir registros ─────────────────────────
            escribir(raf, 1, "Ana", 8.5);
            escribir(raf, 2, "Luis", 4.0);
            escribir(raf, 3, "Marta", 9.25);
            escribir(raf, 4, "Pablo", 6.0);


            // ─── PASO 3 · ¿Cuántos registros hay? ────────────────────
            // length() = tamaño del fichero en bytes. Entre 52 = registros.
            //
            System.out.println("\nPARTE B → fichero de " + raf.length() + " bytes = "
                    + (raf.length() / TAM_REGISTRO) + " registros");


            // ─── PASO 4 · Leer directamente el 3 y cambiar la nota del 2
            System.out.print("Registro 3: ");
            leer(raf, 3);
            modificarNota(raf, 2, 7.0);
            System.out.println("Nota del 2 cambiada a 7.0");


            // ─── PASO 5 · Mostrar todos ──────────────────────────────
            System.out.println("\n=== TODOS ===");
            long total = raf.length() / TAM_REGISTRO;
            for (int id = 1; id <= total; id++) {
                leer(raf, id);
            }
        }
    }


    // ─── PASO 6 · Escribir un registro ───────────────────────────────
    // 1) seek a su posición: (id - 1) * TAM_REGISTRO
    //    El (long) es porque seek pide un long (por si el fichero es enorme).
    // 2) writeInt(id)   → 4 bytes
    // 3) El nombre tiene que ocupar SIEMPRE 20 chars, mida lo que mida.
    //    StringBuilder.setLength(20) rellena con caracteres vacíos si es
    //    corto, o recorta si es largo. writeChars → 2 bytes por letra.
    // 4) writeDouble(nota) → 8 bytes
    //
    static void escribir(RandomAccessFile raf, int id, String nombre, double nota) throws IOException {
        raf.seek((long) (id - 1) * TAM_REGISTRO);
        raf.writeInt(id);
        StringBuilder sb = new StringBuilder(nombre);
        sb.setLength(TAM_NOMBRE);
        raf.writeChars(sb.toString());
        raf.writeDouble(nota);
    }


    // ─── PASO 7 · Leer un registro ───────────────────────────────────
    // Se lee EXACTAMENTE en el mismo orden y con los mismos tipos que
    // se escribió: readInt, 20 × readChar, readDouble.
    // Si la posición está más allá del final → ese registro no existe.
    // trim() quita el relleno vacío del final del nombre.
    //
    static void leer(RandomAccessFile raf, int id) throws IOException {
        long posicion = (long) (id - 1) * TAM_REGISTRO;
        if (id < 1 || posicion >= raf.length()) {
            System.out.println("No existe el registro " + id);
            return;
        }
        raf.seek(posicion);
        int idLeido = raf.readInt();
        char[] letras = new char[TAM_NOMBRE];
        for (int i = 0; i < TAM_NOMBRE; i++) {
            letras[i] = raf.readChar();
        }
        String nombre = new String(letras).trim();
        double nota = raf.readDouble();
        System.out.println(idLeido + " | " + nombre + " | " + nota);
    }


    // ─── PASO 8 · Modificar SOLO la nota ─────────────────────────────
    // La nota está después del id (4 bytes) y del nombre (40 bytes).
    // Saltamos justo ahí y escribimos 8 bytes nuevos. Nada más se toca.
    //
    static void modificarNota(RandomAccessFile raf, int id, double nueva) throws IOException {
        raf.seek((long) (id - 1) * TAM_REGISTRO + 4 + TAM_NOMBRE * 2);
        raf.writeDouble(nueva);
    }
}


/*
 *  SALIDA ESPERADA
 *      PARTE A → Titanic (1997): 17:00
 *
 *      PARTE B → fichero de 208 bytes = 4 registros
 *      Registro 3: 3 | Marta | 9.25
 *      Nota del 2 cambiada a 7.0
 *
 *      === TODOS ===
 *      1 | Ana | 8.5
 *      2 | Luis | 7.0
 *      3 | Marta | 9.25
 *      4 | Pablo | 6.0
 *
 *  PREGUNTAS DE EXAMEN
 *  - getFilePointer() → en qué posición está el puntero ahora.
 *  - ¿Qué pasa si haces seek más allá del final y escribes? El fichero
 *    crece (lo de en medio se rellena con ceros).
 *  - ¿Por qué tamaño fijo? Para poder CALCULAR dónde empieza cada registro.
 */
