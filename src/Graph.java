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
        addEdge(from, to, 1);
    }

    public void addEdge(int from, int to, int weight) {
        Vertex source = vertices.get(from);
        Vertex destination = vertices.get(to);

        if (source == null || destination == null) {
            throw new IllegalArgumentException("Both vertices must exist before adding an edge.");
        }

        if (weight < 0) {
            throw new IllegalArgumentException("Dijkstra's algorithm does not work with negative weights.");
        }

        String edgeKey = edgeKey(from, to);
        if (edgeKeys.contains(edgeKey)) {
            return;
        }

        edgeKeys.add(edgeKey);
        adjacencyList.get(from).add(new Edge(source, destination, weight));

        if (!directed) {
            adjacencyList.get(to).add(new Edge(destination, source, weight));
        }
    }

    public void printGraph() {
        for (int id : vertices.keySet()) {
            List<String> neighbors = new ArrayList<>();

            for (Edge edge : adjacencyList.get(id)) {
                neighbors.add(edge.getDestination().getId() + "(" + edge.getWeight() + ")");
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

    public void dijkstra(int start) {
        validateStart(start);

        int maxId = getMaxVertexId();
        int[] distance = new int[maxId + 1];
        boolean[] visited = new boolean[maxId + 1];

        for (int i = 0; i < distance.length; i++) {
            distance[i] = Integer.MAX_VALUE;
        }

        distance[start] = 0;

        for (int i = 0; i < vertices.size(); i++) {
            int current = findMinDistance(distance, visited);

            if (current == -1) {
                break;
            }

            visited[current] = true;

            for (Edge edge : adjacencyList.get(current)) {
                int neighbor = edge.getDestination().getId();
                int weight = edge.getWeight();

                if (!visited[neighbor] && distance[current] != Integer.MAX_VALUE) {
                    int newDistance = distance[current] + weight;

                    if (newDistance < distance[neighbor]) {
                        distance[neighbor] = newDistance;
                    }
                }
            }
        }

        printDijkstraResult(start, distance);
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public int getEdgeCount() {
        return edgeKeys.size();
    }

    private void dfsHelper(int current, Set<Integer> visited, List<Integer> order) {
        visited.add(current);
        order.add(current);

        for (Edge edge : adjacencyList.get(current)) {
            int next = edge.getDestination().getId();

            if (!visited.contains(next)) {
                dfsHelper(next, visited, order);
            }
        }
    }

    private int findMinDistance(int[] distance, boolean[] visited) {
        int minDistance = Integer.MAX_VALUE;
        int minIndex = -1;

        for (int id : vertices.keySet()) {
            if (!visited[id] && distance[id] < minDistance) {
                minDistance = distance[id];
                minIndex = id;
            }
        }

        return minIndex;
    }

    private void printDijkstraResult(int start, int[] distance) {
        System.out.println("Shortest distances from vertex " + start + ":");

        for (int id : vertices.keySet()) {
            if (distance[id] == Integer.MAX_VALUE) {
                System.out.println("Vertex " + id + " is unreachable");
            } else {
                System.out.println("Vertex " + id + " = " + distance[id]);
            }
        }
    }

    private int getMaxVertexId() {
        int max = 0;

        for (int id : vertices.keySet()) {
            if (id > max) {
                max = id;
            }
        }

        return max;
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
