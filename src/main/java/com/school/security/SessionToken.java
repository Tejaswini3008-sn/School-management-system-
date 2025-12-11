package com.school.security;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Session Token for user authentication and authorization
 * Contains user information, role, and expiration details
 */
public class SessionToken implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String token;
    private String userId;
    private String userName;
    private String userRole;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private boolean active;
    private static final int SESSION_TIMEOUT_MINUTES = 30;
    
    public SessionToken(String token, String userId, String userName, String userRole) {
        this.token = token;
        this.userId = userId;
        this.userName = userName;
        this.userRole = userRole;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES);
        this.active = true;
    }
    
    /**
     * Check if session is still valid (not expired and active)
     * @return true if session is valid
     */
    public boolean isValid() {
        return active && LocalDateTime.now().isBefore(expiresAt);
    }
    
    /**
     * Extend session timeout
     */
    public void extendTimeout() {
        this.expiresAt = LocalDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES);
    }
    
    /**
     * Invalidate session (logout)
     */
    public void invalidate() {
        this.active = false;
    }
    
    // Getters and Setters
    public String getToken() {
        return token;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public String getUserRole() {
        return userRole;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    public boolean isActive() {
        return active;
    }
}
