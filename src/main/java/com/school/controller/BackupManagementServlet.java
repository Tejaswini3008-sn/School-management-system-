package com.school.controller;

import com.school.backup.BackupRecoveryManager;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Backup Management Servlet
 * Handles backup creation, restoration, and verification
 */
@WebServlet("/admin/backup")
public class BackupManagementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final BackupRecoveryManager backupManager = BackupRecoveryManager.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("list".equals(action)) {
            listBackups(request, response);
        } else if ("verify".equals(action)) {
            verifyBackup(request, response);
        } else {
            listBackups(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("create".equals(action)) {
            createBackup(request, response);
        } else if ("restore".equals(action)) {
            restoreBackup(request, response);
        } else if ("delete".equals(action)) {
            deleteBackup(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
    
    private void listBackups(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<String> backups = backupManager.listBackups();
            request.setAttribute("backups", backups);
            request.getRequestDispatcher("/jsp/admin/backup-list.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void createBackup(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String backupFileName = backupManager.createBackup();
            
            if (backupFileName != null) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                System.out.println("[Backup] Created: " + backupFileName);
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                System.err.println("[Backup] Failed to create backup");
            }
            
            response.sendRedirect(request.getContextPath() + "/admin/backup?action=list");
        } catch (Exception e) {
            System.err.println("[Backup] Error: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void restoreBackup(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String backupFileName = request.getParameter("backupFile");
            
            if (backupFileName == null || backupFileName.isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Backup file not specified");
                return;
            }
            
            boolean success = backupManager.restoreFromBackup(backupFileName);
            
            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                System.out.println("[Backup] Restored: " + backupFileName);
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                System.err.println("[Backup] Failed to restore backup");
            }
            
            response.sendRedirect(request.getContextPath() + "/admin/backup?action=list");
        } catch (Exception e) {
            System.err.println("[Backup] Error: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void verifyBackup(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String backupFileName = request.getParameter("backupFile");
            
            boolean isValid = backupManager.verifyBackupIntegrity(backupFileName);
            
            String status = isValid ? "VALID" : "CORRUPTED";
            request.setAttribute("backupFile", backupFileName);
            request.setAttribute("verificationStatus", status);
            
            request.getRequestDispatcher("/jsp/admin/backup-verify.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void deleteBackup(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String backupFileName = request.getParameter("backupFile");
            
            boolean success = backupManager.deleteBackup(backupFileName);
            
            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                System.out.println("[Backup] Deleted: " + backupFileName);
            }
            
            response.sendRedirect(request.getContextPath() + "/admin/backup?action=list");
        } catch (Exception e) {
            System.err.println("[Backup] Error deleting backup: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
