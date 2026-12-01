package OtherSystems;

import Structures.UserHashMap;
import Models.User;

public class AuthService {
    private UserHashMap userMap;
    private User currentUser;
    private FileStorageService fileStorageService;

    public AuthService(UserHashMap userMap, FileStorageService fileStorageService) {
        this.userMap = (userMap != null) ? userMap : new UserHashMap();
        this.fileStorageService = fileStorageService;
        this.currentUser = null;
    }

    public UserHashMap getUserMap() { return userMap; }
    public void setUserMap(UserHashMap userMap) { this.userMap = userMap; }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User currentUser) { this.currentUser = currentUser; }

    public FileStorageService getFileStorageService() { return fileStorageService; }
    public void setFileStorageService(FileStorageService fileStorageService) { this.fileStorageService = fileStorageService; }

    public User signUp(String name, String contactInfo, String locationID, String role, String rawPassword) {
        if (name == null || name.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        String normalizedRole = (role == null || role.trim().isEmpty()) ? "Buyer" : role.trim();
        String newUserID = generateUserID(normalizedRole);
        String hashed = User.hashText(rawPassword);

        User newUser = new User(
                newUserID,
                name.trim(),
                (contactInfo == null) ? "" : contactInfo.trim(),
                (locationID == null) ? "" : locationID.trim(),
                normalizedRole,
                hashed
        );

        userMap.put(newUserID, newUser);
        if (fileStorageService != null) {
            fileStorageService.saveUsers(userMap);
        }
        this.currentUser = newUser;
        return newUser;
    }

    public User login(String userIDOrIdentifier, String rawPassword) {
        if (userIDOrIdentifier == null || rawPassword == null) return null;
        String query = userIDOrIdentifier.trim();

        // 1. Direct O(1) lookup by userID
        User found = userMap.get(query);

        // 2. Fallback lookup by exact name or contactInfo (case-insensitive)
        if (found == null) {
            for (User u : userMap.values()) {
                if (query.equalsIgnoreCase(u.getName()) || query.equalsIgnoreCase(u.getContactInfo())) {
                    found = u;
                    break;
                }
            }
        }

        if (found != null && found.verifyPassword(rawPassword)) {
            this.currentUser = found;
            return found;
        }
        return null;
    }

    public void logout() {
        this.currentUser = null;
    }

    private String generateUserID(String role) {
        String prefix = "USR";
        if ("Farmer".equalsIgnoreCase(role) || "Seller".equalsIgnoreCase(role)) {
            prefix = "FRM";
        } else if ("Buyer".equalsIgnoreCase(role)) {
            prefix = "BUY";
        } else if ("Admin".equalsIgnoreCase(role)) {
            prefix = "ADM";
        }

        int counter = 1001 + userMap.getSize();
        String candidate = prefix + "-" + counter;
        while (userMap.containsKey(candidate)) {
            counter++;
            candidate = prefix + "-" + counter;
        }
        return candidate;
    }
}
