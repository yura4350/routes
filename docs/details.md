# Route Finding Project - Technical Details

This document provides detailed technical information about the Route Finding Project, including implementation details, data formats, and usage instructions.

## Project Overview

The Route Finding Project is a complete Java implementation of a routing service that represents highway networks as weighted graphs. The system can calculate optimal routes between any two points using Dijkstra's shortest path algorithm and visualize results on geographic maps.

## Core Architecture

The project is built around several key classes that work together to provide routing functionality:

- **`GraphProcessor`**: Main class implementing graph operations and pathfinding
- **`Point`**: Immutable geographic coordinate representation
- **`Visualize`**: Route visualization and mapping
- **`GraphDemo`**: Interactive demonstration application

## Data Formats and File Structure

### Graph Data Files (.graph)

Graph files represent highway networks in a standardized format:

```
num_vertices num_edges
node0_name node0_latitude node0_longitude
node1_name node1_latitude node1_longitude
...
index_u_edge0 index_v_edge0 optional_edge0_name
index_v_edge1 index_v_edge1 optional_edge1_name
...
```

**Format Details:**
- First line: Number of vertices and edges (space-separated)
- Next N lines: Vertex definitions with name, latitude, longitude
- Remaining lines: Edge definitions with vertex indices (0-indexed)
- Optional edge names may be included (handled automatically)

### Visualization Files (.vis)

Visualization files define the coordinate mapping for background images:

```
min_longitude max_longitude
min_latitude max_latitude
width height
```

**Parameters:**
- `min_longitude` to `max_longitude`: Horizontal bounds in degrees
- `min_latitude` to `max_latitude`: Vertical bounds in degrees  
- `width` and `height`: Image dimensions in pixels

### Available Datasets

1. **`simple.graph`**: Small abstract graph (10 nodes, 10 edges) - ideal for development and testing
2. **`durham.graph`**: Real-world Durham, NC road network subset
3. **`usa.graph`**: Complete US highway network (85,000+ vertices) - production use

## Core Implementation Details

### Graph Representation

The system uses an adjacency list representation:
```java
Map<Point, List<Point>> myGraph
```

This provides O(1) access to neighbors and efficient iteration over graph structure.

### Key Algorithms

#### 1. Nearest Point Search (`nearestPoint`)
- **Purpose**: Find closest vertex to any geographic point
- **Algorithm**: Linear search through all vertices
- **Complexity**: O(N) where N is number of vertices
- **Implementation**: Iterate through vertices, calculate distances using `Point.distance()`

#### 2. Route Distance Calculation (`routeDistance`)
- **Purpose**: Calculate total distance along a path
- **Algorithm**: Sum of straight-line distances between consecutive points
- **Complexity**: O(route.size()) linear in path length
- **Implementation**: Iterate through route points, accumulate distances

#### 3. Connectivity Check (`connected`)
- **Purpose**: Determine if two points are connected in the graph
- **Algorithm**: Depth-first search (DFS) or breadth-first search (BFS)
- **Complexity**: O(V+E) where V is vertices, E is edges
- **Implementation**: Use stack/queue to explore reachable vertices

#### 4. Shortest Path Finding (`route`)
- **Purpose**: Find optimal route between two points
- **Algorithm**: Dijkstra's algorithm with priority queue
- **Complexity**: O((V+E)log(V)) with proper data structures
- **Implementation**: Priority queue-based exploration with distance tracking

## Dijkstra's Algorithm Implementation

The `route` method implements Dijkstra's shortest path algorithm:

### Core Data Structures
- **`distanceMap`**: Maps vertices to their current best distance from start
- **`predMap`**: Maps vertices to their predecessor in the shortest path
- **`PriorityQueue`**: Orders vertices by current best distance

### Algorithm Steps
1. Initialize start vertex with distance 0
2. Add start to priority queue
3. While queue is not empty:
   - Remove vertex with minimum distance
   - If target reached, reconstruct path and return
   - For each neighbor, update distances if better path found
4. If target not reached, throw exception

### Path Reconstruction
After finding the shortest path, reconstruct the route:
```java
private List<Point> findPath(Map<Point,Point> predMap, Point end) {
    LinkedList<Point> path = new LinkedList<>();
    Point current = end;
    while (current != null) {
        path.addFirst(current);
        current = predMap.get(current);
    }
    return path;
}
```

## Visualization System

### Background Images
The system uses geographic background images from OpenStreetMap for realistic route visualization. Images are automatically scaled and positioned based on `.vis` file coordinates.

