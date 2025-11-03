package org.example.util;

import org.example.graph.Graph;
import org.example.graph.Metrics;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVExporter {
    private static final List<CSVRow> results = new ArrayList<>();
    
    public static void addResult(String dataset, String algorithm, int vertices, int edges, 
                                  double timeMs, int dfsVisits, int edgeTraversals, 
                                  int queuePops, int queuePushes, int relaxations) {
        results.add(new CSVRow(dataset, algorithm, vertices, edges, timeMs, 
                              dfsVisits, edgeTraversals, queuePops, queuePushes, relaxations));
    }
    
    public static void exportToCSV(String filename) throws IOException {
        FileWriter writer = new FileWriter(filename);
        
        writer.append("Dataset,Algorithm,Vertices,Edges,Time(ms),DFS_Visits,Edge_Traversals,Queue_Pops,Queue_Pushes,Relaxations\n");
        
        for (CSVRow row : results) {
            writer.append(row.toCSVString()).append("\n");
        }
        
        writer.close();
        System.out.println("\nResults exported to: " + filename);
    }
    
    public static void reset() {
        results.clear();
    }
    
    public static void addSCCResult(String dataset, Graph graph, Metrics metrics) {
        addResult(dataset, "SCC (Tarjan)", graph.getVertexCount(), graph.getEdgeCount(),
                 metrics.getElapsedMillis(), metrics.getDfsVisits(), metrics.getEdgeTraversals(),
                 0, 0, 0);
    }
    
    public static void addTopoResult(String dataset, Graph graph, Metrics metrics) {
        addResult(dataset, "Topological Sort (Kahn)", graph.getVertexCount(), graph.getEdgeCount(),
                 metrics.getElapsedMillis(), 0, metrics.getEdgeTraversals(),
                 metrics.getQueuePops(), metrics.getQueuePushes(), 0);
    }
    
    public static void addDAGSPResult(String dataset, Graph graph, Metrics metrics) {
        addResult(dataset, "DAG Shortest Path", graph.getVertexCount(), graph.getEdgeCount(),
                 metrics.getElapsedMillis(), 0, metrics.getEdgeTraversals(),
                 0, 0, metrics.getRelaxations());
    }
    
    private static class CSVRow {
        String dataset;
        String algorithm;
        int vertices;
        int edges;
        double timeMs;
        int dfsVisits;
        int edgeTraversals;
        int queuePops;
        int queuePushes;
        int relaxations;
        
        CSVRow(String dataset, String algorithm, int vertices, int edges, 
               double timeMs, int dfsVisits, int edgeTraversals,
               int queuePops, int queuePushes, int relaxations) {
            this.dataset = dataset;
            this.algorithm = algorithm;
            this.vertices = vertices;
            this.edges = edges;
            this.timeMs = timeMs;
            this.dfsVisits = dfsVisits;
            this.edgeTraversals = edgeTraversals;
            this.queuePops = queuePops;
            this.queuePushes = queuePushes;
            this.relaxations = relaxations;
        }
        
        String toCSVString() {
            return String.format("%s,%s,%d,%d,%.3f,%d,%d,%d,%d,%d",
                    dataset, algorithm, vertices, edges, timeMs,
                    dfsVisits, edgeTraversals, queuePops, queuePushes, relaxations);
        }
    }
}
