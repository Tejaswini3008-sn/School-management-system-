package com.school.service;

import com.school.model.*;
import com.school.storage.CacheManager;
import com.school.storage.FileStorageManager;
import com.school.security.SecurityManager;
import java.util.Map;

/**
 * Authentication Service for user login and password verification
 */
public class AuthenticationService {
    private static final AuthenticationService instance = new AuthenticationService();
    private final CacheManager cacheManager;
    private final FileStorageManager storageManager;
    private final SecurityManager securityManager;
    
    private AuthenticationService() {
        this.cacheManager = CacheManager.getInstance();
        this.storageManager = FileStorageManager.getInstance();
        this.securityManager = SecurityManager.getInstance();
    }
    
    public static AuthenticationService getInstance() {
        return instance;
    }
    
    /**
     * Authenticate user by username and password
     * @param userName user name
     * @param password plain password
     * @return User object if authentication successful, null otherwise
     */
    public User authenticate(String userName, String password) {
        try {
            // Get user from cache
            Map<String, Object> usersCache = cacheManager.getAll("users");
            
            for (Object obj : usersCache.values()) {
                if (obj instanceof User) {
                    User user = (User) obj;
                    
                    // Check username and verify password
                    if (user.getUserName().equals(userName) && 
                        securityManager.verifyPassword(password, user.getPasswordHash())) {
                        
                        if (user.isActive()) {
                            // Update last login
                            user.setLastLogin(java.time.LocalDateTime.now());
                            cacheManager.put("users", user.getUserId(), user);
                            cacheManager.setDirty("users");
                            
                            return user;
                        }
                    }
                }
            }
            
            return null;
        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Verify if user password is correct
     * @param userId user ID
     * @param password plain password
     * @return true if password is correct
     */
    public boolean verifyPassword(String userId, String password) {
        try {
            User user = (User) cacheManager.get("users", userId);
            if (user == null) {
                return false;
            }
            
            return securityManager.verifyPassword(password, user.getPasswordHash());
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Change user password
     * @param userId user ID
     * @param oldPassword old password plain text
     * @param newPassword new password plain text
     * @return true if successful
     */
    public boolean changePassword(String userId, String oldPassword, String newPassword) {
        try {
            User user = (User) cacheManager.get("users", userId);
            if (user == null) {
                return false;
            }
            
            // Verify old password
            if (!securityManager.verifyPassword(oldPassword, user.getPasswordHash())) {
                return false;
            }
            
            // Set new password
            String newHash = securityManager.hashPassword(newPassword);
            user.setPasswordHash(newHash);
            user.setUpdatedAt(java.time.LocalDateTime.now());
            
            cacheManager.put("users", userId, user);
            cacheManager.setDirty("users");
            
            System.out.println("[Auth] Password changed for user: " + userId);
            return true;
        } catch (Exception e) {
            System.err.println("Password change error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Reset password (for admin)
     * @param userId user ID
     * @param newPassword new password
     * @return true if successful
     */
    public boolean resetPassword(String userId, String newPassword) {
        try {
            User user = (User) cacheManager.get("users", userId);
            if (user == null) {
                return false;
            }
            
            String newHash = securityManager.hashPassword(newPassword);
            user.setPasswordHash(newHash);
            user.setUpdatedAt(java.time.LocalDateTime.now());
            
            cacheManager.put("users", userId, user);
            cacheManager.setDirty("users");
            
            System.out.println("[Auth] Password reset for user: " + userId);
            return true;
        } catch (Exception e) {
            System.err.println("Password reset error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get user by ID
     * @param userId user ID
     * @return User object or null
     */
    public User getUserById(String userId) {
        try {
            return (User) cacheManager.get("users", userId);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Get user by username
     * @param userName user name
     * @return User object or null
     */
    public User getUserByName(String userName) {
        try {
            Map<String, Object> usersCache = cacheManager.getAll("users");
            
            for (Object obj : usersCache.values()) {
                if (obj instanceof User) {
                    User user = (User) obj;
                    if (user.getUserName().equals(userName)) {
                        return user;
                    }
                }
            }
            
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
