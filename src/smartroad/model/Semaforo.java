package smartroad.model;

public class Semaforo {
    private EstadoSemaforo estado;
    private int duracionSegundos;

    public Semaforo(EstadoSemaforo estado, int duracionSegundos) {
        if (estado == null) throw new IllegalArgumentException("El estado del semáforo es obligatorio.");
        if (duracionSegundos <= 0) throw new IllegalArgumentException("La duración debe ser positiva.");
        this.estado = estado;
        this.duracionSegundos = duracionSegundos;
    }

    public EstadoSemaforo getEstado() { return estado; }
    public void setEstado(EstadoSemaforo estado) { this.estado = estado; }
    public int getDuracionSegundos() { return duracionSegundos; }
    public void setDuracionSegundos(int duracionSegundos) {
        if (duracionSegundos <= 0) throw new IllegalArgumentException("La duración debe ser positiva.");
        this.duracionSegundos = duracionSegundos;
    }
    public void cambiarEstado() {
        estado = switch (estado) { case ROJO -> EstadoSemaforo.VERDE; case VERDE -> EstadoSemaforo.AMARILLO; case AMARILLO -> EstadoSemaforo.ROJO; };
    }
    @Override public String toString() { return estado + " (" + duracionSegundos + "s)"; }
}
