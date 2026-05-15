import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class Graph {
    private final Map<Integer, Vertex> vertices;
    private final Map<Integer, List<Edge>> adjacencyList;
    private final Set<String> edgeKeys;
    private final boolean directed;

    public Graph() {
        this(false);
    }

    public Graph(boolean directed) {
        this.vertices = new LinkedHashMap<>();
        this.adjacencyList = new LinkedHashMap<>();
        this.edgeKeys = new HashSet<>();
        this.directed = directed;
    }

    public void addVertex(Vertex vertex) {
        vertices.put(vertex.getId(), vertex);
        adjacencyList.putIfAbsent(vertex.getId(), new ArrayList<>());
    }

    public void addEdge(int from, int to) {
        Vertex source = vertices.get(from);
        Vertex destination = vertices.get(to);

        if (source == null || destination == null) {
            throw new IllegalArgumentException("Both vertices must exist before adding an edge.");
        }

        String edgeKey = edgeKey(from, to);
        if (edgeKeys.contains(edgeKey)) {
            return;
        }

        edgeKeys.add(edgeKey);
        adjacencyList.get(from).add(new Edge(source, destination));

        if (!directed) {
            adjacencyList.get(to).add(new Edge(destination, source));
        }
    }

    public void printGraph() {
        for (int id : vertices.keySet()) {
            List<Integer> neighbors = new ArrayList<>();
            for (Edge edge : adjacencyList.get(id)) {
                neighbors.add(edge.getDestination().getId());
            }
            System.out.println(id + " -> " + neighbors);
        }
    }

    public void bfs(int start) {
        System.out.println("BFS traversal: " + getBfsOrder(start));
    }

    public void dfs(int start) {
        System.out.println("DFS traversal: " + getDfsOrder(start));
    }

    public List<Integer> getBfsOrder(int start) {
        validateStart(start);

        List<Integer> order = new ArrayList<>();
        Set<Integer> visited = new LinkedHashSet<>();
        Queue<Integer> queue = new ArrayDeque<>();

        // BFS visits vertices level by level using a queue.
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            order.add(current);

            for (Edge edge : adjacencyList.get(current)) {
                int next = edge.getDestination().getId();
                if (!visited.contains(next)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }

        return order;
    }

    public List<Integer> getDfsOrder(int start) {
        validateStart(start);

        List<Integer> order = new ArrayList<>();
        Set<Integer> visited = new LinkedHashSet<>();
        dfsHelper(start, visited, order);
        return order;
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public int getEdgeCount() {
        return edgeKeys.size();
    }

    private void dfsHelper(int current, Set<Integer> visited, List<Integer> order) {
        // DFS follows one path as far as possible before backtracking.
        visited.add(current);
        order.add(current);

        for (Edge edge : adjacencyList.get(current)) {
            int next = edge.getDestination().getId();
            if (!visited.contains(next)) {
                dfsHelper(next, visited, order);
            }
        }
    }

    private void validateStart(int start) {
        if (!vertices.containsKey(start)) {
            throw new IllegalArgumentException("Start vertex does not exist: " + start);
        }
    }

    private String edgeKey(int from, int to) {
        if (directed || from <= to) {
            return from + "-" + to;
        }
        return to + "-" + from;
    }
}
