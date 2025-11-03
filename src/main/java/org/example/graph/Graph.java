package org.example.graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Graph {
    private final List<Vertex> vertices;
    private final Map<Integer, Vertex> vertexMap;
    private final List<Edge> edges;
    
    public Graph() {
        this.vertices = new ArrayList<>();
        this.vertexMap = new HashMap<>();
        this.edges = new ArrayList<>();
    }
    
    public void addVertex(Vertex vertex) {
        vertices.add(vertex);
        vertexMap.put(vertex.getId(), vertex);
    }
    
    public Vertex getVertex(int id) {
        return vertexMap.get(id);
    }
    
    public List<Vertex> getVertices() {
        return vertices;
    }
    
    public int getVertexCount() {
        return vertices.size();
    }
    
    public void addEdge(int from, int to, int weight) {
        Vertex fromVertex = vertexMap.get(from);
        Vertex toVertex = vertexMap.get(to);
        
        if (fromVertex != null && toVertex != null) {
            fromVertex.addNeighbor(to);
            toVertex.addReverseNeighbor(from);
            edges.add(new Edge(from, to, weight));
        }
    }
    
    public List<Edge> getEdges() {
        return edges;
    }
    
    public int getEdgeCount() {
        return edges.size();
    }
    
    public Graph getReverse() {
        Graph reverse = new Graph();
        
        for (Vertex v : vertices) {
            reverse.addVertex(new Vertex(v.getId(), v.getName()));
        }
        
        for (Edge e : edges) {
            reverse.addEdge(e.getTo(), e.getFrom(), e.getWeight());
        }
        
        return reverse;
    }
}
