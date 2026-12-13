// Ejercicio: escribir, añadir y leer un fichero de texto línea a línea.
// Ejecutar desde la raíz del repo:  java practica_examen/T1_ficheros/Ej02_EscribirYLeerTexto.java

// Todo lo de ficheros está en java.io (io = input/output)
import java.io.BufferedReader;   // lee texto línea a línea
import java.io.BufferedWriter;   // escribe texto (más rápido, y tiene newLine)
import java.io.File;             // representa una ruta (no crea nada por sí solo)
import java.io.FileReader;       // lee caracteres de un fichero
import java.io.FileWriter;       // escribe caracteres en un fichero
import java.io.IOException;      // el error que puede saltar al usar ficheros

public class Ej02_EscribirYLeerTexto {

    // Carpeta donde se guarda el fichero (ruta relativa: desde donde ejecutas)
    static final String CARPETA = "practica_examen/T1_ficheros/salida";

    public static void main(String[] args) {

        // Crea la carpeta (y las de encima) si no existe. Si no, FileWriter fallaría.
        new File(CARPETA).mkdirs();
        // Ruta del fichero: carpeta + nombre. Todavía no existe en el disco.
        File fichero = new File(CARPETA, "peliculitasss.txt");

        // ===== 1. ESCRIBIR (machacando lo que hubiera) =====
        // new FileWriter(fichero) SIN true → borra el contenido y empieza de cero.
        // El try (...) con paréntesis cierra el fichero solo al acabar.
        // Cerrar es importante: hasta que no se cierra, lo escrito puede no llegar al disco.
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero))) {
            bw.write("Her (2002)");   // escribe el texto
            bw.newLine();                   // salto de línea
            bw.write("pelicula20202030 (2008)");
            bw.newLine();
            bw.write("Titanic (1997)");
            bw.newLine();
            System.out.println("3 películas escritas y muy facheritas");
        } catch (IOException e) {
            // Si algo falla (sin permisos, ruta mal...), lo decimos y el programa sigue
            System.out.println("Error al escribir: " + e.getMessage() + "ni idea de que error");
        }

        // ===== 2. AÑADIR al final (append) =====
        // La única diferencia: el true → añade al final SIN borrar lo anterior.
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero, true))) {
            bw.write("Batman Begins (2005)");
            bw.newLine();
            bw.write("Ant-Man (2015)");
            bw.newLine();
            System.out.println("2 películas añadidas.");
        } catch (IOException e) {
            System.out.println("Error al añadir: " + e.getMessage());
        }

        // ===== 3. LEER línea a línea =====
        System.out.println("\n=== CONTENIDO ===");
        try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
            String linea;      // aquí se guarda cada línea leída
            int numero = 0;    // contador de líneas
            // readLine() devuelve la siguiente línea, o null cuando ya no quedan.
            // Se lee: "lee una línea, guárdala en linea, y si no es null, entra".
            while ((linea = br.readLine()) != null) {
                numero++;
                System.out.println(numero + ": " + linea);
            }
        } catch (IOException e) {
            System.out.println("Error al leer: " + e.getMessage());
        }

        // ===== 4. CONTAR líneas que contienen una palabra =====
        String palabra = "man";
        int coincidencias = 0;
        // Hay que abrir otro BufferedReader: el anterior ya llegó al final del fichero
        try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                // Pasamos las dos a minúsculas para que "Man" y "man" cuenten igual.
                // contains() mira si un texto está dentro de otro.
                if (linea.toLowerCase().contains(palabra.toLowerCase())) {
                    coincidencias++;
                }
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        // \" dentro de un String = unas comillas que se imprimen
        System.out.println("\nLíneas que contienen \"" + palabra + "\": " + coincidencias);
    }
}
