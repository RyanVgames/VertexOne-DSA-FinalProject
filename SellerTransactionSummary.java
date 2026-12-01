package agrilink.sellerintegration;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class SellerTransactionSummary {
    public record ProductSales(int productID, String productName, BigDecimal quantity, BigDecimal revenue) {}
    public record Summary(int pendingOrders, int activeOrders, int deliveredOrders, int cancelledOrders, BigDecimal quantitySold, BigDecimal revenue, List<ProductSales> products) {
        public Summary { products = List.copyOf(products); }
    }
    private final SellerCenter sellerCenter;
    public SellerTransactionSummary(SellerCenter sellerCenter) { this.sellerCenter = Objects.requireNonNull(sellerCenter); }
    public Summary summarize(String sellerID) { return summarize(sellerID, null, null, ZoneId.systemDefault()); }
    public Summary summarize(String sellerID, LocalDate from, LocalDate to, ZoneId zone) {
        Objects.requireNonNull(zone);
        if (from != null && to != null && from.isAfter(to)) throw new IllegalArgumentException("Start date must not follow end date.");
        int pending = 0, active = 0, delivered = 0, cancelled = 0;
        BigDecimal quantity = new BigDecimal("0.000"), revenue = new BigDecimal("0.00");
        Map<Integer, ProductSales> totals = new HashMap<>();
        for (SubOrder sub : sellerCenter.getSellerOrders(sellerID)) {
            LocalDate date = sub.createdAt().atZone(zone).toLocalDate();
            if ((from != null && date.isBefore(from)) || (to != null && date.isAfter(to))) continue;
            switch (sub.status()) {
                case PENDING -> pending++;
                case CONFIRMED, IN_TRANSIT -> active++;
                case CANCELLED -> cancelled++;
                case DELIVERED -> {
                    delivered++;
                    for (OrderItem item : sub.items()) {
                        ProductSales old = totals.get(item.productID());
                        BigDecimal weight = item.weightKg().add(old == null ? BigDecimal.ZERO : old.quantity());
                        BigDecimal value = item.getLineTotal().add(old == null ? BigDecimal.ZERO : old.revenue());
                        totals.put(item.productID(), new ProductSales(item.productID(), item.productName(), weight, value));
                        quantity = quantity.add(item.weightKg());
                        revenue = revenue.add(item.getLineTotal());
                    }
                }
            }
        }
        List<ProductSales> products = totals.values().stream().sorted(Comparator.comparing(ProductSales::revenue).reversed().thenComparingInt(ProductSales::productID)).toList();
        return new Summary(pending, active, delivered, cancelled, quantity, revenue, products);
    }
}
