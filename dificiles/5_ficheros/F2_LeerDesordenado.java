/*
 * =====================================================================
 *  DIFÍCILES · F2 — DataStreams: ¿qué pasa si lees en otro orden?
 *  Nivel: ★★☆ (predice y luego ejecuta)
 * =====================================================================
 *
 *  Este programa YA ESTÁ ESCRITO. Escribe en binario:
 *      writeInt(5)   writeInt(10)   writeUTF("Hola")   writeDouble(2.5)
 *
 *  y luego lo lee de 4 formas distintas. ANTES DE EJECUTARLO, apunta para
 *  cada prueba: ¿da error? ¿cuál? ¿o lee valores raros sin error?
 *
 *    Prueba 1: lo lee en el MISMO orden y tipos.
 *    Prueba 2: lee readDouble() en vez de los dos readInt().
 *    Prueba 3: lee readUTF() lo primero.
 *    Prueba 4: lo lee bien y luego intenta leer un readInt() de más.
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java practica_examen/dificiles/5_ficheros/F2_LeerDesordenado.java
 * =====================================================================
 */

import java.io.*;

public class F2_LeerDesordenado {

    static final String RUTA = "practica_examen/dificiles/5_ficheros/datos.bin";

    public static void main(String[] args) throws IOException {
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(RUTA))) {
            dos.writeInt(5);
            dos.writeInt(10);
            dos.writeUTF("Hola");
            dos.writeDouble(2.5);
            System.out.println("Escrito: int 5, int 10, UTF \"Hola\", double 2.5  → " + dos.size() + " bytes\n");
        }

        // ── Prueba 1: el mismo orden ──
        try (DataInputStream dis = abrir()) {
            System.out.println("Prueba 1: " + dis.readInt() + ", " + dis.readInt() + ", "
                    + dis.readUTF() + ", " + dis.readDouble());
        } catch (IOException e) {
            System.out.println("Prueba 1: ERROR " + e);
        }

        // ── Prueba 2: un double donde había dos int ──
        try (DataInputStream dis = abrir()) {
            System.out.println("Prueba 2: readDouble() = " + dis.readDouble() + ", luego readUTF() = " + dis.readUTF());
        } catch (IOException e) {
            System.out.println("Prueba 2: ERROR " + e);
        }

        // ── Prueba 3: un UTF lo primero ──
        try (DataInputStream dis = abrir()) {
            System.out.println("Prueba 3: readUTF() = \"" + dis.readUTF() + "\"");
        } catch (IOException e) {
            System.out.println("Prueba 3: ERROR " + e);
        }

        // ── Prueba 4: leer de más ──
        try (DataInputStream dis = abrir()) {
            dis.readInt(); dis.readInt(); dis.readUTF(); dis.readDouble();
            System.out.println("Prueba 4: todo leído bien, ahora un readInt() de más...");
            System.out.println("Prueba 4: " + dis.readInt());
        } catch (EOFException e) {
            System.out.println("Prueba 4: EOFException → no quedan bytes (es la forma NORMAL de saber que se acabó)");
        } catch (IOException e) {
            System.out.println("Prueba 4: ERROR " + e);
        }
    }

    static DataInputStream abrir() throws IOException {
        return new DataInputStream(new FileInputStream(RUTA));
    }
}

/* =====================================================================
 *                       ⬇️  RESPUESTAS  ⬇️
 * =====================================================================
 *
 *  LA IDEA: en el fichero no hay nada que diga "esto es un int" o "esto es
 *  un String". Son bytes seguidos. Cada readX coge los bytes que le tocan
 *  y los interpreta a su manera.
 *
 *      bytes:  [00 00 00 05] [00 00 00 0A] [00 04 'H' 'o' 'l' 'a'] [8 bytes del 2.5]
 *               int 5         int 10        UTF: 2 de longitud + 4   double
 *
 *  Prueba 1: 5, 10, Hola, 2.5. Todo bien.
 *
 *  Prueba 2: readDouble coge 8 bytes (los dos int juntos) → un número
 *     rarísimo, del orden de 1e-313. SIN ERROR. Luego readUTF sigue
 *     bien porque, por casualidad, los dos int miden lo mismo que un double.
 *     → Lo peligroso: no avisa. Te enteras porque los números no tienen sentido.
 *
 *  Prueba 3: readUTF lee los 2 primeros bytes como LONGITUD del texto
 *     (00 00 → 0) → devuelve "" (texto vacío). SIN ERROR.
 *     (Si la longitud saliera más grande que lo que queda → EOFException.
 *      Y si los bytes no fueran texto válido → UTFDataFormatException.)
 *
 *  Prueba 4: EOFException. Por eso al leer "hasta el final" se hace
 *     while (true) { ... } y se sale capturando EOFException.
 *
 *  REGLA DE ORO: leer EXACTAMENTE en el mismo orden y con los mismos tipos
 *  con los que se escribió.
 */
