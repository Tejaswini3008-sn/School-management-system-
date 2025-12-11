package com.school.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Marks Entity
 * Stores student marks/grades for exams and assessments
 */
public class Marks implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String marksId;
    private String studentId;
    private String subject;
    private String classSection;
    private int examNumber; // 1st, 2nd, 3rd etc
    private int obtainedMarks;
    private int totalMarks;
    private String grade; // A, B, C, D, F
    private double percentage;
    private String remarks;
    private LocalDateTime recordedAt;
    private String recordedBy; // Teacher ID
    private LocalDateTime updatedAt;
    private String feedback;
    
    public Marks(String marksId, String studentId, String subject, String classSection,
                 int examNumber, int obtainedMarks, int totalMarks) {
        this.marksId = marksId;
        this.studentId = studentId;
        this.subject = subject;
        this.classSection = classSection;
        this.examNumber = examNumber;
        this.obtainedMarks = obtainedMarks;
        this.totalMarks = totalMarks;
        this.percentage = calculatePercentage();
        this.grade = calculateGrade();
        this.recordedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    private double calculatePercentage() {
        if (totalMarks == 0) return 0.0;
        return (obtainedMarks * 100.0) / totalMarks;
    }
    
    private String calculateGrade() {
        if (percentage >= 90) return "A";
        if (percentage >= 80) return "B";
        if (percentage >= 70) return "C";
        if (percentage >= 60) return "D";
        return "F";
    }
    
    // Getters and Setters
    public String getMarksId() {
        return marksId;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public String getClassSection() {
        return classSection;
    }
    
    public int getExamNumber() {
        return examNumber;
    }
    
    public int getObtainedMarks() {
        return obtainedMarks;
    }
    
    public void setObtainedMarks(int obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
        this.percentage = calculatePercentage();
        this.grade = calculateGrade();
        this.updatedAt = LocalDateTime.now();
    }
    
    public int getTotalMarks() {
        return totalMarks;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public double getPercentage() {
        return percentage;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
    
    public String getRecordedBy() {
        return recordedBy;
    }
    
    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public String getFeedback() {
        return feedback;
    }
    
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
    
    @Override
    public String toString() {
        return "Marks{" +
                "marksId='" + marksId + '\'' +
                ", studentId='" + studentId + '\'' +
                ", subject='" + subject + '\'' +
                ", obtainedMarks=" + obtainedMarks +
                ", totalMarks=" + totalMarks +
                ", percentage=" + percentage +
                ", grade='" + grade + '\'' +
                '}';
    }
}
