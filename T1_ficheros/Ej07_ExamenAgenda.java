// ✅ RESUELTO: arriba siguen las pistas (para estudiar el porqué); la solución de abajo ya es código real y comentado.
/*
 * =====================================================================
 *  TEMA 1 · EJERCICIO 7 — SIMULACRO DE EXAMEN: Agenda de contactos
 *  Nivel: ★★★ (solo enunciado; solución abajo del todo)
 *  Tiempo recomendado: 40 minutos, sin mirar NADA.
 * =====================================================================
 *
 *  ENUNCIADO
 *  La agenda se guarda en  practica_examen/T1_ficheros/salida/agenda/contactos.txt
 *  Cada línea:  nombre;telefono;email     (OJO: separador ;  no coma)
 *
 *  Menú:
 *    1. Añadir contacto        → pide los 3 datos y lo añade AL FINAL del fichero.
 *                                Si el nombre ya existe, no lo añade.
 *    2. Listar contactos       → "Nombre: X | Tel: Y | Email: Z"
 *    3. Buscar por nombre      → texto parcial, sin mirar mayúsculas
 *                                ("an" encuentra a "Ana" y a "Juan").
 *    4. Cambiar teléfono       → por nombre exacto (técnica del temporal).
 *    5. Borrar contacto        → por nombre exacto (técnica del temporal).
 *    6. Copia de seguridad     → crea la carpeta agenda/backup y copia ahí el
 *                                fichero con el nombre contactos_backup.txt
 *                                (léelo con BufferedReader y escríbelo con BufferedWriter).
 *    0. Salir
 *
 *  REQUISITOS
 *  - La carpeta "agenda" se crea sola si no existe al arrancar.
 *  - Ninguna opción debe petar si el fichero aún no existe (avisa y ya).
 *  - Crea una clase Contacto con toString() y toLinea().
 *
 *  CHECKLIST DE CORRECCIÓN (lo que miraría el profe)
 *  [ ] mkdirs al arrancar               [ ] FileWriter(..., true) al añadir
 *  [ ] split(";") y comprobar longitud  [ ] equalsIgnoreCase / contains
 *  [ ] cierre de ficheros (try-with-resources)
 *  [ ] delete + renameTo FUERA del try  [ ] mensajes "no existe"
 *
 *  EJECUTAR:  java practica_examen/T1_ficheros/Ej07_ExamenAgenda.java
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

public class Ej07_ExamenAgenda {

    static final File CARPETA = new File("practica_examen/T1_ficheros/salida/agenda");
    static final File FICHERO = new File(CARPETA, "contactos.txt");
    static final File TEMPORAL = new File(CARPETA, "contactos.tmp");
    static Scanner sc = new Scanner(System.in);

    static class Contacto {
        String nombre, telefono, email;

        Contacto(String nombre, String telefono, String email) {
            this.nombre = nombre;
            this.telefono = telefono;
            this.email = email;
        }

        String toLinea() { return nombre + ";" + telefono + ";" + email; }

        @Override
        public String toString() {
            return "Nombre: " + nombre + " | Tel: " + telefono + " | Email: " + email;
        }
    }

    public static void main(String[] args) {
        CARPETA.mkdirs();
        int op;
        do {
            System.out.println("\n1.Añadir 2.Listar 3.Buscar 4.Cambiar tel 5.Borrar 6.Backup 0.Salir");
            System.out.print("Opción: ");
            try {
                op = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                op = -1;
            }
            switch (op) {
                case 1 -> anadir();
                case 2 -> listar();
                case 3 -> buscar();
                case 4 -> cambiarTelefono();
                case 5 -> borrar();
                case 6 -> backup();
                case 0 -> System.out.println("Adiós");
                default -> System.out.println("Opción no válida");
            }
        } while (op != 0);
    }

    // Lee todo el fichero a una lista. Si no existe, lista vacía.
    static ArrayList<Contacto> leerTodos() {
        ArrayList<Contacto> lista = new ArrayList<>();
        if (!FICHERO.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(FICHERO))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(";");
                if (p.length == 3) lista.add(new Contacto(p[0], p[1], p[2]));
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return lista;
    }

    static void anadir() {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        for (Contacto c : leerTodos()) {
            if (c.nombre.equalsIgnoreCase(nombre)) {
                System.out.println("Ya existe ese contacto.");
                return;
            }
        }
        System.out.print("Teléfono: ");
        String tel = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FICHERO, true))) {
            bw.write(new Contacto(nombre, tel, email).toLinea());
            bw.newLine();
            System.out.println("Contacto añadido.");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void listar() {
        ArrayList<Contacto> lista = leerTodos();
        if (lista.isEmpty()) {
            System.out.println("La agenda está vacía.");
            return;
        }
        for (Contacto c : lista) System.out.println(c);
    }

    static void buscar() {
        System.out.print("Texto a buscar: ");
        String texto = sc.nextLine().trim().toLowerCase();
        boolean alguno = false;
        for (Contacto c : leerTodos()) {
            if (c.nombre.toLowerCase().contains(texto)) {
                System.out.println(c);
                alguno = true;
            }
        }
        if (!alguno) System.out.println("Sin resultados.");
    }

    static void cambiarTelefono() {
        if (!FICHERO.exists()) { System.out.println("No hay agenda."); return; }
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Nuevo teléfono: ");
        String tel = sc.nextLine().trim();
        boolean encontrado = false;
        try (BufferedReader br = new BufferedReader(new FileReader(FICHERO));
             BufferedWriter bw = new BufferedWriter(new FileWriter(TEMPORAL))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(";");
                if (p.length == 3 && p[0].equalsIgnoreCase(nombre)) {
                    linea = p[0] + ";" + tel + ";" + p[2];
                    encontrado = true;
                }
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        FICHERO.delete();
        TEMPORAL.renameTo(FICHERO);
        System.out.println(encontrado ? "Teléfono cambiado." : "No existe ese contacto.");
    }

    static void borrar() {
        if (!FICHERO.exists()) { System.out.println("No hay agenda."); return; }
        System.out.print("Nombre a borrar: ");
        String nombre = sc.nextLine().trim();
        boolean encontrado = false;
        try (BufferedReader br = new BufferedReader(new FileReader(FICHERO));
             BufferedWriter bw = new BufferedWriter(new FileWriter(TEMPORAL))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(";");
                if (p.length == 3 && p[0].equalsIgnoreCase(nombre)) {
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
        FICHERO.delete();
        TEMPORAL.renameTo(FICHERO);
        System.out.println(encontrado ? "Contacto borrado." : "No existe ese contacto.");
    }

    static void backup() {
        if (!FICHERO.exists()) { System.out.println("No hay agenda que copiar."); return; }
        File carpetaBackup = new File(CARPETA, "backup");
        carpetaBackup.mkdirs();
        File copia = new File(carpetaBackup, "contactos_backup.txt");
        try (BufferedReader br = new BufferedReader(new FileReader(FICHERO));
             BufferedWriter bw = new BufferedWriter(new FileWriter(copia))) {
            String linea;
            int n = 0;
            while ((linea = br.readLine()) != null) {
                bw.write(linea);
                bw.newLine();
                n++;
            }
            System.out.println("Backup hecho: " + n + " contactos en " + copia.getPath());
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

/*
 */
