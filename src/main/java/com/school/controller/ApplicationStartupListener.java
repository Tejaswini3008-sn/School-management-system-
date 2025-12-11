package com.school.controller;

import com.school.backup.BackupRecoveryManager;
import com.school.security.SecurityManager;
import com.school.service.AuthenticationService;
import com.school.storage.CacheManager;
import com.school.storage.FileStorageManager;
import com.school.sync.AutoSyncEngine;
import com.school.model.User;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.util.HashMap;
import java.util.Map;

/**
 * Application Startup Listener
 * Initializes the system on application startup
 */
public class ApplicationStartupListener implements ServletContextListener {
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("\n========================================");
        System.out.println("  SCHOOL MANAGEMENT SYSTEM STARTUP");
        System.out.println("========================================\n");
        
        try {
            // Initialize components
            System.out.println("[Startup] Initializing Storage Manager...");
            FileStorageManager storageManager = FileStorageManager.getInstance();
            
            System.out.println("[Startup] Initializing Cache Manager...");
            CacheManager cacheManager = CacheManager.getInstance();
            
            System.out.println("[Startup] Initializing Security Manager...");
            SecurityManager securityManager = SecurityManager.getInstance();
            
            System.out.println("[Startup] Initializing Backup & Recovery Manager...");
            BackupRecoveryManager backupManager = BackupRecoveryManager.getInstance();
            
            // Load data from disk
            System.out.println("[Startup] Loading data from disk...");
            AutoSyncEngine syncEngine = AutoSyncEngine.getInstance();
            syncEngine.loadAllFromDisk();
            
            // Initialize default users if database is empty
            initializeDefaultUsers(cacheManager, securityManager);
            
            // Start auto sync engine
            System.out.println("[Startup] Starting Auto Sync Engine...");
            syncEngine.start();
            
            // Log system info
            System.out.println("[Startup] Data directory: " + storageManager.getDataDirectory());
            System.out.println("[Startup] Backup directory: " + backupManager.getBackupDirectory());
            System.out.println("[Startup] Total users in cache: " + cacheManager.size("users"));
            System.out.println("[Startup] Total students in cache: " + cacheManager.size("students"));
            System.out.println("[Startup] Total teachers in cache: " + cacheManager.size("teachers"));
            
            System.out.println("\n========================================");
            System.out.println("  SYSTEM INITIALIZED SUCCESSFULLY");
            System.out.println("========================================\n");
            
        } catch (Exception e) {
            System.err.println("[Startup] ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Initialize default users if system is empty
     */
    private void initializeDefaultUsers(CacheManager cacheManager, SecurityManager securityManager) {
        try {
            // Check if users already exist
            if (cacheManager.size("users") > 0) {
                return; // Users already exist
            }
            
            System.out.println("[Startup] Creating default users...");
            
            Map<String, Object> usersMap = new HashMap<>();
            
            // Create admin user
            User admin = new User(
                "ADMIN001",
                "admin",
                "admin@school.com",
                securityManager.hashPassword("admin123"),
                "ADMIN",
                "System",
                "Administrator",
                "9000000000",
                "School Address"
            );
            admin.setActive(true);
            usersMap.put("ADMIN001", admin);
            
            // Create sample teacher
            User teacher = new User(
                "TEACHER001",
                "teacher",
                "teacher@school.com",
                securityManager.hashPassword("teacher123"),
                "TEACHER",
                "John",
                "Doe",
                "9111111111",
                "School Address"
            );
            teacher.setActive(true);
            usersMap.put("TEACHER001", teacher);
            
            // Create sample student
            User student = new User(
                "STUDENT001",
                "student",
                "student@school.com",
                securityManager.hashPassword("student123"),
                "STUDENT",
                "Jane",
                "Smith",
                "9222222222",
                "Student Address"
            );
            student.setActive(true);
            usersMap.put("STUDENT001", student);
            
            // Create sample parent
            User parent = new User(
                "PARENT001",
                "parent",
                "parent@school.com",
                securityManager.hashPassword("parent123"),
                "PARENT",
                "Mr.",
                "Smith",
                "9333333333",
                "Parent Address"
            );
            parent.setActive(true);
            usersMap.put("PARENT001", parent);
            
            // Load users into cache
            cacheManager.loadCache("users", usersMap);
            cacheManager.setDirty("users");
            
            System.out.println("[Startup] Default users created:");
            System.out.println("  - Admin: admin/admin123");
            System.out.println("  - Teacher: teacher/teacher123");
            System.out.println("  - Student: student/student123");
            System.out.println("  - Parent: parent/parent123");
            
        } catch (Exception e) {
            System.err.println("[Startup] Error creating default users: " + e.getMessage());
        }
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("\n========================================");
        System.out.println("  SYSTEM SHUTDOWN");
        System.out.println("========================================\n");
        
        try {
            // Force final sync
            System.out.println("[Shutdown] Performing final sync...");
            AutoSyncEngine syncEngine = AutoSyncEngine.getInstance();
            syncEngine.forceSync();
            
            // Stop auto sync engine
            System.out.println("[Shutdown] Stopping Auto Sync Engine...");
            syncEngine.stop();
            
            System.out.println("[Shutdown] System shutdown complete\n");
        } catch (Exception e) {
            System.err.println("[Shutdown] ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
