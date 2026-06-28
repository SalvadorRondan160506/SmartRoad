package smartroad.ui;

import smartroad.model.*;
import smartroad.persistence.ReportExporter;
import smartroad.services.SmartRoadService;
import smartroad.structures.WeightedGraph;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class SmartRoadDashboard extends JFrame {
    private final SmartRoadService service;
    private final JTextArea output = new JTextArea();
    private final JComboBox<Interseccion> origenCombo = new JComboBox<>();
    private final JComboBox<Interseccion> destinoCombo = new JComboBox<>();
    private final JComboBox<String> viasCombo = new JComboBox<>();
    private final JTabbedPane tabs = new JTabbedPane();

    public SmartRoadDashboard(SmartRoadService service) {
        this.service = service;
        configurarVentana();
        construirInterfaz();
        recargarCombos();
        mostrarBienvenida();
    }

    private void configurarVentana() {
        setTitle("SmartRoad - Sistema Inteligente de Tráfico Urbano");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
    }

    private void construirInterfaz() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        JLabel header = new JLabel("SMARTROAD - Dashboard Visual", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 26));
        root.add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, crearPanelControles(), crearPanelResultados());
        split.setResizeWeight(0.34);
        root.add(split, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refrescar = new JButton("Refrescar datos");
        refrescar.addActionListener(e -> { recargarCombos(); mostrarResumen(); });
        JButton limpiar = new JButton("Limpiar salida");
        limpiar.addActionListener(e -> output.setText(""));
        footer.add(refrescar);
        footer.add(limpiar);
        root.add(footer, BorderLayout.SOUTH);
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Opciones del sistema"));

        JPanel rutas = new JPanel(new GridLayout(4, 1, 5, 5));
        rutas.setBorder(BorderFactory.createTitledBorder("Selección de rutas"));
        rutas.add(labeled("Origen:", origenCombo));
        rutas.add(labeled("Destino:", destinoCombo));
        JButton rutaRapida = new JButton("Calcular ruta rápida (Dijkstra)");
        rutaRapida.addActionListener(e -> calcularRuta(true));
        JButton rutaCorta = new JButton("Calcular ruta corta (Dijkstra)");
        rutaCorta.addActionListener(e -> calcularRuta(false));
        rutas.add(rutaRapida);
        rutas.add(rutaCorta);

        JPanel acciones = new JPanel(new GridLayout(0, 1, 6, 6));
        acciones.setBorder(BorderFactory.createTitledBorder("Acciones principales"));
        acciones.add(button("Ver intersecciones AVL", e -> mostrarTablaIntersecciones()));
        acciones.add(button("Ver vehículos BST", e -> mostrarTablaVehiculos()));
        acciones.add(button("Ver vías del grafo", e -> mostrarTablaVias()));
        acciones.add(button("Historial de eventos", e -> mostrarEventos()));
        acciones.add(button("BFS desde origen", e -> mostrarBfs()));
        acciones.add(button("DFS desde origen", e -> mostrarDfs()));
        acciones.add(button("Atender semáforo (Queue)", e -> atenderSemaforo()));
        acciones.add(button("Atender emergencia (Priority Queue)", e -> atenderEmergencia()));
        acciones.add(button("Ver estadísticas", e -> mostrarResumen()));
        acciones.add(button("Generar reporte TXT", e -> generarReporte()));

        JPanel viaPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        viaPanel.setBorder(BorderFactory.createTitledBorder("Control de vía"));
        viaPanel.add(labeled("Vía:", viasCombo));
        JButton cerrar = new JButton("Cerrar vía");
        cerrar.addActionListener(e -> cambiarEstadoVia(false));
        JButton abrir = new JButton("Abrir vía");
        abrir.addActionListener(e -> cambiarEstadoVia(true));
        viaPanel.add(cerrar);
        viaPanel.add(abrir);

        JPanel forms = new JPanel(new GridLayout(0, 1, 6, 6));
        forms.setBorder(BorderFactory.createTitledBorder("Registro rápido"));
        forms.add(button("Registrar vehículo", e -> registrarVehiculoDialog()));
        forms.add(button("Buscar vehículo por placa", e -> buscarVehiculoDialog()));
        forms.add(button("Actualizar ubicación", e -> actualizarUbicacionDialog()));
        forms.add(button("Registrar evento", e -> registrarEventoDialog()));
        forms.add(button("Actualizar congestión", e -> actualizarCongestionDialog()));

        JPanel all = new JPanel();
        all.setLayout(new BoxLayout(all, BoxLayout.Y_AXIS));
        all.add(rutas);
        all.add(Box.createVerticalStrut(8));
        all.add(acciones);
        all.add(Box.createVerticalStrut(8));
        all.add(viaPanel);
        all.add(Box.createVerticalStrut(8));
        all.add(forms);

        JScrollPane scroll = new JScrollPane(all);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelResultados() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Resultados"));
        output.setEditable(false);
        output.setFont(new Font("Consolas", Font.PLAIN, 14));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        tabs.addTab("Consola visual", new JScrollPane(output));
        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel labeled(String label, JComponent component) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.add(new JLabel(label), BorderLayout.WEST);
        p.add(component, BorderLayout.CENTER);
        return p;
    }

    private JButton button(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.addActionListener(action);
        return b;
    }

    private void recargarCombos() {
        origenCombo.removeAllItems();
        destinoCombo.removeAllItems();
        for (Interseccion i : service.listarInterseccionesOrdenadas()) {
            origenCombo.addItem(i);
            destinoCombo.addItem(i);
        }
        viasCombo.removeAllItems();
        for (Via v : service.listarVias()) viasCombo.addItem(v.getNombre());
    }

    private Interseccion origenSeleccionado() { return (Interseccion) origenCombo.getSelectedItem(); }
    private Interseccion destinoSeleccionado() { return (Interseccion) destinoCombo.getSelectedItem(); }

    private void mostrarBienvenida() {
        append("=== SMARTROAD VISUAL ===\n");
        append("Interfaz gráfica desarrollada en Java Swing.\n");
        append("Usa los botones para probar AVL, BST, Grafo, Queue, Priority Queue, Stack, BFS, DFS y Dijkstra.\n\n");
        mostrarResumen();
    }

    private void mostrarTablaIntersecciones() {
        String[] cols = {"ID", "Nombre", "Semáforo", "Duración"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Interseccion i : service.listarInterseccionesOrdenadas()) {
            model.addRow(new Object[]{i.getId(), i.getNombre(), i.getSemaforo().getEstado(), i.getSemaforo().getDuracionSegundos() + " s"});
        }
        mostrarTabla("Intersecciones AVL", model);
        append("[AVL] Intersecciones mostradas en orden ascendente por ID mediante recorrido InOrder.\n");
    }

    private void mostrarTablaVehiculos() {
        String[] cols = {"Placa", "Tipo", "Ubicación", "Prioridad", "Km"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Vehiculo v : service.listarVehiculosOrdenados()) {
            model.addRow(new Object[]{v.getPlaca(), v.getTipo(), v.getUbicacionActual() == null ? "N/A" : v.getUbicacionActual().getNombre(), v.getTipo().getPrioridad(), String.format("%.2f", v.getKilometrosRecorridos())});
        }
        mostrarTabla("Vehículos BST", model);
        append("[BST] Vehículos mostrados ordenados alfabéticamente por placa.\n");
    }

    private void mostrarTablaVias() {
        String[] cols = {"Nombre", "Origen", "Destino", "Km", "Min", "Congestión", "Estado"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Via v : service.listarVias()) {
            model.addRow(new Object[]{v.getNombre(), v.getOrigen().getNombre(), v.getDestino().getNombre(), v.getDistanciaKm(), v.getTiempoEstimadoMin(), v.getNivelCongestion(), v.isHabilitada() ? "Habilitada" : "Cerrada"});
        }
        mostrarTabla("Vías del Grafo", model);
        append("[GRAFO] Cada vía es una arista dirigida con distancia, tiempo y congestión.\n");
    }

    private void mostrarTabla(String title, DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table);
        int idx = tabs.indexOfTab(title);
        if (idx >= 0) tabs.setComponentAt(idx, scroll); else tabs.addTab(title, scroll);
        tabs.setSelectedComponent(scroll);
    }

    private void calcularRuta(boolean rapida) {
        Interseccion o = origenSeleccionado();
        Interseccion d = destinoSeleccionado();
        if (o == null || d == null) { error("Selecciona origen y destino."); return; }
        WeightedGraph.RouteResult r = rapida ? service.calcularRutaRapida(o, d) : service.calcularRutaCorta(o, d);
        append("\n[DIJKSTRA - " + (rapida ? "RUTA RÁPIDA" : "RUTA CORTA") + "]\n");
        append("Origen: " + o.getNombre() + " | Destino: " + d.getNombre() + "\n");
        append(r.formatPath() + "\n");
    }

    private void mostrarBfs() {
        Interseccion o = origenSeleccionado();
        if (o == null) { error("Selecciona un origen."); return; }
        append("\n[BFS desde " + o.getNombre() + "]\n");
        append(nombres(service.explorarCercanasBfs(o)) + "\n");
        append("BFS explora primero las intersecciones cercanas y luego avanza por niveles.\n");
    }

    private void mostrarDfs() {
        Interseccion o = origenSeleccionado();
        if (o == null) { error("Selecciona un origen."); return; }
        append("\n[DFS desde " + o.getNombre() + "]\n");
        append(nombres(service.recorrerRedDfs(o)) + "\n");
        append("DFS avanza en profundidad por una ruta antes de retroceder.\n");
    }

    private String nombres(List<Interseccion> lista) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(lista.get(i).getNombre());
        }
        return sb.toString();
    }

    private void atenderSemaforo() {
        try {
            Vehiculo v = service.atenderSiguienteSemaforo();
            append("\n[QUEUE] Vehículo atendido en semáforo: " + v + "\n");
        } catch (Exception ex) { error("La cola de semáforo está vacía."); }
    }

    private void atenderEmergencia() {
        Vehiculo v = service.atenderEmergenciaPrioritaria();
        append("\n[PRIORITY QUEUE] Emergencia atendida: " + (v == null ? "No hay emergencias pendientes" : v) + "\n");
    }

    private void mostrarEventos() {
        append("\n[LINKED LIST - HISTORIAL DE EVENTOS]\n");
        for (EventoTrafico e : service.listarEventos()) append(e + "\n");
    }

    private void mostrarResumen() {
        append("\n[ESTADÍSTICAS]\n" + service.resumenEstadistico() + "\n");
        append("\nIntersecciones más congestionadas:\n");
        for (String s : service.interseccionesMasCongestionadas()) append("- " + s + "\n");
        append("\nÚltima acción Stack: " + service.ultimaAccion() + "\n");
    }

    private void generarReporte() {
        try {
            java.nio.file.Path f = ReportExporter.exportarReporte(service, "reporte_smartroad_visual.txt");
            append("\n[OK] Reporte generado: " + f.toAbsolutePath() + "\n");
        } catch (Exception ex) { error("No se pudo generar el reporte: " + ex.getMessage()); }
    }

    private void cambiarEstadoVia(boolean abrir) {
        String nombre = (String) viasCombo.getSelectedItem();
        if (nombre == null) { error("Selecciona una vía."); return; }
        try {
            if (abrir) service.abrirVia(nombre); else service.cerrarVia(nombre);
            append("\n[OK] Vía " + nombre + (abrir ? " abierta" : " cerrada") + ".\n");
            mostrarTablaVias();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void registrarVehiculoDialog() {
        JTextField placa = new JTextField();
        JComboBox<TipoVehiculo> tipo = new JComboBox<>(TipoVehiculo.values());
        JComboBox<Interseccion> ubic = comboIntersecciones();
        Object[] msg = {"Placa:", placa, "Tipo:", tipo, "Ubicación:", ubic};
        if (JOptionPane.showConfirmDialog(this, msg, "Registrar vehículo", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Vehiculo v = new Vehiculo(placa.getText(), (TipoVehiculo) tipo.getSelectedItem(), (Interseccion) ubic.getSelectedItem());
                service.registrarVehiculo(v);
                append("\n[OK] Vehículo registrado: " + v + "\n");
                mostrarTablaVehiculos();
            } catch (Exception ex) { error(ex.getMessage()); }
        }
    }

    private void buscarVehiculoDialog() {
        String placa = JOptionPane.showInputDialog(this, "Ingrese la placa:", "Buscar vehículo", JOptionPane.QUESTION_MESSAGE);
        if (placa == null || placa.isBlank()) return;
        Vehiculo v = service.buscarVehiculoPorPlaca(placa);
        append("\n[BÚSQUEDA BST] " + (v == null ? "No encontrado: " + placa : v.toString()) + "\n");
    }

    private void actualizarUbicacionDialog() {
        JTextField placa = new JTextField();
        JComboBox<Interseccion> ubic = comboIntersecciones();
        Object[] msg = {"Placa:", placa, "Nueva ubicación:", ubic};
        if (JOptionPane.showConfirmDialog(this, msg, "Actualizar ubicación", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                service.actualizarUbicacion(placa.getText(), (Interseccion) ubic.getSelectedItem());
                append("\n[OK] Ubicación actualizada para " + placa.getText().toUpperCase() + "\n");
                mostrarTablaVehiculos();
            } catch (Exception ex) { error(ex.getMessage()); }
        }
    }

    private void registrarEventoDialog() {
        JComboBox<TipoEvento> tipo = new JComboBox<>(TipoEvento.values());
        JTextField desc = new JTextField();
        JComboBox<Interseccion> ubic = comboIntersecciones();
        Object[] msg = {"Tipo:", tipo, "Descripción:", desc, "Ubicación:", ubic};
        if (JOptionPane.showConfirmDialog(this, msg, "Registrar evento", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                EventoTrafico e = service.registrarEvento((TipoEvento) tipo.getSelectedItem(), desc.getText(), (Interseccion) ubic.getSelectedItem());
                append("\n[OK] Evento registrado: " + e + "\n");
                mostrarEventos();
            } catch (Exception ex) { error(ex.getMessage()); }
        }
    }

    private void actualizarCongestionDialog() {
        JComboBox<String> via = new JComboBox<>();
        for (Via v : service.listarVias()) via.addItem(v.getNombre());
        JSpinner nivel = new JSpinner(new SpinnerNumberModel(5, 0, 10, 1));
        Object[] msg = {"Vía:", via, "Nivel de congestión (0-10):", nivel};
        if (JOptionPane.showConfirmDialog(this, msg, "Actualizar congestión", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                service.actualizarCongestion((String) via.getSelectedItem(), (Integer) nivel.getValue());
                append("\n[OK] Congestión actualizada.\n");
                mostrarTablaVias();
            } catch (Exception ex) { error(ex.getMessage()); }
        }
    }

    private JComboBox<Interseccion> comboIntersecciones() {
        JComboBox<Interseccion> c = new JComboBox<>();
        for (Interseccion i : service.listarInterseccionesOrdenadas()) c.addItem(i);
        return c;
    }

    private void append(String text) {
        output.append(text);
        output.setCaretPosition(output.getDocument().getLength());
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "SmartRoad", JOptionPane.WARNING_MESSAGE);
        append("\n[ERROR] " + msg + "\n");
    }
}
