package com.school.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Attendance Entity
 * Records student attendance for each date
 */
public class Attendance implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String attendanceId;
    private String studentId;
    private String classSection;
    private LocalDate date;
    private String status; // PRESENT, ABSENT, LEAVE, LATE
    private String markedBy; // Teacher ID who marked attendance
    private String remarks;
    private LocalDate remarksDate;
    
    public Attendance(String attendanceId, String studentId, String classSection, LocalDate date) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.classSection = classSection;
        this.date = date;
        this.status = "PRESENT";
    }
    
    // Getters and Setters
    public String getAttendanceId() {
        return attendanceId;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public String getClassSection() {
        return classSection;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getMarkedBy() {
        return markedBy;
    }
    
    public void setMarkedBy(String markedBy) {
        this.markedBy = markedBy;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    public LocalDate getRemarksDate() {
        return remarksDate;
    }
    
    public void setRemarksDate(LocalDate remarksDate) {
        this.remarksDate = remarksDate;
    }
    
    @Override
    public String toString() {
        return "Attendance{" +
                "attendanceId='" + attendanceId + '\'' +
                ", studentId='" + studentId + '\'' +
                ", date=" + date +
                ", status='" + status + '\'' +
                '}';
    }
}
