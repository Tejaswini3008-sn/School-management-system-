package com.school.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Homework Entity
 * Stores homework assignments created by teachers
 */
public class Homework implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String homeworkId;
    private String teacherId;
    private String subject;
    private String classSection;
    private String title;
    private String description;
    private String instructions;
    private LocalDateTime createdAt;
    private LocalDateTime dueDate;
    private LocalDateTime deadline;
    private int maxMarks;
    private String attachmentPath;
    private String type; // ASSIGNMENT, PROJECT, PRACTICE
    private boolean isActive;
    private List<String> submissionIds; // List of submission IDs
    private String rubric; // Grading rubric in JSON format
    private boolean allowLateSubmission;
    private int latePenaltyPercent;
    
    public Homework(String homeworkId, String teacherId, String subject, String classSection,
                    String title, String description, LocalDateTime dueDate, int maxMarks) {
        this.homeworkId = homeworkId;
        this.teacherId = teacherId;
        this.subject = subject;
        this.classSection = classSection;
        this.title = title;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.dueDate = dueDate;
        this.deadline = dueDate;
        this.maxMarks = maxMarks;
        this.type = "ASSIGNMENT";
        this.isActive = true;
        this.submissionIds = new ArrayList<>();
        this.allowLateSubmission = true;
        this.latePenaltyPercent = 10;
    }
    
    // Getters and Setters
    public String getHomeworkId() {
        return homeworkId;
    }
    
    public String getTeacherId() {
        return teacherId;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getClassSection() {
        return classSection;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getInstructions() {
        return instructions;
    }
    
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }
    
    public LocalDateTime getDeadline() {
        return deadline;
    }
    
    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }
    
    public int getMaxMarks() {
        return maxMarks;
    }
    
    public void setMaxMarks(int maxMarks) {
        this.maxMarks = maxMarks;
    }
    
    public String getAttachmentPath() {
        return attachmentPath;
    }
    
    public void setAttachmentPath(String attachmentPath) {
        this.attachmentPath = attachmentPath;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public List<String> getSubmissionIds() {
        return submissionIds;
    }
    
    public void addSubmission(String submissionId) {
        if (!submissionIds.contains(submissionId)) {
            submissionIds.add(submissionId);
        }
    }
    
    public String getRubric() {
        return rubric;
    }
    
    public void setRubric(String rubric) {
        this.rubric = rubric;
    }
    
    public boolean isAllowLateSubmission() {
        return allowLateSubmission;
    }
    
    public void setAllowLateSubmission(boolean allowLateSubmission) {
        this.allowLateSubmission = allowLateSubmission;
    }
    
    public int getLatePenaltyPercent() {
        return latePenaltyPercent;
    }
    
    public void setLatePenaltyPercent(int latePenaltyPercent) {
        this.latePenaltyPercent = latePenaltyPercent;
    }
    
    public boolean isDeadlinePassed() {
        return LocalDateTime.now().isAfter(deadline);
    }
    
    @Override
    public String toString() {
        return "Homework{" +
                "homeworkId='" + homeworkId + '\'' +
                ", title='" + title + '\'' +
                ", subject='" + subject + '\'' +
                ", classSection='" + classSection + '\'' +
                ", dueDate=" + dueDate +
                ", maxMarks=" + maxMarks +
                ", isActive=" + isActive +
                '}';
    }
}
