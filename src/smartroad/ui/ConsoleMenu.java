package smartroad.ui;

import smartroad.model.*;
import smartroad.persistence.ReportExporter;
import smartroad.services.SmartRoadService;

import java.util.*;

public class ConsoleMenu {
    private static final String LINE = "================================================================================";
    private static final String THIN = "--------------------------------------------------------------------------------";
    private final SmartRoadService service;
    private final Scanner sc = new Scanner(System.in);

    public ConsoleMenu(SmartRoadService service) {
        this.service = service;
    }

    public void iniciar() {
        int op;
        limpiarPantalla();
        mostrarBienvenida();
        do {
            mostrarMenu();
            op = leerEntero("Seleccione una opcion: ");
            try {
                ejecutar(op);
            } catch (Exception e) {
                error(e.getMessage());
            }
            if (op != 0) pausar();
        } while (op != 0);
        exito("SmartRoad finalizado correctamente.");
    }

    private void mostrarBienvenida() {
        System.out.println(LINE);
        System.out.println("                 SMARTROAD - SISTEMA INTELIGENTE DE TRAFICO");
        System.out.println("             Algoritmos y Estructuras de Datos | Proyecto Final");
        System.out.println(LINE);
        System.out.println("Sistema cargado con datos iniciales de ciudad, vehiculos, vias y eventos.");
        System.out.println();
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println(LINE);
        System.out.println("RESUMEN ACTUAL  |  Intersecciones: " + service.totalIntersecciones()
                + "  Vehiculos: " + service.totalVehiculos()
                + "  Vias: " + service.listarVias().size()
                + "  Eventos: " + service.totalEventos());
        System.out.println(LINE);
        System.out.println("  GESTION BASICA");
        System.out.println("  1.  Listar intersecciones AVL");
        System.out.println("  2.  Listar vehiculos BST");
        System.out.println("  3.  Buscar vehiculo por placa");
        System.out.println("  4.  Registrar vehiculo");
        System.out.println("  5.  Actualizar ubicacion de vehiculo");
        System.out.println();
        System.out.println("  RED VIAL Y EVENTOS");
        System.out.println("  6.  Listar vias del grafo");
        System.out.println("  7.  Actualizar congestion de una via");
        System.out.println("  8.  Cerrar o abrir via");
        System.out.println("  9.  Registrar evento de trafico");
        System.out.println();
        System.out.println("  ALGORITMOS");
        System.out.println("  10. Calcular ruta rapida con Dijkstra");
        System.out.println("  11. Calcular ruta mas corta con Dijkstra");
        System.out.println("  12. Recorrido BFS");
        System.out.println("  13. Recorrido DFS");
        System.out.println();
        System.out.println("  SIMULACION Y REPORTES");
        System.out.println("  14. Atender cola de semaforo");
        System.out.println("  15. Atender emergencia prioritaria");
        System.out.println("  16. Ver estadisticas");
        System.out.println("  17. Exportar reporte TXT");
        System.out.println("  0.  Salir");
        System.out.println(LINE);
    }

    private void ejecutar(int op) throws Exception {
        limpiarPantalla();
        switch (op) {
            case 1 -> listarIntersecciones();
            case 2 -> listarVehiculos();
            case 3 -> buscarVehiculo();
            case 4 -> registrarVehiculo();
            case 5 -> actualizarUbicacion();
            case 6 -> listarVias();
            case 7 -> actualizarCongestion();
            case 8 -> cambiarEstadoVia();
            case 9 -> registrarEvento();
            case 10 -> ruta(true);
            case 11 -> ruta(false);
            case 12 -> recorridoBfs();
            case 13 -> recorridoDfs();
            case 14 -> atenderColaSemaforo();
            case 15 -> atenderEmergencia();
            case 16 -> estadisticas();
            case 17 -> exportarReporte();
            case 0 -> {}
            default -> error("Opcion no valida. Intente nuevamente.");
        }
    }

