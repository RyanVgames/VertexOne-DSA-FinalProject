import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class OrderManager {
    private final ProductManager products;
    private final ArrayList<Order> orders = new ArrayList<>();
    private int nextId = 1;

    public OrderManager(ProductManager products) {
        this.products = Objects.requireNonNull(products);
    }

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

        for (OrderItem item : cartItems) {
            Product p = products.find(item.productId);
            if (p == null || item.quantity < p.minimumOrder || !p.hasEnoughStock(item.quantity))
                throw new IllegalArgumentException("Stock or minimum order changed for " + item.productName);
            if (!Objects.equals(p.farmerId, item.farmerId) || !Objects.equals(p.name, item.productName)
                    || !Double.isFinite(p.price) || p.price < 0 || Double.compare(p.price, item.unitPrice) != 0)
                throw new IllegalArgumentException("Listing changed for " + item.productName + ". Update the cart quantity to refresh it, or remove it.");
            validated.add(p);
            order.items.add(item);
        }
        if (!Double.isFinite(order.total())) throw new IllegalArgumentException("Order total is invalid.");
        for (int i = 0; i < validated.size(); i++)
            validated.get(i).updateStock(cartItems.get(i).quantity);
        orders.add(order);
        nextId++;
        cart.clear();
        return order;
    }

    public Order checkoutFromCart(User buyer, ShopCartService cartService, String address, PaymentMethod method) {
        if (buyer == null || buyer.role != Role.BUYER || cartService == null)
            throw new IllegalArgumentException("A buyer account and cart are required.");
        ShoppingCart legacyCart = new ShoppingCart(products);
        for (CartItem item : cartService.getCartSummary(buyer.id)) {
            Product product = products.find(item.getProductID());
            if (product == null || !"kg".equalsIgnoreCase(product.unit)
                    || !Objects.equals(product.farmerId, item.getSellerID())
                    || !Objects.equals(product.name, item.getProductName())
                    || Double.compare(product.price, item.getPricePerKilo()) != 0)
                throw new IllegalArgumentException("Listing changed for " + item.getProductName() + ". Update the cart or remove it.");
            double weight = item.getWeightKg();
            if (weight != Math.rint(weight) || weight > Integer.MAX_VALUE)
                throw new IllegalArgumentException("Checkout currently requires whole kilograms.");
            legacyCart.setQuantity(product.id, (int) weight);
        }
        Order order = checkout(buyer, legacyCart, address, method);
        cartService.clearCart(buyer.id);
        return order;
    }

    public Order getOrderDetails(String buyerID, int orderID) {
        for (Order order : orders)
            if (order.id == orderID && Objects.equals(order.buyerId, buyerID)) return order;
        throw new IllegalArgumentException("Order not found.");
    }

    public void cancelOrder(User buyer, int orderID) {
        if (buyer == null || buyer.role != Role.BUYER) throw new IllegalArgumentException("Buyer required.");
        Order order = getOrderDetails(buyer.id, orderID);
        if (order.status != OrderStatus.PENDING || order.paymentStatus != PaymentStatus.UNPAID)
            throw new IllegalArgumentException("Only unpaid pending orders can be cancelled.");
        java.util.Map<Integer, Integer> quantities = new java.util.LinkedHashMap<>();
        for (OrderItem item : order.items) {
            Product product = products.find(item.productId);
            if (product == null || !Objects.equals(product.farmerId, item.farmerId) || item.quantity <= 0)
                throw new IllegalArgumentException("Original listing unavailable. Contact the seller.");
            long combined = (long) quantities.getOrDefault(item.productId, 0) + item.quantity;
            if (combined > Integer.MAX_VALUE || (long) product.stock + combined > Integer.MAX_VALUE)
                throw new IllegalArgumentException("Stock restoration exceeds the stock limit.");
            quantities.put(item.productId, (int) combined);
        }
        for (java.util.Map.Entry<Integer, Integer> entry : quantities.entrySet())
            products.find(entry.getKey()).restock(entry.getValue());
        order.status = OrderStatus.CANCELLED;
    }

    public List<Order> ordersFor(String buyerId) {
        ArrayList<Order> result = new ArrayList<>();
        for (Order order : orders) if (Objects.equals(order.buyerId, buyerId)) result.add(order);
        return List.copyOf(result);
    }

    public List<Order> all() { return List.copyOf(orders); }
}
