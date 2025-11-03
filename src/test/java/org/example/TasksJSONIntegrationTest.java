package org.example;

import org.example.graph.Graph;
import org.example.graph.dagsp.DAGShortestPath;
import org.example.graph.scc.CondensationGraph;
import org.example.graph.scc.TarjanSCC;
import org.example.graph.topo.TopologicalSort;
import org.example.util.GraphJSONParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TasksJSONIntegrationTest {
    
    @Test
    void testTasksJSONFullPipeline() throws Exception {
        Graph graph = GraphJSONParser.parseGraph("tasks.json");
        
        assertNotNull(graph);
        assertEquals(8, graph.getVertexCount());
        assertEquals(7, graph.getEdgeCount());
        
        TarjanSCC tarjan = new TarjanSCC(graph);
        List<List<Integer>> sccs = tarjan.findSCCs();
        assertNotNull(sccs);
        assertTrue(sccs.size() > 0);
        
        boolean foundCycle = false;
        for (List<Integer> scc : sccs) {
            if (scc.size() > 1) {
                foundCycle = true;
                break;
            }
        }
        assertTrue(foundCycle, "Should find at least one cycle in tasks.json");
        
        CondensationGraph condensation = new CondensationGraph(graph, sccs);
        Graph condensationDAG = condensation.getCondensationGraph();
        assertNotNull(condensationDAG);
        assertTrue(condensationDAG.getVertexCount() > 0);
        
        TopologicalSort topo = new TopologicalSort(condensationDAG);
        List<Integer> topoOrder = topo.topologicalSort();
        assertNotNull(topoOrder);
        assertEquals(condensationDAG.getVertexCount(), topoOrder.size());
        
        DAGShortestPath dagSP = new DAGShortestPath(condensationDAG);
        
        int source = 0;
        int[] distances = dagSP.shortestPaths(source);
        assertNotNull(distances);
        
        DAGShortestPath.CriticalPathResult criticalPath = dagSP.findCriticalPath();
        assertNotNull(criticalPath);
        assertTrue(criticalPath.getLength() >= 0);
        assertNotNull(criticalPath.getPath());
        
        System.out.println("TasksJSON integration test passed!");
        System.out.println("Found " + sccs.size() + " strongly connected components");
        System.out.println("Critical path length: " + criticalPath.getLength());
        
        boolean foundCycle123 = false;
        for (List<Integer> scc : sccs) {
            if (scc.size() == 3 && scc.contains(1) && scc.contains(2) && scc.contains(3)) {
                foundCycle123 = true;
                break;
            }
        }
        assertTrue(foundCycle123, "Should find cycle {1,2,3}");
    }
}