    private void listarIntersecciones() {
        titulo("INTERSECCIONES REGISTRADAS - AVL TREE");
        System.out.printf("%-5s %-25s %-18s%n", "ID", "Nombre", "Semaforo");
        System.out.println(THIN);
        for (Interseccion i : service.listarInterseccionesOrdenadas()) {
            System.out.printf("%-5d %-25s %-18s%n", i.getId(), i.getNombre(), i.getSemaforo());
        }
        nota("Ordenadas por ID mediante recorrido InOrder del arbol AVL.");
    }

    private void listarVehiculos() {
        titulo("VEHICULOS REGISTRADOS - BST POR PLACA");
        System.out.printf("%-12s %-14s %-25s %-10s%n", "Placa", "Tipo", "Ubicacion", "Km");
        System.out.println(THIN);
        for (Vehiculo v : service.listarVehiculosOrdenados()) {
            System.out.printf("%-12s %-14s %-25s %-10.2f%n",
                    v.getPlaca(), v.getTipo(), nombreUbicacion(v.getUbicacionActual()), v.getKilometrosRecorridos());
        }
        nota("Ordenados alfabeticamente por placa usando BST + recorrido InOrder.");
    }

    private void buscarVehiculo() {
        titulo("BUSQUEDA DE VEHICULO POR PLACA");
        String placa = leerTexto("Ingrese placa: ").toUpperCase();
        Vehiculo v = service.buscarVehiculoPorPlaca(placa);
        if (v == null) {
            error("No se encontro un vehiculo con placa " + placa + ".");
            return;
        }
        System.out.printf("%-12s %-14s %-25s %-10s%n", "Placa", "Tipo", "Ubicacion", "Emergencia");
        System.out.println(THIN);
        System.out.printf("%-12s %-14s %-25s %-10s%n", v.getPlaca(), v.getTipo(), nombreUbicacion(v.getUbicacionActual()), v.esEmergencia() ? "Si" : "No");
        nota("La busqueda compara la placa ingresada con los nodos del BST.");
    }

    private void registrarVehiculo() {
        titulo("REGISTRAR NUEVO VEHICULO");
        String placa = leerTexto("Placa: ").toUpperCase();
        TipoVehiculo tipo = leerEnum(TipoVehiculo.class, "Tipo de vehiculo");
        mostrarInterseccionesCompactas();
        Interseccion ubicacion = pedirInterseccion("ID ubicacion inicial: ");
        service.registrarVehiculo(new Vehiculo(placa, tipo, ubicacion));
        exito("Vehiculo " + placa + " registrado correctamente en el BST.");
    }

    private void actualizarUbicacion() {
        titulo("ACTUALIZAR UBICACION DE VEHICULO");
        String placa = leerTexto("Placa: ").toUpperCase();
        mostrarInterseccionesCompactas();
        Interseccion nueva = pedirInterseccion("Nuevo ID de interseccion: ");
        service.actualizarUbicacion(placa, nueva);
        exito("Ubicacion actualizada: " + placa + " ahora esta en " + nueva.getNombre() + ".");
    }

    private void listarVias() {
        titulo("VIAS DEL GRAFO PONDERADO");
        System.out.printf("%-24s %-20s %-20s %8s %9s %12s %-10s%n", "Via", "Origen", "Destino", "Km", "Min", "Congestion", "Estado");
        System.out.println(THIN);
        for (Via v : service.listarVias()) {
            System.out.printf("%-24s %-20s %-20s %8.2f %9.2f %12d %-10s%n",
                    v.getNombre(), v.getOrigen().getNombre(), v.getDestino().getNombre(),
                    v.getDistanciaKm(), v.getTiempoEstimadoMin(), v.getNivelCongestion(),
                    v.isHabilitada() ? "Abierta" : "Cerrada");
        }
        nota("Cada via es una arista dirigida con pesos: distancia, tiempo y congestion.");
    }

    private void actualizarCongestion() {
        titulo("ACTUALIZAR CONGESTION DE VIA");
        mostrarViasCompactas();
        String nombreVia = leerTexto("Nombre exacto de la via: ");
        int nivel = leerEnteroEnRango("Nuevo nivel de congestion [0-10]: ", 0, 10);
        service.actualizarCongestion(nombreVia, nivel);
        exito("Congestion actualizada. Las rutas rapidas consideraran este nuevo peso.");
    }

