public final class User {
    public final String id, username;
    public Role role;
    public String passwordHash, email, phone, address;
    public User(String id, String username, Role role, String passwordHash) {
        this.id=id; this.username=username; this.role=role; this.passwordHash=passwordHash;
    }
}
