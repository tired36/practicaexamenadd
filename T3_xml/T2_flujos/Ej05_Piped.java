// ✅ RESUELTO: las líneas que antes eran "// ESCRIBE:" ahora son código real. Las explicaciones siguen en los comentarios.
/*
 * =====================================================================
 *  TEMA 2 · EJERCICIO 5 — PipedInputStream / PipedOutputStream (tubería entre hilos)
 *  Nivel: ★☆☆ (guiado, pero con hilos: un poco más difícil)
 * =====================================================================
 *
 *  ENUNCIADO
 *  Un hilo "COCINA" prepara 3 platos y los envía por una tubería.
 *  Otro hilo "CAMARERO" los recibe y los va sirviendo.
 *  Cuando la cocina termina, cierra la tubería y el camarero acaba.
 *
 *  LA IDEA CLAVE
 *  Una tubería tiene dos extremos:
 *      PipedOutputStream  → por aquí se METEN datos  (lo usa la cocina)
 *      PipedInputStream   → por aquí se SACAN datos  (lo usa el camarero)
 *  Hay que CONECTARLOS (connect) y usarlos en HILOS DISTINTOS.
 *  ¿Por qué? Porque read() se queda ESPERANDO (bloqueado) hasta que
 *  llegan datos. Si escritor y lector fuesen el mismo hilo, se
 *  quedaría esperándose a sí mismo para siempre.
 *
 *  EJECUTAR:  java practica_examen/T2_flujos/Ej05_Piped.java
 * =====================================================================
 */

import java.io.*;


public class Ej05_Piped {


    // ─── PASO 1 · main con throws IOException ────────────────────────
    // Creamos los dos extremos y los conectamos. Da igual conectar
    // salida.connect(entrada) o entrada.connect(salida): solo UNA vez.
    // Si los conectas dos veces → IOException: Already connected.
    //
    public static void main(String[] args) throws IOException {
        PipedOutputStream salida = new PipedOutputStream();
        PipedInputStream entrada = new PipedInputStream();
        salida.connect(entrada);


        // ─── PASO 2 · El hilo COCINA (escribe) ───────────────────────
        // new Thread(() -> { ... }) crea un hilo con el código de dentro.
        // ( () -> {...} es una "lambda": un trozo de código que se pasa
        //   como si fuera una variable. )
        //
        // Escribimos cada plato como bytes + un '\n' para separarlos.
        // Thread.sleep(500) = espera medio segundo (para que se vea).
        // Al final close(): así el lector recibe -1 (fin) y sale de su bucle.
        //
        Thread cocina = new Thread(() -> {
            try {
                String[] platos = {"Paella", "Gazpacho", "Tortilla"};
                for (String plato : platos) {
                    System.out.println("COCINA: preparo " + plato);
                    salida.write((plato + "\n").getBytes());
                    Thread.sleep(500);
                }
                salida.close();
            } catch (IOException | InterruptedException e) {
                System.out.println("Error en cocina: " + e.getMessage());
            }
        });
        //
        // catch (A | B e) = multi-catch: captura cualquiera de las dos.
        // sleep lanza InterruptedException, por eso hay que capturarla.


        // ─── PASO 3 · El hilo CAMARERO (lee) ─────────────────────────
        // Para leer líneas cómodamente, envolvemos la entrada:
        //   BufferedReader( InputStreamReader( entrada ) )
        // InputStreamReader es el "puente" de bytes → caracteres.
        // readLine() se BLOQUEA esperando cada plato. Devuelve null
        // cuando la cocina hace close().
        //
        Thread camarero = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(entrada))) {
                String plato;
                while ((plato = br.readLine()) != null) {
                    System.out.println("   CAMARERO: sirvo " + plato);
                }
                System.out.println("   CAMARERO: no hay más platos, me voy.");
            } catch (IOException e) {
                System.out.println("Error en camarero: " + e.getMessage());
            }
        });


        // ─── PASO 4 · Arrancar los hilos ─────────────────────────────
        // start() lanza el hilo (NO run(): run() lo ejecutaría en este
        // mismo hilo, sin paralelismo). join() = "espera a que acabe".
        //
        cocina.start();
        camarero.start();
        try {
            cocina.join();
            camarero.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Fin del servicio.");
    }
}


/*
 *  SALIDA ESPERADA (el orden exacto puede variar un poco: son hilos)
 *      COCINA: preparo Paella
 *         CAMARERO: sirvo Paella
 *      COCINA: preparo Gazpacho
 *         CAMARERO: sirvo Gazpacho
 *      COCINA: preparo Tortilla
 *         CAMARERO: sirvo Tortilla
 *         CAMARERO: no hay más platos, me voy.
 *      Fin del servicio.
 *
 *  PREGUNTAS DE EXAMEN
 *  - ¿Qué pasa si lees de una tubería vacía? → se bloquea esperando.
 *  - ¿Puedo conectar una salida a dos entradas? → no: "Already connected".
 *  - ¿Y si el hilo escritor muere sin close()? → el lector acaba con
 *    IOException "Write end dead" / "Pipe broken".
 */
