// Representa una fila de la tabla JUGADOR
// ✅ J6 (sitio 3): añadido el atributo dorsal (en los dos constructores, getter y toString)
public class Jugador {

    private int id;
    private String nombre;
    private String posicion;
    private int dorsal;             // J6. Los jugadores antiguos tienen dorsal NULL en la BBDD → getInt da 0 → "#0"
    private boolean herido;
    private Integer entrenadorId;   // Integer (no int) porque puede ser NULL si se borra su entrenador

    // Constructor para crear un jugador nuevo (el id lo pone la BBDD, y empieza sin herir)
    public Jugador(String nombre, String posicion, int dorsal, Integer entrenadorId) {
        this.nombre = nombre;
        this.posicion = posicion;
        this.dorsal = dorsal;
        this.herido = false;
        this.entrenadorId = entrenadorId;
    }

    // Constructor completo, para cuando lo leemos de la BBDD
    public Jugador(int id, String nombre, String posicion, int dorsal, boolean herido, Integer entrenadorId) {
        this.id = id;
        this.nombre = nombre;
        this.posicion = posicion;
        this.dorsal = dorsal;
        this.herido = herido;
        this.entrenadorId = entrenadorId;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPosicion() { return posicion; }
    public void setPosicion(String posicion) { this.posicion = posicion; }

    public int getDorsal() { return dorsal; }
    public void setDorsal(int dorsal) { this.dorsal = dorsal; }

    public boolean isHerido() { return herido; }
    public void setHerido(boolean herido) { this.herido = herido; }

    public Integer getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(Integer entrenadorId) { this.entrenadorId = entrenadorId; }

    @Override
    public String toString() {
        String estado = herido ? "HERIDO" : "sano";
        // Formato que pide J6:  [3] Karl Stein | #7 | Posición: Blitzer | sano
        return "[" + id + "] " + nombre + " | #" + dorsal + " | Posición: " + posicion + " | " + estado;
    }
}
