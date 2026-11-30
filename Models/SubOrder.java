package Models;

import java.util.ArrayList;
import java.util.List;

public class SubOrder {
    private String subOrderID;
    private String sellerID;
    private String originLocationID;
    private String destinationLocationID;
    private List<OrderItem> items;
    private List<String> routePath;
    private double deliveryFee;
    private String status;

    public SubOrder() {
        this.items = new ArrayList<>();
        this.routePath = new ArrayList<>();
        this.status = "PENDING";
    }

    public SubOrder(String subOrderID, String sellerID, String originLocationID,
                    String destinationLocationID, List<OrderItem> items,
                    List<String> routePath, double deliveryFee, String status) {
        this.subOrderID = subOrderID;
        this.sellerID = sellerID;
        this.originLocationID = originLocationID;
        this.destinationLocationID = destinationLocationID;
        this.items = (items != null) ? items : new ArrayList<>();
        this.routePath = (routePath != null) ? routePath : new ArrayList<>();
        this.deliveryFee = deliveryFee;
        this.status = status;
    }

    public String getSubOrderID() {
        return subOrderID;
    }

    public void setSubOrderID(String subOrderID) {
        this.subOrderID = subOrderID;
    }

    public String getSellerID() {
        return sellerID;
    }

    public void setSellerID(String sellerID) {
        this.sellerID = sellerID;
    }

    public String getOriginLocationID() {
        return originLocationID;
    }

    public void setOriginLocationID(String originLocationID) {
        this.originLocationID = originLocationID;
    }

    public String getDestinationLocationID() {
        return destinationLocationID;
    }

    public void setDestinationLocationID(String destinationLocationID) {
        this.destinationLocationID = destinationLocationID;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = (items != null) ? items : new ArrayList<>();
    }

    public List<String> getRoutePath() {
        return routePath;
    }

    public void setRoutePath(List<String> routePath) {
        this.routePath = (routePath != null) ? routePath : new ArrayList<>();
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double calculateTotal() {
        double itemsSum = 0.0;
        if (items != null) {
            for (OrderItem item : items) {
                itemsSum += item.getLineTotal();
            }
        }
        return itemsSum + deliveryFee;
    }

    public void updateStatus(String newStatus) {
        if (newStatus != null && !newStatus.trim().isEmpty()) {
            this.status = newStatus.trim();
        }
    }
}
