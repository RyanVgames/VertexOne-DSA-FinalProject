package Models;

public class Product implements Comparable<Product> {
    private String productID;
    private String productName;
    private String category;
    private String sellerID;
    private String originLocID;
    private double pricePerKilo;
    private double WeightKg;
    private String harvestDate;
    private String batchNum;

    public Product() {
    }

    public Product(String productID, String productName, String category, String sellerID,
                   String originLocID, double pricePerKilo, double weightKg,
                   String harvestDate, String batchNum) {
        this.productID = productID;
        this.productName = productName;
        this.category = category;
        this.sellerID = sellerID;
        this.originLocID = originLocID;
        this.pricePerKilo = pricePerKilo;
        this.WeightKg = weightKg;
        this.harvestDate = harvestDate;
        this.batchNum = batchNum;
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

    public double getPricePerKilo() {
        return pricePerKilo;
    }

    public void setPricePerKilo(double pricePerKilo) {
        this.pricePerKilo = pricePerKilo;
    }

    public String getSellerID() {
        return sellerID;
    }

    public void setSellerID(String sellerID) {
        this.sellerID = sellerID;
    }

    public String getOriginLocID() {
        return originLocID;
    }

    public void setOriginLocID(String originLocID) {
        this.originLocID = originLocID;
    }

    public String getCategoryName() {
        return category;
    }

    public void setCategoryName(String categoryName) {
        this.category = categoryName;
    }

    public double getWeightKg() {
        return WeightKg;
    }

    public void setWeightKg(double WeightKg) {
        this.WeightKg = WeightKg;
    }

    public String getHarvestDate() {
        return harvestDate;
    }

    public void setHarvestDate(String harvestDate) {
        this.harvestDate = harvestDate;
    }

    public String getBatchNum() {
        return batchNum;
    }

    public void setBatchNumber(String batchNum) {
        this.batchNum = batchNum;
    }

    @Override
    public int compareTo(Product other) {
        if (other == null) return 1;
        if (this.productID == null && other.productID == null) return 0;
        if (this.productID == null) return -1;
        if (other.productID == null) return 1;
        return this.productID.compareTo(other.productID);
    }

    public double getSubtotal(double weight) {
        if (weight <= 0) return 0.0;
        return pricePerKilo * weight;
    }

    public boolean hasEnoughStock(double requestedWeightKg) {
        return requestedWeightKg > 0 && this.WeightKg >= requestedWeightKg;
    }

    public boolean deductWeight(double amountKg) {
        if (!hasEnoughStock(amountKg)) return false;
        this.WeightKg -= amountKg;
        return true;
    }

    public void restoreWeight(double amountKg) {
        if (amountKg > 0) {
            this.WeightKg += amountKg;
        }
    }

    public String toFileString() {
        return escape(productID) + "|"
                + escape(productName) + "|"
                + escape(category) + "|"
                + escape(sellerID) + "|"
                + escape(originLocID) + "|"
                + pricePerKilo + "|"
                + WeightKg + "|"
                + escape(harvestDate) + "|"
                + escape(batchNum);
    }

    public static Product fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split("\\|", -1);
        if (parts.length < 9) return null;
        try {
            double price = Double.parseDouble(parts[5].trim());
            double weight = Double.parseDouble(parts[6].trim());
            return new Product(
                    unescape(parts[0]),
                    unescape(parts[1]),
                    unescape(parts[2]),
                    unescape(parts[3]),
                    unescape(parts[4]),
                    price,
                    weight,
                    unescape(parts[7]),
                    unescape(parts[8])
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("|", "\\p");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                out.append(next == 'p' ? '|' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
