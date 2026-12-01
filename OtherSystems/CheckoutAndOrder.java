package OtherSystems;

import Structures.Graph;
import Structures.UserHashMap;
import Models.CartItem;
import Models.Order;
import Models.OrderItem;
import Models.Product;
import Models.SubOrder;
import Models.SystemSettings;
import Models.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CheckoutAndOrder {
    private Map<String, Order> orderMap;
    private ShopCartService cartService;
    private InventoryService inventoryService;
    private UserHashMap userMap;
    private Graph graph;
    private SystemSettings systemSettings;
    private FileStorageService fileStorageService;

    public CheckoutAndOrder(Map<String, Order> orderMap,
                            ShopCartService cartService,
                            InventoryService inventoryService,
                            UserHashMap userMap,
                            Graph graph,
                            SystemSettings systemSettings,
                            FileStorageService fileStorageService) {
        this.orderMap = (orderMap != null) ? orderMap : new LinkedHashMap<>();
        this.cartService = cartService;
        this.inventoryService = inventoryService;
        this.userMap = userMap;
        this.graph = graph;
        this.systemSettings = (systemSettings != null) ? systemSettings : new SystemSettings();
        this.fileStorageService = fileStorageService;
    }

    public Map<String, Order> getOrderMap() { return orderMap; }
    public void setOrderMap(Map<String, Order> orderMap) { this.orderMap = orderMap; }

    public ShopCartService getCartService() { return cartService; }
    public void setCartService(ShopCartService cartService) { this.cartService = cartService; }

    public InventoryService getInventoryService() { return inventoryService; }
    public void setInventoryService(InventoryService inventoryService) { this.inventoryService = inventoryService; }

    public UserHashMap getUserMap() { return userMap; }
    public void setUserMap(UserHashMap userMap) { this.userMap = userMap; }

    public Graph getGraph() { return graph; }
    public void setGraph(Graph graph) { this.graph = graph; }

    public SystemSettings getSystemSettings() { return systemSettings; }
    public void setSystemSettings(SystemSettings systemSettings) { this.systemSettings = systemSettings; }

    public FileStorageService getFileStorageService() { return fileStorageService; }
    public void setFileStorageService(FileStorageService fileStorageService) { this.fileStorageService = fileStorageService; }

    public Order checkout(String buyerID) {
        User buyer = (userMap != null) ? userMap.get(buyerID) : null;
        if (buyer == null) return null;

        List<CartItem> cartItems = cartService.getCartSummary(buyerID);
        if (cartItems.isEmpty()) return null;

        // 1. Validate stock for every item before committing
        Map<String, Product> lookup = inventoryService.getProductLookupMap();
        for (CartItem ci : cartItems) {
            Product p = lookup.get(ci.getProductID());
            if (p == null || !p.hasEnoughStock(ci.getWeightKg())) {
                return null;
            }
        }

        // 2. Group cart items by sellerID
        Map<String, List<CartItem>> bySeller = new LinkedHashMap<>();
        for (CartItem ci : cartItems) {
            bySeller.computeIfAbsent(ci.getSellerID(), k -> new ArrayList<>()).add(ci);
        }

        String orderID = generateOrderID();
        String destinationLocID = buyer.getLocationID();
        List<SubOrder> subOrders = new ArrayList<>();
        int subIndex = 1;

        for (Map.Entry<String, List<CartItem>> entry : bySeller.entrySet()) {
            String sellerID = entry.getKey();
            List<CartItem> sellerItems = entry.getValue();
            String originLocID = sellerItems.get(0).getOriginLocationID();

            List<OrderItem> orderItems = new ArrayList<>();
            double subWeightKg = 0.0;

            for (CartItem ci : sellerItems) {
                Product p = lookup.get(ci.getProductID());
                p.deductWeight(ci.getWeightKg());
                subWeightKg += ci.getWeightKg();
                orderItems.add(new OrderItem(
                        ci.getProductID(),
                        ci.getProductName(),
                        ci.getSellerID(),
                        ci.getOriginLocationID(),
                        ci.getWeightKg(),
                        ci.getPricePerKilo(),
                        ci.getLineTotal()
                ));
            }

            List<String> routePath = (graph != null)
                    ? graph.getShortestPath(originLocID, destinationLocID)
                    : new ArrayList<>();
            double deliveryFee = (graph != null)
                    ? Math.max(0.0, graph.calculateDeliveryFee(originLocID, destinationLocID, subWeightKg, systemSettings))
                    : 0.0;

            String subOrderID = orderID + "-S" + subIndex++;
            subOrders.add(new SubOrder(
                    subOrderID,
                    sellerID,
                    originLocID,
                    destinationLocID,
                    orderItems,
                    routePath,
                    deliveryFee,
                    "PENDING"
            ));
        }

        Order order = new Order(orderID, buyerID, LocalDateTime.now().toString(), subOrders, 0.0, "PENDING");
        order.calculateGrandTotal();

        orderMap.put(orderID, order);
        cartService.clearCart(buyerID);

        if (fileStorageService != null) {
            fileStorageService.saveProducts(inventoryService.getCategoryRegistry());
            fileStorageService.saveOrders(orderMap);
        }
        return order;
    }

    public boolean cancelOrder(String orderID) {
        Order order = orderMap.get(orderID);
        if (order == null || "CANCELLED".equalsIgnoreCase(order.getStatus())
                || "COMPLETED".equalsIgnoreCase(order.getStatus())) {
            return false;
        }

        Map<String, Product> lookup = inventoryService.getProductLookupMap();
        for (SubOrder sub : order.getSubOrders()) {
            sub.updateStatus("CANCELLED");
            for (OrderItem item : sub.getItems()) {
                Product p = lookup.get(item.getProductID());
                if (p != null) {
                    p.restoreWeight(item.getWeightKg());
                }
            }
        }
        order.setStatus("CANCELLED");

        if (fileStorageService != null) {
            fileStorageService.saveProducts(inventoryService.getCategoryRegistry());
            fileStorageService.saveOrders(orderMap);
        }
        return true;
    }

    public List<Order> getBuyerOrderHistory(String buyerID) {
        List<Order> result = new ArrayList<>();
        if (buyerID == null) return result;
        for (Order order : orderMap.values()) {
            if (buyerID.equals(order.getBuyerID())) {
                result.add(order);
            }
        }
        return result;
    }

    public List<Order> getSellerOrderHistory(String sellerID) {
        List<Order> result = new ArrayList<>();
        if (sellerID == null) return result;
        for (Order order : orderMap.values()) {
            if (!order.getSubOrdersBySeller(sellerID).isEmpty()) {
                result.add(order);
            }
        }
        return result;
    }

    public Order getOrderDetails(String orderID) {
        return orderMap.get(orderID);
    }

    private String generateOrderID() {
        int counter = 5001 + orderMap.size();
        String candidate = "ORD-" + counter;
        while (orderMap.containsKey(candidate)) {
            counter++;
            candidate = "ORD-" + counter;
        }
        return candidate;
    }
}
