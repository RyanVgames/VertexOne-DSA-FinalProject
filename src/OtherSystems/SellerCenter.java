package OtherSystems;

import Structures.UserHashMap;
import Models.Order;
import Models.Product;
import Models.SubOrder;
import Models.User;

import java.util.ArrayList;
import java.util.List;

public class SellerCenter {
    private InventoryService inventoryService;
    private CheckoutAndOrder checkoutAndOrder;
    private UserHashMap userMap;

    public SellerCenter(InventoryService inventoryService,
                        CheckoutAndOrder checkoutAndOrder,
                        UserHashMap userMap) {
        this.inventoryService = inventoryService;
        this.checkoutAndOrder = checkoutAndOrder;
        this.userMap = userMap;
    }

    public InventoryService getInventoryService() { return inventoryService; }
    public void setInventoryService(InventoryService inventoryService) { this.inventoryService = inventoryService; }

    public CheckoutAndOrder getCheckoutAndOrder() { return checkoutAndOrder; }
    public void setCheckoutAndOrder(CheckoutAndOrder checkoutAndOrder) { this.checkoutAndOrder = checkoutAndOrder; }

    public UserHashMap getUserMap() { return userMap; }
    public void setUserMap(UserHashMap userMap) { this.userMap = userMap; }

    public Product publishListing(String sellerID, String productName, String category,
                                  double pricePerKilo, double weightKg,
                                  String harvestDate, String batchNum) {
        User seller = (userMap != null) ? userMap.get(sellerID) : null;
        String originLocID = (seller != null && seller.getLocationID() != null) ? seller.getLocationID() : "LOC-DEFAULT";

        String productID = generateProductID();
        Product product = new Product(
                productID,
                productName,
                category,
                sellerID,
                originLocID,
                pricePerKilo,
                weightKg,
                harvestDate,
                batchNum
        );

        inventoryService.addProduct(product);
        return product;
    }

    public boolean editListingPrice(String sellerID, String productID, double newPrice) {
        Product p = inventoryService.getProductLookupMap().get(productID);
        if (p == null || !sellerID.equals(p.getSellerID())) return false;
        return inventoryService.updateProductPrice(productID, newPrice);
    }

    public boolean restockListing(String sellerID, String productID, double additionalKg) {
        if (additionalKg <= 0) return false;
        Product p = inventoryService.getProductLookupMap().get(productID);
        if (p == null || !sellerID.equals(p.getSellerID())) return false;
        return inventoryService.updateProductStock(productID, p.getWeightKg() + additionalKg);
    }

    public boolean delistProduct(String sellerID, String productID) {
        Product p = inventoryService.getProductLookupMap().get(productID);
        if (p == null || !sellerID.equals(p.getSellerID())) return false;
        return inventoryService.removeProduct(productID);
    }

    public List<Product> getSellerListings(String sellerID) {
        List<Product> result = new ArrayList<>();
        if (sellerID == null) return result;
        for (Product p : inventoryService.getSortedListings("All")) {
            if (sellerID.equals(p.getSellerID())) {
                result.add(p);
            }
        }
        return result;
    }

    public List<SubOrder> getIncomingSubOrders(String sellerID) {
        List<SubOrder> result = new ArrayList<>();
        if (sellerID == null || checkoutAndOrder == null) return result;
        for (Order order : checkoutAndOrder.getSellerOrderHistory(sellerID)) {
            result.addAll(order.getSubOrdersBySeller(sellerID));
        }
        return result;
    }

    public boolean advanceSubOrderStatus(String sellerID, String orderID, String subOrderID, String nextStatus) {
        if (checkoutAndOrder == null) return false;
        Order order = checkoutAndOrder.getOrderDetails(orderID);
        if (order == null) return false;

        for (SubOrder sub : order.getSubOrders()) {
            if (sub.getSubOrderID().equals(subOrderID) && sellerID.equals(sub.getSellerID())) {
                sub.updateStatus(nextStatus);
                refreshParentOrderStatus(order);
                if (checkoutAndOrder.getFileStorageService() != null) {
                    checkoutAndOrder.getFileStorageService().saveOrders(checkoutAndOrder.getOrderMap());
                }
                return true;
            }
        }
        return false;
    }

    private void refreshParentOrderStatus(Order order) {
        boolean allDelivered = true;
        for (SubOrder sub : order.getSubOrders()) {
            if (!"DELIVERED".equalsIgnoreCase(sub.getStatus())) {
                allDelivered = false;
                break;
            }
        }
        if (allDelivered && !order.getSubOrders().isEmpty()) {
            order.setStatus("COMPLETED");
        } else {
            order.setStatus("IN_PROGRESS");
        }
    }

    private String generateProductID() {
        int counter = 101 + inventoryService.getProductLookupMap().size();
        String candidate = "PRD-" + counter;
        while (inventoryService.getProductLookupMap().containsKey(candidate)) {
            counter++;
            candidate = "PRD-" + counter;
        }
        return candidate;
    }
}