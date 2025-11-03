# Smart City / Smart Campus Scheduling
## Assignment 4 - SCC & DAG Algorithms

This project implements fundamental graph algorithms for the Smart City / Smart Campus Scheduling system, focusing on:
1. **Strongly Connected Components (SCC)** using Tarjan's algorithm
2. **Topological Sorting** using Kahn's algorithm
3. **Shortest and Longest Paths in DAGs** using dynamic programming

---

## Project Structure

```
DAA4/
├── src/
│   ├── main/java/
│   │   ├── org/example/
│   │   │   ├── Main.java                    # Main entry point
│   │   │   ├── graph/
│   │   │   │   ├── Metrics.java             # Instrumentation & timing
│   │   │   │   ├── Vertex.java              # Graph vertex
│   │   │   │   ├── Edge.java                # Graph edge
│   │   │   │   ├── Graph.java               # Graph data structure
│   │   │   │   ├── scc/
│   │   │   │   │   ├── TarjanSCC.java       # SCC algorithm
│   │   │   │   │   └── CondensationGraph.java  # Condensation DAG builder
│   │   │   │   ├── topo/
│   │   │   │   │   └── TopologicalSort.java # Kahn's algorithm
│   │   │   │   └── dagsp/
│   │   │   │       └── DAGShortestPath.java # Shortest/longest paths
│   │   │   └── util/
│   │   │       ├── GraphJSONParser.java     # JSON parser
│   │   │       └── CSVExporter.java         # CSV export utility
│   │   └── resources/
│   └── test/java/
│       └── org/example/
│           ├── graph/
│           │   ├── GraphTest.java
│           │   ├── scc/
│           │   │   └── TarjanSCCTest.java
│           │   ├── topo/
│           │   │   └── TopologicalSortTest.java
│           │   └── dagsp/
│           │       └── DAGShortestPathTest.java
│           └── util/
│               └── GraphJSONParserTest.java
├── data/                                    # Test datasets (auto-generated)
├── pom.xml                                  # Maven configuration
└── README.md                                # This file
```

---

## Build Instructions

### Prerequisites
- Java 23 or higher
- Maven 3.6+

### Building the Project

```bash
# Clone the repository
git clone <repository-url>
cd DAA4

# Build the project
mvn clean compile

# Run tests
mvn test

# Package as JAR
mvn package

# Run the application
mvn exec:java -Dexec.mainClass="org.example.Main"
```

Or simply:

```bash
mvn clean test exec:java
```

---

## Running the Application

The application will:
1. Process each dataset from `/data/` directory through all algorithms:
   - Find SCCs using Tarjan's algorithm
   - Build condensation DAG
   - Compute topological order
   - Calculate shortest paths
   - Find critical path (longest path)
2. Export all results to `results.csv`

```bash
mvn exec:java
```

**Note**: All test datasets should be pre-created and stored in the `/data/` directory before running the application.

### Output Format

For each dataset, the application prints:
- **Graph statistics**: number of vertices and edges
- **SCC results**: list of SCCs with sizes, metrics, and timing
- **Condensation graph**: statistics of the compressed DAG
- **Topological order**: valid ordering of components
- **Shortest paths**: distances from source to all vertices
- **Critical path**: longest path with reconstruction

---

## Dataset Description

The project includes 9 test datasets organized by size:

### Small Datasets (6-10 nodes)

| Dataset | Nodes | Edges | Type | Description |
|---------|-------|-------|------|-------------|
| `graph_small_1_dag.json` | 6 | 5 | Pure DAG | Simple acyclic structure |
| `graph_small_2_cycle.json` | 8 | 8 | 1 cycle | Single cycle + branches |
| `graph_small_3_mixed.json` | 10 | 12 | 2 cycles | Multiple cycles connected |

### Medium Datasets (10-20 nodes)

| Dataset | Nodes | Edges | Type | Description |
|---------|-------|-------|------|-------------|
| `graph_medium_1_dag.json` | 15 | 20 | Pure DAG | Layered DAG structure |
| `graph_medium_2_sccs.json` | 18 | 23 | 3 SCCs | Multiple SCCs connected |
| `graph_medium_3_dense.json` | 20 | 34 | Mixed | Dense graph with cycles |

### Large Datasets (20-50 nodes)

| Dataset | Nodes | Edges | Type | Description |
|---------|-------|-------|------|-------------|
| `graph_large_1_dag.json` | 30 | ~50 | Pure DAG | Large acyclic graph |
| `graph_large_2_sccs.json` | 40 | ~60 | 4 SCCs | Multiple large SCCs |
| `graph_large_3_perf.json` | 50 | ~65 | Sparse | Performance testing |

**Weight Model**: We use **EDGE WEIGHTS** for all algorithms. Edge weights represent the cost/duration between tasks.

---

## Algorithm Details

### 1. Strongly Connected Components (Tarjan's Algorithm)

**Time Complexity**: O(V + E)  
**Space Complexity**: O(V)

```java
TarjanSCC tarjan = new TarjanSCC(graph);
List<List<Integer>> sccs = tarjan.findSCCs();
```

**Features**:
- Uses DFS with discovery/low-link tracking
- Single pass through graph
- Tracks DFS visits and edge traversals
- Outputs SCCs with sizes

### 2. Condensation Graph

Transforms SCCs into a single vertex, creating a DAG:

```java
CondensationGraph condensation = new CondensationGraph(graph, sccs);
Graph dag = condensation.getCondensationGraph();
```

**Features**:
- Aggregates node weights within each SCC
- Removes self-loops
- Preserves inter-component dependencies

