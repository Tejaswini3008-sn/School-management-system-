package com.school.service;

import com.school.model.Homework;
import com.school.model.Submission;
import com.school.storage.CacheManager;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Homework Service for managing homework and submissions
 */
public class HomeworkService {
    private static final HomeworkService instance = new HomeworkService();
    private final CacheManager cacheManager;
    
    private HomeworkService() {
        this.cacheManager = CacheManager.getInstance();
    }
    
    public static HomeworkService getInstance() {
        return instance;
    }
    
    /**
     * Create homework
     */
    public boolean createHomework(Homework homework) {
        try {
            cacheManager.put("homework", homework.getHomeworkId(), homework);
            cacheManager.setDirty("homework");
            System.out.println("[HomeworkService] Created homework: " + homework.getHomeworkId());
            return true;
        } catch (Exception e) {
            System.err.println("[HomeworkService] Error creating homework: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get homework by ID
     */
    public Homework getHomeworkById(String homeworkId) {
        try {
            return (Homework) cacheManager.get("homework", homeworkId);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Get all homework for a teacher
     */
    public List<Homework> getHomeworkByTeacher(String teacherId) {
        List<Homework> result = new ArrayList<>();
        try {
            Map<String, Object> homeworkCache = cacheManager.getAll("homework");
            for (Object obj : homeworkCache.values()) {
                if (obj instanceof Homework) {
                    Homework hw = (Homework) obj;
                    if (hw.getTeacherId().equals(teacherId) && hw.isActive()) {
                        result.add(hw);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[HomeworkService] Error getting homework: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * Get homework for a class
     */
    public List<Homework> getHomeworkByClass(String classSection) {
        List<Homework> result = new ArrayList<>();
        try {
            Map<String, Object> homeworkCache = cacheManager.getAll("homework");
            for (Object obj : homeworkCache.values()) {
                if (obj instanceof Homework) {
                    Homework hw = (Homework) obj;
                    if (hw.getClassSection().equals(classSection) && hw.isActive()) {
                        result.add(hw);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[HomeworkService] Error getting homework by class: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * Submit homework
     */
    public boolean submitHomework(Submission submission) {
        try {
            Homework homework = getHomeworkById(submission.getHomeworkId());
            if (homework == null) {
                return false;
            }
            
            // Check if late submission
            if (LocalDateTime.now().isAfter(homework.getDeadline())) {
                submission.setLateSubmission(true);
                if (!homework.isAllowLateSubmission()) {
                    return false;
                }
            }
            
            submission.setStatus("SUBMITTED");
            submission.setDeadline(homework.getDeadline());
            submission.setMaxMarks(homework.getMaxMarks());
            
            // Add to submissions cache
            cacheManager.put("submissions", submission.getSubmissionId(), submission);
            cacheManager.setDirty("submissions");
            
            // Update homework submissions list
            homework.addSubmission(submission.getSubmissionId());
            cacheManager.put("homework", homework.getHomeworkId(), homework);
            cacheManager.setDirty("homework");
            
            System.out.println("[HomeworkService] Homework submitted: " + submission.getSubmissionId());
            return true;
        } catch (Exception e) {
            System.err.println("[HomeworkService] Error submitting homework: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get submission by ID
     */
    public Submission getSubmissionById(String submissionId) {
        try {
            return (Submission) cacheManager.get("submissions", submissionId);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Get submissions for a homework
     */
    public List<Submission> getSubmissionsByHomework(String homeworkId) {
        List<Submission> result = new ArrayList<>();
        try {
            Map<String, Object> submissionsCache = cacheManager.getAll("submissions");
            for (Object obj : submissionsCache.values()) {
                if (obj instanceof Submission) {
                    Submission sub = (Submission) obj;
                    if (sub.getHomeworkId().equals(homeworkId)) {
                        result.add(sub);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[HomeworkService] Error getting submissions: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * Get submissions for a student
     */
    public List<Submission> getSubmissionsByStudent(String studentId) {
        List<Submission> result = new ArrayList<>();
        try {
            Map<String, Object> submissionsCache = cacheManager.getAll("submissions");
            for (Object obj : submissionsCache.values()) {
                if (obj instanceof Submission) {
                    Submission sub = (Submission) obj;
                    if (sub.getStudentId().equals(studentId)) {
                        result.add(sub);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[HomeworkService] Error getting student submissions: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * Grade submission
     */
    public boolean gradeSubmission(String submissionId, int obtainedMarks, String feedback, String gradedBy) {
        try {
            Submission submission = getSubmissionById(submissionId);
            if (submission == null) {
                return false;
            }
            
            submission.setObtainedMarks(obtainedMarks);
            submission.setFeedback(feedback);
            submission.setGradedBy(gradedBy);
            submission.setStatus("GRADED");
            submission.setGradedAt(LocalDateTime.now());
            
            cacheManager.put("submissions", submissionId, submission);
            cacheManager.setDirty("submissions");
            
            System.out.println("[HomeworkService] Graded submission: " + submissionId + " marks: " + obtainedMarks);
            return true;
        } catch (Exception e) {
            System.err.println("[HomeworkService] Error grading submission: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Calculate plagiarism percentage (simple text matching)
     */
    public String calculatePlagiarismPercentage(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return "0%";
        }
        
        String[] words1 = text1.toLowerCase().split("\\s+");
        String[] words2 = text2.toLowerCase().split("\\s+");
        
        Set<String> commonWords = new HashSet<>();
        for (String word : words1) {
            for (String word2 : words2) {
                if (word.equals(word2)) {
                    commonWords.add(word);
                }
            }
        }
        
        int totalWords = Math.max(words1.length, words2.length);
        double percentage = (commonWords.size() * 100.0) / totalWords;
        
        return String.format("%.2f%%", percentage);
    }
}
