package smartroad.model;

public class Via {
    private final Interseccion origen;
    private final Interseccion destino;
    private final String nombre;
    private final double distanciaKm;
    private double tiempoEstimadoMin;
    private int nivelCongestion;
    private boolean habilitada = true;

    public Via(Interseccion origen, Interseccion destino, String nombre, double distanciaKm, double tiempoEstimadoMin, int nivelCongestion) {
        if (origen == null || destino == null) throw new IllegalArgumentException("Origen y destino son obligatorios.");
        if (distanciaKm <= 0 || tiempoEstimadoMin <= 0) throw new IllegalArgumentException("Distancia y tiempo deben ser positivos.");
        this.origen = origen; this.destino = destino; this.nombre = (nombre == null || nombre.isBlank()) ? origen.getNombre() + "-" + destino.getNombre() : nombre.trim();
        this.distanciaKm = distanciaKm; this.tiempoEstimadoMin = tiempoEstimadoMin; setNivelCongestion(nivelCongestion);
    }
    public Interseccion getOrigen() { return origen; }
    public Interseccion getDestino() { return destino; }
    public String getNombre() { return nombre; }
    public double getDistanciaKm() { return distanciaKm; }
    public double getTiempoEstimadoMin() { return tiempoEstimadoMin; }
    public void setTiempoEstimadoMin(double tiempoEstimadoMin) { if (tiempoEstimadoMin <= 0) throw new IllegalArgumentException("Tiempo inválido."); this.tiempoEstimadoMin = tiempoEstimadoMin; }
    public int getNivelCongestion() { return nivelCongestion; }
    public void setNivelCongestion(int nivelCongestion) { if (nivelCongestion < 0 || nivelCongestion > 10) throw new IllegalArgumentException("Congestión entre 0 y 10."); this.nivelCongestion = nivelCongestion; }
    public boolean isHabilitada() { return habilitada; }
    public void setHabilitada(boolean habilitada) { this.habilitada = habilitada; }
    public double pesoRutaRapida() { return habilitada ? tiempoEstimadoMin * (1 + nivelCongestion / 10.0) : Double.POSITIVE_INFINITY; }
    public double pesoRutaCorta() { return habilitada ? distanciaKm : Double.POSITIVE_INFINITY; }
    @Override public String toString() { return nombre + ": " + origen.getNombre() + " -> " + destino.getNombre() + " [" + distanciaKm + " km, " + tiempoEstimadoMin + " min, congestión " + nivelCongestion + ", " + (habilitada ? "habilitada" : "cerrada") + "]"; }
}
