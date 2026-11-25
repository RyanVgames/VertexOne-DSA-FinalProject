import java.util.ArrayList;
import java.util.List;
public final class Order {
    public final int id;
    public final String buyerId;
    public final long createdAt;
    public OrderStatus status;
    public PaymentMethod paymentMethod;
    public PaymentStatus paymentStatus;
    public String deliveryAddress, trackingNumber, orderNotes;
    public double deliveryFee;
    public final List<OrderItem> items = new ArrayList<>();
    public Order(int id, String buyerId, long createdAt, OrderStatus status) {
        this.id=id; this.buyerId=buyerId; this.createdAt=createdAt; this.status=status;
        this.paymentStatus=PaymentStatus.UNPAID; this.deliveryFee=0;
    }
    public double subtotal() {
        double sum=0; for (OrderItem item:items) sum+=item.subtotal(); return sum;
    }
    public double total() { return subtotal()+deliveryFee; }
    public boolean involvesFarmer(String farmerId) {
        for (OrderItem item:items) if (item.farmerId.equals(farmerId)) return true;
        return false;
    }
}
