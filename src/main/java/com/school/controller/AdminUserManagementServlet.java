package com.school.controller;

import com.school.model.*;
import com.school.security.SecurityManager;
import com.school.service.AuthenticationService;
import com.school.service.StudentService;
import com.school.storage.CacheManager;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
 * Admin User Management Servlet
 * Handles creation, update, deletion of users
 */
@WebServlet("/admin/users")
public class AdminUserManagementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CacheManager cacheManager = CacheManager.getInstance();
    private final AuthenticationService authService = AuthenticationService.getInstance();
    private final SecurityManager securityManager = SecurityManager.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("list".equals(action)) {
            listAllUsers(request, response);
        } else if ("view".equals(action)) {
            viewUser(request, response);
        } else {
            listAllUsers(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("create".equals(action)) {
            createUser(request, response);
        } else if ("update".equals(action)) {
            updateUser(request, response);
        } else if ("delete".equals(action)) {
            deleteUser(request, response);
        } else if ("resetPassword".equals(action)) {
            resetUserPassword(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
        }
    }
    
    private void listAllUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Map<String, Object> usersMap = cacheManager.getAll("users");
            List<User> users = new ArrayList<>();
            
            for (Object obj : usersMap.values()) {
                if (obj instanceof User) {
                    users.add((User) obj);
                }
            }
            
            request.setAttribute("users", users);
            request.setAttribute("totalUsers", users.size());
            
            request.getRequestDispatcher("/jsp/admin/users-list.jsp").forward(request, response);
        } catch (Exception e) {
            System.err.println("[AdminUsers] Error listing users: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void viewUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String userId = request.getParameter("userId");
            User user = (User) cacheManager.get("users", userId);
            
            if (user == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            request.setAttribute("user", user);
            request.getRequestDispatcher("/jsp/admin/user-view.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void createUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String userId = "USER_" + System.currentTimeMillis();
            String userName = request.getParameter("userName");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String role = request.getParameter("role");
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String phone = request.getParameter("phone");
            String address = request.getParameter("address");
            
            // Validate inputs
            if (userName == null || email == null || password == null || role == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing required fields");
                return;
            }
            
            // Hash password
            String passwordHash = securityManager.hashPassword(password);
            
            // Create user
            User user = new User(userId, userName, email, passwordHash, role, firstName, lastName, phone, address);
            user.setActive(true);
            
            // Add to cache
            cacheManager.put("users", userId, user);
            cacheManager.setDirty("users");
            
            System.out.println("[AdminUsers] Created user: " + userId + " (" + role + ")");
            
            response.setStatus(HttpServletResponse.SC_CREATED);
            response.sendRedirect(request.getContextPath() + "/admin/users?action=view&userId=" + userId);
        } catch (Exception e) {
            System.err.println("[AdminUsers] Error creating user: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void updateUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String userId = request.getParameter("userId");
            User user = (User) cacheManager.get("users", userId);
            
            if (user == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            // Update fields
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String address = request.getParameter("address");
            String active = request.getParameter("active");
            
            if (firstName != null) user.setFirstName(firstName);
            if (lastName != null) user.setLastName(lastName);
            if (email != null) user.setEmail(email);
            if (phone != null) user.setPhone(phone);
            if (address != null) user.setAddress(address);
            if (active != null) user.setActive("true".equals(active));
            
            user.setUpdatedAt(java.time.LocalDateTime.now());
            
            cacheManager.put("users", userId, user);
            cacheManager.setDirty("users");
            
            System.out.println("[AdminUsers] Updated user: " + userId);
            
            response.setStatus(HttpServletResponse.SC_OK);
            response.sendRedirect(request.getContextPath() + "/admin/users?action=view&userId=" + userId);
        } catch (Exception e) {
            System.err.println("[AdminUsers] Error updating user: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String userId = request.getParameter("userId");
            cacheManager.remove("users", userId);
            cacheManager.setDirty("users");
            
            System.out.println("[AdminUsers] Deleted user: " + userId);
            
            response.sendRedirect(request.getContextPath() + "/admin/users?action=list");
        } catch (Exception e) {
            System.err.println("[AdminUsers] Error deleting user: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void resetUserPassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String userId = request.getParameter("userId");
            String newPassword = request.getParameter("newPassword");
            
            User user = (User) cacheManager.get("users", userId);
            if (user == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            String passwordHash = securityManager.hashPassword(newPassword);
            user.setPasswordHash(passwordHash);
            
            cacheManager.put("users", userId, user);
            cacheManager.setDirty("users");
            
            System.out.println("[AdminUsers] Password reset for user: " + userId);
            
            response.setStatus(HttpServletResponse.SC_OK);
            response.sendRedirect(request.getContextPath() + "/admin/users?action=view&userId=" + userId);
        } catch (Exception e) {
            System.err.println("[AdminUsers] Error resetting password: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
