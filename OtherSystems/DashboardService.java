package OtherSystems;

import Structures.AVLTree;
import Structures.Graph;
import Structures.UserHashMap;
import Models.Order;
import Models.Product;
import Models.SubOrder;
import Models.SystemSettings;

import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardService {
    private UserHashMap userMap;
    private CategoryRegistry categoryRegistry;
    private Map<String, Order> orderMap;
    private Graph graph;
    private SystemSettings systemSettings;

    public DashboardService(UserHashMap userMap,
                            CategoryRegistry categoryRegistry,
                            Map<String, Order> orderMap,
                            Graph graph,
                            SystemSettings systemSettings) {
        this.userMap = userMap;
        this.categoryRegistry = categoryRegistry;
        this.orderMap = orderMap;
        this.graph = graph;
        this.systemSettings = systemSettings;
    }

    public UserHashMap getUserMap() { return userMap; }
    public void setUserMap(UserHashMap userMap) { this.userMap = userMap; }

    public CategoryRegistry getCategoryRegistry() { return categoryRegistry; }
    public void setCategoryRegistry(CategoryRegistry categoryRegistry) { this.categoryRegistry = categoryRegistry; }

    public Map<String, Order> getOrderMap() { return orderMap; }
    public void setOrderMap(Map<String, Order> orderMap) { this.orderMap = orderMap; }

    public Graph getGraph() { return graph; }
    public void setGraph(Graph graph) { this.graph = graph; }

    public SystemSettings getSystemSettings() { return systemSettings; }
    public void setSystemSettings(SystemSettings systemSettings) { this.systemSettings = systemSettings; }

    public Map<String, Object> getBuyerOverview(String buyerID) {
        Map<String, Object> stats = new LinkedHashMap<>();
        int totalOrders = 0;
        int activeOrders = 0;
        double totalSpent = 0.0;

        if (orderMap != null && buyerID != null) {
            for (Order order : orderMap.values()) {
                if (buyerID.equals(order.getBuyerID())) {
                    totalOrders++;
                    if (!"CANCELLED".equalsIgnoreCase(order.getStatus())) {
                        totalSpent += order.getGrandTotal();
                    }
                    if ("PENDING".equalsIgnoreCase(order.getStatus()) || "IN_PROGRESS".equalsIgnoreCase(order.getStatus())) {
                        activeOrders++;
                    }
                }
            }
        }

        stats.put("totalOrders", totalOrders);
        stats.put("activeOrders", activeOrders);
        stats.put("totalSpent", totalSpent);
        stats.put("availableCategories", (categoryRegistry != null) ? categoryRegistry.listCategories().size() : 0);
        return stats;
    }

    public Map<String, Object> getSellerOverview(String sellerID) {
        Map<String, Object> stats = new LinkedHashMap<>();
        int activeListings = 0;
        int lowStockListings = 0;
        double totalStockKg = 0.0;
        double lowThreshold = (systemSettings != null) ? systemSettings.getLowStockKg() : 10.0;

        if (categoryRegistry != null && sellerID != null) {
            for (String cat : categoryRegistry.listCategories()) {
                AVLTree tree = categoryRegistry.getCategoryTree(cat);
                if (tree != null) {
                    for (Product p : tree.inOrderTraversal()) {
                        if (sellerID.equals(p.getSellerID())) {
                            activeListings++;
                            totalStockKg += p.getWeightKg();
                            if (p.getWeightKg() <= lowThreshold) {
                                lowStockListings++;
                            }
                        }
                    }
                }
            }
        }

        int pendingSubOrders = 0;
        double totalRevenue = 0.0;
        if (orderMap != null && sellerID != null) {
            for (Order order : orderMap.values()) {
                if (!"CANCELLED".equalsIgnoreCase(order.getStatus())) {
                    for (SubOrder sub : order.getSubOrdersBySeller(sellerID)) {
                        totalRevenue += sub.calculateTotal();
                        if (!"DELIVERED".equalsIgnoreCase(sub.getStatus()) && !"CANCELLED".equalsIgnoreCase(sub.getStatus())) {
                            pendingSubOrders++;
                        }
                    }
                }
            }
        }

        stats.put("activeListings", activeListings);
        stats.put("lowStockListings", lowStockListings);
        stats.put("totalStockKg", totalStockKg);
        stats.put("pendingSubOrders", pendingSubOrders);
        stats.put("totalRevenue", totalRevenue);
        return stats;
    }

    public Map<String, Object> getSystemMetrics() {
        Map<String, Object> metrics = new LinkedHashMap<>();
        int totalProducts = 0;
        if (categoryRegistry != null) {
            for (String cat : categoryRegistry.listCategories()) {
                AVLTree tree = categoryRegistry.getCategoryTree(cat);
                if (tree != null) {
                    totalProducts += tree.getSize();
                }
            }
        }

        double grossVolume = 0.0;
        if (orderMap != null) {
            for (Order order : orderMap.values()) {
                if (!"CANCELLED".equalsIgnoreCase(order.getStatus())) {
                    grossVolume += order.getGrandTotal();
                }
            }
        }

        metrics.put("totalUsers", (userMap != null) ? userMap.getSize() : 0);
        metrics.put("totalCategories", (categoryRegistry != null) ? categoryRegistry.listCategories().size() : 0);
        metrics.put("totalProducts", totalProducts);
        metrics.put("totalOrders", (orderMap != null) ? orderMap.size() : 0);
        metrics.put("grossOrderVolume", grossVolume);
        metrics.put("totalLocations", (graph != null) ? graph.getLocations().size() : 0);
        return metrics;
    }
}