### Route Rendering
Routes are drawn as connected line segments with:
- **Points**: Marked as small circles at each vertex
- **Edges**: Drawn as lines connecting consecutive points
- **Colors**: Configurable for different route types

### Interactive Features
- **City Selection**: Dropdown menus for start/destination cities
- **Route Display**: Real-time route calculation and visualization
- **Performance Metrics**: Timing and distance information

## Testing and Validation

### JUnit Test Suite
- **`TestSimpleGraphProcessor`**: Basic functionality tests on small graphs
- **`TestUSGraphProcessor`**: Comprehensive tests on real highway data
- **`PathBenchmark`**: Performance comparison and validation

### Test Configuration
Configure VS Code for proper JUnit execution:
```json
{
    "java.test.config": {
        "workingDirectory": "${workspaceFolder}"
    }
}
```

### Performance Benchmarks
The system includes performance validation:
- **Correctness**: All algorithms produce mathematically correct results
- **Efficiency**: Runtime complexity meets theoretical bounds
- **Scalability**: Performance scales appropriately with graph size

## Usage Examples

### Basic Graph Operations
```java
// Initialize graph processor
GraphProcessor gp = new GraphProcessor();
gp.initialize(new FileInputStream("data/usa.graph"));

// Find nearest point
Point query = new Point(40.7128, -74.0060);
Point nearest = gp.nearestPoint(query);

// Check connectivity
boolean connected = gp.connected(point1, point2);
```

### Route Finding
```java
// Calculate shortest path
List<Point> route = gp.route(start, end);

// Get route distance
double distance = gp.routeDistance(route);

// Visualize route
Visualize viz = new Visualize("data/usa.vis", "images/usa.png");
viz.drawRoute(route);
```

### Interactive Demo
```java
// Run interactive demonstration
GraphDemo demo = new GraphDemo(gp, viz);
ArrayList<String> cities = demo.readData("data/uscities.csv");
demo.userInteract(cities);
```

## Performance Characteristics

### Time Complexity
- **Graph Initialization**: O(V+E) for file parsing and graph building
- **Nearest Point**: O(N) linear search through vertices
- **Route Distance**: O(route.size()) linear in path length
- **Connectivity**: O(V+E) using DFS/BFS
- **Shortest Path**: O((V+E)log(V)) using Dijkstra's with priority queue

### Space Complexity
- **Graph Storage**: O(V+E) for adjacency list representation
- **Path Finding**: O(V) for distance and predecessor maps
- **Route Storage**: O(route.size()) for path representation

### Optimization Strategies
- **Priority Queue**: Efficient vertex selection in Dijkstra's algorithm
- **Hash Maps**: O(1) access to graph structure and visited sets
- **Lazy Initialization**: Distance maps initialized on-demand

## Error Handling

### Input Validation
- **File Format**: Validates `.graph` file structure
- **Coordinate Bounds**: Ensures latitude/longitude within valid ranges
- **Graph Consistency**: Verifies vertex and edge counts match

### Runtime Exceptions
- **File Errors**: IOException for file reading problems
- **Invalid Routes**: IllegalArgumentException for unreachable destinations
- **Graph State**: Ensures proper initialization before operations

## Extensibility

### Additional Algorithms
The modular design allows easy addition of:
- **Alternative Pathfinding**: A*, Bellman-Ford, Floyd-Warshall
- **Multiple Objectives**: Time-based, toll-based, scenic routes
- **Real-time Updates**: Dynamic graph modifications

### Data Sources
The system can be extended to support:
- **Real-time Traffic**: Live road condition data
- **Multiple Networks**: Air, rail, or pedestrian networks
- **Custom Formats**: Additional graph file formats

## Author and Development

**Iurii Beliaev** - Complete implementation including:
- Graph data structures and algorithms
- Pathfinding and routing logic
- Visualization and user interface
- Testing and performance optimization
- Documentation and examples

## Technical Requirements

- **Java**: Version 8 or higher
- **Dependencies**: JUnit for testing, StdDraw for visualization
- **Memory**: Sufficient heap space for large graphs (USA dataset: ~100MB)
- **Performance**: Optimized for interactive use with sub-second response times

## Future Enhancements

Potential improvements and extensions:
- **Parallel Processing**: Multi-threaded pathfinding for large graphs
- **Caching**: Route caching for frequently requested paths
- **Web Interface**: REST API and web-based visualization
- **Mobile Support**: Android/iOS applications
- **Real-time Updates**: Live traffic and road condition integration

