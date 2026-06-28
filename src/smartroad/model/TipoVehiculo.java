package smartroad.model;

public enum TipoVehiculo {
    PARTICULAR(4), TAXI(4), BUS(3), AMBULANCIA(1), BOMBEROS(1), POLICIA(1);
    private final int prioridad;
    TipoVehiculo(int prioridad) { this.prioridad = prioridad; }
    public int getPrioridad() { return prioridad; }
    public boolean esEmergencia() { return prioridad == 1; }
}
