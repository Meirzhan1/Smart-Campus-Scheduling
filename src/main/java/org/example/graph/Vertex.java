package org.example.graph;

import java.util.ArrayList;
import java.util.List;

public class Vertex {
    private final int id;
    private final String name;
    private final List<Integer> neighbors;
    private final List<Integer> reverseNeighbors;
    private int weight;
    
    public Vertex(int id, String name) {
        this.id = id;
        this.name = name;
        this.neighbors = new ArrayList<>();
        this.reverseNeighbors = new ArrayList<>();
        this.weight = 0;
    }
    
    public int getId() { return id; }
    public String getName() { return name; }
    public List<Integer> getNeighbors() { return neighbors; }
    public List<Integer> getReverseNeighbors() { return reverseNeighbors; }
    public int getWeight() { return weight; }
    public void setWeight(int weight) { this.weight = weight; }
    
    public void addNeighbor(int neighborId) {
        neighbors.add(neighborId);
    }
    
    public void addReverseNeighbor(int neighborId) {
        reverseNeighbors.add(neighborId);
    }
}
