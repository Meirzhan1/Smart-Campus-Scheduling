package org.example.util;

import org.example.graph.Graph;
import org.example.graph.Vertex;
import org.junit.jupiter.api.Test;

import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class GraphJSONParserTest {
    
    @Test
    void testParseGraph() throws IOException {
        String json = """
            {
              "vertices": [
                {"id": 0, "name": "Task1", "weight": 1},
                {"id": 1, "name": "Task2", "weight": 2}
              ],
              "edges": [
                {"from": 0, "to": 1, "weight": 5}
              ]
            }
            """;
        
        FileWriter writer = new FileWriter("test_graph.json");
        writer.write(json);
        writer.close();
        
        Graph graph = GraphJSONParser.parseGraph("test_graph.json");
        
        assertEquals(2, graph.getVertexCount());
        assertEquals(1, graph.getEdgeCount());
        
        Vertex v0 = graph.getVertex(0);
        assertNotNull(v0);
        assertEquals("Task1", v0.getName());
        assertEquals(1, v0.getWeight());
        
        new java.io.File("test_graph.json").delete();
    }
    
    @Test
    void testParseTasksJSON() throws IOException {
        String json = """
            {
              "directed": true,
              "n": 8,
              "edges": [
                {"u": 0, "v": 1, "w": 3},
                {"u": 1, "v": 2, "w": 2},
                {"u": 2, "v": 3, "w": 4},
                {"u": 3, "v": 1, "w": 1},
                {"u": 4, "v": 5, "w": 2},
                {"u": 5, "v": 6, "w": 5},
                {"u": 6, "v": 7, "w": 1}
              ],
              "source": 4,
              "weight_model": "edge"
            }
            """;
        
        FileWriter writer = new FileWriter("test_tasks.json");
        writer.write(json);
        writer.close();
        
        Graph graph = GraphJSONParser.parseGraph("test_tasks.json");
        
        assertEquals(8, graph.getVertexCount());
        assertEquals(7, graph.getEdgeCount());
        
        Vertex v0 = graph.getVertex(0);
        assertNotNull(v0);
        assertEquals(0, v0.getId());
        
        new java.io.File("test_tasks.json").delete();
    }
}
