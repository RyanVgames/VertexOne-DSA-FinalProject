package OtherSystems;

import Structures.AVLTree;
import Structures.Graph;
import Structures.UserHashMap;
import Models.Location;
import Models.Order;
import Models.Product;
import Models.RouteEdge;
import Models.SystemSettings;
import Models.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileStorageService {
    private String dataDirectoryPath;
    private String usersFileName;
    private String productsFileName;
    private String ordersFileName;
    private String locationsFileName;
    private String routesFileName;
    private String settingsFileName;

    public FileStorageService() {
        this("data");
    }

    public FileStorageService(String dataDirectoryPath) {
        this.dataDirectoryPath = (dataDirectoryPath != null && !dataDirectoryPath.isEmpty()) ? dataDirectoryPath : "data";
        this.usersFileName = "users.txt";
        this.productsFileName = "products.txt";
        this.ordersFileName = "orders.txt";
        this.locationsFileName = "locations.txt";
        this.routesFileName = "routes.txt";
        this.settingsFileName = "settings.txt";
        ensureDirectoryExists();
    }

    private void ensureDirectoryExists() {
        File dir = new File(dataDirectoryPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private File getFile(String fileName) {
        ensureDirectoryExists();
        return new File(dataDirectoryPath, fileName);
    }

    public String getDataDirectoryPath() { return dataDirectoryPath; }
    public void setDataDirectoryPath(String dataDirectoryPath) {
        this.dataDirectoryPath = dataDirectoryPath;
        ensureDirectoryExists();
    }

    public String getUsersFileName() {
        return usersFileName;
    }
    public void setUsersFileName(String usersFileName) { this.usersFileName = usersFileName; }

    public String getProductsFileName() { return productsFileName; }
    public void setProductsFileName(String productsFileName) { this.productsFileName = productsFileName; }

    public String getOrdersFileName() { return ordersFileName; }
    public void setOrdersFileName(String ordersFileName) { this.ordersFileName = ordersFileName; }

    public String getLocationsFileName() { return locationsFileName; }
    public void setLocationsFileName(String locationsFileName) { this.locationsFileName = locationsFileName; }

    public String getRoutesFileName() { return routesFileName; }
    public void setRoutesFileName(String routesFileName) { this.routesFileName = routesFileName; }

    public String getSettingsFileName() { return settingsFileName; }
    public void setSettingsFileName(String settingsFileName) { this.settingsFileName = settingsFileName; }

    public void saveUsers(UserHashMap userMap) {
        if (userMap == null) return;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getFile(usersFileName)))) {
            for (User user : userMap.values()) {
                writer.write(user.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public UserHashMap loadUsers() {
        UserHashMap map = new UserHashMap();
        File file = getFile(usersFileName);
        if (!file.exists()) return map;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                User user = User.fromFileString(line);
                if (user != null && user.getUserID() != null) {
                    map.put(user.getUserID(), user);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return map;
    }

    public void saveProducts(CategoryRegistry categoryRegistry) {
        if (categoryRegistry == null) return;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getFile(productsFileName)))) {
            for (String cat : categoryRegistry.listCategories()) {
                AVLTree tree = categoryRegistry.getCategoryTree(cat);
                if (tree != null) {
                    for (Product product : tree.inOrderTraversal()) {
                        writer.write(product.toFileString());
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving products: " + e.getMessage());
        }
    }

    public void loadProducts(CategoryRegistry categoryRegistry, Map<String, Product> productLookupMap) {
        if (categoryRegistry == null) return;
        File file = getFile(productsFileName);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Product p = Product.fromFileString(line);
                if (p != null && p.getProductID() != null) {
                    String cat = (p.getCategoryName() == null || p.getCategoryName().isEmpty())
                            ? "General" : p.getCategoryName();
                    categoryRegistry.createCategory(cat);
                    categoryRegistry.getCategoryTree(cat).insert(p);
                    if (productLookupMap != null) {
                        productLookupMap.put(p.getProductID(), p);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
    }

    public void saveOrders(Map<String, Order> orderMap) {
        if (orderMap == null) return;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getFile(ordersFileName)))) {
            for (Order order : orderMap.values()) {
                writer.write(order.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving orders: " + e.getMessage());
        }
    }

    public Map<String, Order> loadOrders() {
        Map<String, Order> map = new HashMap<>();
        File file = getFile(ordersFileName);
        if (!file.exists()) return map;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Order order = Order.fromFileString(line);
                if (order != null && order.getOrderID() != null) {
                    map.put(order.getOrderID(), order);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading orders: " + e.getMessage());
        }
        return map;
    }

    public void saveGraph(Graph graph) {
        if (graph == null) return;
        try (BufferedWriter locWriter = new BufferedWriter(new FileWriter(getFile(locationsFileName)))) {
            for (Location loc : graph.getLocations().values()) {
                locWriter.write(loc.toFileString());
                locWriter.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving locations: " + e.getMessage());
        }

        try (BufferedWriter routeWriter = new BufferedWriter(new FileWriter(getFile(routesFileName)))) {
            for (List<RouteEdge> edges : graph.getAdjacencyList().values()) {
                for (RouteEdge edge : edges) {
                    routeWriter.write(edge.toFileString());
                    routeWriter.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving routes: " + e.getMessage());
        }
    }

    public Graph loadGraph() {
        Graph graph = new Graph();
        File locFile = getFile(locationsFileName);
        if (locFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(locFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Location loc = Location.fromFileString(line);
                    if (loc != null) {
                        graph.addLocation(loc);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading locations: " + e.getMessage());
            }
        }

        File routeFile = getFile(routesFileName);
        if (routeFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(routeFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    RouteEdge edge = RouteEdge.fromFileString(line);
                    if (edge != null) {
                        // Stored edges already include reverse direction if saved from adjacencyList
                        graph.addRoute(edge, false);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading routes: " + e.getMessage());
            }
        }
        return graph;
    }

    public void saveSettings(SystemSettings settings) {
        if (settings == null) return;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getFile(settingsFileName)))) {
            writer.write(settings.toFileString());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error saving settings: " + e.getMessage());
        }
    }

    public SystemSettings loadSettings() {
        File file = getFile(settingsFileName);
        if (!file.exists()) return new SystemSettings();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            SystemSettings parsed = SystemSettings.fromFileString(line);
            return (parsed != null) ? parsed : new SystemSettings();
        } catch (IOException e) {
            System.err.println("Error loading settings: " + e.getMessage());
            return new SystemSettings();
        }
    }
}
