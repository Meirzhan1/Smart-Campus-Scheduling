package org.example.graph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GraphTest {
    private Graph graph;
    
    @BeforeEach
    void setUp() {
        graph = new Graph();
    }
    
    @Test
    void testAddVertex() {
        Vertex v1 = new Vertex(0, "Task1");
        graph.addVertex(v1);
        
        assertEquals(1, graph.getVertexCount());
        assertEquals(v1, graph.getVertex(0));
    }
    
    @Test
    void testAddEdge() {
        graph.addVertex(new Vertex(0, "Task1"));
        graph.addVertex(new Vertex(1, "Task2"));
        
        graph.addEdge(0, 1, 5);
        assertEquals(1, graph.getEdgeCount());
        
        Vertex v0 = graph.getVertex(0);
        assertTrue(v0.getNeighbors().contains(1));
        
        Vertex v1 = graph.getVertex(1);
        assertTrue(v1.getReverseNeighbors().contains(0));
    }
    
    @Test
    void testReverseGraph() {
        graph.addVertex(new Vertex(0, "Task1"));
        graph.addVertex(new Vertex(1, "Task2"));
        graph.addEdge(0, 1, 5);
        
        Graph reverse = graph.getReverse();
        
        assertEquals(2, reverse.getVertexCount());
        assertEquals(1, reverse.getEdgeCount());
        
        Vertex rv0 = reverse.getVertex(0);
        assertTrue(rv0.getReverseNeighbors().contains(1));
        
        Vertex rv1 = reverse.getVertex(1);
        assertTrue(rv1.getNeighbors().contains(0));
    }
}
