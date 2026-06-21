import java.util.*;
import java.io.*;

public class Dijkstra {

    // ── Adjacency matrix representation of the graph ─────────────────────────
    static class AdjacencyMatrix {
        public int vertices;
        public int[][] matrix;

        public AdjacencyMatrix(int vertices) {
            this.vertices = vertices;
            this.matrix = new int[vertices][vertices];
        }

        // Add a bidirectional (undirected) weighted edge
        public void addEdge(int v1, int v2, int weight) {
            matrix[v1][v2] = weight;
            matrix[v2][v1] = weight;
        }

        // Run Dijkstra from source (0-indexed internally)
        public GraphInfo dijkstra(int source) {
            GraphInfo info = new GraphInfo(vertices);
            info.setDistance(source, 0);
            info.setPrev(source, -1); // source has no predecessor

            // Visited array
            boolean[] visited = new boolean[vertices];

            for (int iter = 0; iter < vertices; iter++) {
                // Pick the unvisited vertex with minimum distance
                // Tie-break: lower index wins (lower-numbered vertex)
                int u = -1;
                for (int i = 0; i < vertices; i++) {
                    if (!visited[i] && info.getDistance(i) != Integer.MAX_VALUE) {
                        if (u == -1 || info.getDistance(i) < info.getDistance(u)) {
                            u = i;
                        }
                        // Same distance → pick lower index (already handled since we scan i ascending)
                    }
                }

                if (u == -1) break; // All remaining vertices are unreachable

                visited[u] = true;

                // Relax all neighbors of u
                for (int v = 0; v < vertices; v++) {
                    if (matrix[u][v] != 0 && !visited[v]) {
                        int newDist = info.getDistance(u) + matrix[u][v];
                        if (newDist < info.getDistance(v)) {
                            info.setDistance(v, newDist);
                            info.setPrev(v, u + 1); // Store 1-indexed predecessor
                        }
                    }
                }
            }

            return info;
        }
    }

    // ── Per-vertex result storage ─────────────────────────────────────────────
    static class GraphInfo {
        private int[] distance;
        private int[] prev;

        public GraphInfo(int vertices) {
            distance = new int[vertices];
            prev     = new int[vertices];
            Arrays.fill(distance, Integer.MAX_VALUE);
            Arrays.fill(prev, -1);
        }

        public void setDistance(int i, int d) { distance[i] = d; }
        public int  getDistance(int i)        { return distance[i]; }
        public void setPrev(int i, int p)     { prev[i] = p; }
        public int  getPrev(int i)            { return prev[i]; }
    }

    // ── Main: read input, run algorithm, write output ─────────────────────────
    public static void main(String[] args) throws IOException {

        Scanner sc = new Scanner(new File("cop3503-dijkstra-input.txt"));

        int V      = sc.nextInt();  // number of vertices
        int source = sc.nextInt();  // source vertex (1-indexed in file)
        int E      = sc.nextInt();  // number of edges

        AdjacencyMatrix graph = new AdjacencyMatrix(V);

        for (int i = 0; i < E; i++) {
            int v1     = sc.nextInt() - 1; // convert to 0-indexed
            int v2     = sc.nextInt() - 1;
            int weight = sc.nextInt();
            graph.addEdge(v1, v2, weight);
        }
        sc.close();

        // Run Dijkstra from source (convert to 0-indexed)
        GraphInfo result = graph.dijkstra(source - 1);

        // Write output
        PrintWriter pw = new PrintWriter(new FileWriter(
                "cop3503-dijkstra-output-hernandez-santiago.txt"));

        pw.println(V);

        for (int i = 0; i < V; i++) {
            int dist = result.getDistance(i);
            int p    = result.getPrev(i);

            // Source vertex: distance = 0, prev = -1, cost = 0 → output "-1 -1"
            // Unreachable vertex: dist = MAX_VALUE → represent as needed
            if (i == source - 1) {
                pw.printf("%d -1 -1%n", i + 1);
            } else {
                pw.printf("%d %d %d%n", i + 1, dist, p);
            }
        }

        pw.close();
        System.out.println("Output written to cop3503-dijkstra-output-hernandez-santiago.txt");
    }
}