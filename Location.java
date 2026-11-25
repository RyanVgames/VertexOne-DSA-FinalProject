public final class Location {
    public final String id;
    public String region, province, city, barangay, street, postalCode;
    public double latitude, longitude;
    public Location(String id, String region, String province, String city,
                    String barangay, String street, String postalCode) {
        this.id=id; this.region=region; this.province=province; this.city=city;
        this.barangay=barangay; this.street=street; this.postalCode=postalCode;
    }
    public void setCoordinates(double latitude, double longitude) {
        this.latitude=latitude; this.longitude=longitude;
    }
    public String getFullAddress() {
        return street+", "+barangay+", "+city+", "+province+", "+region+" "+postalCode;
    }
}
