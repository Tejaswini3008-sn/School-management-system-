package com.school.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Parent Entity
 * Extends User with parent-specific information
 */
public class Parent extends User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String occupationFather;
    private String occupationMother;
    private String contactPersonName;
    private String relationshipWithStudent;
    private String studentIds; // Comma-separated student IDs
    private String parentType; // MOTHER, FATHER, GUARDIAN
    private String workPhone;
    private String homePhone;
    private String alternateEmail;
    private boolean receiveNotifications;
    private LocalDateTime lastLogin;
    
    public Parent(String userId, String userName, String email, String passwordHash,
                  String firstName, String lastName, String parentType) {
        super(userId, userName, email, passwordHash, "PARENT", firstName, lastName, "", "");
        this.parentType = parentType;
        this.receiveNotifications = true;
    }
    
    // Getters and Setters
    public String getOccupationFather() {
        return occupationFather;
    }
    
    public void setOccupationFather(String occupationFather) {
        this.occupationFather = occupationFather;
    }
    
    public String getOccupationMother() {
        return occupationMother;
    }
    
    public void setOccupationMother(String occupationMother) {
        this.occupationMother = occupationMother;
    }
    
    public String getContactPersonName() {
        return contactPersonName;
    }
    
    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }
    
    public String getRelationshipWithStudent() {
        return relationshipWithStudent;
    }
    
    public void setRelationshipWithStudent(String relationshipWithStudent) {
        this.relationshipWithStudent = relationshipWithStudent;
    }
    
    public String getStudentIds() {
        return studentIds;
    }
    
    public void setStudentIds(String studentIds) {
        this.studentIds = studentIds;
    }
    
    public String getParentType() {
        return parentType;
    }
    
    public void setParentType(String parentType) {
        this.parentType = parentType;
    }
    
    public String getWorkPhone() {
        return workPhone;
    }
    
    public void setWorkPhone(String workPhone) {
        this.workPhone = workPhone;
    }
    
    public String getHomePhone() {
        return homePhone;
    }
    
    public void setHomePhone(String homePhone) {
        this.homePhone = homePhone;
    }
    
    public String getAlternateEmail() {
        return alternateEmail;
    }
    
    public void setAlternateEmail(String alternateEmail) {
        this.alternateEmail = alternateEmail;
    }
    
    public boolean isReceiveNotifications() {
        return receiveNotifications;
    }
    
    public void setReceiveNotifications(boolean receiveNotifications) {
        this.receiveNotifications = receiveNotifications;
    }
    
    public LocalDateTime getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    @Override
    public String toString() {
        return "Parent{" +
                "userId='" + getUserId() + '\'' +
                ", parentType='" + parentType + '\'' +
                ", contactPersonName='" + contactPersonName + '\'' +
                ", studentIds='" + studentIds + '\'' +
                '}';
    }
}
