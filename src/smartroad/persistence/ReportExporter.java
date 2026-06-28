package smartroad.persistence;

import smartroad.services.SmartRoadService;
import java.io.*;
import java.nio.file.*;

public class ReportExporter {
    public static Path exportarReporte(SmartRoadService s, String fileName) throws IOException {
        Path path = Paths.get(fileName);
        try (BufferedWriter w = Files.newBufferedWriter(path)) {
            w.write("SMARTROAD - REPORTE DEL SISTEMA\n");
            w.write("================================\n\n");
            w.write("RESUMEN ESTADÍSTICO\n" + s.resumenEstadistico() + "\n\n");
            w.write("INTERSECCIONES AVL\n"); for (var i : s.listarInterseccionesOrdenadas()) w.write(i + "\n");
            w.write("\nVEHÍCULOS BST\n"); for (var v : s.listarVehiculosOrdenados()) w.write(v + "\n");
            w.write("\nVÍAS DEL GRAFO\n"); for (var v : s.listarVias()) w.write(v + "\n");
            w.write("\nEVENTOS LINKED LIST\n"); for (var e : s.listarEventos()) w.write(e + "\n");
            w.write("\nÚLTIMAS ACCIONES STACK\n"); for (var a : s.listarAcciones()) w.write(a + "\n");
        }
        return path.toAbsolutePath();
    }
}
