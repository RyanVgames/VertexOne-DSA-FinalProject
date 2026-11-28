import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class ShopCartService {
    private Map<String, List<CartItem>> buyerCarts = new LinkedHashMap<>();
    private Map<Integer, Product> productLookupMap;

    public ShopCartService(Map<Integer, Product> productLookupMap) {
        setProductLookupMap(productLookupMap);
    }

    public Map<String, List<CartItem>> getBuyerCarts() {
        Map<String, List<CartItem>> result = new LinkedHashMap<>();
        for (String buyerID : buyerCarts.keySet()) result.put(buyerID, getCartSummary(buyerID));
        return Collections.unmodifiableMap(result);
    }

    public void setBuyerCarts(Map<String, List<CartItem>> buyerCarts) {
        Objects.requireNonNull(buyerCarts);
        Map<String, List<CartItem>> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<CartItem>> entry : buyerCarts.entrySet()) {
            validateBuyer(entry.getKey());
            List<CartItem> items = new ArrayList<>();
            Set<Integer> ids = new HashSet<>();
            for (CartItem item : Objects.requireNonNull(entry.getValue())) {
                if (!ids.add(item.getProductID())) throw new IllegalArgumentException("Duplicate product in cart.");
                CartItem saved = copy(item);
                if (!Double.isFinite(saved.getLineTotal())) throw new IllegalArgumentException("Invalid line total.");
                items.add(saved);
            }
            totalOf(items);
            if (!items.isEmpty()) result.put(entry.getKey(), items);
        }
        this.buyerCarts = result;
    }

    public Map<Integer, Product> getProductLookupMap() {
        return Collections.unmodifiableMap(productLookupMap);
    }

    public void setProductLookupMap(Map<Integer, Product> productLookupMap) {
        this.productLookupMap = Objects.requireNonNull(productLookupMap);
    }

    public void addItem(String buyerID, int productID, double weightKg) {
        validateBuyer(buyerID);
        validateWeight(weightKg);
        List<CartItem> items = buyerCarts.getOrDefault(buyerID, List.of());
        int index = indexOf(items, productID);
        double combined = index < 0 ? weightKg : BigDecimal.valueOf(items.get(index).getWeightKg())
                .add(BigDecimal.valueOf(weightKg)).doubleValue();
        saveItem(buyerID, productID, combined, items, index);
    }

    public void updateItemWeight(String buyerID, int productID, double weightKg) {
        validateBuyer(buyerID);
        validateWeight(weightKg);
        List<CartItem> items = buyerCarts.getOrDefault(buyerID, List.of());
        int index = indexOf(items, productID);
        if (index < 0) throw new IllegalArgumentException("Product not in cart.");
        saveItem(buyerID, productID, weightKg, items, index);
    }

    public boolean removeItem(String buyerID, int productID) {
        validateBuyer(buyerID);
        List<CartItem> items = buyerCarts.get(buyerID);
        if (items == null) return false;
        int index = indexOf(items, productID);
        if (index < 0) return false;
        items.remove(index);
        if (items.isEmpty()) buyerCarts.remove(buyerID);
        return true;
    }

    public void clearCart(String buyerID) {
        validateBuyer(buyerID);
        buyerCarts.remove(buyerID);
    }

    public List<CartItem> getCartSummary(String buyerID) {
        validateBuyer(buyerID);
        List<CartItem> result = new ArrayList<>();
        for (CartItem item : buyerCarts.getOrDefault(buyerID, List.of())) result.add(copy(item));
        return List.copyOf(result);
    }

    public double getCartTotal(String buyerID) {
        validateBuyer(buyerID);
        return totalOf(buyerCarts.getOrDefault(buyerID, List.of()));
    }

    private void saveItem(String buyerID, int productID, double weightKg, List<CartItem> items, int index) {
        validateWeight(weightKg);
        Product product = productLookupMap.get(productID);
        if (product == null || product.id != productID) throw new IllegalArgumentException("Product not found.");
        if (!"kg".equalsIgnoreCase(product.unit)) throw new IllegalArgumentException("Only kilogram listings are supported.");
        if (weightKg < product.minimumOrder) throw new IllegalArgumentException("Minimum order: " + product.minimumOrder + " kg.");
        if (weightKg > product.stock) throw new IllegalArgumentException("Only " + product.stock + " kg available.");
        String originLocationID = index < 0 ? null : items.get(index).getOriginLocationID();
        CartItem item = new CartItem(product.id, product.farmerId, originLocationID, product.name, product.price, weightKg);
        if (!Double.isFinite(item.getLineTotal())) throw new IllegalArgumentException("Invalid line total.");
        List<CartItem> updated = new ArrayList<>(items);
        if (index < 0) updated.add(item); else updated.set(index, item);
        totalOf(updated);
        buyerCarts.put(buyerID, updated);
    }

    private static double totalOf(List<CartItem> items) {
        double total = 0;
        for (CartItem item : items) total += item.getLineTotal();
        if (!Double.isFinite(total)) throw new IllegalArgumentException("Invalid cart total.");
        return total;
    }

    private static CartItem copy(CartItem item) {
        return new CartItem(item.getProductID(), item.getSellerID(), item.getOriginLocationID(),
                item.getProductName(), item.getPricePerKilo(), item.getWeightKg());
    }

    private static int indexOf(List<CartItem> items, int productID) {
        for (int i = 0; i < items.size(); i++) if (items.get(i).getProductID() == productID) return i;
        return -1;
    }

    private static void validateBuyer(String buyerID) {
        if (buyerID == null || buyerID.isBlank()) throw new IllegalArgumentException("Buyer ID required.");
    }

    private static void validateWeight(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg <= 0) throw new IllegalArgumentException("Invalid weight.");
    }
}
