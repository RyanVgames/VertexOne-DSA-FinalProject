import java.time.LocalDate;
public final class WishlistItem {
    public final String buyerId;
    public final int productId;
    public final LocalDate dateAdded;
    public WishlistItem(String buyerId, int productId) {
        this.buyerId=buyerId; this.productId=productId; this.dateAdded=LocalDate.now();
    }
}
