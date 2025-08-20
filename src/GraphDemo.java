/**
 * Demonstrates the calculation of shortest paths in highway networks,
 * showing the functionality of GraphProcessor with interactive visualization.
 * 
 * @author Iurii Beliaev - Enhanced implementation and user interface
 * @author Brandon Fain - Original project structure
 * @author Owen Astrachan - Fall 2023 modifications
 */
import java.util.*;
import java.io.*;

public class GraphDemo {
    
    /**
     * Maps location names to their geographic coordinates.
     * Keys are formatted as "City State" (e.g., "Durham NC").
     */
    private Map<String, Point> myMap;
    private GraphProcessor myGP;
    private Visualize myViz;

    public GraphDemo(GraphProcessor gp, Visualize viz) {
        myMap = new HashMap<>();
        myGP = gp;
        myViz = viz;
    }

    /**
     * Reads city data from CSV file and populates location map.
     * Expected format: city,state,latitude,longitude
     * 
     * @param filename path to CSV file
     * @throws IOException if file reading fails
     * @return list of formatted city names
     */
    public ArrayList<String> readData(String filename) throws IOException {
        Scanner s = new Scanner(new File(filename));
        ArrayList<String> list = new ArrayList<>();
        
        while (s.hasNextLine()) {
            String line = s.nextLine();
            String[] data = line.split(",");
            String name = data[0] + " " + data[1];
            list.add(name);
            myMap.put(name, new Point(Double.parseDouble(data[2]),
                                      Double.parseDouble(data[3])));
        }
        s.close();
        return list;
    }

    /**
     * Calculates and displays route between two points with timing information.
     * 
     * @param start starting point
     * @param end destination point
     */
    public void showRoute(Point start, Point end) {
        double stime = System.nanoTime();
        List<Point> path = myGP.route(start, end);
        double etime = System.nanoTime();
        double dtime = (etime - stime) / 1e9;

        double dist = myGP.routeDistance(path);
        System.out.printf("start: %s, end: %s\n", start, end);
        System.out.printf("shortest path has %d points\n", path.size());
        System.out.printf("shortest path is %2.3f miles\n", dist);
        System.out.printf("calculation time: %1.3f seconds\n", dtime);

        myViz.drawRoute(path);
    }

    /**
     * Interactive interface for user to select cities and view routes.
     * 
     * @param list available city choices
     */
    public void userInteract(ArrayList<String> list) {
        String start = CitySelector.showDialog(list, "Choose Start City");
        String end = CitySelector.showDialog(list, "Choose End City");
        System.out.printf("Calculating route from %s to %s\n", start, end);

        StdDraw.setTitle(String.format("Route from %s to %s", start, end));
      
        // Find nearest graph vertices to selected cities
        Point nearStart = myGP.nearestPoint(myMap.get(start));
        Point nearEnd = myGP.nearestPoint(myMap.get(end));
        showRoute(nearStart, nearEnd);       
    }
   
    /**
     * Main method demonstrating the routing system with different datasets.
     */
    public static void main(String[] args) throws IOException {
        String usaCityFile = "data/uscities.csv";

        String[] durhamData = {"images/durham.png", 
                               "data/durham.vis",
                               "data/durham.graph"};
        String[] usaData = {"images/usa.png",
                            "data/usa.vis",
                            "data/usa.graph"};
        String[] simpleData = {"images/simple.png",
                               "data/simple.vis",
                               "data/simple.graph"};

        // Choose dataset for demonstration
        String[] data = simpleData;  // Change to usaData for full US network
        
        GraphProcessor gp = new GraphProcessor();
        gp.initialize(new FileInputStream(data[2]));
        
        Visualize viz = new Visualize(data[1], data[0]);
        GraphDemo demo = new GraphDemo(gp, viz);
        
        ArrayList<String> cities = demo.readData(usaCityFile);
        demo.userInteract(cities);
    }
}