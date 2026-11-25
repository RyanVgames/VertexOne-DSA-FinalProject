import java.time.LocalDate;
public final class Product {
    public final int id;
    public String name, category, description, unit;
    public double price, weightKg;
    public int stock, minimumOrder;
    public LocalDate harvestDate, expirationDate;
    public final String farmerId;
    public Product(int id, String name, String category, double price,
                   double weightKg, int stock, String farmerId) {
        this.id=id; this.name=name; this.category=category; this.price=price;
        this.weightKg=weightKg; this.stock=stock; this.farmerId=farmerId;
        this.minimumOrder=1; this.unit="kg";
    }
    public boolean isAvailable() { return stock >= minimumOrder; }
    public boolean hasEnoughStock(int quantity) { return quantity > 0 && stock >= quantity; }
    public void updateStock(int quantity) {
        if (quantity <= 0 || quantity > stock) throw new IllegalArgumentException("Invalid stock quantity.");
        stock -= quantity;
    }
    public void restock(int quantity) {
        if (quantity <= 0 || quantity > Integer.MAX_VALUE-stock)
            throw new IllegalArgumentException("Invalid restock quantity.");
        stock += quantity;
    }
}
