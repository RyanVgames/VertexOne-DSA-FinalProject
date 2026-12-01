package Models;

public class OrderItem {
    private String productID;
    private String productName;
    private String sellerID;
    private String originLocationID;
    private double weightKg;
    private double pricePerKilo;
    private double lineTotal;

    public OrderItem() {
    }

    public OrderItem(String productID, String productName, String sellerID,
                     String originLocationID, double weightKg, double pricePerKilo, double lineTotal) {
        this.productID = productID;
        this.productName = productName;
        this.sellerID = sellerID;
        this.originLocationID = originLocationID;
        this.weightKg = weightKg;
        this.pricePerKilo = pricePerKilo;
        this.lineTotal = (lineTotal > 0) ? lineTotal : (weightKg * pricePerKilo);
    }

    public String getProductID() {
        return productID;
    }

    public void setProductID(String productID) {
        this.productID = productID;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSellerID() {
        return sellerID;
    }

    public void setSellerID(String sellerID) {
        this.sellerID = sellerID;
    }

    public String getOriginLocationID() {
        return originLocationID;
    }

    public void setOriginLocationID(String originLocationID) {
        this.originLocationID = originLocationID;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
        this.lineTotal = this.weightKg * this.pricePerKilo;
    }

    public double getPricePerKilo() {
        return pricePerKilo;
    }

    public void setPricePerKilo(double pricePerKilo) {
        this.pricePerKilo = pricePerKilo;
        this.lineTotal = this.weightKg * this.pricePerKilo;
    }

    public double getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(double lineTotal) {
        this.lineTotal = lineTotal;
    }
}