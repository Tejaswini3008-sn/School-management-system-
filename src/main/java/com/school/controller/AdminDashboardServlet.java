package com.school.controller;

import com.school.backup.BackupRecoveryManager;
import com.school.service.StudentService;
import com.school.storage.CacheManager;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
 * Admin Dashboard Servlet
 * Provides analytics and dashboard data for administrators
 */
public class AdminDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CacheManager cacheManager = CacheManager.getInstance();
    private final StudentService studentService = StudentService.getInstance();
    private final BackupRecoveryManager backupManager = BackupRecoveryManager.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        try {
            // Prepare dashboard statistics
            Map<String, Integer> stats = new HashMap<>();
            stats.put("totalUsers", cacheManager.size("users"));
            stats.put("totalStudents", cacheManager.size("students"));
            stats.put("totalTeachers", cacheManager.size("teachers"));
            stats.put("totalParents", cacheManager.size("parents"));
            stats.put("totalHomework", cacheManager.size("homework"));
            stats.put("totalSubmissions", cacheManager.size("submissions"));
            stats.put("totalAttendance", cacheManager.size("attendance"));
            
            // Get recent backups
            List<String> backups = backupManager.listBackups();
            
            // Get system info
            Map<String, Object> systemInfo = new HashMap<>();
            systemInfo.put("dataDirectory", cacheManager.getInstance().getClass().getClassLoader().getResource(""));
            systemInfo.put("backupDirectory", backupManager.getBackupDirectory());
            systemInfo.put("recentBackups", backups.size());
            
            request.setAttribute("statistics", stats);
            request.setAttribute("backups", backups);
            request.setAttribute("systemInfo", systemInfo);
            
            request.getRequestDispatcher("/jsp/admin/dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            System.err.println("[AdminDashboard] Error: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
