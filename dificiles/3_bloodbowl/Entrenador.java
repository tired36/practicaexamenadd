// Representa una fila de la tabla ENTRENADOR
public class Entrenador {

    private int id;
    private String nombre;
    private String raza;
    private int n_partidos;

    // Constructor para crear un entrenador nuevo (el id lo pone la BBDD)
    public Entrenador(String nombre, String raza) {
        this.nombre = nombre;
        this.raza = raza;
        this.n_partidos = 0;
    }

    // Constructor completo, para cuando lo leemos de la BBDD
    public Entrenador(int id, String nombre, String raza, int n_partidos) {
        this.id = id;
        this.nombre = nombre;
        this.raza = raza;
        this.n_partidos = n_partidos;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }

    public int getPartidos() { return n_partidos; }
    public void setPartidos(int n_partidos) { this.n_partidos = n_partidos; }

    @Override
    public String toString() {
        return "[" + id + "] " + nombre + " | Raza: " + raza + " | Partidos: " + n_partidos;
    }
}
