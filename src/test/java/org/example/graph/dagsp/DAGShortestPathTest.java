package org.example.graph.dagsp;

import org.example.graph.Graph;
import org.example.graph.Vertex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DAGShortestPathTest {
    private Graph dag;
    
    @BeforeEach
    void setUp() {
        dag = new Graph();
        for (int i = 0; i < 5; i++) {
            dag.addVertex(new Vertex(i, "Task" + i));
        }
        dag.addEdge(0, 1, 5);
        dag.addEdge(0, 2, 3);
        dag.addEdge(1, 3, 2);
        dag.addEdge(2, 3, 4);
        dag.addEdge(3, 4, 1);
    }
    
    @Test
    void testShortestPaths() {
        DAGShortestPath sp = new DAGShortestPath(dag);
        int[] distances = sp.shortestPaths(0);
        
        assertNotNull(distances);
        assertEquals(0, distances[0]);
        assertEquals(5, distances[1]);
        assertEquals(3, distances[2]);
        assertEquals(7, distances[3]);
        assertEquals(8, distances[4]);
    }
    
    @Test
    void testLongestPaths() {
        DAGShortestPath sp = new DAGShortestPath(dag);
        int[] distances = sp.longestPaths(0);
        
        assertNotNull(distances);
        assertEquals(0, distances[0]);
        assertEquals(5, distances[1]);
        assertEquals(3, distances[2]);
        assertEquals(7, distances[3]);
        assertEquals(8, distances[4]);
    }
    
    @Test
    void testCriticalPath() {
        DAGShortestPath sp = new DAGShortestPath(dag);
        DAGShortestPath.CriticalPathResult result = sp.findCriticalPath();
        
        assertNotNull(result);
        assertTrue(result.getLength() >= 0);
        assertNotNull(result.getPath());
        assertTrue(result.getPath().size() > 0);
    }
    
    @Test
    void testPathReconstruction() {
        DAGShortestPath sp = new DAGShortestPath(dag);
        sp.shortestPaths(0);
        
        List<Integer> path = sp.reconstructPath(0, 4, sp.getParentShortest());
        assertNotNull(path);
        assertTrue(path.size() >= 2);
        assertEquals(0, (int)path.get(0));
        assertEquals(4, (int)path.get(path.size() - 1));
    }
    
    @Test
    void testMetrics() {
        DAGShortestPath sp = new DAGShortestPath(dag);
        sp.shortestPaths(0);
        
        assertTrue(sp.getMetrics().getRelaxations() > 0);
        assertTrue(sp.getMetrics().getElapsedMillis() >= 0);
    }
}