    private void cambiarEstadoVia() {
        titulo("CERRAR O ABRIR VIA");
        mostrarViasCompactas();
        String nombre = leerTexto("Nombre exacto de la via: ");
        String estado = leerTexto("Escriba CERRAR o ABRIR: ");
        if (estado.equalsIgnoreCase("cerrar")) {
            service.cerrarVia(nombre);
            exito("La via fue cerrada. Dijkstra ya no la considerara.");
        } else if (estado.equalsIgnoreCase("abrir")) {
            service.abrirVia(nombre);
            exito("La via fue habilitada nuevamente.");
        } else {
            error("Debe escribir CERRAR o ABRIR.");
        }
    }

    private void registrarEvento() {
        titulo("REGISTRAR EVENTO DE TRAFICO");
        TipoEvento tipo = leerEnum(TipoEvento.class, "Tipo de evento");
        String desc = leerTexto("Descripcion: ");
        mostrarInterseccionesCompactas();
        Interseccion lugar = pedirInterseccion("ID interseccion afectada: ");
        EventoTrafico e = service.registrarEvento(tipo, desc, lugar);
        exito("Evento registrado: " + e);
        nota("El evento queda guardado en la Linked List y puede afectar vias cercanas.");
    }

    private void ruta(boolean rapida) {
        titulo(rapida ? "RUTA RAPIDA - DIJKSTRA POR TIEMPO Y CONGESTION" : "RUTA MAS CORTA - DIJKSTRA POR DISTANCIA");
        mostrarInterseccionesCompactas();
        Interseccion origen = pedirInterseccion("ID origen: ");
        Interseccion destino = pedirInterseccion("ID destino: ");
        var resultado = rapida ? service.calcularRutaRapida(origen, destino) : service.calcularRutaCorta(origen, destino);
        System.out.println();
        System.out.println("Resultado:");
        System.out.println("  " + resultado.formatPath());
        nota("Dijkstra evalua caminos disponibles y elige el menor costo segun el criterio seleccionado.");
    }

    private void recorridoBfs() {
        titulo("RECORRIDO BFS - EXPLORACION POR NIVELES");
        mostrarInterseccionesCompactas();
        Interseccion origen = pedirInterseccion("ID origen: ");
        imprimirRecorrido(service.explorarCercanasBfs(origen));
        nota("BFS visita primero las intersecciones mas cercanas al origen.");
    }

    private void recorridoDfs() {
        titulo("RECORRIDO DFS - EXPLORACION EN PROFUNDIDAD");
        mostrarInterseccionesCompactas();
        Interseccion origen = pedirInterseccion("ID origen: ");
        imprimirRecorrido(service.recorrerRedDfs(origen));
        nota("DFS avanza por una ruta hasta el fondo antes de retroceder.");
    }

    private void atenderColaSemaforo() {
        titulo("ATENDER COLA DE SEMAFORO - QUEUE FIFO");
        Vehiculo v = service.atenderSiguienteSemaforo();
        exito("Vehiculo atendido: " + v.getPlaca() + " | " + v.getTipo());
        nota("FIFO: el primer vehiculo en entrar a la cola es el primero en salir.");
    }

    private void atenderEmergencia() {
        titulo("ATENDER EMERGENCIA - PRIORITY QUEUE");
        Vehiculo v = service.atenderEmergenciaPrioritaria();
        if (v == null) {
            error("No hay emergencias pendientes.");
        } else {
            exito("Emergencia atendida: " + v.getPlaca() + " | " + v.getTipo() + " | ubicacion: " + nombreUbicacion(v.getUbicacionActual()));
            nota("La prioridad se define por el tipo de vehiculo: ambulancia, bomberos y policia tienen prioridad alta.");
        }
    }

