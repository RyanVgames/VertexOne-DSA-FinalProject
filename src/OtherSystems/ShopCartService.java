package OtherSystems;

import Models.CartItem;
import Models.Product;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ShopCartService {
    private Map<String, List<CartItem>> buyerCarts;
    private Map<String, Product> productLookupMap;

    public ShopCartService(Map<String, Product> productLookupMap) {
        this.buyerCarts = new HashMap<>();
        this.productLookupMap = (productLookupMap != null) ? productLookupMap : new HashMap<>();
    }

    public Map<String, List<CartItem>> getBuyerCarts() { return buyerCarts; }
    public void setBuyerCarts(Map<String, List<CartItem>> buyerCarts) {
        this.buyerCarts = (buyerCarts != null) ? buyerCarts : new HashMap<>();
    }

    public Map<String, Product> getProductLookupMap() { return productLookupMap; }
    public void setProductLookupMap(Map<String, Product> productLookupMap) { this.productLookupMap = productLookupMap; }

    public boolean addItem(String buyerID, String productID, double weightKg) {
        if (buyerID == null || productID == null || weightKg <= 0) return false;
        Product product = productLookupMap.get(productID);
        if (product == null) return false;

        List<CartItem> cart = buyerCarts.computeIfAbsent(buyerID, k -> new ArrayList<>());
        for (CartItem item : cart) {
            if (item.getProductID().equals(productID)) {
                double combinedWeight = item.getWeightKg() + weightKg;
                if (!product.hasEnoughStock(combinedWeight)) return false;
                item.setWeightKg(combinedWeight);
                item.setPricePerKilo(product.getPricePerKilo());
                return true;
            }
        }

        if (!product.hasEnoughStock(weightKg)) return false;
        cart.add(new CartItem(
                product.getProductID(),
                product.getSellerID(),
                product.getOriginLocID(),
                product.getProductName(),
                product.getPricePerKilo(),
                weightKg
        ));
        return true;
    }

    public boolean updateItemWeight(String buyerID, String productID, double newWeightKg) {
        List<CartItem> cart = buyerCarts.get(buyerID);
        if (cart == null) return false;

        if (newWeightKg <= 0) {
            return removeItem(buyerID, productID);
        }

        Product product = productLookupMap.get(productID);
        if (product == null || !product.hasEnoughStock(newWeightKg)) return false;

        for (CartItem item : cart) {
            if (item.getProductID().equals(productID)) {
                item.setWeightKg(newWeightKg);
                item.setPricePerKilo(product.getPricePerKilo());
                return true;
            }
        }
        return false;
    }

    public boolean removeItem(String buyerID, String productID) {
        List<CartItem> cart = buyerCarts.get(buyerID);
        if (cart == null) return false;

        Iterator<CartItem> it = cart.iterator();
        while (it.hasNext()) {
            if (it.next().getProductID().equals(productID)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public void clearCart(String buyerID) {
        if (buyerID != null) {
            buyerCarts.remove(buyerID);
        }
    }

    public List<CartItem> getCartSummary(String buyerID) {
        List<CartItem> cart = buyerCarts.get(buyerID);
        return (cart == null) ? new ArrayList<>() : new ArrayList<>(cart);
    }
}