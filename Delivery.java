import java.time.LocalDate;
public final class Delivery {
    public final String deliveryId;
    public final int orderId;
    public String courierName, trackingNumber, deliveryAddress;
    public DeliveryStatus status;
    public LocalDate estimatedArrival;
    public Delivery(String deliveryId, int orderId, String deliveryAddress) {
        this.deliveryId=deliveryId; this.orderId=orderId; this.deliveryAddress=deliveryAddress;
        this.status=DeliveryStatus.PROCESSING;
    }
}
