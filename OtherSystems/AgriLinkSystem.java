package OtherSystems;

import Structures.Graph;
import Structures.UserHashMap;
import Models.Location;
import Models.Order;
import Models.Product;
import Models.RouteEdge;
import Models.SystemSettings;
import Models.User;

import java.util.HashMap;
import java.util.Map;

public class AgriLinkSystem {
    private AuthService authService;
    private UserAccountService userAccountService;
    private CategoryRegistry categoryRegistry;
    private InventoryService inventoryService;
    private SellerCenter sellerCenter;
    private ShopCartService shopcartService;
    private CheckoutAndOrder checkoutAndOrder;
    private DashboardService dashboardService;
    private FileStorageService fileStorageService;
    private SystemSettings systemSettings;
    private Graph graph;

    public AgriLinkSystem() {
        initializeSystem();
    }

    public AuthService getAuthService() { return authService; }
    public UserAccountService getUserAccountService() { return userAccountService; }
    public CategoryRegistry getCategoryRegistry() { return categoryRegistry; }
    public InventoryService getInventoryService() { return inventoryService; }
    public SellerCenter getSellerCenter() { return sellerCenter; }
    public ShopCartService getCartService() { return shopcartService; }
    public CheckoutAndOrder getCheckoutAndOrder() { return checkoutAndOrder; }
    public DashboardService getDashboardService() { return dashboardService; }
    public FileStorageService getFileStorageService() { return fileStorageService; }
    public SystemSettings getSystemSettings() { return systemSettings; }
    public Graph getGraph() { return graph; }

    public void initializeSystem() {
        this.fileStorageService = new FileStorageService("data");
        this.systemSettings = fileStorageService.loadSettings();
        this.fileStorageService.setDataDirectoryPath(systemSettings.getDataDirectoryPath());

        UserHashMap userMap = fileStorageService.loadUsers();
        this.graph = fileStorageService.loadGraph();
        Map<String, Order> orderMap = fileStorageService.loadOrders();

        this.categoryRegistry = new CategoryRegistry();
        Map<String, Product> productLookupMap = new HashMap<>();
        fileStorageService.loadProducts(categoryRegistry, productLookupMap);

        if (graph.getLocations().isEmpty()) {
            seedDefaultGraph();
        }
        if (userMap.getSize() == 0) {
            seedDefaultUsers(userMap);
        }

        this.authService = new AuthService(userMap, fileStorageService);
        this.userAccountService = new UserAccountService(userMap, fileStorageService);
        this.inventoryService = new InventoryService(categoryRegistry, productLookupMap, fileStorageService);
        this.shopcartService = new ShopCartService(productLookupMap);
        this.checkoutAndOrder = new CheckoutAndOrder(
                orderMap, shopcartService, inventoryService, userMap, graph, systemSettings, fileStorageService
        );
        this.sellerCenter = new SellerCenter(inventoryService, checkoutAndOrder, userMap);
        this.dashboardService = new DashboardService(userMap, categoryRegistry, orderMap, graph, systemSettings);

        if (productLookupMap.isEmpty()) {
            seedDefaultProducts();
        }
    }

    public void shutdownAndSave() {
        if (fileStorageService == null) return;
        if (authService != null) fileStorageService.saveUsers(authService.getUserMap());
        if (categoryRegistry != null) fileStorageService.saveProducts(categoryRegistry);
        if (checkoutAndOrder != null) fileStorageService.saveOrders(checkoutAndOrder.getOrderMap());
        if (graph != null) fileStorageService.saveGraph(graph);
        if (systemSettings != null) fileStorageService.saveSettings(systemSettings);
    }

    private void seedDefaultGraph() {
        graph.addLocation(new Location("LOC-BOAC", "Boac Public Market", "Boac", "Market Hub"));
        graph.addLocation(new Location("LOC-MOGPOG", "Mogpog Town Center", "Mogpog", "Municipal Hub"));
        graph.addLocation(new Location("LOC-GASAN", "Gasan Coastal Hub", "Gasan", "Municipal Hub"));
        graph.addLocation(new Location("LOC-STACRUZ", "Sta. Cruz Trading Post", "Sta. Cruz", "Trading Post"));
        graph.addLocation(new Location("LOC-BUENAVISTA", "Buenavista Depot", "Buenavista", "Depot"));
        graph.addLocation(new Location("LOC-TORRIJOS", "Torrijos Highland Hub", "Torrijos", "Farm Hub"));

        graph.addRoute(new RouteEdge("LOC-BOAC", "LOC-MOGPOG", 6.5, 35.0, 6.5));
        graph.addRoute(new RouteEdge("LOC-BOAC", "LOC-GASAN", 15.0, 50.0, 15.0));
        graph.addRoute(new RouteEdge("LOC-MOGPOG", "LOC-STACRUZ", 24.0, 75.0, 24.0));
        graph.addRoute(new RouteEdge("LOC-GASAN", "LOC-BUENAVISTA", 18.0, 60.0, 18.0));
        graph.addRoute(new RouteEdge("LOC-STACRUZ", "LOC-TORRIJOS", 22.0, 70.0, 22.0));
        graph.addRoute(new RouteEdge("LOC-BUENAVISTA", "LOC-TORRIJOS", 26.0, 80.0, 26.0));
        fileStorageService.saveGraph(graph);
    }

    private void seedDefaultUsers(UserHashMap userMap) {
        userMap.put("FRM-1001", new User("FRM-1001", "M. Santos", "09171234567", "LOC-BOAC", "Farmer", User.hashText("1234")));
        userMap.put("BUY-1002", new User("BUY-1002", "A. Reyes", "09187654321", "LOC-MOGPOG", "Buyer", User.hashText("1234")));
        userMap.put("ADM-1003", new User("ADM-1003", "System Admin", "admin@agrilink.local", "LOC-BOAC", "Admin", User.hashText("admin")));
        fileStorageService.saveUsers(userMap);
    }

    private void seedDefaultProducts() {
        sellerCenter.publishListing("FRM-1001", "Red Onions", "Vegetables", 110.0, 85.0, "2026-11-20", "BCH-01");
        sellerCenter.publishListing("FRM-1001", "Calamansi", "Fruits", 45.0, 140.0, "2026-11-22", "BCH-02");
        sellerCenter.publishListing("FRM-1001", "Saba Banana", "Fruits", 28.5, 320.0, "2026-11-23", "BCH-03");
        sellerCenter.publishListing("FRM-1001", "Sweet Potato", "Root Crops", 32.0, 210.0, "2026-11-24", "BCH-04");
    }
}