### 3. Topological Sort (Kahn's Algorithm)

**Time Complexity**: O(V + E)  
**Space Complexity**: O(V)

```java
TopologicalSort topo = new TopologicalSort(dag);
List<Integer> order = topo.topologicalSort();
```

**Features**:
- In-degree based approach
- Detects cycles (returns null)
- Tracks queue operations
- Outputs valid ordering

### 4. Shortest/Longest Paths in DAG

**Time Complexity**: O(V + E)  
**Space Complexity**: O(V)

```java
DAGShortestPath sp = new DAGShortestPath(dag);
int[] distances = sp.shortestPaths(source);
DAGShortestPath.CriticalPathResult critical = sp.findCriticalPath();
```

**Features**:
- Single-source shortest paths
- Critical path (longest path) detection
- Path reconstruction
- Edge relaxation counting

---

## Instrumentation & Metrics

All algorithms implement comprehensive metrics via the `Metrics` class:

- **Timing**: Using `System.nanoTime()` for accurate measurements
- **Counters**:
  - SCC: DFS visits, edge traversals
  - Topo: Queue pops, pushes
  - DAG-SP: Edge relaxations

Example output:
```
Metrics{time=2.543ms, dfsVisits=10, edges=15, pops=5, pushes=5, relaxations=8}
```

---

## Testing

Comprehensive JUnit tests cover:

### Unit Tests
- `GraphTest`: Graph construction and reverse graph
- `TarjanSCCTest`: SCC detection for various cycle patterns
- `TopologicalSortTest`: DAG ordering and cycle detection
- `DAGShortestPathTest`: Shortest/longest path calculations
- `GraphJSONParserTest`: JSON parsing and validation

### Edge Cases Tested
- Empty graphs
- Single vertex graphs
- Graphs with cycles
- Pure DAGs
- Disconnected components

Run tests with:
```bash
mvn test
```

---

## Results Export

The application automatically exports all results to **CSV format** for analysis:

```bash
mvn exec:java  # Creates results.csv
```

### CSV Structure

The `results.csv` file contains:
- **Dataset**: Graph file name
- **Algorithm**: SCC, Topological Sort, or DAG Shortest Path
- **Vertices**: Number of vertices
- **Edges**: Number of edges
- **Time(ms)**: Execution time in milliseconds
- **DFS_Visits**: DFS visit count
- **Edge_Traversals**: Edge traversals
- **Queue_Pops**: Queue pop operations
- **Queue_Pushes**: Queue push operations
- **Relaxations**: Edge relaxations

Example:
```csv
Dataset,Algorithm,Vertices,Edges,Time(ms),DFS_Visits,Edge_Traversals,Queue_Pops,Queue_Pushes,Relaxations
tasks.json,SCC (Tarjan),8,7,0.123,8,7,0,0,0
tasks.json,Topological Sort (Kahn),5,6,0.045,0,6,5,5,0
tasks.json,DAG Shortest Path,5,6,0.234,0,6,0,0,6
```

---

## Expected Results

### Example Output for Small Dataset

```
Processing: data/graph_small_1_dag.json
Graph loaded: 6 vertices, 5 edges

--- Task 1.1: Strongly Connected Components ---
Number of SCCs: 6
SCC 1: [0] (size: 1)
SCC 2: [1] (size: 1)
SCC 3: [2] (size: 1)
...
Metrics{time=0.123ms, dfsVisits=6, edges=5, pops=0, pushes=0, relaxations=0}

--- Task 1.2: Topological Sort ---
Topological order: [0, 1, 3, 2, 4, 5]
Metrics{time=0.045ms, dfsVisits=0, edges=5, pops=6, pushes=6, relaxations=0}

--- Task 1.3: DAG Shortest Paths ---
Vertex 0: distance = 0
Vertex 1: distance = 2
Vertex 2: distance = 5
...
Metrics{time=0.234ms, dfsVisits=0, edges=5, pops=0, pushes=0, relaxations=5}
```

---

## Analysis & Conclusions

### Performance Characteristics

| Algorithm | Time | Space | Bottleneck |
|-----------|------|-------|------------|
| SCC (Tarjan) | O(V+E) | O(V) | DFS stack depth |
| Topo Sort (Kahn) | O(V+E) | O(V) | In-degree computation |
| DAG Shortest | O(V+E) | O(V) | Topological order dependency |

### Observations

1. **SCC Algorithm**:
   - Tarjan's algorithm is efficient for dense graphs
   - Performance scales linearly with graph size
   - Cycle detection is immediate

2. **Topological Sort**:
   - Kahn's algorithm provides natural ordering
   - Queue operations dominate for large graphs
   - Cycle detection is O(V+E)

3. **DAG Shortest Paths**:
   - Simpler than general shortest path (no cycles)
   - Critical path useful for project scheduling
   - Path reconstruction requires parent tracking

### Practical Recommendations

- **When to use SCC**: Dependency cycle detection, clustering analysis
- **When to use Topo Sort**: Task scheduling, build systems, prerequisite ordering
- **When to use DAG-SP**: Project management, critical path analysis, resource allocation

---

## Code Quality

- **Packages**: Well-organized by algorithm type
- **Documentation**: Javadoc for all public classes and methods
- **Comments**: Key algorithmic steps explained
- **Naming**: Clear, descriptive identifiers
- **Testing**: Comprehensive coverage with edge cases

---

## Author

Assignment 4 - Data Structures and Algorithms  
Smart City / Smart Campus Scheduling System

---

## License

This project is for educational purposes only.

