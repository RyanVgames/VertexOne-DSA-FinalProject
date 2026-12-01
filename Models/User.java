package Models;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class User {
    private String userID;
    private String name;
    private String contactInfo;
    private String locationID;
    private String role;
    private String passwordHash;

    public User() {
    }

    public User(String userID, String name, String contactInfo, String locationID, String role, String passwordHash) {
        this.userID = userID;
        this.name = name;
        this.contactInfo = contactInfo;
        this.locationID = locationID;
        this.role = role;
        this.passwordHash = passwordHash;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getLocationID() {
        return locationID;
    }

    public void setLocationID(String locationID) {
        this.locationID = locationID;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void updateProfile(String name, String contactInfo, String locationID) {
        if (name != null) this.name = name;
        if (contactInfo != null) this.contactInfo = contactInfo;
        if (locationID != null) this.locationID = locationID;
    }

    public boolean verifyPassword(String plainOrHashedPassword) {
        if (plainOrHashedPassword == null || passwordHash == null) return false;
        if (passwordHash.equals(plainOrHashedPassword)) return true;
        return passwordHash.equals(hashText(plainOrHashedPassword));
    }

    public String toFileString() {
        return escape(userID) + "|"
                + escape(name) + "|"
                + escape(contactInfo) + "|"
                + escape(locationID) + "|"
                + escape(role) + "|"
                + escape(passwordHash);
    }

    public static User fromFileString(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] parts = line.split("\\|", -1);
        if (parts.length < 6) return null;
        return new User(
                unescape(parts[0]),
                unescape(parts[1]),
                unescape(parts[2]),
                unescape(parts[3]),
                unescape(parts[4]),
                unescape(parts[5])
        );
    }

    public static String hashText(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return Integer.toHexString(input.hashCode());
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