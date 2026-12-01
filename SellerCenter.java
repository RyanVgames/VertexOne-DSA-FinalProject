package agrilink.sellerintegration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public final class SellerCenter {
    private InventoryService inventoryService;
    private CheckoutAndOrder checkoutAndOrder;
    private UserHashMap userMap;

    public SellerCenter(InventoryService inventoryService, CheckoutAndOrder checkoutAndOrder, UserHashMap userMap) {
        this.inventoryService = Objects.requireNonNull(inventoryService);
        this.checkoutAndOrder = Objects.requireNonNull(checkoutAndOrder);
        this.userMap = Objects.requireNonNull(userMap);
        requireSharedStorage(inventoryService, checkoutAndOrder, userMap);
    }
    private static void requireSharedStorage(InventoryService inventory, CheckoutAndOrder checkout, UserHashMap users) {
        if (inventory.storage() != checkout.storage() || users.storage() != checkout.storage()) throw new IllegalArgumentException("All services must share one storage instance.");
    }
    public synchronized InventoryService getInventoryService() { return inventoryService; }
    public synchronized void setInventoryService(InventoryService value) {
        requireSharedStorage(Objects.requireNonNull(value), checkoutAndOrder, userMap);
        inventoryService = value;
    }
    public synchronized CheckoutAndOrder getCheckoutAndOrder() { return checkoutAndOrder; }
    public synchronized void setCheckoutAndOrder(CheckoutAndOrder value) {
        requireSharedStorage(inventoryService, Objects.requireNonNull(value), userMap);
        checkoutAndOrder = value;
    }
    public synchronized UserHashMap getUserMap() { return userMap; }
    public synchronized void setUserMap(UserHashMap value) {
        requireSharedStorage(inventoryService, checkoutAndOrder, Objects.requireNonNull(value));
        userMap = value;
    }
    private User requireSeller(String sellerID) {
        User u = userMap.get(Values.text(sellerID));
        if (u == null || !u.isSeller()) throw new IllegalArgumentException("A valid seller account is required.");
        return u;
    }
    public synchronized Product publishListing(String sellerID, int productID, String productName, String category, String originLocationID, BigDecimal pricePerKilo, BigDecimal weightKg, LocalDate harvestDate, String batchNum) {
        requireSeller(sellerID);
        return inventoryService.addProduct(sellerID, new Product(productID, productName, category, sellerID, originLocationID, pricePerKilo, weightKg, harvestDate, batchNum, true));
    }
    public synchronized Product editListingPrice(String sellerID, int productID, BigDecimal pricePerKilo) {
        requireSeller(sellerID);
        return inventoryService.updateProductPrice(sellerID, productID, pricePerKilo);
    }
    public synchronized Product restockListing(String sellerID, int productID, BigDecimal addedWeightKg) {
        requireSeller(sellerID);
        return inventoryService.updateProductStock(sellerID, productID, addedWeightKg);
    }
    public synchronized void delistProduct(String sellerID, int productID) {
        requireSeller(sellerID);
        inventoryService.removeProduct(sellerID, productID);
    }
    public synchronized List<Product> getSellerListings(String sellerID) {
        requireSeller(sellerID);
        return inventoryService.getSellerListings(sellerID);
    }
    public synchronized List<SubOrder> getSellerOrders(String sellerID) {
        requireSeller(sellerID);
        return checkoutAndOrder.getSellerOrderHistory(sellerID);
    }
    private static ArrayDeque<SubOrder> pendingQueue(List<SubOrder> history) {
        ArrayDeque<SubOrder> queue = new ArrayDeque<>();
        history.stream().filter(s -> s.status() == OrderStatus.PENDING).forEach(queue::offer);
        return queue;
    }
    public synchronized List<SubOrder> getIncomingSubOrders(String sellerID) { return List.copyOf(pendingQueue(getSellerOrders(sellerID))); }
    public synchronized SubOrder findOrder(String sellerID, long subOrderID) {
        return getSellerOrders(sellerID).stream().filter(s -> s.subOrderID() == subOrderID).findFirst().orElseThrow(() -> new IllegalArgumentException("Suborder not found for this seller."));
    }
    public synchronized SubOrder confirmNextOrder(String sellerID) {
        requireSeller(sellerID);
        return checkoutAndOrder.storage().change(s -> {
            SubOrder first = pendingQueue(CheckoutAndOrder.sellerHistory(s, sellerID)).poll();
            if (first == null) throw new IllegalStateException("No eligible pending suborders.");
            return replace(s, first, OrderStatus.CONFIRMED);
        });
    }
    public synchronized SubOrder advanceSubOrderStatus(String sellerID, long subOrderID) {
        requireSeller(sellerID);
        return checkoutAndOrder.storage().change(s -> {
            List<SubOrder> history = CheckoutAndOrder.sellerHistory(s, sellerID);
            SubOrder sub = history.stream().filter(x -> x.subOrderID() == subOrderID).findFirst().orElseThrow(() -> new IllegalArgumentException("Suborder not found for this seller."));
            OrderStatus next = switch (sub.status()) {
                case PENDING -> {
                    SubOrder first = pendingQueue(history).peek();
                    if (first == null || first.subOrderID() != subOrderID) throw new IllegalStateException("Confirm the oldest pending suborder first.");
                    yield OrderStatus.CONFIRMED;
                }
                case CONFIRMED -> OrderStatus.IN_TRANSIT;
                case IN_TRANSIT -> OrderStatus.DELIVERED;
                default -> throw new IllegalStateException("Suborder cannot be advanced from " + sub.status());
            };
            return replace(s, sub, next);
        });
    }
    private static SubOrder replace(FileStorageService.State s, SubOrder sub, OrderStatus next) {
        SubOrder updated = sub.updateStatus(next);
        Order order = s.orders.get(sub.orderID());
        s.orders.put(order.orderID(), order.replace(updated));
        return updated;
    }
}
