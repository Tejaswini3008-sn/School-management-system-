package com.school.security;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Session Manager for maintaining active user sessions
 * Thread-safe session storage and token validation
 */
public class SessionManager {
    private static final SessionManager instance = new SessionManager();
    private final Map<String, SessionToken> activeSessions = new ConcurrentHashMap<>();
    
    private SessionManager() {
    }
    
    public static SessionManager getInstance() {
        return instance;
    }
    
    /**
     * Create and store new session
     * @param userId user ID
     * @param userName user name
     * @param userRole user role
     * @return session token
     */
    public SessionToken createSession(String userId, String userName, String userRole) {
        String token = SecurityManager.getInstance().generateSecureToken();
        SessionToken sessionToken = new SessionToken(token, userId, userName, userRole);
        activeSessions.put(token, sessionToken);
        return sessionToken;
    }
    
    /**
     * Get session by token
     * @param token session token
     * @return session token object if valid, null otherwise
     */
    public SessionToken getSession(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        
        SessionToken session = activeSessions.get(token);
        
        // Check if session is valid
        if (session != null && session.isValid()) {
            session.extendTimeout(); // Extend timeout on each access
            return session;
        }
        
        // Remove expired sessions
        if (session != null && !session.isValid()) {
            activeSessions.remove(token);
        }
        
        return null;
    }
    
    /**
     * Invalidate session (logout)
     * @param token session token
     */
    public void invalidateSession(String token) {
        SessionToken session = activeSessions.get(token);
        if (session != null) {
            session.invalidate();
            activeSessions.remove(token);
        }
    }
    
    /**
     * Check if token is valid and active
     * @param token session token
     * @return true if valid
     */
    public boolean isValidToken(String token) {
        SessionToken session = getSession(token);
        return session != null && session.isValid();
    }
    
    /**
     * Get user role from token
     * @param token session token
     * @return user role or null
     */
    public String getUserRole(String token) {
        SessionToken session = getSession(token);
        return session != null ? session.getUserRole() : null;
    }
    
    /**
     * Get user ID from token
     * @param token session token
     * @return user ID or null
     */
    public String getUserId(String token) {
        SessionToken session = getSession(token);
        return session != null ? session.getUserId() : null;
    }
    
    /**
     * Clean up expired sessions (can be called periodically)
     */
    public void cleanupExpiredSessions() {
        activeSessions.entrySet().removeIf(entry -> !entry.getValue().isValid());
    }
    
    /**
     * Get count of active sessions
     * @return number of active sessions
     */
    public int getActiveSessions() {
        cleanupExpiredSessions();
        return activeSessions.size();
    }
}
