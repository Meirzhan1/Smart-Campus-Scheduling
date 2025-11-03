package org.example.graph.dagsp;

import org.example.graph.Graph;
import org.example.graph.Metrics;
import org.example.graph.Vertex;
import org.example.graph.topo.TopologicalSort;

import java.util.*;

public class DAGShortestPath {
    private final Graph graph;
    private final Metrics metrics;
    private List<Integer> topologicalOrder;
    private int[] shortestDistances;
    private int[] longestDistances;
    private int[] parentShortest;
    private int[] parentLongest;
    
    public DAGShortestPath(Graph graph) {
        this.graph = graph;
        this.metrics = new Metrics();
        this.topologicalOrder = null;
    }
    
    public int[] shortestPaths(int source) {
        metrics.startTiming();
        
        if (topologicalOrder == null) {
            TopologicalSort topo = new TopologicalSort(graph);
            topologicalOrder = topo.topologicalSort();
            
            if (topologicalOrder == null) {
                metrics.endTiming();
                return null;
            }
        }
        
        int n = graph.getVertexCount();
        shortestDistances = new int[n];
        parentShortest = new int[n];
        
        Arrays.fill(shortestDistances, Integer.MAX_VALUE);
        Arrays.fill(parentShortest, -1);
        shortestDistances[source] = 0;
        
        for (int u : topologicalOrder) {
            if (shortestDistances[u] == Integer.MAX_VALUE) {
                continue;
            }
            
            Vertex vertex = graph.getVertex(u);
            for (int v : vertex.getNeighbors()) {
                metrics.incrementEdgeTraversals();
                
                int weight = findEdgeWeight(u, v);
                
                if (shortestDistances[u] + weight < shortestDistances[v]) {
                    shortestDistances[v] = shortestDistances[u] + weight;
                    parentShortest[v] = u;
                    metrics.incrementRelaxations();
                }
            }
        }
        
        metrics.endTiming();
        return shortestDistances;
    }
    
    public int[] longestPaths(int source) {
        metrics.startTiming();
        
        if (topologicalOrder == null) {
            TopologicalSort topo = new TopologicalSort(graph);
            topologicalOrder = topo.topologicalSort();
            
            if (topologicalOrder == null) {
                metrics.endTiming();
                return null;
            }
        }
        
        int n = graph.getVertexCount();
        longestDistances = new int[n];
        parentLongest = new int[n];
        
        Arrays.fill(longestDistances, Integer.MIN_VALUE);
        Arrays.fill(parentLongest, -1);
        longestDistances[source] = 0;
        
        for (int u : topologicalOrder) {
            if (longestDistances[u] == Integer.MIN_VALUE) {
                continue;
            }
            
            Vertex vertex = graph.getVertex(u);
            for (int v : vertex.getNeighbors()) {
                metrics.incrementEdgeTraversals();
                
                int weight = findEdgeWeight(u, v);
                
                if (longestDistances[u] + weight > longestDistances[v]) {
                    longestDistances[v] = longestDistances[u] + weight;
                    parentLongest[v] = u;
                    metrics.incrementRelaxations();
                }
            }
        }
        
        metrics.endTiming();
        return longestDistances;
    }
    
    public CriticalPathResult findCriticalPath() {
        int n = graph.getVertexCount();
        
        int maxDistance = Integer.MIN_VALUE;
        int endVertex = -1;
        int startVertex = -1;
        
        for (int src = 0; src < n; src++) {
            longestPaths(src);
            
            for (int i = 0; i < n; i++) {
                if (longestDistances[i] > maxDistance && longestDistances[i] != Integer.MIN_VALUE) {
                    maxDistance = longestDistances[i];
                    endVertex = i;
                    startVertex = src;
                }
            }
        }
        
        if (endVertex == -1) {
            return null;
        }
        
        List<Integer> path = reconstructPath(startVertex, endVertex, parentLongest);
        return new CriticalPathResult(maxDistance, path, startVertex, endVertex);
    }
    
    public List<Integer> reconstructPath(int source, int dest, int[] parent) {
        List<Integer> path = new ArrayList<>();
        int current = dest;
        
        while (current != -1) {
            path.add(current);
            current = parent[current];
        }
        
        Collections.reverse(path);
        return path;
    }
    
    private int findEdgeWeight(int from, int to) {
        for (Vertex v : graph.getVertices()) {
            if (v.getId() == from) {
                for (int neighbor : v.getNeighbors()) {
                    if (neighbor == to) {
                        for (var edge : graph.getEdges()) {
                            if (edge.getFrom() == from && edge.getTo() == to) {
                                return edge.getWeight();
                            }
                        }
                        return 1;
                    }
                }
            }
        }
        return 1;
    }
    
    public Metrics getMetrics() {
        return metrics;
    }
    
    public int[] getParentShortest() {
        return parentShortest;
    }
    
    public int[] getParentLongest() {
        return parentLongest;
    }
    
    public void printShortestPaths(int source, int[] distances) {
        System.out.println("\n=== Shortest Paths from Source " + source + " ===");
        if (distances == null) {
            System.out.println("Graph contains cycles!");
            return;
        }
        
        for (int i = 0; i < distances.length; i++) {
            if (distances[i] == Integer.MAX_VALUE) {
                System.out.printf("Vertex %d: unreachable%n", i);
            } else {
                System.out.printf("Vertex %d: distance = %d%n", i, distances[i]);
            }
        }
        System.out.println(metrics);
    }
    
    public void printCriticalPath(CriticalPathResult result) {
        System.out.println("\n=== Critical Path (Longest Path) ===");
        if (result == null) {
            System.out.println("No valid critical path found!");
            return;
        }
        
        System.out.println("Length: " + result.getLength());
        System.out.println("Path: " + result.getPath());
        System.out.println(metrics);
    }
    
    public static class CriticalPathResult {
        private final int length;
        private final List<Integer> path;
        private final int startVertex;
        private final int endVertex;
        
        public CriticalPathResult(int length, List<Integer> path, int startVertex, int endVertex) {
            this.length = length;
            this.path = path;
            this.startVertex = startVertex;
            this.endVertex = endVertex;
        }
        
        public int getLength() { return length; }
        public List<Integer> getPath() { return path; }
        public int getStartVertex() { return startVertex; }
        public int getEndVertex() { return endVertex; }
    }
}
