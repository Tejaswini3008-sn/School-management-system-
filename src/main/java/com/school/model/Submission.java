package com.school.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Submission Entity
 * Stores student homework submissions and grades
 */
public class Submission implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String submissionId;
    private String homeworkId;
    private String studentId;
    private String submissionFilePath;
    private LocalDateTime submittedAt;
    private LocalDateTime deadline;
    private boolean isLateSubmission;
    private String status; // PENDING, SUBMITTED, GRADED, REJECTED
    private int obtainedMarks;
    private int maxMarks;
    private double submissionPercentage;
    private String feedback;
    private int version; // Version number for multiple submissions
    private String plagiarismPercentage;
    private String teacherComments;
    private LocalDateTime gradedAt;
    private String gradedBy;
    private boolean resubmissionAllowed;
    
    public Submission(String submissionId, String homeworkId, String studentId) {
        this.submissionId = submissionId;
        this.homeworkId = homeworkId;
        this.studentId = studentId;
        this.submittedAt = LocalDateTime.now();
        this.status = "PENDING";
        this.version = 1;
        this.obtainedMarks = 0;
        this.submissionPercentage = 0.0;
        this.resubmissionAllowed = true;
    }
    
    // Getters and Setters
    public String getSubmissionId() {
        return submissionId;
    }
    
    public String getHomeworkId() {
        return homeworkId;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public String getSubmissionFilePath() {
        return submissionFilePath;
    }
    
    public void setSubmissionFilePath(String submissionFilePath) {
        this.submissionFilePath = submissionFilePath;
    }
    
    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
    
    public LocalDateTime getDeadline() {
        return deadline;
    }
    
    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }
    
    public boolean isLateSubmission() {
        return isLateSubmission;
    }
    
    public void setLateSubmission(boolean lateSubmission) {
        isLateSubmission = lateSubmission;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public int getObtainedMarks() {
        return obtainedMarks;
    }
    
    public void setObtainedMarks(int obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
    }
    
    public int getMaxMarks() {
        return maxMarks;
    }
    
    public void setMaxMarks(int maxMarks) {
        this.maxMarks = maxMarks;
    }
    
    public double getSubmissionPercentage() {
        if (maxMarks == 0) return 0.0;
        return (obtainedMarks * 100.0) / maxMarks;
    }
    
    public String getFeedback() {
        return feedback;
    }
    
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
    
    public int getVersion() {
        return version;
    }
    
    public void setVersion(int version) {
        this.version = version;
    }
    
    public void incrementVersion() {
        this.version++;
    }
    
    public String getPlagiarismPercentage() {
        return plagiarismPercentage;
    }
    
    public void setPlagiarismPercentage(String plagiarismPercentage) {
        this.plagiarismPercentage = plagiarismPercentage;
    }
    
    public String getTeacherComments() {
        return teacherComments;
    }
    
    public void setTeacherComments(String teacherComments) {
        this.teacherComments = teacherComments;
    }
    
    public LocalDateTime getGradedAt() {
        return gradedAt;
    }
    
    public void setGradedAt(LocalDateTime gradedAt) {
        this.gradedAt = gradedAt;
    }
    
    public String getGradedBy() {
        return gradedBy;
    }
    
    public void setGradedBy(String gradedBy) {
        this.gradedBy = gradedBy;
    }
    
    public boolean isResubmissionAllowed() {
        return resubmissionAllowed;
    }
    
    public void setResubmissionAllowed(boolean resubmissionAllowed) {
        this.resubmissionAllowed = resubmissionAllowed;
    }
    
    @Override
    public String toString() {
        return "Submission{" +
                "submissionId='" + submissionId + '\'' +
                ", homeworkId='" + homeworkId + '\'' +
                ", studentId='" + studentId + '\'' +
                ", status='" + status + '\'' +
                ", obtainedMarks=" + obtainedMarks +
                ", version=" + version +
                ", isLateSubmission=" + isLateSubmission +
                '}';
    }
}
