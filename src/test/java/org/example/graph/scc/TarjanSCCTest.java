package org.example.graph.scc;

import org.example.graph.Graph;
import org.example.graph.Vertex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TarjanSCCTest {
    private Graph simpleCyclicGraph;
    
    @BeforeEach
    void setUp() {
        simpleCyclicGraph = new Graph();
        simpleCyclicGraph.addVertex(new Vertex(0, "Task0"));
        simpleCyclicGraph.addVertex(new Vertex(1, "Task1"));
        simpleCyclicGraph.addVertex(new Vertex(2, "Task2"));
        simpleCyclicGraph.addVertex(new Vertex(3, "Task3"));
        
        simpleCyclicGraph.addEdge(0, 1, 1);
        simpleCyclicGraph.addEdge(1, 2, 1);
        simpleCyclicGraph.addEdge(2, 0, 1);
    }
    
    @Test
    void testSimpleCycle() {
        TarjanSCC tarjan = new TarjanSCC(simpleCyclicGraph);
        List<List<Integer>> sccs = tarjan.findSCCs();
        
        assertEquals(2, sccs.size());
        
        boolean foundThree = false;
        boolean foundOne = false;
        for (List<Integer> scc : sccs) {
            if (scc.size() == 3) {
                foundThree = true;
                assertTrue(scc.contains(0) && scc.contains(1) && scc.contains(2));
            } else if (scc.size() == 1) {
                foundOne = true;
                assertEquals(3, scc.get(0));
            }
        }
        assertTrue(foundThree && foundOne);
    }
    
    @Test
    void testTwoCycles() {
        Graph graph = new Graph();
        for (int i = 0; i < 5; i++) {
            graph.addVertex(new Vertex(i, "Task" + i));
        }
        
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 0, 1);
        
        graph.addEdge(2, 3, 1);
        graph.addEdge(3, 4, 1);
        graph.addEdge(4, 2, 1);
        
        TarjanSCC tarjan = new TarjanSCC(graph);
        List<List<Integer>> sccs = tarjan.findSCCs();
        
        assertEquals(2, sccs.size());
        
        boolean foundSize2 = false;
        boolean foundSize3 = false;
        for (List<Integer> scc : sccs) {
            if (scc.size() == 2) {
                foundSize2 = true;
            } else if (scc.size() == 3) {
                foundSize3 = true;
            }
        }
        assertTrue(foundSize2 && foundSize3);
    }
    
    @Test
    void testMetrics() {
        TarjanSCC tarjan = new TarjanSCC(simpleCyclicGraph);
        tarjan.findSCCs();
        
        assertTrue(tarjan.getMetrics().getDfsVisits() > 0);
        assertTrue(tarjan.getMetrics().getElapsedMillis() >= 0);
    }
}
