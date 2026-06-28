package smartroad.services;

import smartroad.model.*;
import smartroad.structures.*;
import java.util.*;
import java.util.stream.Collectors;

public class SmartRoadService {
    private final BinarySearchTree<Vehiculo> vehiculosPorPlaca = new BinarySearchTree<>();
    private final AVLTree<Interseccion> intersecciones = new AVLTree<>();
    private final SmartLinkedList<EventoTrafico> historialEventos = new SmartLinkedList<>();
    private final SmartQueue<Vehiculo> colaSemaforo = new SmartQueue<>();
    private final SmartStack<String> historialAcciones = new SmartStack<>();
    private final PriorityQueue<Vehiculo> colaEmergencias = new PriorityQueue<>(Comparator.comparingInt((Vehiculo v)->v.getTipo().getPrioridad()).thenComparing(Vehiculo::getPlaca));
    private final WeightedGraph grafoCiudad = new WeightedGraph();
    private int nextEventoId = 1;

    public void registrarInterseccion(Interseccion i){ intersecciones.insert(i); grafoCiudad.addVertex(i); accion("Intersección registrada: " + i.getNombre()); }
    public void registrarVia(Via v){ grafoCiudad.addEdge(v); accion("Vía registrada: " + v.getNombre()); }
    public void registrarVehiculo(Vehiculo v){ vehiculosPorPlaca.insert(v); if(v.esEmergencia()) colaEmergencias.add(v); accion("Vehículo registrado: " + v.getPlaca()); }
    public EventoTrafico registrarEvento(TipoEvento tipo, String desc, Interseccion lugar){ EventoTrafico e = new EventoTrafico(nextEventoId++, tipo, desc, lugar); historialEventos.addLast(e); aplicarImpactoEvento(e); accion("Evento registrado: " + e.getTipo() + " en " + lugar.getNombre()); return e; }
    public void registrarEvento(EventoTrafico e){ historialEventos.addLast(e); accion("Evento registrado: " + e.getTipo()); }
    private void aplicarImpactoEvento(EventoTrafico e){ for(Via v: grafoCiudad.getVias()) if(v.getOrigen().equals(e.getUbicacion())) { switch(e.getTipo()){ case CONGESTION -> v.setNivelCongestion(Math.min(10, v.getNivelCongestion()+3)); case ACCIDENTE, CIERRE_TEMPORAL -> v.setHabilitada(false); case OBRA_VIAL -> { v.setNivelCongestion(Math.min(10, v.getNivelCongestion()+2)); v.setTiempoEstimadoMin(v.getTiempoEstimadoMin()*1.25); } } } }
    public Vehiculo buscarVehiculoPorPlaca(String placa){ return vehiculosPorPlaca.search(new Vehiculo(placa, TipoVehiculo.PARTICULAR, null)); }
    public Interseccion buscarInterseccionPorId(int id){ return intersecciones.search(new Interseccion(id, "Temporal", new Semaforo(EstadoSemaforo.ROJO, 1))); }
    public void actualizarUbicacion(String placa, Interseccion nueva){ Vehiculo v=buscarVehiculoPorPlaca(placa); if(v==null) throw new IllegalArgumentException("Vehículo no encontrado."); v.setUbicacionActual(nueva); accion("Ubicación actualizada: " + placa + " -> " + nueva.getNombre()); }
    public void actualizarCongestion(String nombreVia, int nivel){ Via v=buscarViaPorNombre(nombreVia); if(v==null) throw new IllegalArgumentException("Vía no encontrada."); v.setNivelCongestion(nivel); accion("Congestión actualizada: " + nombreVia + " = " + nivel); }
    public Via buscarViaPorNombre(String nombre){ for(Via v:grafoCiudad.getVias()) if(v.getNombre().equalsIgnoreCase(nombre)) return v; return null; }
    public void cerrarVia(String nombreVia){ Via v=buscarViaPorNombre(nombreVia); if(v==null) throw new IllegalArgumentException("Vía no encontrada."); v.setHabilitada(false); accion("Vía cerrada: " + nombreVia); }
    public void abrirVia(String nombreVia){ Via v=buscarViaPorNombre(nombreVia); if(v==null) throw new IllegalArgumentException("Vía no encontrada."); v.setHabilitada(true); accion("Vía abierta: " + nombreVia); }
    public void encolarVehiculoSemaforo(Vehiculo v){ colaSemaforo.enqueue(v); accion("Vehículo encolado en semáforo: " + v.getPlaca()); }
    public Vehiculo atenderSiguienteSemaforo(){ Vehiculo v=colaSemaforo.dequeue(); accion("Semáforo atendió: " + v.getPlaca()); return v; }
    public Vehiculo atenderEmergenciaPrioritaria(){ Vehiculo v=colaEmergencias.poll(); if(v!=null) accion("Emergencia atendida: " + v.getPlaca()); return v; }
    public WeightedGraph.RouteResult calcularRutaRapida(Interseccion o, Interseccion d){ return grafoCiudad.dijkstraRapido(o,d); }
    public WeightedGraph.RouteResult calcularRutaCorta(Interseccion o, Interseccion d){ return grafoCiudad.dijkstraCorto(o,d); }
    public List<Interseccion> explorarCercanasBfs(Interseccion o){ return grafoCiudad.bfs(o); }
    public List<Interseccion> recorrerRedDfs(Interseccion o){ return grafoCiudad.dfs(o); }
    public List<Vehiculo> listarVehiculosOrdenados(){ return vehiculosPorPlaca.inOrder(); }
    public List<Interseccion> listarInterseccionesOrdenadas(){ return intersecciones.inOrder(); }
    public List<Via> listarVias(){ return grafoCiudad.getVias(); }
    public List<EventoTrafico> listarEventos(){ return historialEventos.toList(); }
    public List<String> listarAcciones(){ return historialAcciones.toList(); }
    public String ultimaAccion(){ return historialAcciones.peek(); }
    public List<Vehiculo> colaSemaforoActual(){ return colaSemaforo.toList(); }
    public List<Vehiculo> emergenciasPendientes(){ return new ArrayList<>(colaEmergencias); }
    public int totalIntersecciones(){ return intersecciones.size(); }
    public int totalVehiculos(){ return vehiculosPorPlaca.size(); }
    public int totalEventos(){ return historialEventos.size(); }
    public double tiempoPromedioVias(){ return grafoCiudad.getVias().stream().mapToDouble(Via::getTiempoEstimadoMin).average().orElse(0); }
    public List<String> interseccionesMasCongestionadas(){ return grafoCiudad.rankingCongestionIntersecciones().stream().limit(5).map(e -> e.getKey().getNombre()+" -> score " + e.getValue()).collect(Collectors.toList()); }
    public List<String> viasMasCongestionadas(){ return grafoCiudad.getVias().stream().sorted((a,b)->Integer.compare(b.getNivelCongestion(), a.getNivelCongestion())).limit(5).map(Via::toString).collect(Collectors.toList()); }
    public String resumenEstadistico(){ return "Intersecciones: " + totalIntersecciones() + "\nVehículos: " + totalVehiculos() + "\nVías: " + listarVias().size() + "\nEventos: " + totalEventos() + "\nTiempo promedio de vías: " + String.format("%.2f", tiempoPromedioVias()) + " min"; }
    private void accion(String texto){ historialAcciones.push(texto); }
}
