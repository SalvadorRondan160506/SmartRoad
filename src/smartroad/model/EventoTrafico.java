package smartroad.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EventoTrafico {
    private final int id;
    private final TipoEvento tipo;
    private final String descripcion;
    private final Interseccion ubicacion;
    private final LocalDateTime fechaHora;
    private boolean activo;

    public EventoTrafico(int id, TipoEvento tipo, String descripcion, Interseccion ubicacion) {
        this.id = id; this.tipo = tipo; this.descripcion = descripcion == null ? "Sin descripción" : descripcion.trim(); this.ubicacion = ubicacion; this.fechaHora = LocalDateTime.now(); this.activo = true;
    }
    public int getId() { return id; }
    public TipoEvento getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public Interseccion getUbicacion() { return ubicacion; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public boolean isActivo() { return activo; }
    public void cerrarEvento() { activo = false; }
    @Override public String toString() { return "Evento{" + id + ", " + tipo + ", lugar=" + ubicacion.getNombre() + ", activo=" + activo + ", fecha=" + fechaHora.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + ", desc='" + descripcion + "'}"; }
}
