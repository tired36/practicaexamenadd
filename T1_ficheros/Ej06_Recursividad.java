// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 1 · EJERCICIO 6 — Recorrer carpetas con subcarpetas (recursivo)
 *  Nivel: ★★☆ (pistas; solución abajo)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Usando la carpeta T1/ejercicio_completo/Biblioteca del repo (que tiene
 *  subcarpetas Arte, Ciencia...), haz:
 *    1. listar(carpeta, sangria) → muestra el árbol con sangría:
 *           Biblioteca/
 *             Arte/
 *               catalogo.txt (123 bytes)
 *    2. tamanoTotal(carpeta) → devuelve la suma de bytes de todo lo de dentro.
 *    3. contarFicheros(carpeta, extension) → cuántos ficheros acaban en ".txt".
 *    4. Copia la carpeta a salida/copia_biblio (copiar es OPCIONAL, el
 *       borrado no): y luego borra salida/copia_biblio con borrarTodo().
 *
 *  LA IDEA CLAVE: RECURSIVIDAD
 *  Un método que se llama a sí mismo. Para recorrer carpetas:
 *      para cada cosa dentro de la carpeta:
 *          si es carpeta → me llamo a mí mismo con esa carpeta
 *          si es fichero → hago lo que toque
 *  Se para solo, porque al final solo quedan ficheros.
 *
 *  EJECUTAR:  java practica_examen/T1_ficheros/Ej06_Recursividad.java
 * =====================================================================
 */

// PASO 1 · import java.io.*;  y la clase Ej06_Recursividad.



// PASO 2 · listar(File carpeta, String sangria):
//   - File[] hijos = carpeta.listFiles();  si es null → return
//   - for (File f : hijos):
//       si f.isDirectory() → println(sangria + f.getName() + "/")  y
//                            listar(f, sangria + "  ");   ← ¡se llama a sí mismo!
//       si no → println(sangria + f.getName() + " (" + f.length() + " bytes)")



// PASO 3 · long tamanoTotal(File carpeta):
//   - long total = 0;
//   - recorre los hijos: si es carpeta → total += tamanoTotal(f);
//                         si no → total += f.length();
//   - return total;



// PASO 4 · int contarFicheros(File carpeta, String extension):
//   igual que el 3, pero sumando 1 si f.getName().endsWith(extension)



// PASO 5 · copiar(File origen, File destino)  (OPCIONAL, más difícil):
//   - si origen es carpeta: destino.mkdirs(); y para cada hijo:
//         copiar(hijo, new File(destino, hijo.getName()));
//   - si es fichero: Files.copy(origen.toPath(), destino.toPath(),
//         StandardCopyOption.REPLACE_EXISTING);
//     (necesitas import java.nio.file.Files; y java.nio.file.StandardCopyOption;)



// PASO 6 · borrarTodo(File f):
//   delete() solo borra carpetas VACÍAS → primero vacías, luego borras:
//   - si f.isDirectory(): para cada hijo → borrarTodo(hijo);
//   - después (fuera del if): f.delete();



// PASO 7 · main: File biblio = new File("T1/ejercicio_completo/Biblioteca");
//   llama a los métodos y muestra los resultados.



/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class Ej06_Recursividad {

    public static void main(String[] args) throws IOException {
        File biblio = new File("T1/ejercicio_completo/Biblioteca");
        if (!biblio.isDirectory()) {
            System.out.println("No encuentro " + biblio.getAbsolutePath() + ". ¿Ejecutas desde la raíz del repo?");
            return;
        }

        System.out.println(biblio.getName() + "/");
        listar(biblio, "  ");

        System.out.println("\nTamaño total: " + tamanoTotal(biblio) + " bytes");
        System.out.println("Ficheros .txt: " + contarFicheros(biblio, ".txt"));

        File copia = new File("practica_examen/T1_ficheros/salida/copia_biblio");
        copiar(biblio, copia);
        System.out.println("\nCopiada. ¿Existe la copia? " + copia.exists());
        borrarTodo(copia);
        System.out.println("Borrada. ¿Existe la copia? " + copia.exists());
    }

    static void listar(File carpeta, String sangria) {
        File[] hijos = carpeta.listFiles();
        if (hijos == null) return;
        for (File f : hijos) {
            if (f.isDirectory()) {
                System.out.println(sangria + f.getName() + "/");
                listar(f, sangria + "  ");
            } else {
                System.out.println(sangria + f.getName() + " (" + f.length() + " bytes)");
            }
        }
    }

    static long tamanoTotal(File carpeta) {
        long total = 0;
        File[] hijos = carpeta.listFiles();
        if (hijos == null) return 0;
        for (File f : hijos) {
            if (f.isDirectory()) total += tamanoTotal(f);
            else total += f.length();
        }
        return total;
    }

    static int contarFicheros(File carpeta, String extension) {
        int contador = 0;
        File[] hijos = carpeta.listFiles();
        if (hijos == null) return 0;
        for (File f : hijos) {
            if (f.isDirectory()) contador += contarFicheros(f, extension);
            else if (f.getName().endsWith(extension)) contador++;
        }
        return contador;
    }

    static void copiar(File origen, File destino) throws IOException {
        if (origen.isDirectory()) {
            destino.mkdirs();
            for (File hijo : origen.listFiles()) {
                copiar(hijo, new File(destino, hijo.getName()));
            }
        } else {
            Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    static void borrarTodo(File f) {
        if (f.isDirectory()) {
            for (File hijo : f.listFiles()) {
                borrarTodo(hijo);
            }
        }
        f.delete();
    }
}

/*
 */
