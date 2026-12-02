package OtherSystems;

import Structures.UserHashMap;
import Models.User;

public class UserAccountService {
    private UserHashMap userMap;
    private FileStorageService fileStorageService;

    public UserAccountService(UserHashMap userMap, FileStorageService fileStorageService) {
        this.userMap = (userMap != null) ? userMap : new UserHashMap();
        this.fileStorageService = fileStorageService;
    }

    public UserHashMap getUserMap() { return userMap; }
    public void setUserMap(UserHashMap userMap) { this.userMap = userMap; }

    public FileStorageService getFileStorageService() { return fileStorageService; }
    public void setFileStorageService(FileStorageService fileStorageService) { this.fileStorageService = fileStorageService; }

    public User getProfile(String userID) {
        return userMap.get(userID);
    }

    public boolean updateProfile(String userID, String newName, String newContactInfo, String newLocationID) {
        User user = userMap.get(userID);
        if (user == null) return false;

        user.updateProfile(newName, newContactInfo, newLocationID);
        if (fileStorageService != null) {
            fileStorageService.saveUsers(userMap);
        }
        return true;
    }

    public boolean changePassword(String userID, String oldPassword, String newPassword) {
        User user = userMap.get(userID);
        if (user == null || newPassword == null || newPassword.isEmpty()) return false;
        if (!user.verifyPassword(oldPassword)) return false;

        user.setPasswordHash(User.hashText(newPassword));
        if (fileStorageService != null) {
            fileStorageService.saveUsers(userMap);
        }
        return true;
    }

    public boolean deactivateOrDeleteAccount(String userID) {
        User removed = userMap.remove(userID);
        if (removed == null) return false;

        if (fileStorageService != null) {
            fileStorageService.saveUsers(userMap);
        }
        return true;
    }
}