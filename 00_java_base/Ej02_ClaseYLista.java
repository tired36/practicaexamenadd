// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  JAVA BASE · EJERCICIO 2 — Una clase "modelo" y una lista de objetos
 *  Nivel: ★☆☆ (guiado)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Crea la clase Alumno (nombre, edad, nota). Mete 4 alumnos en una
 *  lista, muéstralos todos, busca uno por nombre y calcula la nota media.
 *
 *  POR QUÉ ES IMPORTANTE
 *  En T1 (cinema2000: User, Review) y en T4 (Entrenador, Jugador) cada
 *  línea de un fichero o cada fila de una tabla se convierte en UN OBJETO
 *  de una clase así. Si dominas esto, el resto es "rellenar".
 *
 *  EJECUTAR:  java practica_examen/00_java_base/Ej02_ClaseYLista.java
 * =====================================================================
 */

// ─── PASO 1 · Import ─────────────────────────────────────────────────
// ArrayList es una lista que CRECE sola (un array normal tiene tamaño fijo).
//
import java.util.ArrayList;


public class Ej02_ClaseYLista {


    // ─── PASO 2 · La clase Alumno ────────────────────────────────────
    // La escribimos DENTRO de la principal (static class) para tenerlo
    // todo en un fichero. En el examen iría en Alumno.java como
    // "public class Alumno" y el contenido sería el mismo.
    //
    // Los atributos son private: nadie de fuera puede tocarlos
    // directamente, solo a través de getters/setters (encapsulación).
    //
    static class Alumno {
        private String nombre;
        private int edad;
        private double nota;


        // ─── PASO 3 · El constructor ─────────────────────────────────
        // Se llama igual que la clase y NO tiene tipo de retorno.
        // Se ejecuta al hacer new Alumno(...).
        // this.nombre = el ATRIBUTO del objeto
        //      nombre = el PARÁMETRO que te pasan
        // Sin "this" estarías asignando el parámetro a sí mismo.
        //
            public Alumno(String nombre, int edad, double nota) {
                this.nombre = nombre;
                this.edad = edad;
                this.nota = nota;
            }


        // ─── PASO 4 · Getters y un setter ────────────────────────────
        // getX() devuelve el valor. setX() lo cambia.
        //
            public String getNombre() { return nombre; }
            public int getEdad() { return edad; }
            public double getNota() { return nota; }
            public void setNota(double nota) { this.nota = nota; }


        // ─── PASO 5 · toString() ─────────────────────────────────────
        // Es lo que sale cuando haces System.out.println(alumno).
        // Sin él saldría algo feo tipo "Alumno@1b6d3586".
        // @Override = "estoy sobrescribiendo un método que ya existe".
        //
            @Override
            public String toString() {
                return nombre + " (" + edad + " años) - nota: " + nota;
            }
        }


    public static void main(String[] args) {


        // ─── PASO 6 · Crear la lista ─────────────────────────────────
        // Entre < > va el tipo de cosas que guarda. El segundo <> va
        // vacío porque Java ya lo deduce ("diamond").
        //
        ArrayList<Alumno> alumnos = new ArrayList<>();


        // ─── PASO 7 · Añadir objetos ─────────────────────────────────
        // new Alumno(...) llama al constructor. add() lo mete al final.
        //
        alumnos.add(new Alumno("Ana", 20, 8.5));
        alumnos.add(new Alumno("Luis", 22, 4.0));
        alumnos.add(new Alumno("Marta", 19, 9.25));
        alumnos.add(new Alumno("Pablo", 21, 6.0));


        // ─── PASO 8 · Recorrer la lista (for-each) ───────────────────
        // Se lee: "para cada Alumno a de la lista alumnos...".
        // println(a) llama solo al toString().
        //
        System.out.println("=== LISTA (" + alumnos.size() + " alumnos) ===");
        for (Alumno a : alumnos) {
            System.out.println(a);
        }


        // ─── PASO 9 · Buscar por nombre ──────────────────────────────
        // ¡NUNCA compares Strings con ==! == compara si son el mismo
        // objeto en memoria, no si tienen el mismo texto.
        // equalsIgnoreCase = igual pero sin mirar mayúsculas ("ana" = "Ana").
        // El boolean "encontrado" nos sirve para saber, al final, si hay
        // que decir "no existe".
        //
        String buscado = "marta";
        boolean encontrado = false;
        for (Alumno a : alumnos) {
            if (a.getNombre().equalsIgnoreCase(buscado)) {
                System.out.println("Encontrado: " + a);
                encontrado = true;
            }
        }
        if (!encontrado) {
            System.out.println("No existe " + buscado);
        }


        // ─── PASO 10 · Nota media ────────────────────────────────────
        // Acumulamos en "suma" y dividimos entre cuántos hay.
        // Comprobamos que la lista no esté vacía: dividir entre 0 da NaN.
        // %.2f = número con 2 decimales. %n = salto de línea.
        //
        double suma = 0;
        for (Alumno a : alumnos) {
            suma += a.getNota();
        }
        if (!alumnos.isEmpty()) {
            System.out.printf("Nota media: %.2f%n", suma / alumnos.size());
        }


        // ─── PASO 11 · Modificar un objeto con el setter ─────────────
        // get(1) = el SEGUNDO de la lista (se empieza a contar en 0).
        //
        alumnos.get(1).setNota(5.0);
        System.out.println("Luis después de revisar: " + alumnos.get(1));


    }
}


/*
 *  SALIDA ESPERADA
 *      === LISTA (4 alumnos) ===
 *      Ana (20 años) - nota: 8.5
 *      Luis (22 años) - nota: 4.0
 *      Marta (19 años) - nota: 9.25
 *      Pablo (21 años) - nota: 6.0
 *      Encontrado: Marta (19 años) - nota: 9.25
 *      Nota media: 6,94
 *      Luis después de revisar: Luis (22 años) - nota: 5.0
 *
 *  RETO EXTRA (sin ayuda)
 *  1. Muestra solo los aprobados (nota >= 5).
 *  2. Muestra el alumno con la nota más alta (pista: guarda "el mejor
 *     hasta ahora" en una variable y compáralo con cada uno).
 *  3. Borra a los suspensos con alumnos.removeIf(a -> a.getNota() < 5);
 */
