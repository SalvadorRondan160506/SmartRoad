package smartroad.app;

import smartroad.persistence.DataSeeder;
import smartroad.services.SmartRoadService;
import smartroad.ui.SmartRoadDashboard;

import javax.swing.*;

public class MainVisual {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            SmartRoadService smartRoad = new SmartRoadService();
            DataSeeder.cargarDatosIniciales(smartRoad);
            new SmartRoadDashboard(smartRoad).setVisible(true);
        });
    }
}
