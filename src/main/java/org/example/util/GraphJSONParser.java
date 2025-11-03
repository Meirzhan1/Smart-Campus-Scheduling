package org.example.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.graph.Edge;
import org.example.graph.Graph;
import org.example.graph.Vertex;

import java.io.File;
import java.io.IOException;

public class GraphJSONParser {
    private static final ObjectMapper mapper = new ObjectMapper();
    
    public static Graph parseGraph(String filePath) throws IOException {
        Graph graph = new Graph();
        JsonNode root = mapper.readTree(new File(filePath));
        
        if (root.has("n") && root.has("edges")) {
            return parseAlternativeFormat(root);
        }
        
        JsonNode vertices = root.get("vertices");
        if (vertices != null && vertices.isArray()) {
            for (JsonNode vertexNode : vertices) {
                int id = vertexNode.get("id").asInt();
                String name = vertexNode.has("name") ? vertexNode.get("name").asText() : "Task" + id;
                int weight = vertexNode.has("weight") ? vertexNode.get("weight").asInt() : 1;
                
                Vertex vertex = new Vertex(id, name);
                vertex.setWeight(weight);
                graph.addVertex(vertex);
            }
        }
        
        JsonNode edges = root.get("edges");
        if (edges != null && edges.isArray()) {
            for (JsonNode edgeNode : edges) {
                int from = edgeNode.get("from").asInt();
                int to = edgeNode.get("to").asInt();
                int weight = edgeNode.has("weight") ? edgeNode.get("weight").asInt() : 1;
                
                graph.addEdge(from, to, weight);
            }
        }
        
        return graph;
    }
    
    private static Graph parseAlternativeFormat(JsonNode root) {
        Graph graph = new Graph();
        int n = root.get("n").asInt();
        
        for (int i = 0; i < n; i++) {
            Vertex vertex = new Vertex(i, "Task" + i);
            vertex.setWeight(1);
            graph.addVertex(vertex);
        }
        
        JsonNode edges = root.get("edges");
        if (edges != null && edges.isArray()) {
            for (JsonNode edgeNode : edges) {
                int from = edgeNode.get("u").asInt();
                int to = edgeNode.get("v").asInt();
                int weight = edgeNode.has("w") ? edgeNode.get("w").asInt() : 1;
                
                graph.addEdge(from, to, weight);
            }
        }
        
        return graph;
    }
}
