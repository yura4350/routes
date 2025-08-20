# Route Finding Project

A Java implementation of a routing service that represents highway networks as graphs and calculates optimal routes using Dijkstra's algorithm.

## Overview

This project implements a complete routing system that can:
- Load and parse graph data from `.graph` files
- Find the nearest point on a graph to any given location
- Calculate route distances between points
- Determine connectivity between locations
- Find shortest paths using Dijkstra's algorithm
- Visualize routes on geographic maps

## Features

- **Graph Processing**: Efficient graph representation using adjacency lists
- **Pathfinding**: Implementation of Dijkstra's shortest path algorithm
- **Visualization**: Interactive route visualization using geographic maps
- **Multiple Datasets**: Support for simple, Durham, and USA highway networks
- **Performance**: Optimized algorithms with proper time complexity guarantees

## Project Structure

- [Project Introduction](#project-introduction)
    - [Summary](#summary)
    - [The `Point` Class](#the-point-class)
    - [The `Visualize` Class](#the-visualize-class)
    - [Graph Data](#graph-data)
- [Implementing `GraphProcessor`](#implementing-graphprocessor)
- [Running `GraphDemo`](#running-graphdemo)
- [Testing and Performance](#testing-and-performance)

## Project Introduction

This routing service represents highway networks as weighted graphs where vertices are geographic points and edges represent road segments. The system provides methods to answer connectivity, distance, and pathfinding queries efficiently.

### Key Components

The project includes several core classes that work together:

- **`GraphProcessor`**: Main class that stores graph representation and provides routing methods
- **`Point`**: Immutable class representing latitude-longitude coordinates
- **`Visualize`**: Handles route visualization on geographic maps
- **`GraphDemo`**: Interactive demonstration application

## Summary

The core implementation consists of four main methods in `GraphProcessor.java`:

1. **`initialize`**: Loads and parses graph data from `.graph` files
2. **`nearestPoint`**: Finds the closest vertex to any given point
3. **`routeDistance`**: Calculates total distance along a route
4. **`connected`**: Determines if two points are connected in the graph
5. **`route`**: Implements Dijkstra's algorithm for shortest path finding

## Classes

### The `Point` Class

Represents an immutable point on the Earth's surface using latitude and longitude coordinates. Points are comparable, hashable, and support distance calculations using great circle formulas.

### The `Visualize` Class

Handles the visualization of routes on geographic maps. Uses the `StdDraw` library to render routes over background images with proper coordinate mapping.

## Implementing `GraphProcessor`

The `GraphProcessor` class is the heart of the system, storing graph data and providing routing functionality. It uses an adjacency list representation for efficient graph operations.

### Core Methods

- **`initialize`**: Parses `.graph` files and builds graph representation
- **`nearestPoint`**: O(N) algorithm to find closest vertex
- **`routeDistance`**: O(route.size()) calculation of total path distance
- **`connected`**: O(V+E) connectivity check using DFS/BFS
- **`route`**: O((V+E)log(V)) shortest path using Dijkstra's algorithm

## Running `GraphDemo`

The `GraphDemo` application provides an interactive interface for testing the routing system:

1. Choose start and destination cities from a comprehensive list
2. View calculated routes with distance and timing information
3. Visualize routes on geographic maps
4. Compare performance with different datasets

## Testing and Performance

The project includes comprehensive JUnit tests for all functionality:

- **`TestSimpleGraphProcessor`**: Tests on small abstract graphs
- **`TestUSGraphProcessor`**: Tests on real highway network data
- **`PathBenchmark`**: Performance comparison and validation

### Performance Characteristics

- **`nearestPoint`**: O(N) where N is the number of vertices
- **`routeDistance`**: O(route.size()) linear in path length
- **`connected`**: O(V+E) using depth-first search
- **`route`**: O((V+E)log(V)) using priority queue-based Dijkstra's

## Data Formats

### Graph Files (.graph)
```
num_vertices num_edges
node0_name node0_latitude node0_longitude
node1_name node1_latitude node1_longitude
...
index_u_edge0 index_v_edge0 optional_edge0_name
index_v_edge1 index_v_edge1 optional_edge1_name
...
```

### Visualization Files (.vis)
```
min_longitude max_longitude
min_latitude max_latitude
width height
```

## Usage Examples

```java
// Initialize with a graph file
GraphProcessor gp = new GraphProcessor();
gp.initialize(new FileInputStream("data/usa.graph"));

// Find shortest route
Point start = new Point(40.7128, -74.0060); // New York
Point end = new Point(34.0522, -118.2437);  // Los Angeles
List<Point> route = gp.route(start, end);

// Calculate route distance
double distance = gp.routeDistance(route);
```

## Author

**Iurii Beliaev** - Complete implementation of the routing system including:
- Graph data parsing and representation
- Efficient pathfinding algorithms
- Performance optimization
- Comprehensive testing suite
- Interactive visualization system

## License

This project is for educational and personal use. Geographic data is sourced from OpenStreetMap and other open sources for educational purposes only.

