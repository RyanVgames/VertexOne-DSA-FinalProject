import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Buyer cart: one row per product, stored in an ArrayList. */
public final class ShoppingCart {
    private final ProductManager products;
    private final ArrayList<OrderItem> items = new ArrayList<>();

    public ShoppingCart(ProductManager products) {
        this.products = Objects.requireNonNull(products);
    }

    // O(n): find a product in the cart by ID.
    private int indexOf(int productId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).productId == productId) return i;
        }
        return -1;
    }

    // Repeated additions merge into a single cart row.
    public void add(int productId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        int index = indexOf(productId);
        long combined = (long) quantity + (index < 0 ? 0 : items.get(index).quantity);
        if (combined > Integer.MAX_VALUE) throw new IllegalArgumentException("Quantity too large.");
        setQuantity(productId, (int) combined);
    }

    public void setQuantity(int productId, int quantity) {
        Product p = products.find(productId);
        if (p == null) throw new IllegalArgumentException("Product not found.");
        if (quantity <= 0 || quantity < p.minimumOrder)
            throw new IllegalArgumentException("Minimum order: " + p.minimumOrder);
        if (!p.hasEnoughStock(quantity))
            throw new IllegalArgumentException("Only " + p.stock + " units available.");
        if (!Double.isFinite(p.price) || p.price < 0)
            throw new IllegalArgumentException("Invalid product price.");
        OrderItem item = new OrderItem(p.id, p.name, p.farmerId, quantity, p.price);
        int index = indexOf(productId);
        if (index < 0) items.add(item); else items.set(index, item);
    }

    public boolean remove(int productId) {
        int index = indexOf(productId);
        if (index < 0) return false;
        items.remove(index);
        return true;
    }

    public List<OrderItem> items() { return List.copyOf(items); }
    public boolean isEmpty() { return items.isEmpty(); }
    public void clear() { items.clear(); }
    public double subtotal() {
        double total = 0;
        for (OrderItem item : items) total += item.subtotal();
        return total;
    }

    // Checkout must use the same catalog that the cart uses.
    boolean usesCatalog(ProductManager manager) { return products == manager; }
}
