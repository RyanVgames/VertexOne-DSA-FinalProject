package agrLink;

//TEMPORARY MODELS
public class CropListing {
    public String cropId;
    public String cropName;
    public String farmerName;
    public String originLocation;
    public double pricePerKg;
    public double availableKg;

    public CropListing(String cropId, String cropName, String farmerName,
                       String originLocation, double pricePerKg, double availableKg) {
        this.cropId = cropId;
        this.cropName = cropName;
        this.farmerName = farmerName;
        this.originLocation = originLocation;
        this.pricePerKg = pricePerKg;
        this.availableKg = availableKg;
    }
}
