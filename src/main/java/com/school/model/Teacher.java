package com.school.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Teacher Entity
 * Extends User with teacher-specific information
 */
public class Teacher extends User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String employeeId;
    private String qualification;
    private String specialization;
    private String department;
    private String assignedClasses; // Comma-separated class sections
    private String assignedSubjects; // Comma-separated subjects
    private LocalDateTime joiningDate;
    private double experience; // In years
    private String workingHours;
    private List<String> createdHomeworks; // List of homework IDs
    private List<String> createdExams; // List of exam IDs
    private int totalClassesTaken;
    private double averageRating;
    private boolean available;
    
    public Teacher(String userId, String userName, String email, String passwordHash,
                   String firstName, String lastName, String employeeId, String qualification,
                   String specialization) {
        super(userId, userName, email, passwordHash, "TEACHER", firstName, lastName, "", "");
        this.employeeId = employeeId;
        this.qualification = qualification;
        this.specialization = specialization;
        this.joiningDate = LocalDateTime.now();
        this.experience = 0.0;
        this.createdHomeworks = new ArrayList<>();
        this.createdExams = new ArrayList<>();
        this.totalClassesTaken = 0;
        this.averageRating = 0.0;
        this.available = true;
    }
    
    // Getters and Setters
    public String getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
    
    public String getQualification() {
        return qualification;
    }
    
    public void setQualification(String qualification) {
        this.qualification = qualification;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getAssignedClasses() {
        return assignedClasses;
    }
    
    public void setAssignedClasses(String assignedClasses) {
        this.assignedClasses = assignedClasses;
    }
    
    public String getAssignedSubjects() {
        return assignedSubjects;
    }
    
    public void setAssignedSubjects(String assignedSubjects) {
        this.assignedSubjects = assignedSubjects;
    }
    
    public LocalDateTime getJoiningDate() {
        return joiningDate;
    }
    
    public double getExperience() {
        return experience;
    }
    
    public void setExperience(double experience) {
        this.experience = experience;
    }
    
    public String getWorkingHours() {
        return workingHours;
    }
    
    public void setWorkingHours(String workingHours) {
        this.workingHours = workingHours;
    }
    
    public List<String> getCreatedHomeworks() {
        return createdHomeworks;
    }
    
    public void addCreatedHomework(String homeworkId) {
        if (!createdHomeworks.contains(homeworkId)) {
            createdHomeworks.add(homeworkId);
        }
    }
    
    public List<String> getCreatedExams() {
        return createdExams;
    }
    
    public void addCreatedExam(String examId) {
        if (!createdExams.contains(examId)) {
            createdExams.add(examId);
        }
    }
    
    public int getTotalClassesTaken() {
        return totalClassesTaken;
    }
    
    public void setTotalClassesTaken(int totalClassesTaken) {
        this.totalClassesTaken = totalClassesTaken;
    }
    
    public double getAverageRating() {
        return averageRating;
    }
    
    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }
    
    public boolean isAvailable() {
        return available;
    }
    
    public void setAvailable(boolean available) {
        this.available = available;
    }
    
    @Override
    public String toString() {
        return "Teacher{" +
                "userId='" + getUserId() + '\'' +
                ", employeeId='" + employeeId + '\'' +
                ", qualification='" + qualification + '\'' +
                ", specialization='" + specialization + '\'' +
                ", experience=" + experience +
                ", averageRating=" + averageRating +
                '}';
    }
}
