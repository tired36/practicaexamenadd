// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 1 · EJERCICIO 3 — Guardar OBJETOS en un fichero (formato CSV)
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  1. Tienes una lista de alumnos (nombre, edad, nota). Guárdala en
 *     alumnos.csv, un alumno por línea:  Ana,20,8.5
 *  2. Lee el fichero y vuelve a convertir cada línea en un objeto Alumno.
 *  3. Calcula la nota media.
 *  4. Guarda SOLO los aprobados en aprobados.csv.
 *
 *  LA IDEA CLAVE (es lo que hacía cinema2000 con User y Review)
 *  - Objeto → línea:  toCSV() devuelve "Ana,20,8.5" y se escribe.
 *  - Línea → objeto:  linea.split(",") parte el texto en trozos y con
 *    ellos hacemos new Alumno(...).
 *
 *  EJECUTAR:  java practica_examen/T1_ficheros/Ej03_FicheroCSV.java
 * =====================================================================
 */

import java.io.*;
import java.util.ArrayList;
//
// (java.io.* = todo java.io: File, FileReader, BufferedReader, ...)


public class Ej03_FicheroCSV {


    static final String CARPETA = "practica_examen/T1_ficheros/salida";


    // ─── PASO 1 · La clase Alumno ────────────────────────────────────
    // Igual que en 00_java_base, pero con un método toCSV() que
    // convierte el objeto en la línea que guardaremos.
    //
    static class Alumno {
        String nombre;
        int edad;
        double nota;
    
        Alumno(String nombre, int edad, double nota) {
            this.nombre = nombre;
            this.edad = edad;
            this.nota = nota;
        }
    
        String toCSV() {
            return nombre + "," + edad + "," + nota;
        }
    
        @Override
        public String toString() {
            return nombre + " | " + edad + " años | nota " + nota;
        }
    }


    public static void main(String[] args) {
        new File(CARPETA).mkdirs();
        File fichero = new File(CARPETA, "alumnos.csv");


        // ─── PASO 2 · Datos de prueba ────────────────────────────────
        ArrayList<Alumno> lista = new ArrayList<>();
        lista.add(new Alumno("Ana", 20, 8.5));
        lista.add(new Alumno("Luis", 22, 4.25));
        lista.add(new Alumno("Marta", 19, 9.0));
        lista.add(new Alumno("Pablo", 21, 3.5));
        lista.add(new Alumno("Sara", 20, 6.75));


        // ─── PASO 3 · Guardar la lista (objeto → línea) ──────────────
        // Llamamos a un método aparte que escribimos abajo. Así lo
        // podemos reutilizar para guardar los aprobados.
        //
        guardar(lista, fichero);
        System.out.println("Guardados " + lista.size() + " alumnos en " + fichero.getName());


        // ─── PASO 4 · Leerla de vuelta (línea → objeto) ──────────────
        ArrayList<Alumno> leidos = leer(fichero);
        System.out.println("\n=== LEÍDOS DEL FICHERO ===");
        for (Alumno a : leidos) {
            System.out.println(a);
        }


        // ─── PASO 5 · Media y aprobados ──────────────────────────────
        double suma = 0;
        ArrayList<Alumno> aprobados = new ArrayList<>();
        for (Alumno a : leidos) {
            suma += a.nota;
            if (a.nota >= 5) {
                aprobados.add(a);
            }
        }
        if (!leidos.isEmpty()) {
            System.out.printf("%nNota media: %.2f%n", suma / leidos.size());
        }


        // ─── PASO 6 · Guardar los aprobados en OTRO fichero ──────────
        // ¿Ves la ventaja de haber hecho guardar() como método? Una línea.
        //
        guardar(aprobados, new File(CARPETA, "aprobados.csv"));
        System.out.println("Aprobados guardados: " + aprobados.size());
    }


    // ─── PASO 7 · Método guardar ─────────────────────────────────────
    // Recibe la lista y el fichero. Escribe una línea por alumno.
    // Sin "true" en FileWriter: queremos que el fichero quede SOLO con
    // esta lista, no que se acumule cada vez que ejecutas.
    //
    static void guardar(ArrayList<Alumno> lista, File fichero) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero))) {
            for (Alumno a : lista) {
                bw.write(a.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }


    // ─── PASO 8 · Método leer ────────────────────────────────────────
    // split(",") parte "Ana,20,8.5" en un array:
    //     partes[0] = "Ana"   partes[1] = "20"   partes[2] = "8.5"
    // Pero OJO: son TODOS Strings. Para la edad y la nota hay que
    // convertir: Integer.parseInt(...) y Double.parseDouble(...).
    //
    // Si una línea está vacía o mal, la saltamos con "continue"
    // (continue = pasa a la siguiente vuelta del bucle).
    //
    static ArrayList<Alumno> leer(File fichero) {
        ArrayList<Alumno> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(",");
                if (partes.length != 3) continue;
                String nombre = partes[0];
                int edad = Integer.parseInt(partes[1]);
                double nota = Double.parseDouble(partes[2]);
                lista.add(new Alumno(nombre, edad, nota));
            }
        } catch (IOException e) {
            System.out.println("Error al leer: " + e.getMessage());
        }
        return lista;
    }
}


/*
 *  SALIDA ESPERADA
 *      Guardados 5 alumnos en alumnos.csv
 *      === LEÍDOS DEL FICHERO ===
 *      Ana | 20 años | nota 8.5
 *      ...
 *      Nota media: 6,40
 *      Aprobados guardados: 3
 *
 *  Abre salida/alumnos.csv y salida/aprobados.csv para ver cómo quedan.
 *
 *  RETO EXTRA (sin ayuda)
 *  Añade un método que reciba un nombre y devuelva el Alumno del fichero
 *  con ese nombre, o null si no está.
 */
