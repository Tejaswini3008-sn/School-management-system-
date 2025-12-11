package com.school.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Notification Entity
 * Stores notifications for users
 */
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String notificationId;
    private String recipientId;
    private String senderName;
    private String title;
    private String message;
    private String type; // HOMEWORK, MARKS, ATTENDANCE, SYSTEM, ALERT
    private LocalDateTime createdAt;
    private boolean read;
    private LocalDateTime readAt;
    private String priority; // LOW, MEDIUM, HIGH, URGENT
    private String actionUrl;
    private String relatedId; // ID of related object (homework, marks, etc)
    
    public Notification(String notificationId, String recipientId, String title, String message, String type) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.createdAt = LocalDateTime.now();
        this.read = false;
        this.priority = "MEDIUM";
    }
    
    // Getters and Setters
    public String getNotificationId() {
        return notificationId;
    }
    
    public String getRecipientId() {
        return recipientId;
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getMessage() {
        return message;
    }
    
    public String getType() {
        return type;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public boolean isRead() {
        return read;
    }
    
    public void setRead(boolean read) {
        this.read = read;
        if (read && readAt == null) {
            this.readAt = LocalDateTime.now();
        }
    }
    
    public LocalDateTime getReadAt() {
        return readAt;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public String getActionUrl() {
        return actionUrl;
    }
    
    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }
    
    public String getRelatedId() {
        return relatedId;
    }
    
    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
    }
    
    @Override
    public String toString() {
        return "Notification{" +
                "notificationId='" + notificationId + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", title='" + title + '\'' +
                ", type='" + type + '\'' +
                ", read=" + read +
                ", priority='" + priority + '\'' +
                '}';
    }
}
