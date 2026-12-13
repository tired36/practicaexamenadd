// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 1 · EJERCICIO 4 — Modificar y borrar UNA línea de un .txt
 *  Nivel: ★★☆ (pistas; solución abajo del todo)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Fichero usuarios.txt con líneas "nombre,codigo,password", p.ej.:
 *      jairo,J01,1234
 *  Haz dos métodos:
 *    - cambiarPassword(codigo, nueva)  → cambia la contraseña de ese usuario
 *    - borrarUsuario(codigo)            → elimina su línea
 *  Los dos deben decir si el usuario existía o no.
 *
 *  LA IDEA CLAVE (pregunta de examen MUY típica)
 *  Un fichero de texto NO se puede editar "por el medio". La técnica es:
 *     1. Abrir el original para LEER y un temporal para ESCRIBIR.
 *     2. Copiar línea a línea al temporal:
 *          - si es la línea a borrar → no la copias (continue)
 *          - si es la línea a cambiar → copias la versión cambiada
 *          - si no → la copias tal cual
 *     3. Cerrar los dos (¡importante! si no, Windows no deja borrar).
 *     4. Borrar el original y renombrar el temporal con el nombre original.
 *
 *  EJECUTAR:  java practica_examen/T1_ficheros/Ej04_ModificarYBorrarLinea.java
 * =====================================================================
 */

// PASO 1 · Imports: import java.io.*;



// PASO 2 · Clase Ej04_ModificarYBorrarLinea con dos constantes File:
//   ORIGINAL = new File("practica_examen/T1_ficheros/salida/usuarios.txt")
//   TEMPORAL = new File("practica_examen/T1_ficheros/salida/usuarios.tmp")



// PASO 3 · main:
//   - crea la carpeta padre:  ORIGINAL.getParentFile().mkdirs();
//   - llama a crearDatosDePrueba()  (escribe 3 usuarios, sin append)
//   - mostrar()
//   - cambiarPassword("L02", "nueva99")  y  mostrar()
//   - borrarUsuario("M03")  y  mostrar()
//   - borrarUsuario("X99")  → debe decir que no existe



// PASO 4 · crearDatosDePrueba(): BufferedWriter + FileWriter(ORIGINAL),
//   escribe "jairo,J01,1234", "luis,L02,abcd", "marta,M03,qwer" con newLine().



// PASO 5 · mostrar(): BufferedReader + bucle while ((linea = br.readLine()) != null)



// PASO 6 · cambiarPassword(String codigo, String nueva):
//   - boolean encontrado = false;
//   - try-with-resources con LOS DOS a la vez, separados por ;
//       try (BufferedReader br = ...ORIGINAL...;  BufferedWriter bw = ...TEMPORAL...) {
//   - en el bucle:  String[] p = linea.split(",");
//       si p[1].equals(codigo) → linea = p[0] + "," + p[1] + "," + nueva;  encontrado = true;
//       SIEMPRE: bw.write(linea); bw.newLine();
//   - DESPUÉS del try (ya cerrados):  ORIGINAL.delete();  TEMPORAL.renameTo(ORIGINAL);
//   - mensaje según "encontrado".



// PASO 7 · borrarUsuario(String codigo): igual que el 6 pero:
//       si p[1].equals(codigo) → encontrado = true;  continue;   (no se copia)
//   Y el resto de líneas se copian.
//
//   PIENSA: ¿por qué el delete/renameTo va FUERA del try y no dentro?
//   (Respuesta en la solución.)



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.*;

public class Ej04_ModificarYBorrarLinea {

    static final File ORIGINAL = new File("practica_examen/T1_ficheros/salida/usuarios.txt");
    static final File TEMPORAL = new File("practica_examen/T1_ficheros/salida/usuarios.tmp");

    public static void main(String[] args) {
        ORIGINAL.getParentFile().mkdirs();
        crearDatosDePrueba();
        mostrar();

        cambiarPassword("L02", "nueva99");
        mostrar();

        borrarUsuario("M03");
        mostrar();

        borrarUsuario("X99");
    }

    static void crearDatosDePrueba() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ORIGINAL))) {
            bw.write("jairo,J01,1234"); bw.newLine();
            bw.write("luis,L02,abcd");  bw.newLine();
            bw.write("marta,M03,qwer"); bw.newLine();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void mostrar() {
        System.out.println("--- usuarios.txt ---");
        try (BufferedReader br = new BufferedReader(new FileReader(ORIGINAL))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                System.out.println(linea);
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void cambiarPassword(String codigo, String nueva) {
        boolean encontrado = false;
        try (BufferedReader br = new BufferedReader(new FileReader(ORIGINAL));
             BufferedWriter bw = new BufferedWriter(new FileWriter(TEMPORAL))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                if (p[1].equals(codigo)) {
                    linea = p[0] + "," + p[1] + "," + nueva;
                    encontrado = true;
                }
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        ORIGINAL.delete();
        TEMPORAL.renameTo(ORIGINAL);
        System.out.println(encontrado ? "Contraseña de " + codigo + " cambiada." : "No existe " + codigo);
    }

    static void borrarUsuario(String codigo) {
        boolean encontrado = false;
        try (BufferedReader br = new BufferedReader(new FileReader(ORIGINAL));
             BufferedWriter bw = new BufferedWriter(new FileWriter(TEMPORAL))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                if (p[1].equals(codigo)) {
                    encontrado = true;
                    continue;
                }
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        ORIGINAL.delete();
        TEMPORAL.renameTo(ORIGINAL);
        System.out.println(encontrado ? "Usuario " + codigo + " borrado." : "No existe " + codigo);
    }
}

/*
 *
 *  RESPUESTA AL "PIENSA":
 *  Dentro del try los ficheros siguen ABIERTOS. En Windows no puedes
 *  borrar ni renombrar un fichero abierto: delete() devolvería false.
 *  Al salir del try-with-resources ya están cerrados → ahora sí.
 *
 *  ¿Y el "return" en el catch? Si algo falla a mitad, el temporal está
 *  incompleto: mejor NO borrar el original.
 */
