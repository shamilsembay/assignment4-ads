import java.util.ArrayList;
import java.util.List;

public class Experiment {
    private final List<Result> results;

    public Experiment() {
        this.results = new ArrayList<>();
    }

    public void runTraversals(Graph graph) {
        long start = System.nanoTime();
        List<Integer> bfsOrder = graph.getBfsOrder(0);
        long end = System.nanoTime();
        long bfsTime = end - start;

        start = System.nanoTime();
        List<Integer> dfsOrder = graph.getDfsOrder(0);
        end = System.nanoTime();
        long dfsTime = end - start;

        results.add(new Result(graph.getVertexCount(), graph.getEdgeCount(), bfsTime, dfsTime));

        if (graph.getVertexCount() == 10) {
            System.out.println("Small weighted graph structure:");
            graph.printGraph();
            System.out.println();
            System.out.println("BFS order: " + bfsOrder);
            System.out.println("DFS order: " + dfsOrder);
            System.out.println();
            graph.dijkstra(0);
            System.out.println();
        }
    }

    public void runMultipleTests() {
        int[] sizes = {10, 30, 100};

        for (int size : sizes) {
            Graph graph = createGraph(size);
            runTraversals(graph);
        }
    }

    public void printResults() {
        System.out.println("Execution time comparison");
        System.out.println("Vertices | Edges | BFS Time (ns) | DFS Time (ns)");
        System.out.println("---------|-------|---------------|--------------");

        for (Result result : results) {
            System.out.printf(
                    "%8d | %5d | %13d | %12d%n",
                    result.vertices,
                    result.edges,
                    result.bfsTime,
                    result.dfsTime
            );
        }
    }

    private Graph createGraph(int size) {
        Graph graph = new Graph(false);

        for (int i = 0; i < size; i++) {
            graph.addVertex(new Vertex(i));
        }

        for (int i = 0; i < size - 1; i++) {
            graph.addEdge(i, i + 1, i + 2);
        }

        for (int i = 0; i < size - 2; i += 2) {
            graph.addEdge(i, i + 2, 3);
        }

        for (int i = 0; i < size / 2; i++) {
            graph.addEdge(i, size - 1 - i, 5);
        }

        return graph;
    }

    private static class Result {
        private final int vertices;
        private final int edges;
        private final long bfsTime;
        private final long dfsTime;

        private Result(int vertices, int edges, long bfsTime, long dfsTime) {
            this.vertices = vertices;
            this.edges = edges;
            this.bfsTime = bfsTime;
            this.dfsTime = dfsTime;
        }
    }
}
