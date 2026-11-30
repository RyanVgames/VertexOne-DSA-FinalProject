package Models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String orderID;
    private String buyerID;
    private String createdAt;
    private List<SubOrder> subOrders;
    private double grandTotal;
    private String status;

    public Order() {
        this.createdAt = LocalDateTime.now().toString();
        this.subOrders = new ArrayList<>();
        this.status = "PENDING";
    }

    public Order(String orderID, String buyerID, String createdAt,
                 List<SubOrder> subOrders, double grandTotal, String status) {
        this.orderID = orderID;
        this.buyerID = buyerID;
        this.createdAt = (createdAt != null && !createdAt.isEmpty()) ? createdAt : LocalDateTime.now().toString();
        this.subOrders = (subOrders != null) ? subOrders : new ArrayList<>();
        this.grandTotal = grandTotal;
        this.status = status;
    }

    public String getOrderID() {
        return orderID;
    }

    public void setOrderID(String orderID) {
        this.orderID = orderID;
    }

    public String getBuyerID() {
        return buyerID;
    }

    public void setBuyerID(String buyerID) {
        this.buyerID = buyerID;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<SubOrder> getSubOrders() {
        return subOrders;
    }

    public void setSubOrders(List<SubOrder> subOrders) {
        this.subOrders = (subOrders != null) ? subOrders : new ArrayList<>();
    }

    public double getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(double grandTotal) {
        this.grandTotal = grandTotal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double calculateGrandTotal() {
        double sum = 0.0;
        if (subOrders != null) {
            for (SubOrder sub : subOrders) {
                sum += sub.calculateTotal();
            }
        }
        this.grandTotal = sum;
        return this.grandTotal;
    }

    public List<SubOrder> getSubOrdersBySeller(String sellerID) {
        List<SubOrder> result = new ArrayList<>();
        if (sellerID == null || subOrders == null) return result;
        for (SubOrder sub : subOrders) {
            if (sellerID.equals(sub.getSellerID())) {
                result.add(sub);
            }
        }
        return result;
    }

    public List<SubOrder> getSubOrdersByBuyer(String targetBuyerID) {
        List<SubOrder> result = new ArrayList<>();
        if (targetBuyerID == null || !targetBuyerID.equals(this.buyerID) || subOrders == null) {
            return result;
        }
        result.addAll(subOrders);
        return result;
    }

    public String toFileString() {
        StringBuilder sb = new StringBuilder();
        sb.append(escape(orderID)).append("|")
                .append(escape(buyerID)).append("|")
                .append(escape(createdAt)).append("|")
                .append(grandTotal).append("|")
                .append(escape(status)).append("|");

        if (subOrders != null) {
            for (int i = 0; i < subOrders.size(); i++) {
                if (i > 0) sb.append(";");
                SubOrder s = subOrders.get(i);
                sb.append(escape(s.getSubOrderID())).append(",")
                        .append(escape(s.getSellerID())).append(",")
                        .append(escape(s.getOriginLocationID())).append(",")
                        .append(escape(s.getDestinationLocationID())).append(",")
                        .append(s.getDeliveryFee()).append(",")
                        .append(escape(s.getStatus())).append(",")
                        .append(encodeStringList(s.getRoutePath())).append(",")
                        .append(encodeItems(s.getItems()));
            }
        }
        return sb.toString();
    }

    public static Order fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split("\\|", -1);
        if (parts.length < 6) return null;
        try {
            String orderID = unescape(parts[0]);
            String buyerID = unescape(parts[1]);
            String createdAt = unescape(parts[2]);
            double grandTotal = Double.parseDouble(parts[3].trim());
            String status = unescape(parts[4]);

            List<SubOrder> subs = new ArrayList<>();
            if (!parts[5].isEmpty()) {
                String[] subTokens = parts[5].split(";");
                for (String token : subTokens) {
                    String[] fields = token.split(",", -1);
                    if (fields.length >= 8) {
                        SubOrder sub = new SubOrder(
                                unescape(fields[0]),
                                unescape(fields[1]),
                                unescape(fields[2]),
                                unescape(fields[3]),
                                decodeItems(fields[7]),
                                decodeStringList(fields[6]),
                                Double.parseDouble(fields[4].trim()),
                                unescape(fields[5])
                        );
                        subs.add(sub);
                    }
                }
            }
            return new Order(orderID, buyerID, createdAt, subs, grandTotal, status);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String encodeStringList(List<String> list) {
        if (list == null || list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append("~");
            sb.append(escape(list.get(i)));
        }
        return sb.toString();
    }

    private static List<String> decodeStringList(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String s : raw.split("~")) {
            out.add(unescape(s));
        }
        return out;
    }

    private static String encodeItems(List<OrderItem> items) {
        if (items == null || items.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append("^");
            OrderItem it = items.get(i);
            sb.append(escape(it.getProductID())).append(":")
                    .append(escape(it.getProductName())).append(":")
                    .append(escape(it.getSellerID())).append(":")
                    .append(escape(it.getOriginLocationID())).append(":")
                    .append(it.getWeightKg()).append(":")
                    .append(it.getPricePerKilo()).append(":")
                    .append(it.getLineTotal());
        }
        return sb.toString();
    }

    private static List<OrderItem> decodeItems(String raw) {
        List<OrderItem> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String entry : raw.split("\\^")) {
            String[] f = entry.split(":", -1);
            if (f.length >= 7) {
                out.add(new OrderItem(
                        unescape(f[0]),
                        unescape(f[1]),
                        unescape(f[2]),
                        unescape(f[3]),
                        Double.parseDouble(f[4].trim()),
                        Double.parseDouble(f[5].trim()),
                        Double.parseDouble(f[6].trim())
                ));
            }
        }
        return out;
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("|", "\\p");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                out.append(next == 'p' ? '|' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
