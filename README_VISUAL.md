# SmartRoad - Versión con Interfaz Visual

Esta versión mantiene el proyecto por consola y agrega una interfaz gráfica desarrollada con **Java Swing**.

## Cómo ejecutar la interfaz visual

Desde la carpeta `SmartRoad_Final`:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out smartroad.app.MainVisual
```

En IntelliJ IDEA:

1. Abre la carpeta `SmartRoad_Final`.
2. Ve a `src/smartroad/app/MainVisual.java`.
3. Ejecuta el método `main`.

## Qué incluye la interfaz

- Panel visual con botones y tablas.
- Intersecciones ordenadas por AVL.
- Vehículos ordenados por BST.
- Vías del grafo ponderado.
- Cálculo de rutas con Dijkstra.
- Recorridos BFS y DFS.
- Registro y búsqueda de vehículos.
- Actualización de ubicación.
- Registro de eventos de tráfico.
- Apertura y cierre de vías.
- Atención de semáforo con Queue.
- Atención de emergencias con Priority Queue.
- Historial de acciones con Stack.
- Reporte TXT exportable.

## Archivos importantes

- `smartroad.app.MainVisual`: inicia la interfaz gráfica.
- `smartroad.ui.SmartRoadDashboard`: contiene la ventana visual.
- `smartroad.app.Main`: conserva el menú por consola.
