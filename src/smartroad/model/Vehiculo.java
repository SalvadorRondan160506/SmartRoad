package smartroad.model;

public class Vehiculo implements Comparable<Vehiculo> {
    private final String placa;
    private TipoVehiculo tipo;
    private Interseccion ubicacionActual;
    private double kilometrosRecorridos;

    public Vehiculo(String placa, TipoVehiculo tipo, Interseccion ubicacionActual) {
        if (placa == null || placa.isBlank()) throw new IllegalArgumentException("La placa no puede estar vacía.");
        if (tipo == null) throw new IllegalArgumentException("El tipo es obligatorio.");
        this.placa = placa.trim().toUpperCase();
        this.tipo = tipo;
        this.ubicacionActual = ubicacionActual;
    }
    public String getPlaca() { return placa; }
    public TipoVehiculo getTipo() { return tipo; }
    public void setTipo(TipoVehiculo tipo) { this.tipo = tipo; }
    public Interseccion getUbicacionActual() { return ubicacionActual; }
    public void setUbicacionActual(Interseccion ubicacionActual) { this.ubicacionActual = ubicacionActual; }
    public double getKilometrosRecorridos() { return kilometrosRecorridos; }
    public void sumarKilometros(double km) { if (km > 0) kilometrosRecorridos += km; }
    public boolean esEmergencia() { return tipo.esEmergencia(); }
    @Override public int compareTo(Vehiculo other) { return this.placa.compareTo(other.placa); }
    @Override public String toString() { return "Vehículo{placa='" + placa + "', tipo=" + tipo + ", ubicación=" + (ubicacionActual == null ? "N/A" : ubicacionActual.getNombre()) + ", km=" + String.format("%.2f", kilometrosRecorridos) + "}"; }
}