    private void estadisticas() {
        titulo("ESTADISTICAS GENERALES DEL SISTEMA");
        System.out.println(service.resumenEstadistico());
        System.out.println();
        System.out.println("Intersecciones mas congestionadas:");
        service.interseccionesMasCongestionadas().forEach(s -> System.out.println("  • " + s));
        System.out.println();
        System.out.println("Vias mas congestionadas:");
        service.viasMasCongestionadas().forEach(s -> System.out.println("  • " + s));
        System.out.println();
        System.out.println("Eventos registrados:");
        service.listarEventos().forEach(e -> System.out.println("  • " + e));
        System.out.println();
        System.out.println("Ultima accion registrada en Stack: " + service.ultimaAccion());
    }

    private void exportarReporte() throws Exception {
        titulo("EXPORTAR REPORTE TXT");
        String ruta = ReportExporter.exportarReporte(service, "reporte_smartroad.txt").toString();
        exito("Reporte generado correctamente: " + ruta);
        nota("El archivo contiene el estado actual de intersecciones, vias, vehiculos, eventos y estadisticas.");
    }

    private Interseccion pedirInterseccion(String msg) {
        Interseccion i = service.buscarInterseccionPorId(leerEntero(msg));
        if (i == null) throw new IllegalArgumentException("Interseccion no encontrada.");
        return i;
    }

    private void imprimirRecorrido(List<Interseccion> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay recorrido disponible.");
            return;
        }
        StringJoiner joiner = new StringJoiner(" -> ");
        for (Interseccion i : lista) joiner.add(i.getNombre());
        System.out.println("Recorrido: " + joiner);
    }

    private void mostrarInterseccionesCompactas() {
        System.out.println("Intersecciones disponibles:");
        for (Interseccion i : service.listarInterseccionesOrdenadas()) {
            System.out.printf("  %2d  %-25s%n", i.getId(), i.getNombre());
        }
        System.out.println();
    }

    private void mostrarViasCompactas() {
        System.out.println("Vias disponibles:");
        for (Via v : service.listarVias()) {
            System.out.printf("  %-24s  %s -> %s  [%s]%n",
                    v.getNombre(), v.getOrigen().getNombre(), v.getDestino().getNombre(), v.isHabilitada() ? "abierta" : "cerrada");
        }
        System.out.println();
    }

    private int leerEntero(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    private int leerEnteroEnRango(String msg, int min, int max) {
        while (true) {
            int value = leerEntero(msg);
            if (value >= min && value <= max) return value;
            System.out.println("Ingrese un valor entre " + min + " y " + max + ".");
        }
    }

    private String leerTexto(String msg) {
        while (true) {
            System.out.print(msg);
            String value = sc.nextLine().trim();
            if (!value.isBlank()) return value;
            System.out.println("El texto no puede estar vacio.");
        }
    }

    private <E extends Enum<E>> E leerEnum(Class<E> clazz, String label) {
        while (true) {
            System.out.println(label + " disponible:");
            E[] values = clazz.getEnumConstants();
            for (int i = 0; i < values.length; i++) {
                System.out.println("  " + (i + 1) + ". " + values[i]);
            }
            int op = leerEnteroEnRango("Seleccione una opcion: ", 1, values.length);
            return values[op - 1];
        }
    }

    private void titulo(String texto) {
        System.out.println(LINE);
        System.out.println(texto);
        System.out.println(LINE);
    }

    private void nota(String texto) {
        System.out.println();
        System.out.println("Nota tecnica: " + texto);
    }

    private void exito(String texto) {
        System.out.println("[OK] " + texto);
    }

    private void error(String texto) {
        System.out.println("[ERROR] " + texto);
    }

    private String nombreUbicacion(Interseccion i) {
        return i == null ? "N/A" : i.getNombre();
    }

    private void pausar() {
        System.out.println();
        System.out.print("Presione ENTER para volver al menu...");
        sc.nextLine();
        limpiarPantalla();
    }

    private void limpiarPantalla() {
        // Saltos de linea para mantener compatibilidad con CMD, PowerShell, Terminal e IntelliJ.
        for (int i = 0; i < 30; i++) System.out.println();
    }
}
