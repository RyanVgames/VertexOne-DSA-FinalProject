public final class OrderItem {
    public final int productId, quantity;
    public final String productName, farmerId;
    public final double unitPrice;
    public OrderItem(int productId, String productName, String farmerId, int quantity, double unitPrice) {
        this.productId=productId; this.productName=productName; this.farmerId=farmerId;
        this.quantity=quantity; this.unitPrice=unitPrice;
    }
    public double subtotal() { return quantity * unitPrice; }
}
