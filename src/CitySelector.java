import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

/**
 * Interactive city selection dialog with search functionality.
 * Provides a user-friendly interface for selecting start and destination cities.
 * 
 * @author Iurii Beliaev - Enhanced user interface and search functionality
 * @author Brandon Fain - Original dialog structure
 */
public class CitySelector extends JPanel {
    private JTextField searchField;
    private JList<String> citiesList;
    private DefaultListModel<String> listModel;
    private ArrayList<String> allCities;
    private String selectedCity;
    private JDialog dialog;

    /**
     * Creates a new city selector with the given list of cities.
     * 
     * @param cities list of available cities
     */
    public CitySelector(ArrayList<String> cities) {
        this.allCities = cities;
        this.setLayout(new BorderLayout());
        
        // Initialize components
        searchField = new JTextField(20);
        listModel = new DefaultListModel<>();
        citiesList = new JList<>(listModel);
        citiesList.setVisibleRowCount(10);
        
        // Add all cities initially
        updateList("");
        
        // Add search functionality
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateList(searchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateList(searchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateList(searchField.getText()); }
        });
        
        // Add double-click functionality
        citiesList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && citiesList.getSelectedValue() != null) {
                    selectedCity = citiesList.getSelectedValue();
                    if (dialog != null) {
                        dialog.dispose();
                    }
                }
            }
        });
        
        // Layout components
        this.add(new JLabel("Search:"), BorderLayout.NORTH);
        this.add(searchField, BorderLayout.CENTER);
        this.add(new JScrollPane(citiesList), BorderLayout.SOUTH);
    }
    
    /**
     * Updates the displayed city list based on search text.
     * Limits results to 100 cities for performance.
     * 
     * @param searchText text to filter cities by
     */
    private void updateList(String searchText) {
        listModel.clear();
        String search = searchText.toLowerCase();
        
        for (String city : allCities) {
            if (city.toLowerCase().contains(search)) {
                listModel.addElement(city);
                if (listModel.size() >= 100) break; // Performance limit
            }
        }
    }
    
    /**
     * Returns the currently selected city.
     * 
     * @return selected city name or null if none selected
     */
    public String getSelectedCity() {
        return selectedCity;
    }
    
    /**
     * Shows a modal dialog for city selection.
     * 
     * @param cities list of available cities
     * @param title dialog title
     * @return selected city name or null if dialog cancelled
     */
    public static String showDialog(ArrayList<String> cities, String title) {
        JFrame parent = null;
        CitySelector selector = new CitySelector(cities);
        JDialog dialog = new JDialog(parent, title, true);
        selector.dialog = dialog;
        
        dialog.setContentPane(selector);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        
        return selector.getSelectedCity();
    }
    
    /**
     * Example usage and testing method.
     */
    public static void main(String[] args) {
        // Sample city data for testing
        ArrayList<String> cities = new ArrayList<>();
        cities.add("New York, NY");
        cities.add("Los Angeles, CA");
        cities.add("Chicago, IL");
        cities.add("Houston, TX");
        cities.add("Phoenix, AZ");
        
        SwingUtilities.invokeLater(() -> {
            String selected = CitySelector.showDialog(cities, "Select City");
            if (selected != null) {
                System.out.println("Selected: " + selected);
            }
        });
    }
}