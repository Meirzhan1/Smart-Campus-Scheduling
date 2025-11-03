package org.example.graph;

public class Metrics {
    private long startTime;
    private long endTime;
    
    private int dfsVisits;
    private int edgeTraversals;
    
    private int queuePops;
    private int queuePushes;
    
    private int relaxations;
    
    public void startTiming() {
        startTime = System.nanoTime();
    }
    
    public void endTiming() {
        endTime = System.nanoTime();
    }
    
    public long getElapsedNanos() {
        return endTime - startTime;
    }
    
    public double getElapsedMillis() {
        return getElapsedNanos() / 1_000_000.0;
    }
    
    public void incrementDfsVisits() { dfsVisits++; }
    public int getDfsVisits() { return dfsVisits; }
    
    public void incrementEdgeTraversals() { edgeTraversals++; }
    public int getEdgeTraversals() { return edgeTraversals; }
    
    public void incrementQueuePops() { queuePops++; }
    public int getQueuePops() { return queuePops; }
    
    public void incrementQueuePushes() { queuePushes++; }
    public int getQueuePushes() { return queuePushes; }
    
    public void incrementRelaxations() { relaxations++; }
    public int getRelaxations() { return relaxations; }
    
    public void reset() {
        dfsVisits = 0;
        edgeTraversals = 0;
        queuePops = 0;
        queuePushes = 0;
        relaxations = 0;
        startTime = 0;
        endTime = 0;
    }
    
    @Override
    public String toString() {
        return String.format(
            "Metrics{time=%.3fms, dfsVisits=%d, edges=%d, pops=%d, pushes=%d, relaxations=%d}",
            getElapsedMillis(), dfsVisits, edgeTraversals, queuePops, queuePushes, relaxations
        );
    }
}
