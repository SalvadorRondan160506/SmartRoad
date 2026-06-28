# SmartRoad - Proyecto Final Completo

Sistema inteligente de gestion y optimizacion del trafico urbano desarrollado en Java.

## Version mejorada

Esta version incluye una interfaz por consola mas profesional:

- Menu dividido por secciones.
- Resumen del sistema antes de cada operacion.
- Tablas para intersecciones, vehiculos y vias.
- Validacion de entradas numericas y rangos.
- Seleccion de enums mediante lista numerada.
- Mensajes [OK] y [ERROR].
- Pausa automatica para revisar resultados.
- Notas tecnicas para explicar la estructura de datos usada.

## Como compilar

Desde la carpeta del proyecto:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

En Windows PowerShell puedes compilar desde IntelliJ o usar:

```powershell
Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName } > sources.txt
javac -encoding UTF-8 -d out @sources.txt
```

## Como ejecutar el menu

```bash
java -cp out smartroad.app.Main
```

## Como ejecutar la demo automatica

```bash
java -cp out smartroad.app.Main demo
```

## Estructuras de datos usadas

- AVL Tree: intersecciones ordenadas por ID.
- BST: vehiculos ordenados y buscados por placa.
- Linked List: historial de eventos.
- Queue: cola de vehiculos en semaforo.
- Priority Queue: atencion de emergencias.
- Stack: historial de acciones.
- Grafo ponderado dirigido: red vial de la ciudad.
- Dijkstra: rutas rapidas y rutas cortas.
- BFS y DFS: recorridos de la red vial.
