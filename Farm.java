public final class Farm {
    public final String id, farmerId;
    public String farmName, location, description;
    public Farm(String id, String farmerId, String farmName, String location, String description) {
        this.id=id; this.farmerId=farmerId; this.farmName=farmName;
        this.location=location; this.description=description;
    }
}
