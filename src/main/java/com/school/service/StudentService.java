package com.school.service;

import com.school.model.Student;
import com.school.storage.CacheManager;
import java.util.*;

/**
 * Student Service for managing student operations
 */
public class StudentService {
    private static final StudentService instance = new StudentService();
    private final CacheManager cacheManager;
    
    private StudentService() {
        this.cacheManager = CacheManager.getInstance();
    }
    
    public static StudentService getInstance() {
        return instance;
    }
    
    /**
     * Create new student
     */
    public boolean createStudent(Student student) {
        try {
            cacheManager.put("students", student.getUserId(), student);
            cacheManager.setDirty("students");
            System.out.println("[StudentService] Created student: " + student.getUserId());
            return true;
        } catch (Exception e) {
            System.err.println("[StudentService] Error creating student: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get student by ID
     */
    public Student getStudentById(String studentId) {
        try {
            return (Student) cacheManager.get("students", studentId);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Get all students in a class
     */
    public List<Student> getStudentsByClass(String classSection) {
        List<Student> result = new ArrayList<>();
        try {
            Map<String, Object> studentsCache = cacheManager.getAll("students");
            for (Object obj : studentsCache.values()) {
                if (obj instanceof Student) {
                    Student student = (Student) obj;
                    if (student.getClassSection().equals(classSection)) {
                        result.add(student);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[StudentService] Error getting students by class: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * Update student
     */
    public boolean updateStudent(Student student) {
        try {
            student.setUpdatedAt(java.time.LocalDateTime.now());
            cacheManager.put("students", student.getUserId(), student);
            cacheManager.setDirty("students");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Delete student
     */
    public boolean deleteStudent(String studentId) {
        try {
            cacheManager.remove("students", studentId);
            cacheManager.setDirty("students");
            System.out.println("[StudentService] Deleted student: " + studentId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get total student count
     */
    public int getTotalStudents() {
        return cacheManager.size("students");
    }
}
