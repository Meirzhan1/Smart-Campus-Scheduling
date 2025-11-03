package org.example;

import org.example.graph.Graph;
import org.example.graph.Vertex;
import org.example.graph.dagsp.DAGShortestPath;
import org.example.graph.scc.CondensationGraph;
import org.example.graph.scc.TarjanSCC;
import org.example.graph.topo.TopologicalSort;
import org.example.util.CSVExporter;
import org.example.util.GraphJSONParser;

import java.io.File;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("Smart City / Smart Campus Scheduling");
        System.out.println("Assignment 4 - SCC & DAG Algorithms");
        System.out.println("==========================================");
        
        try {
            CSVExporter.reset();
            
            if (new File("tasks.json").exists()) {
                System.out.println("\n>>> Processing teacher's tasks.json <<<");
                processDataset("tasks.json");
                System.out.println("\n==========================================");
            }
            
            String[] datasets = {
                "data/graph_small_1_dag.json",
                "data/graph_small_2_cycle.json",
                "data/graph_small_3_mixed.json",
                "data/graph_medium_1_dag.json",
                "data/graph_medium_2_sccs.json",
                "data/graph_medium_3_dense.json",
                "data/graph_large_1_dag.json",
                "data/graph_large_2_sccs.json",
                "data/graph_large_3_perf.json"
            };
            
            for (String dataset : datasets) {
                processDataset(dataset);
            }
            
            CSVExporter.exportToCSV("results.csv");
            
            System.out.println("\n==========================================");
            System.out.println("All datasets processed successfully!");
            System.out.println("==========================================");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void processDataset(String filePath) throws Exception {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("Processing: " + filePath);
        System.out.println("=".repeat(50));
        
        Graph graph = GraphJSONParser.parseGraph(filePath);
        System.out.println("Graph loaded: " + graph.getVertexCount() + " vertices, " + graph.getEdgeCount() + " edges");
        
        System.out.println("\n--- Task 1.1: Strongly Connected Components ---");
        TarjanSCC tarjan = new TarjanSCC(graph);
        List<List<Integer>> sccs = tarjan.findSCCs();
        tarjan.printSCCs();
        CSVExporter.addSCCResult(filePath, graph, tarjan.getMetrics());
        
        System.out.println("\n--- Task 1.1: Condensation Graph ---");
        CondensationGraph condensation = new CondensationGraph(graph, sccs);
        Graph condensationDAG = condensation.getCondensationGraph();
        System.out.println("Condensation DAG: " + condensationDAG.getVertexCount() + " components, " + 
                          condensationDAG.getEdgeCount() + " edges");
        
        System.out.println("\n--- Task 1.2: Topological Sort ---");
        TopologicalSort topo = new TopologicalSort(condensationDAG);
        List<Integer> topoOrder = topo.topologicalSort();
        topo.printTopologicalOrder(topoOrder);
        CSVExporter.addTopoResult(filePath, condensationDAG, topo.getMetrics());
        
        if (topoOrder != null) {
            List<Integer> orderedVertices = condensation.getOrderedVertices(topoOrder);
            System.out.println("Ordered vertices: " + orderedVertices);
        }
        
        System.out.println("\n--- Task 1.3: DAG Shortest Paths ---");
        DAGShortestPath dagSP = new DAGShortestPath(condensationDAG);
        
        int source = findSourceWithOutgoingEdges(condensationDAG, topoOrder);
        int[] shortestDist = dagSP.shortestPaths(source);
        dagSP.printShortestPaths(source, shortestDist);
        CSVExporter.addDAGSPResult(filePath, condensationDAG, dagSP.getMetrics());
        
        System.out.println("\n--- Task 1.3: Longest Path (Critical Path) ---");
        DAGShortestPath.CriticalPathResult criticalPath = dagSP.findCriticalPath();
        dagSP.printCriticalPath(criticalPath);
        
        if (shortestDist != null && shortestDist.length > 1) {
            int target = condensationDAG.getVertexCount() - 1;
            if (shortestDist[target] != Integer.MAX_VALUE) {
                List<Integer> path = dagSP.reconstructPath(source, target, dagSP.getParentShortest());
                System.out.println("Example reconstructed path from " + source + " to " + target + ": " + path);
            }
        }
    }
    
    private static int findSourceWithOutgoingEdges(Graph dag, List<Integer> topoOrder) {
        if (topoOrder == null || topoOrder.isEmpty()) {
            return 0;
        }
        
        for (int vertexId : topoOrder) {
            Vertex vertex = dag.getVertex(vertexId);
            if (vertex != null && !vertex.getNeighbors().isEmpty()) {
                return vertexId;
            }
        }
        
        return topoOrder.get(0);
    }
}
