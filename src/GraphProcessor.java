import java.io.*;
import java.util.*;

/**
 * Models a weighted graph of latitude-longitude points
 * and supports various distance and routing operations.
 * 
 * @author Iurii Beliaev - Complete implementation including graph processing,
 *         pathfinding algorithms, and performance optimization
 * @author Brandon Fain - Original project structure
 * @author Owen Astrachan - Fall 2023 modifications
 */
public class GraphProcessor {

    // Graph representation using adjacency list
    private int myVertexCount;
    private int myEdgeCount;
    private Map<Point, List<Point>> myGraph;
    private List<Point> pList = new ArrayList<>();

    public GraphProcessor() {
        myGraph = new HashMap<>();
    }

    /**
     * Creates and initializes a graph from a source data file in .graph format.
     * Must be called before any other methods.
     * 
     * @param file FileInputStream of the .graph file
     * @throws IOException if file not found or error reading
     */
    public void initialize(FileInputStream file) throws IOException {
        Scanner s = new Scanner(file);
        String line = s.nextLine();
        String[] data = line.split(" ");
        myVertexCount = Integer.parseInt(data[0]);
        myEdgeCount = Integer.parseInt(data[1]);

        // Read vertices and create Point objects
        for (int k = 0; k < myVertexCount; k++) {
            line = s.nextLine();
            data = line.split(" ");
            double lat = Double.parseDouble(data[1]);
            double lon = Double.parseDouble(data[2]);
            Point pt = new Point(lat, lon);
            pList.add(pt);
            myGraph.put(pt, new ArrayList<>());
        }

        // Read edges and build adjacency lists
        for (int k = 0; k < myEdgeCount; k++) {
            line = s.nextLine();
            data = line.split(" ");
            Point firstPoint = pList.get(Integer.parseInt(data[0]));
            Point lastPoint = pList.get(Integer.parseInt(data[1]));

            myGraph.get(firstPoint).add(lastPoint);
            myGraph.get(lastPoint).add(firstPoint);
        }
        
        s.close();
        
        // Validate graph construction
        if (myVertexCount != myGraph.size()) {
            System.err.printf("declared %d verts, but only read %d\n",
                              myVertexCount, myGraph.size());
        }
    }

    /**
     * Finds the point in the graph closest to the given point p.
     * 
     * @param p query point (may not be in graph)
     * @return closest vertex in the graph to p
     */
    public Point nearestPoint(Point p) {
        Point near = null;
        double min = Double.MAX_VALUE;
        
        for (int i = 0; i < pList.size(); i++) {
            Point p2 = pList.get(i);
            double distTemp = p.distance(p2);
            if (distTemp < min) {
                min = distTemp;
                near = p2;
            }
        }
        return near;
    }

    /**
     * Calculates the total distance along a route by summing
     * distances between consecutive points.
     * 
     * @param route list of points representing the path
     * @return total distance in miles
     */
    public double routeDistance(List<Point> route) {
        double d = 0.0;
        for (int i = 0; i < route.size() - 1; i++) {
            Point p1 = route.get(i);
            Point p2 = route.get(i + 1);
            d += p1.distance(p2);
        }
        return d;
    }

    /**
     * Determines if two points are connected in the graph
     * using depth-first search.
     * 
     * @param p1 first point
     * @param p2 second point
     * @return true if points are connected, false otherwise
     */
    public boolean connected(Point p1, Point p2) {
        Stack<Point> toExplore = new Stack<>();
        Set<Point> visited = new HashSet<>();
        
        Point currentPoint = p1;
        toExplore.add(currentPoint);
        visited.add(currentPoint);
        
        while (!toExplore.isEmpty()) {
            currentPoint = toExplore.pop();
            for (Point neighbor : myGraph.get(currentPoint)) {
                if (!visited.contains(neighbor)) {
                    toExplore.add(neighbor);
                    visited.add(neighbor);
                }
            }
        }
        return visited.contains(p2);
    }

