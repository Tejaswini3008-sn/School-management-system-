package com.school.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Student Entity
 * Extends User with student-specific information
 */
public class Student extends User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String rollNumber;
    private String classSection; // e.g., "10-A"
    private String parentId;
    private double currentGPA;
    private int totalAttendance;
    private int presentDays;
    private String bloodGroup;
    private String emergencyContact;
    private String emergencyContactPhone;
    private LocalDateTime enrollmentDate;
    private List<String> submittedHomeworks; // List of homework IDs
    private boolean suspended;
    private String suspensionReason;
    
    public Student(String userId, String userName, String email, String passwordHash,
                   String firstName, String lastName, String rollNumber, String classSection) {
        super(userId, userName, email, passwordHash, "STUDENT", firstName, lastName, "", "");
        this.rollNumber = rollNumber;
        this.classSection = classSection;
        this.currentGPA = 0.0;
        this.totalAttendance = 0;
        this.presentDays = 0;
        this.enrollmentDate = LocalDateTime.now();
        this.submittedHomeworks = new ArrayList<>();
        this.suspended = false;
    }
    
    // Getters and Setters
    public String getRollNumber() {
        return rollNumber;
    }
    
    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }
    
    public String getClassSection() {
        return classSection;
    }
    
    public void setClassSection(String classSection) {
        this.classSection = classSection;
    }
    
    public String getParentId() {
        return parentId;
    }
    
    public void setParentId(String parentId) {
        this.parentId = parentId;
    }
    
    public double getCurrentGPA() {
        return currentGPA;
    }
    
    public void setCurrentGPA(double currentGPA) {
        this.currentGPA = currentGPA;
    }
    
    public int getTotalAttendance() {
        return totalAttendance;
    }
    
    public void setTotalAttendance(int totalAttendance) {
        this.totalAttendance = totalAttendance;
    }
    
    public int getPresentDays() {
        return presentDays;
    }
    
    public void setPresentDays(int presentDays) {
        this.presentDays = presentDays;
    }
    
    public String getBloodGroup() {
        return bloodGroup;
    }
    
    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
    
    public String getEmergencyContact() {
        return emergencyContact;
    }
    
    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }
    
    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }
    
    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }
    
    public LocalDateTime getEnrollmentDate() {
        return enrollmentDate;
    }
    
    public List<String> getSubmittedHomeworks() {
        return submittedHomeworks;
    }
    
    public void addSubmittedHomework(String homeworkId) {
        if (!submittedHomeworks.contains(homeworkId)) {
            submittedHomeworks.add(homeworkId);
        }
    }
    
    public boolean isSuspended() {
        return suspended;
    }
    
    public void setSuspended(boolean suspended) {
        this.suspended = suspended;
    }
    
    public String getSuspensionReason() {
        return suspensionReason;
    }
    
    public void setSuspensionReason(String suspensionReason) {
        this.suspensionReason = suspensionReason;
    }
    
    public double getAttendancePercentage() {
        if (totalAttendance == 0) return 0.0;
        return (presentDays * 100.0) / totalAttendance;
    }
    
    @Override
    public String toString() {
        return "Student{" +
                "userId='" + getUserId() + '\'' +
                ", rollNumber='" + rollNumber + '\'' +
                ", classSection='" + classSection + '\'' +
                ", currentGPA=" + currentGPA +
                ", attendance=" + getAttendancePercentage() + "%" +
                '}';
    }
}
