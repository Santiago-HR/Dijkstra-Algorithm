import java.io.*;

public class DijkstraAlgorithm {

    public static void main(String[] args) {
        String inputFile = "cop3503-dijkstra-input.txt";
        String outputFile = "cop3503-dijkstra-output-henaorojas.santiago.txt";

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile));
             BufferedReader br = new BufferedReader(new FileReader(inputFile))) {

            int vertices = Integer.parseInt(br.readLine());
            int sourceVertex = Integer.parseInt(br.readLine()); // Use first three lines from input file as info
            int edges = Integer.parseInt(br.readLine());

            AdjacenyMatrix graph = new AdjacenyMatrix(vertices, edges); // Create adjacency matrix

            // Go through each edge and update graph accordingly
            for (int i = 0; i < graph.edges; i++) {
                String[] edgeData = br.readLine().split("\\s+");
                int vertex1 = Integer.parseInt(edgeData[0]) - 1;
                int vertex2 = Integer.parseInt(edgeData[1]) - 1;
                int weight = Integer.parseInt(edgeData[2]);
                graph.updateEdge(vertex1, vertex2, weight);
            }

            // use dijkstra algorithm to fill in graphInfo
            graphInfo info = graph.dijkstraAlgorithm(sourceVertex - 1);
            info.updateIndex(sourceVertex - 1, -1, -1, 1);

            bw.write(vertices + "\n" + info.toString()); // Write info into .txt file

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static class AdjacenyMatrix {
        public int vertices;
        public int edges;
        public int[][] adjacenyMatrix;

        public AdjacenyMatrix(int vertices, int edges) {
            this.vertices = vertices;
            this.edges = edges;
            this.adjacenyMatrix = new int[vertices][vertices];
        }

        public graphInfo dijkstraAlgorithm(int source) {
            graphInfo info = new graphInfo(vertices);
            // Wrapper algorithm to set source vertex to correct numerations
            info.updateIndex(source, 0, -1, 0);
            return dijkstraAlgorithmRec(source, info);
        }

        // Update edges of both vertices
        public void updateEdge(int v1, int v2, int weight) {
            adjacenyMatrix[v1][v2] = weight;
            adjacenyMatrix[v2][v1] = weight;
        }

        // Start by using Dijkstra's algorithm on vertex source
        public graphInfo dijkstraAlgorithmRec(int vertex, graphInfo info) {
            // If vertices have all been visited, return graphInfo
            if (vertex == -1) return info;

            for (int i = 0; i < adjacenyMatrix[vertex].length; i++) {
                if (adjacenyMatrix[vertex][i] != 0) {
                    int oldDistance = info.getDistance(i);
                    int newDistance = info.getDistance(vertex) + adjacenyMatrix[vertex][i];

                    if (newDistance < oldDistance) {
                        info.setDistance(i, newDistance);
                        info.setPrev(i, vertex + 1);
                    }
                }
            }

            info.setVist(vertex, 1);

            int nextVertex = -1;
            for (int i = 0; i < adjacenyMatrix[vertex].length; i++) {
                if ((adjacenyMatrix[vertex][i] != 0) && (info.getVist(i) != 1)) {
                    if (nextVertex == -1) nextVertex = i;
                    else if (info.getDistance(i) < info.getDistance(nextVertex)) nextVertex = i;
                }
            }

            // Recursively go through each vertex
            return dijkstraAlgorithmRec(nextVertex, info);
        }
    }

    public static class graphInfo {
        private static final int DISTANCE = 0;
        private static final int PREV = 1;
        private static final int VIST = 2;

        private int[][] info;

        public graphInfo(int vertices) {
            this.info = new int[vertices][3];
            for (int[] row : info) {
                row[DISTANCE] = Integer.MAX_VALUE;
            }
        }

        // Override toString to write information into .txt
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < info.length; i++) {
                sb.append((i + 1)).append(" ")
                  .append(info[i][DISTANCE]).append(" ")
                  .append(info[i][PREV]);
                if ((i + 1) != info.length) sb.append("\n");
            }
            return sb.toString();
        }

        public void updateIndex(int index, int dist, int prev, int vist) {
            info[index][DISTANCE] = dist;
            info[index][PREV] = prev;
            info[index][VIST] = vist;
        }

        public void setDistance(int index, int dist) {
            info[index][DISTANCE] = dist;
        }

        public int getDistance(int index) {
            return info[index][DISTANCE];
        }

        public void setPrev(int index, int prev) {
            info[index][PREV] = prev;
        }

        public int getPrev(int index) {
            return info[index][PREV];
        }

        public void setVist(int index, int vist) {
            info[index][VIST] = vist;
        }

        public int getVist(int index) {
            return info[index][VIST];
        }
    }
}
