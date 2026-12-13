// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 1 · EJERCICIO 1 — Crear carpetas y ficheros con File
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Crea esta estructura (como el cine_granada de clase):
 *      practica_examen/T1_ficheros/salida/cine/
 *          lunes/sesiones.txt
 *          martes/sesiones.txt
 *          miercoles/sesiones.txt
 *  Después lista lo que hay dentro de "cine", renombra la carpeta
 *  "miercoles" a "festivo" y borra su fichero y la carpeta.
 *
 *  LA IDEA CLAVE DEL TEMA
 *  Un objeto File es solo una RUTA (una "dirección"). Hacer new File(...)
 *  NO crea nada en el disco. Para crear hay que llamar a mkdirs() o
 *  createNewFile().
 *
 *  EJECUTAR (desde la raíz del repo):
 *      java practica_examen/T1_ficheros/Ej01_CarpetasYFicheros.java
 * =====================================================================
 */

// ─── PASO 1 · Imports ────────────────────────────────────────────────
// File e IOException están en java.io (io = input/output).
// IOException hace falta porque createNewFile() puede fallar
// (disco lleno, sin permisos...) y Java nos OBLIGA a tratarlo.
//
import java.io.File;
import java.io.IOException;


public class Ej01_CarpetasYFicheros {


    // ─── PASO 2 · La ruta base como constante ────────────────────────
    // static final = constante (no cambia). Se escribe en MAYÚSCULAS.
    // Ruta RELATIVA: se calcula desde donde ejecutas (la raíz del repo).
    //
    static final String RUTA = "practica_examen/T1_ficheros/salida/cine";


    // ─── PASO 3 · main con "throws IOException" ──────────────────────
    // "throws IOException" = "si algo de ficheros falla, no lo trato yo,
    // que lo lance hacia arriba". Es la forma rápida de cumplir con Java.
    // (La otra forma es try/catch, la verás en el siguiente ejercicio.)
    //
    public static void main(String[] args) throws IOException {


        // ─── PASO 4 · Crear la carpeta "cine" ────────────────────────
        // mkdir()  → crea UNA carpeta. Si falta la padre ("salida"), falla.
        // mkdirs() → crea la carpeta Y TODAS las padres que falten.
        // Las dos devuelven true si la crean, false si ya existía.
        //
        File cine = new File(RUTA);
        if (cine.mkdirs()) {
            System.out.println("Carpeta creada: " + cine.getPath());
        } else {
            System.out.println("La carpeta ya existía: " + cine.getPath());
        }


        // ─── PASO 5 · Crear una subcarpeta y un fichero por día ──────
        // Un array de Strings con los días, y un for-each para no
        // repetir el mismo código 3 veces.
        //
        // new File(padre, "nombre") construye la ruta padre/nombre.
        // Es mejor que concatenar con "/" a mano.
        //
        String[] dias = {"lunes", "martes", "miercoles"};
        for (String dia : dias) {
            File carpetaDia = new File(cine, dia);
            carpetaDia.mkdir();


            // Ahora el fichero dentro de la carpeta del día.
            // createNewFile() crea un fichero VACÍO. Si ya existe, no lo
            // toca y devuelve false (no lo machaca).
            //
                File sesiones = new File(carpetaDia, "sesiones.txt");
                boolean creado = sesiones.createNewFile();
                System.out.println(sesiones.getPath() + (creado ? " → creado" : " → ya existía"));
            }
            //
            // (condición ? siA : siB) es el operador ternario: un if/else en una línea.


        // ─── PASO 6 · Comprobar si algo existe ───────────────────────
        // exists() = ¿está en el disco?  isDirectory() = ¿es carpeta?
        // isFile() = ¿es fichero?
        //
        File prueba = new File(cine, "lunes/sesiones.txt");
        System.out.println("\n¿Existe lunes/sesiones.txt? " + prueba.exists());
        System.out.println("¿Es carpeta? " + prueba.isDirectory() + " | ¿Es fichero? " + prueba.isFile());
        System.out.println("Ruta completa: " + prueba.getAbsolutePath());


        // ─── PASO 7 · Listar lo que hay dentro de "cine" ─────────────
        // listFiles() devuelve un array File[] con lo que hay dentro.
        // OJO: si la ruta no es una carpeta devuelve null → por eso
        // comprobamos != null antes de recorrer (si no: NullPointerException).
        // getName() = solo el nombre;  length() = tamaño en bytes.
        //
        System.out.println("\nContenido de " + cine.getName() + ":");
        File[] contenido = cine.listFiles();
        if (contenido != null) {
            for (File f : contenido) {
                String tipo = f.isDirectory() ? "[CARPETA]" : "[FICHERO]";
                System.out.println("  " + tipo + " " + f.getName());
            }
        }


        // ─── PASO 8 · Renombrar (o mover) ────────────────────────────
        // renameTo(otroFile) cambia el nombre. Si el destino está en otra
        // carpeta, lo MUEVE. Devuelve true/false según si lo consigue.
        //
        File miercoles = new File(cine, "miercoles");
        File festivo = new File(cine, "festivo");
        if (miercoles.renameTo(festivo)) {
            System.out.println("\nmiercoles renombrada a festivo");
        }


        // ─── PASO 9 · Borrar ─────────────────────────────────────────
        // delete() borra un fichero o una carpeta... pero una carpeta
        // SOLO si está vacía. Por eso primero borramos el fichero de
        // dentro y luego la carpeta. (Para borrar con todo dentro hay
        // que hacerlo recursivo → Ej06.)
        //
        File ficheroFestivo = new File(festivo, "sesiones.txt");
        System.out.println("Borro el fichero: " + ficheroFestivo.delete());
        System.out.println("Borro la carpeta: " + festivo.delete());


    }
}


/*
 *  SALIDA ESPERADA (la primera vez)
 *      Carpeta creada: practica_examen\T1_ficheros\salida\cine
 *      practica_examen\T1_ficheros\salida\cine\lunes\sesiones.txt → creado
 *      ...
 *      ¿Existe lunes/sesiones.txt? true
 *      ¿Es carpeta? false | ¿Es fichero? true
 *      Contenido de cine:
 *        [CARPETA] lunes
 *        [CARPETA] martes
 *        [CARPETA] miercoles
 *      miercoles renombrada a festivo
 *      Borro el fichero: true
 *      Borro la carpeta: true
 *
 *  Ejecútalo DOS veces y fíjate en qué cambia (los "ya existía").
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿new File("x.txt") crea el fichero?  → NO, solo la ruta.
 *  - ¿mkdir o mkdirs?  → mkdirs crea también las carpetas padre.
 *  - ¿Por qué delete() devuelve false en una carpeta?  → porque no está vacía.
 */
