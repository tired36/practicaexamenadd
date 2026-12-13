// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 2 · EJERCICIO 6 — SIMULACRO DE EXAMEN: Estación meteorológica
 *  Nivel: ★★★ (solo enunciado; solución abajo del todo)
 *  Tiempo recomendado: 30 minutos.
 * =====================================================================
 *
 *  ENUNCIADO
 *  Fichero binario: practica_examen/T2_flujos/temperaturas.bin
 *  Cada registro: ciudad (String), día (int), temperatura (double)
 *
 *  Menú:
 *    1. Añadir registro   → pide ciudad, día y temperatura y lo AÑADE al
 *                           final del .bin (sin borrar lo anterior).
 *                           Pista: FileOutputStream(ruta, true)
 *    2. Listar todo       → "Granada | día 3 | 21,50 ºC"
 *    3. Estadísticas      → temperatura máxima (con su ciudad), mínima y media.
 *    4. Filtrar ciudad    → muestra solo los registros de una ciudad (sin mayúsculas).
 *    5. Exportar a texto  → escribe temperaturas.txt (una línea por registro)
 *                           usando un BufferedWriter. (Mezcla T1 + T2.)
 *    0. Salir
 *
 *  REQUISITOS
 *  - Lectura con DataInputStream hasta EOFException.
 *  - Si el .bin no existe, las opciones 2-5 avisan "no hay datos".
 *  - Método leerTodos() que devuelva un ArrayList<Registro>
 *    (así las opciones 2-5 no repiten el código de lectura).
 *
 *  PREGUNTAS PARA RESPONDER EN UN COMENTARIO AL FINAL
 *  a) ¿Por qué EOFException va antes que IOException en los catch?
 *  b) ¿Qué pasaría si escribieras el día con writeInt y lo leyeras con readDouble?
 *
 *  EJECUTAR:  java practica_examen/T2_flujos/Ej06_ExamenTemperaturas.java
 * =====================================================================
 */

// ✍️ Escribe aquí tu solución:
























/* =====================================================================
 *                       ⬇️  SOLUCIÓN  ⬇️
 * =====================================================================
 *
*/

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Ej06_ExamenTemperaturas {

    static final File BIN = new File("practica_examen/T2_flujos/temperaturas.bin");
    static final File TXT = new File("practica_examen/T2_flujos/temperaturas.txt");
    static Scanner sc = new Scanner(System.in);

    static class Registro {
        String ciudad;
        int dia;
        double temp;

        Registro(String ciudad, int dia, double temp) {
            this.ciudad = ciudad;
            this.dia = dia;
            this.temp = temp;
        }

        @Override
        public String toString() {
            return String.format("%s | día %d | %.2f ºC", ciudad, dia, temp);
        }
    }

    public static void main(String[] args) {
        int op;
        do {
            System.out.println("\n1.Añadir 2.Listar 3.Estadísticas 4.Filtrar 5.Exportar 0.Salir");
            System.out.print("Opción: ");
            op = leerInt();
            switch (op) {
                case 1 -> anadir();
                case 2 -> listar();
                case 3 -> estadisticas();
                case 4 -> filtrar();
                case 5 -> exportar();
                case 0 -> System.out.println("Adiós");
                default -> System.out.println("Opción no válida");
            }
        } while (op != 0);
    }

    static int leerInt() {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("Número: "); }
        }
    }

    static double leerDouble() {
        while (true) {
            try { return Double.parseDouble(sc.nextLine().trim().replace(',', '.')); }
            catch (NumberFormatException e) { System.out.print("Número: "); }
        }
    }

    static void anadir() {
        System.out.print("Ciudad: ");
        String ciudad = sc.nextLine().trim();
        System.out.print("Día: ");
        int dia = leerInt();
        System.out.print("Temperatura: ");
        double temp = leerDouble();
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(BIN, true))) {
            dos.writeUTF(ciudad);
            dos.writeInt(dia);
            dos.writeDouble(temp);
            System.out.println("Guardado.");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static ArrayList<Registro> leerTodos() {
        ArrayList<Registro> lista = new ArrayList<>();
        if (!BIN.exists()) return lista;
        try (DataInputStream dis = new DataInputStream(new FileInputStream(BIN))) {
            while (true) {
                String ciudad = dis.readUTF();
                int dia = dis.readInt();
                double temp = dis.readDouble();
                lista.add(new Registro(ciudad, dia, temp));
            }
        } catch (EOFException e) {
            // fin del fichero: normal
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return lista;
    }

    static void listar() {
        ArrayList<Registro> lista = leerTodos();
        if (lista.isEmpty()) { System.out.println("No hay datos."); return; }
        for (Registro r : lista) System.out.println(r);
    }

    static void estadisticas() {
        ArrayList<Registro> lista = leerTodos();
        if (lista.isEmpty()) { System.out.println("No hay datos."); return; }
        Registro max = lista.get(0), min = lista.get(0);
        double suma = 0;
        for (Registro r : lista) {
            if (r.temp > max.temp) max = r;
            if (r.temp < min.temp) min = r;
            suma += r.temp;
        }
        System.out.println("Máxima: " + max);
        System.out.println("Mínima: " + min);
        System.out.printf("Media: %.2f ºC%n", suma / lista.size());
    }

    static void filtrar() {
        ArrayList<Registro> lista = leerTodos();
        if (lista.isEmpty()) { System.out.println("No hay datos."); return; }
        System.out.print("Ciudad: ");
        String ciudad = sc.nextLine().trim();
        boolean alguno = false;
        for (Registro r : lista) {
            if (r.ciudad.equalsIgnoreCase(ciudad)) {
                System.out.println(r);
                alguno = true;
            }
        }
        if (!alguno) System.out.println("No hay registros de " + ciudad);
    }

    static void exportar() {
        ArrayList<Registro> lista = leerTodos();
        if (lista.isEmpty()) { System.out.println("No hay datos."); return; }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(TXT))) {
            for (Registro r : lista) {
                bw.write(r.toString());
                bw.newLine();
            }
            System.out.println("Exportados " + lista.size() + " registros a " + TXT.getPath());
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

/*
 *
 *  RESPUESTAS
 *  a) EOFException es una subclase de IOException. Si IOException va primero,
 *     ya la captura ella y el catch de EOFException sería inalcanzable → no compila.
 *  b) No da error de compilación ni normalmente de ejecución: readDouble lee 8 bytes
 *     (los 4 del día + 4 de la temperatura) y los interpreta como un double → basura,
 *     y a partir de ahí todo lo que se lea sale descolocado.
 */
