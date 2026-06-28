package smartroad.app;

import smartroad.persistence.DataSeeder;
import smartroad.services.SmartRoadService;
import smartroad.ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        SmartRoadService smartRoad = new SmartRoadService();
        var demo = DataSeeder.cargarDatosIniciales(smartRoad);

        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            ejecutarDemo(smartRoad, demo);
            return;
        }
        new ConsoleMenu(smartRoad).iniciar();
    }

    private static void ejecutarDemo(SmartRoadService smartRoad, DataSeeder.DemoData demo) {
        System.out.println("=== SMARTROAD - PROYECTO COMPLETO ===");
        System.out.println("\nIntersecciones AVL ordenadas:"); smartRoad.listarInterseccionesOrdenadas().forEach(System.out::println);
        System.out.println("\nVehículos BST ordenados por placa:"); smartRoad.listarVehiculosOrdenados().forEach(System.out::println);
        System.out.println("\nBúsqueda por placa BUS-451:"); System.out.println(smartRoad.buscarVehiculoPorPlaca("BUS-451"));
        System.out.println("\nBFS desde Hospital:"); smartRoad.explorarCercanasBfs(demo.hospital()).forEach(i -> System.out.print(i.getNombre() + " "));
        System.out.println("\n\nDFS desde Hospital:"); smartRoad.recorrerRedDfs(demo.hospital()).forEach(i -> System.out.print(i.getNombre() + " "));
        System.out.println("\n\nRuta rápida Hospital -> Aeropuerto:"); System.out.println(smartRoad.calcularRutaRapida(demo.hospital(), demo.aeropuerto()).formatPath());
        System.out.println("\nRuta corta Hospital -> Aeropuerto:"); System.out.println(smartRoad.calcularRutaCorta(demo.hospital(), demo.aeropuerto()).formatPath());
        System.out.println("\nEmergencia prioritaria atendida:"); System.out.println(smartRoad.atenderEmergenciaPrioritaria());
        System.out.println("\nEstadísticas:"); System.out.println(smartRoad.resumenEstadistico());
        System.out.println("\nHistorial de eventos:"); smartRoad.listarEventos().forEach(System.out::println);
        System.out.println("\nÚltima acción registrada en Stack:"); System.out.println(smartRoad.ultimaAccion());
    }
}
