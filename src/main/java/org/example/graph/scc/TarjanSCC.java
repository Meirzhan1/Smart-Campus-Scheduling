package org.example.graph.scc;

import org.example.graph.Graph;
import org.example.graph.Metrics;
import org.example.graph.Vertex;

import java.util.*;

public class TarjanSCC {
    private final Graph graph;
    private final Metrics metrics;
    
    private int index;
    private int[] disc;
    private int[] low;
    private boolean[] onStack;
    private Deque<Integer> stack;
    private List<List<Integer>> sccs;
    
    public TarjanSCC(Graph graph) {
        this.graph = graph;
        this.metrics = new Metrics();
    }
    
    public List<List<Integer>> findSCCs() {
        metrics.startTiming();
        
        int n = graph.getVertexCount();
        disc = new int[n];
        low = new int[n];
        onStack = new boolean[n];
        stack = new ArrayDeque<>();
        sccs = new ArrayList<>();
        index = 0;
        
        Arrays.fill(disc, -1);
        Arrays.fill(low, -1);
        Arrays.fill(onStack, false);
        
        for (Vertex v : graph.getVertices()) {
            if (disc[v.getId()] == -1) {
                dfs(v.getId());
            }
        }
        
        metrics.endTiming();
        return sccs;
    }
    
    private void dfs(int u) {
        metrics.incrementDfsVisits();
        
        disc[u] = low[u] = index++;
        stack.push(u);
        onStack[u] = true;
        
        Vertex vertex = graph.getVertex(u);
        for (int v : vertex.getNeighbors()) {
            metrics.incrementEdgeTraversals();
            
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (onStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        
        if (low[u] == disc[u]) {
            List<Integer> scc = new ArrayList<>();
            int v;
            do {
                v = stack.pop();
                onStack[v] = false;
                scc.add(v);
            } while (v != u);
            sccs.add(scc);
        }
    }
    
    public Metrics getMetrics() {
        return metrics;
    }
    
    public void printSCCs() {
        System.out.println("\n=== Strongly Connected Components ===");
        System.out.println("Number of SCCs: " + sccs.size());
        
        for (int i = 0; i < sccs.size(); i++) {
            List<Integer> scc = sccs.get(i);
            System.out.printf("SCC %d: %s (size: %d)%n", i + 1, scc, scc.size());
        }
        
        System.out.println(metrics);
    }
}
