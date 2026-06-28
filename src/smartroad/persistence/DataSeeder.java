package smartroad.persistence;

import smartroad.model.*;
import smartroad.services.SmartRoadService;

public class DataSeeder {
    public static DemoData cargarDatosIniciales(SmartRoadService s) {
        Interseccion hospital = new Interseccion(10, "Hospital", new Semaforo(EstadoSemaforo.VERDE, 40));
        Interseccion centro = new Interseccion(20, "Centro", new Semaforo(EstadoSemaforo.ROJO, 50));
        Interseccion universidad = new Interseccion(30, "Universidad", new Semaforo(EstadoSemaforo.AMARILLO, 10));
        Interseccion aeropuerto = new Interseccion(40, "Aeropuerto", new Semaforo(EstadoSemaforo.VERDE, 35));
        Interseccion bomberos = new Interseccion(50, "Estación Bomberos", new Semaforo(EstadoSemaforo.ROJO, 45));
        Interseccion parque = new Interseccion(60, "Parque Industrial", new Semaforo(EstadoSemaforo.VERDE, 30));
        Interseccion mall = new Interseccion(70, "Mall Central", new Semaforo(EstadoSemaforo.ROJO, 55));
        Interseccion terminal = new Interseccion(80, "Terminal Terrestre", new Semaforo(EstadoSemaforo.AMARILLO, 15));

        for (Interseccion i : new Interseccion[]{hospital, centro, universidad, aeropuerto, bomberos, parque, mall, terminal}) s.registrarInterseccion(i);

        s.registrarVia(new Via(hospital, centro, "Av. Salud", 2.4, 8, 3));
        s.registrarVia(new Via(hospital, universidad, "Av. Universitaria", 3.0, 9, 2));
        s.registrarVia(new Via(universidad, aeropuerto, "Vía Expresa Sur", 5.5, 14, 4));
        s.registrarVia(new Via(centro, aeropuerto, "Av. Aviación", 4.2, 15, 8));
        s.registrarVia(new Via(bomberos, centro, "Av. Emergencia", 1.8, 6, 2));
        s.registrarVia(new Via(centro, universidad, "Calle Los Álamos", 2.0, 7, 3));
        s.registrarVia(new Via(centro, mall, "Av. Comercial", 1.5, 6, 7));
        s.registrarVia(new Via(mall, terminal, "Av. Transporte", 2.2, 8, 6));
        s.registrarVia(new Via(terminal, aeropuerto, "Carretera Aeropuerto", 4.8, 12, 4));
        s.registrarVia(new Via(universidad, parque, "Av. Tecnología", 3.7, 10, 5));
        s.registrarVia(new Via(parque, aeropuerto, "Vía Logística", 6.1, 16, 3));
        s.registrarVia(new Via(bomberos, hospital, "Ruta Rescate", 2.1, 5, 1));

        Vehiculo auto = new Vehiculo("V8A-123", TipoVehiculo.PARTICULAR, hospital);
        Vehiculo taxi = new Vehiculo("TAX-777", TipoVehiculo.TAXI, mall);
        Vehiculo bus = new Vehiculo("BUS-451", TipoVehiculo.BUS, centro);
        Vehiculo ambulancia = new Vehiculo("AMB-911", TipoVehiculo.AMBULANCIA, hospital);
        Vehiculo camionBomberos = new Vehiculo("FIR-101", TipoVehiculo.BOMBEROS, bomberos);
        Vehiculo policia = new Vehiculo("POL-105", TipoVehiculo.POLICIA, centro);
        for (Vehiculo v : new Vehiculo[]{auto, taxi, bus, ambulancia, camionBomberos, policia}) s.registrarVehiculo(v);

        s.encolarVehiculoSemaforo(auto); s.encolarVehiculoSemaforo(bus); s.encolarVehiculoSemaforo(taxi);
        s.registrarEvento(TipoEvento.CONGESTION, "Congestión alta cerca del Centro", centro);
        s.registrarEvento(TipoEvento.OBRA_VIAL, "Obras menores en zona comercial", mall);
        return new DemoData(hospital, centro, universidad, aeropuerto, bomberos, parque, mall, terminal);
    }

    public record DemoData(Interseccion hospital, Interseccion centro, Interseccion universidad, Interseccion aeropuerto, Interseccion bomberos, Interseccion parque, Interseccion mall, Interseccion terminal) {}
}
