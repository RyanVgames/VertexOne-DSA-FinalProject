public final class CartItem {
    private int productID;
    private String sellerID;
    private String originLocationID;
    private String productName;
    private double pricePerKilo;
    private double weightKg;

    public CartItem(int productID, String sellerID,
                    String originLocationID, String productName,
                    double pricePerKilo, double weightKg) {
        this.productID = productID;
        this.sellerID = sellerID;
        this.originLocationID = originLocationID;
        this.productName = productName;
        setPricePerKilo(pricePerKilo);
        setWeightKg(weightKg);
    }

    public int getProductID() {
        return productID;
    }

    public void setProductID(int productID) {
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
        if (!Double.isFinite(pricePerKilo) || pricePerKilo < 0) {
            throw new IllegalArgumentException("Invalid price.");
        }
        this.pricePerKilo = pricePerKilo;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException("Invalid weight.");
        }
        this.weightKg = weightKg;
    }

    public double getLineTotal() {
        return pricePerKilo * weightKg;
    }
}
