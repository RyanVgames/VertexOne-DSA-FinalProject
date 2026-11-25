public final class Distributor {
    public final String id, userId;
    public String businessName, contactPerson, email, phone, description;
    public Location location;
    public boolean isVerified, isActive;
    public Distributor(String id, String userId, String businessName, String contactPerson,
                       String email, String phone, Location location) {
        this.id=id; this.userId=userId; this.businessName=businessName;
        this.contactPerson=contactPerson; this.email=email; this.phone=phone;
        this.location=location; this.isVerified=false; this.isActive=true;
    }
    public void verifyDistributor() { isVerified=true; }
    public void deactivate() { isActive=false; }
    public void activate() { isActive=true; }
}
