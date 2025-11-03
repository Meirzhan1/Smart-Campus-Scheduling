package org.example.graph.topo;

import org.example.graph.Graph;
import org.example.graph.Vertex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TopologicalSortTest {
    private Graph dag;
    private Graph cyclicGraph;
    
    @BeforeEach
    void setUp() {
        dag = new Graph();
        for (int i = 0; i < 4; i++) {
            dag.addVertex(new Vertex(i, "Task" + i));
        }
        dag.addEdge(0, 1, 1);
        dag.addEdge(1, 2, 1);
        dag.addEdge(0, 3, 1);
        
        cyclicGraph = new Graph();
        for (int i = 0; i < 3; i++) {
            cyclicGraph.addVertex(new Vertex(i, "Task" + i));
        }
        cyclicGraph.addEdge(0, 1, 1);
        cyclicGraph.addEdge(1, 2, 1);
        cyclicGraph.addEdge(2, 0, 1);
    }
    
    @Test
    void testDAGTopologicalSort() {
        TopologicalSort topo = new TopologicalSort(dag);
        List<Integer> order = topo.topologicalSort();
        
        assertNotNull(order);
        assertEquals(4, order.size());
        
        int idx0 = order.indexOf(0);
        int idx1 = order.indexOf(1);
        int idx3 = order.indexOf(3);
        
        assertTrue(idx0 < idx1);
        assertTrue(idx0 < idx3);
        
        int idx2 = order.indexOf(2);
        assertTrue(idx1 < idx2);
    }
    
    @Test
    void testCyclicGraphReturnsNull() {
        TopologicalSort topo = new TopologicalSort(cyclicGraph);
        List<Integer> order = topo.topologicalSort();
        
        assertNull(order);
    }
    
    @Test
    void testMetrics() {
        TopologicalSort topo = new TopologicalSort(dag);
        topo.topologicalSort();
        
        assertTrue(topo.getMetrics().getQueuePops() > 0);
        assertTrue(topo.getMetrics().getQueuePushes() > 0);
        assertTrue(topo.getMetrics().getElapsedMillis() >= 0);
    }
}
