package org.example.graph.scc;

import org.example.graph.Edge;
import org.example.graph.Graph;
import org.example.graph.Vertex;

import java.util.*;

public class CondensationGraph {
    private final Graph originalGraph;
    private final List<List<Integer>> sccs;
    private Graph condensationGraph;
    private Map<Integer, Integer> vertexToComponent;
    
    public CondensationGraph(Graph graph, List<List<Integer>> sccs) {
        this.originalGraph = graph;
        this.sccs = sccs;
        this.vertexToComponent = new HashMap<>();
        buildComponentMap();
        buildCondensationGraph();
    }
    
    private void buildComponentMap() {
        for (int i = 0; i < sccs.size(); i++) {
            for (int vertex : sccs.get(i)) {
                vertexToComponent.put(vertex, i);
            }
        }
    }
    
    private void buildCondensationGraph() {
        condensationGraph = new Graph();
        
        for (int i = 0; i < sccs.size(); i++) {
            Vertex compVertex = new Vertex(i, "SCC" + i);
            int totalWeight = 0;
            for (int vId : sccs.get(i)) {
                Vertex v = originalGraph.getVertex(vId);
                if (v != null) {
                    totalWeight += v.getWeight();
                }
            }
            compVertex.setWeight(totalWeight);
            condensationGraph.addVertex(compVertex);
        }
        
        Set<String> edgeSet = new HashSet<>();
        for (Edge edge : originalGraph.getEdges()) {
            int fromComp = vertexToComponent.get(edge.getFrom());
            int toComp = vertexToComponent.get(edge.getTo());
            
            if (fromComp != toComp) {
                String edgeKey = fromComp + "->" + toComp;
                if (!edgeSet.contains(edgeKey)) {
                    condensationGraph.addEdge(fromComp, toComp, edge.getWeight());
                    edgeSet.add(edgeKey);
                }
            }
        }
    }
    
    public Graph getCondensationGraph() {
        return condensationGraph;
    }
    
    public Map<Integer, Integer> getVertexToComponent() {
        return vertexToComponent;
    }
    
    public List<Integer> getOrderedVertices(List<Integer> topologicalOrder) {
        List<Integer> result = new ArrayList<>();
        
        for (int compId : topologicalOrder) {
            List<Integer> scc = sccs.get(compId);
            result.addAll(scc);
        }
        
        return result;
    }
}
