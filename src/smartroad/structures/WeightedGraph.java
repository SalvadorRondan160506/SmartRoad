package smartroad.structures;

import smartroad.model.Interseccion;
import smartroad.model.Via;
import java.util.*;
import java.util.function.ToDoubleFunction;

public class WeightedGraph {
    private final Map<Interseccion, List<Via>> adjacency = new HashMap<>();

    public void addVertex(Interseccion i) { adjacency.putIfAbsent(i, new ArrayList<>()); }
    public void addEdge(Via via) { addVertex(via.getOrigen()); addVertex(via.getDestino()); adjacency.get(via.getOrigen()).add(via); }
    public List<Via> getVias() { List<Via> r = new ArrayList<>(); adjacency.values().forEach(r::addAll); return r; }
    public List<Interseccion> getVertices() { return new ArrayList<>(adjacency.keySet()); }
    public List<Via> getOutgoing(Interseccion i) { return adjacency.getOrDefault(i, List.of()); }

    public List<Interseccion> bfs(Interseccion start) {
        List<Interseccion> order = new ArrayList<>(); Set<Interseccion> visited = new HashSet<>(); Queue<Interseccion> q = new LinkedList<>();
        if (start == null || !adjacency.containsKey(start)) return order;
        visited.add(start); q.add(start);
        while (!q.isEmpty()) { Interseccion cur = q.poll(); order.add(cur); for (Via v : getOutgoing(cur)) if (v.isHabilitada() && visited.add(v.getDestino())) q.add(v.getDestino()); }
        return order;
    }
    public List<Interseccion> dfs(Interseccion start) { List<Interseccion> r = new ArrayList<>(); dfs(start, new HashSet<>(), r); return r; }
    private void dfs(Interseccion c, Set<Interseccion> visited, List<Interseccion> r) { if (c == null || !visited.add(c)) return; r.add(c); for (Via v:getOutgoing(c)) if(v.isHabilitada()) dfs(v.getDestino(), visited, r); }

    public RouteResult dijkstraRapido(Interseccion origin, Interseccion destination) { return dijkstra(origin, destination, Via::pesoRutaRapida, "minutos ajustados por congestión"); }
    public RouteResult dijkstraCorto(Interseccion origin, Interseccion destination) { return dijkstra(origin, destination, Via::pesoRutaCorta, "kilómetros"); }

    private RouteResult dijkstra(Interseccion origin, Interseccion destination, ToDoubleFunction<Via> weight, String metric) {
        Map<Interseccion, Double> dist = new HashMap<>(); Map<Interseccion, Interseccion> prev = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>();
        for (Interseccion v : adjacency.keySet()) dist.put(v, Double.POSITIVE_INFINITY);
        dist.put(origin, 0.0); pq.add(new NodeDistance(origin, 0.0));
        while (!pq.isEmpty()) {
            NodeDistance cur = pq.poll(); if (cur.distance > dist.getOrDefault(cur.node, Double.POSITIVE_INFINITY)) continue; if (cur.node.equals(destination)) break;
            for (Via via : getOutgoing(cur.node)) {
                if (!via.isHabilitada()) continue;
                double nd = cur.distance + weight.applyAsDouble(via);
                if (nd < dist.getOrDefault(via.getDestino(), Double.POSITIVE_INFINITY)) { dist.put(via.getDestino(), nd); prev.put(via.getDestino(), cur.node); pq.add(new NodeDistance(via.getDestino(), nd)); }
            }
        }
        List<Interseccion> path = new ArrayList<>();
        if (!dist.containsKey(destination) || Double.isInfinite(dist.get(destination))) return new RouteResult(List.of(), Double.POSITIVE_INFINITY, metric);
        for (Interseccion at = destination; at != null; at = prev.get(at)) path.add(at); Collections.reverse(path);
        return new RouteResult(path, dist.get(destination), metric);
    }

    public List<Map.Entry<Interseccion, Integer>> rankingCongestionIntersecciones() {
        Map<Interseccion, Integer> score = new HashMap<>();
        for (Via v : getVias()) score.merge(v.getOrigen(), v.getNivelCongestion(), Integer::sum);
        List<Map.Entry<Interseccion, Integer>> list = new ArrayList<>(score.entrySet());
        list.sort((a,b) -> Integer.compare(b.getValue(), a.getValue()));
        return list;
    }
    private static class NodeDistance implements Comparable<NodeDistance> { Interseccion node; double distance; NodeDistance(Interseccion n,double d){node=n;distance=d;} public int compareTo(NodeDistance o){return Double.compare(distance,o.distance);} }
    public static class RouteResult {
        private final List<Interseccion> path; private final double cost; private final String metric;
        public RouteResult(List<Interseccion> path, double cost, String metric){this.path=path;this.cost=cost;this.metric=metric;}
        public List<Interseccion> getPath(){return path;} public double getCost(){return cost;}
        public String formatPath(){ if(path.isEmpty()) return "No existe ruta disponible."; StringJoiner j=new StringJoiner(" -> "); for(Interseccion i:path)j.add(i.getNombre()); return j + " | costo=" + String.format("%.2f", cost) + " " + metric; }
    }
}
