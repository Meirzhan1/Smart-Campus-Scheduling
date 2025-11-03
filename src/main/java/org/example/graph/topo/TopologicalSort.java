package org.example.graph.topo;

import org.example.graph.Graph;
import org.example.graph.Metrics;
import org.example.graph.Vertex;

import java.util.*;

public class TopologicalSort {
    private final Graph graph;
    private final Metrics metrics;
    
    public TopologicalSort(Graph graph) {
        this.graph = graph;
        this.metrics = new Metrics();
    }
    
    public List<Integer> topologicalSort() {
        metrics.startTiming();
        
        int n = graph.getVertexCount();
        int[] inDegree = new int[n];
        
        for (Vertex v : graph.getVertices()) {
            for (int neighbor : v.getNeighbors()) {
                inDegree[neighbor]++;
            }
        }
        
        Queue<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
                metrics.incrementQueuePushes();
            }
        }
        
        List<Integer> topologicalOrder = new ArrayList<>();
        int visitedCount = 0;
        
        while (!queue.isEmpty()) {
            int u = queue.poll();
            metrics.incrementQueuePops();
            topologicalOrder.add(u);
            visitedCount++;
            
            Vertex vertex = graph.getVertex(u);
            for (int v : vertex.getNeighbors()) {
                inDegree[v]--;
                metrics.incrementEdgeTraversals();
                if (inDegree[v] == 0) {
                    queue.offer(v);
                    metrics.incrementQueuePushes();
                }
            }
        }
        
        metrics.endTiming();
        
        if (visitedCount != n) {
            return null;
        }
        
        return topologicalOrder;
    }
    
    public Metrics getMetrics() {
        return metrics;
    }
    
    public void printTopologicalOrder(List<Integer> order) {
        if (order == null) {
            System.out.println("\n=== Topological Sort ===");
            System.out.println("Cycle detected! No valid topological order.");
            return;
        }
        
        System.out.println("\n=== Topological Sort ===");
        System.out.println("Topological order: " + order);
        System.out.println(metrics);
    }
}
