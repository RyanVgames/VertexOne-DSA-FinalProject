import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Shared in-memory order store. Use one instance throughout the application. */
public final class OrderManager {
    private final ProductManager products;
    private final ArrayList<Order> orders = new ArrayList<>();
    private int nextId = 1;

    public OrderManager(ProductManager products) {
        this.products = Objects.requireNonNull(products);
    }

    /** Validate every item before deducting any stock. Intended for Swing's single UI thread. */
    public Order checkout(User buyer, ShoppingCart cart, String address, PaymentMethod method) {
        if (buyer == null || buyer.role != Role.BUYER)
            throw new IllegalArgumentException("A buyer account is required.");
        if (cart == null || !cart.usesCatalog(products) || cart.isEmpty())
            throw new IllegalArgumentException("Cart is empty or belongs to another catalog.");
        if (address == null || address.isBlank() || method == null)
            throw new IllegalArgumentException("Enter a delivery address and payment method.");
        if (nextId == Integer.MAX_VALUE) throw new IllegalStateException("Order IDs exhausted.");

        List<OrderItem> cartItems = cart.items();
        ArrayList<Product> validated = new ArrayList<>();
        Order order = new Order(nextId, buyer.id, System.currentTimeMillis(), OrderStatus.PENDING);
        order.deliveryAddress = address.trim();
        order.paymentMethod = method;
        // No payment gateway: payment remains UNPAID and delivery fee is zero.
        for (OrderItem item : cartItems) {
            Product p = products.find(item.productId);
            if (p == null || item.quantity < p.minimumOrder || !p.hasEnoughStock(item.quantity))
                throw new IllegalArgumentException("Stock or minimum order changed for " + item.productName);
            if (!Objects.equals(p.farmerId, item.farmerId) || !Objects.equals(p.name, item.productName)
                    || !Double.isFinite(p.price) || p.price < 0 || Double.compare(p.price, item.unitPrice) != 0)
                throw new IllegalArgumentException("Listing changed for " + item.productName + ". Update the cart quantity to refresh it, or remove it.");
            validated.add(p);
            order.items.add(item); // OrderItem fields are immutable; preserves purchase price.
        }
        if (!Double.isFinite(order.total())) throw new IllegalArgumentException("Order total is invalid.");
        for (int i = 0; i < validated.size(); i++)
            validated.get(i).updateStock(cartItems.get(i).quantity);
        orders.add(order);
        nextId++;
        cart.clear();
        return order;
    }

    /** O(n): return orders belonging only to the specified buyer. */
    public List<Order> ordersFor(String buyerId) {
        ArrayList<Order> result = new ArrayList<>();
        for (Order order : orders) if (Objects.equals(order.buyerId, buyerId)) result.add(order);
        return List.copyOf(result);
    }

    /** For team integration with the seller-side fulfillment module. */
    public List<Order> all() { return List.copyOf(orders); }
}