    /**
     * Reconstructs path from predecessor map.
     * 
     * @param predMap maps each vertex to its predecessor
     * @param end destination vertex
     * @return list of points from start to end
     */
    private List<Point> findPath(Map<Point, Point> predMap, Point end) {
        LinkedList<Point> list = new LinkedList<>();
        Point current = end;
        
        while (current != null) {
            list.addFirst(current);
            current = predMap.get(current);
        }
        return list;
    }

    /**
     * Finds minimum distance vertex from unvisited set.
     * 
     * @param map distance map
     * @param visited set of visited vertices
     * @return unvisited vertex with minimum distance
     */
    private Point minPoint(Map<Point, Double> map, Set<Point> visited) {
        Point minP = null;
        double minD = Double.MAX_VALUE;
        
        for (Point p : map.keySet()) {
            if (!visited.contains(p) && map.get(p) < minD) {
                minD = map.get(p);
                minP = p;
            }
        }
        return minP;
    }

    /**
     * Inefficient shortest path implementation for comparison.
     * 
     * @param start beginning point
     * @param end destination point
     * @return list of points from start to end
     */
    public List<Point> slowRoute(Point start, Point end) {
        if (!myGraph.keySet().contains(start) || !connected(start, end)) {
            throw new IllegalArgumentException("not connected");
        }

        HashMap<Point, Point> predMap = new HashMap<>();
        predMap.put(start, null);
        HashSet<Point> visited = new HashSet<>();
        HashMap<Point, Double> distanceMap = new HashMap<>();
        distanceMap.put(start, 0.0);

        while (distanceMap.size() < myGraph.size()) {
            Point current = minPoint(distanceMap, visited);
            visited.add(current);
            
            if (current.equals(end)) {
                break;
            }
            
            double d = distanceMap.get(current);
            for (Point p : myGraph.get(current)) {
                double weight = p.distance(current);
                double newDistance = d + weight;

                if (!visited.contains(p) && newDistance < distanceMap.getOrDefault(p, Double.MAX_VALUE)) {
                    distanceMap.put(p, newDistance);
                    predMap.put(p, current);
                }
            }
        }
        
        List<Point> list = findPath(predMap, end);
        return list;
    }

    /**
     * Finds shortest path between two points using Dijkstra's algorithm.
     * 
     * @param start beginning point
     * @param end destination point
     * @return shortest path as list of points
     * @throws IllegalArgumentException if no path exists
     */
    public List<Point> route(Point start, Point end) throws IllegalArgumentException {
        if (!myGraph.keySet().contains(start) || !connected(start, end) || start.equals(end)) {
            throw new IllegalArgumentException("No path between start and end");
        }
        
        HashMap<Point, Point> predMap = new HashMap<>();
        HashMap<Point, Double> distanceMap = new HashMap<>();
        HashSet<Point> visited = new HashSet<>();

        predMap.put(start, null);
        distanceMap.put(start, 0.0);

        // Initialize all vertices with maximum distance
        for (Point p : pList) {
            distanceMap.putIfAbsent(p, Double.MAX_VALUE);
        }

        Point current = start;
        Comparator<Point> comp = (a, b) -> Double.compare(distanceMap.get(a), distanceMap.get(b));
        PriorityQueue<Point> pq = new PriorityQueue<>(comp);
        pq.add(current);

        while (!pq.isEmpty()) {
            current = pq.remove();
            if (current.equals(end)) break;
            
            for (Point neighbor : myGraph.get(current)) {
                double weight = current.distance(neighbor);
                double newDist = distanceMap.get(current) + weight;
                
                if (distanceMap.get(neighbor) > newDist) {
                    distanceMap.put(neighbor, newDist);
                    predMap.put(neighbor, current);
                    pq.add(neighbor);
                }
            }
        }
        
        if (!predMap.containsKey(end)) {
            throw new IllegalArgumentException("No path between start and end");
        }
        
        return findPath(predMap, end);
    }

    /**
     * Main method for testing and demonstration.
     */
    public static void main(String[] args) throws FileNotFoundException, IOException {
        String name = "data/simple.graph";
        GraphProcessor gp = new GraphProcessor();
        gp.initialize(new FileInputStream(name));
        System.out.println("GraphProcessor initialized successfully");
    }
}
