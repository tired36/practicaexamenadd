// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 2 · EJERCICIO 1 — DataOutputStream / DataInputStream
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Guarda en un fichero BINARIO (productos.bin) varios productos:
 *      nombre (String), stock (int), precio (double), oferta (boolean)
 *  Después léelos todos hasta el final y muestra el valor total del
 *  almacén (stock × precio).
 *
 *  LA IDEA CLAVE
 *  - Con FileWriter guardas TEXTO: el número 650 son 3 caracteres '6','5','0'.
 *  - Con DataOutputStream guardas el TIPO tal cual en binario:
 *    un int son siempre 4 bytes, un double 8, un boolean 1.
 *    Si abres el .bin con el bloc de notas verás "basura": es normal.
 *  - REGLA DE ORO: hay que LEER EN EL MISMO ORDEN Y TIPOS en que se
 *    ESCRIBIÓ. Si no, no da error... ¡pero salen números locos!
 *
 *  EJECUTAR:  java practica_examen/T2_flujos/Ej01_DataStreams.java
 * =====================================================================
 */

import java.io.*;


public class Ej01_DataStreams {


    static final String RUTA = "practica_examen/T2_flujos/productos.bin";


    public static void main(String[] args) {


        // ─── PASO 1 · Los datos en arrays paralelos ──────────────────
        // La posición 0 de cada array es el producto 0, etc.
        //
        String[] nombres = {"Portátil", "Ratón", "Teclado", "Monitor"};
        int[] stocks = {10, 50, 0, 7};
        double[] precios = {650.0, 25.5, 45.99, 189.9};
        boolean[] ofertas = {false, true, false, true};


        // ─── PASO 2 · ESCRIBIR en binario ────────────────────────────
        // Se encadena: DataOutputStream ( FileOutputStream ( ruta ) )
        //   - FileOutputStream sabe escribir BYTES en un fichero.
        //   - DataOutputStream le añade la capacidad de escribir TIPOS.
        // writeUTF → String   writeInt → int   writeDouble → double
        // writeBoolean → boolean
        //
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(RUTA))) {
            for (int i = 0; i < nombres.length; i++) {
                dos.writeUTF(nombres[i]);
                dos.writeInt(stocks[i]);
                dos.writeDouble(precios[i]);
                dos.writeBoolean(ofertas[i]);
            }
            System.out.println("Escritos " + nombres.length + " productos. Tamaño: " + dos.size() + " bytes");
        } catch (IOException e) {
            System.out.println("Error al escribir: " + e.getMessage());
        }


        // ─── PASO 3 · LEER hasta el final ────────────────────────────
        // Problema: no sabemos cuántos productos hay en el fichero.
        // Truco: while (true) y leemos hasta que Java lance
        // EOFException (End Of File = "ya no queda nada").
        // Esa excepción NO es un error aquí: es la señal de "fin".
        //
        // OJO al orden de los catch: EOFException es "hija" de
        // IOException, así que tiene que ir ANTES. Si pones IOException
        // primero, Java no compila (la de abajo nunca se alcanzaría).
        //
        double valorTotal = 0;
        System.out.println("\n=== PRODUCTOS ===");
        try (DataInputStream dis = new DataInputStream(new FileInputStream(RUTA))) {
            while (true) {
                String nombre = dis.readUTF();
                int stock = dis.readInt();
                double precio = dis.readDouble();
                boolean oferta = dis.readBoolean();
        
                System.out.printf("%-10s stock: %3d  precio: %7.2f  %s%n",
                        nombre, stock, precio, oferta ? "¡OFERTA!" : "");
                valorTotal += stock * precio;
            }
        } catch (EOFException e) {
            System.out.println("--- Fin del fichero ---");
        } catch (IOException e) {
            System.out.println("Error al leer: " + e.getMessage());
        }
        System.out.printf("Valor total del almacén: %.2f €%n", valorTotal);
        //
        // %-10s = texto alineado a la izquierda en 10 huecos.
        // %3d = entero en 3 huecos. %7.2f = decimal en 7 huecos con 2 decimales.
        // (Solo es para que quede en columnas; no es lo importante.)


    }
}


/*
 *  SALIDA ESPERADA
 *      Escritos 4 productos. Tamaño: ... bytes
 *      === PRODUCTOS ===
 *      Portátil   stock:  10  precio:  650,00
 *      Ratón      stock:  50  precio:   25,50  ¡OFERTA!
 *      Teclado    stock:   0  precio:   45,99
 *      Monitor    stock:   7  precio:  189,90  ¡OFERTA!
 *      --- Fin del fichero ---
 *      Valor total del almacén: 9104,30 €
 *
 *  EXPERIMENTO (hazlo, que es pregunta de examen)
 *  En la lectura, cambia el orden: pon readDouble() antes que readInt().
 *  ¿Da error? → Normalmente NO: lee bytes y los interpreta mal → basura.
 *  (Puede acabar en EOFException o en un error raro de readUTF.)
 *
 *  ¿Cuánto ocupa cada producto? writeUTF = 2 bytes de longitud + el texto;
 *  int 4 + double 8 + boolean 1.
 */
