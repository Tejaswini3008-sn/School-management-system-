package com.school.service;

import com.school.model.Attendance;
import com.school.model.Student;
import com.school.storage.CacheManager;
import java.time.LocalDate;
import java.util.*;

/**
 * Attendance Service for managing student attendance
 */
public class AttendanceService {
    private static final AttendanceService instance = new AttendanceService();
    private final CacheManager cacheManager;
    private final StudentService studentService;
    
    private AttendanceService() {
        this.cacheManager = CacheManager.getInstance();
        this.studentService = StudentService.getInstance();
    }
    
    public static AttendanceService getInstance() {
        return instance;
    }
    
    /**
     * Record attendance
     */
    public boolean recordAttendance(Attendance attendance) {
        try {
            cacheManager.put("attendance", attendance.getAttendanceId(), attendance);
            cacheManager.setDirty("attendance");
            
            // Update student attendance stats
            updateStudentAttendance(attendance.getStudentId(), attendance);
            
            System.out.println("[AttendanceService] Recorded: " + attendance.getAttendanceId());
            return true;
        } catch (Exception e) {
            System.err.println("[AttendanceService] Error recording attendance: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get attendance records for a student on a date
     */
    public Attendance getAttendanceByStudentDate(String studentId, LocalDate date) {
        try {
            Map<String, Object> attendanceCache = cacheManager.getAll("attendance");
            for (Object obj : attendanceCache.values()) {
                if (obj instanceof Attendance) {
                    Attendance att = (Attendance) obj;
                    if (att.getStudentId().equals(studentId) && att.getDate().equals(date)) {
                        return att;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[AttendanceService] Error getting attendance: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all attendance records for a student
     */
    public List<Attendance> getAttendanceByStudent(String studentId) {
        List<Attendance> result = new ArrayList<>();
        try {
            Map<String, Object> attendanceCache = cacheManager.getAll("attendance");
            for (Object obj : attendanceCache.values()) {
                if (obj instanceof Attendance) {
                    Attendance att = (Attendance) obj;
                    if (att.getStudentId().equals(studentId)) {
                        result.add(att);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[AttendanceService] Error getting student attendance: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * Get attendance for a class on a date
     */
    public List<Attendance> getAttendanceByClassDate(String classSection, LocalDate date) {
        List<Attendance> result = new ArrayList<>();
        try {
            Map<String, Object> attendanceCache = cacheManager.getAll("attendance");
            for (Object obj : attendanceCache.values()) {
                if (obj instanceof Attendance) {
                    Attendance att = (Attendance) obj;
                    if (att.getClassSection().equals(classSection) && att.getDate().equals(date)) {
                        result.add(att);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[AttendanceService] Error getting class attendance: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * Calculate attendance percentage for a student
     */
    public double calculateAttendancePercentage(String studentId) {
        try {
            List<Attendance> records = getAttendanceByStudent(studentId);
            if (records.isEmpty()) {
                return 0.0;
            }
            
            long presentDays = records.stream()
                .filter(att -> "PRESENT".equals(att.getStatus()))
                .count();
            
            long totalDays = records.size();
            
            return (presentDays * 100.0) / totalDays;
        } catch (Exception e) {
            return 0.0;
        }
    }
    
    /**
     * Update student attendance stats
     */
    private void updateStudentAttendance(String studentId, Attendance attendance) {
        try {
            Student student = studentService.getStudentById(studentId);
            if (student != null) {
                int totalAttendance = student.getTotalAttendance() + 1;
                int presentDays = student.getPresentDays();
                
                if ("PRESENT".equals(attendance.getStatus())) {
                    presentDays++;
                }
                
                student.setTotalAttendance(totalAttendance);
                student.setPresentDays(presentDays);
                
                studentService.updateStudent(student);
            }
        } catch (Exception e) {
            System.err.println("[AttendanceService] Error updating student attendance: " + e.getMessage());
        }
    }
}
