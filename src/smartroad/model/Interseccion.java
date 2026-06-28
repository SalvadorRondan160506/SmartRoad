package smartroad.model;

import java.util.Objects;

public class Interseccion implements Comparable<Interseccion> {
    private final int id;
    private String nombre;
    private Semaforo semaforo;

    public Interseccion(int id, String nombre, Semaforo semaforo) {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser positivo.");
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre no puede estar vacío.");
        this.id = id;
        this.nombre = nombre.trim();
        this.semaforo = semaforo;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Nombre inválido."); this.nombre = nombre.trim(); }
    public Semaforo getSemaforo() { return semaforo; }
    public void setSemaforo(Semaforo semaforo) { this.semaforo = semaforo; }
    @Override public int compareTo(Interseccion other) { return Integer.compare(this.id, other.id); }
    @Override public boolean equals(Object o) { return o instanceof Interseccion that && id == that.id; }
    @Override public int hashCode() { return Objects.hash(id); }
    @Override public String toString() { return "Intersección{id=" + id + ", nombre='" + nombre + "', semáforo=" + semaforo + "}"; }
}
