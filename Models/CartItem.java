package Models;

public class CartItem {
    private String productID;
    private String sellerID;
    private String originLocationID;
    private String productName;
    private double pricePerKilo;
    private double weightKg;

    public CartItem() {
    }

    public CartItem(String productID, String sellerID, String originLocationID,
                    String productName, double pricePerKilo, double weightKg) {
        this.productID = productID;
        this.sellerID = sellerID;
        this.originLocationID = originLocationID;
        this.productName = productName;
        this.pricePerKilo = pricePerKilo;
        this.weightKg = weightKg;
    }

    public String getProductID() {
        return productID;
    }

    public void setProductID(String productID) {
        this.productID = productID;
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

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getPricePerKilo() {
        return pricePerKilo;
    }

    public void setPricePerKilo(double pricePerKilo) {
        this.pricePerKilo = pricePerKilo;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
    }

    public double getLineTotal() {
        return pricePerKilo * weightKg;
    }
}
