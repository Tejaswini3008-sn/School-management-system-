package com.school.controller;

import com.school.model.User;
import com.school.security.SessionManager;
import com.school.security.SessionToken;
import com.school.service.AuthenticationService;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Login Servlet for user authentication
 */
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final AuthenticationService authService = AuthenticationService.getInstance();
    private final SessionManager sessionManager = SessionManager.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Redirect to login page
        request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String userName = request.getParameter("userName");
        String password = request.getParameter("password");
        
        if (userName == null || password == null || userName.isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "Username and password are required");
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
            return;
        }
        
        try {
            // Authenticate user
            User user = authService.authenticate(userName, password);
            
            if (user != null) {
                // Create session token
                SessionToken token = sessionManager.createSession(
                    user.getUserId(),
                    user.getUserName(),
                    user.getRole()
                );
                
                // Set cookie or session attribute
                request.getSession().setAttribute("sessionToken", token.getToken());
                request.getSession().setAttribute("userId", user.getUserId());
                request.getSession().setAttribute("userName", user.getUserName());
                request.getSession().setAttribute("userRole", user.getRole());
                
                System.out.println("[Login] User authenticated: " + userName + " Role: " + user.getRole());
                
                // Redirect based on role
                String redirectUrl = getDashboardUrl(user.getRole());
                response.sendRedirect(redirectUrl);
            } else {
                request.setAttribute("error", "Invalid username or password");
                request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
            }
        } catch (Exception e) {
            System.err.println("[LoginServlet] Error: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "An error occurred during login");
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
        }
    }
    
    /**
     * Get dashboard URL based on user role
     */
    private String getDashboardUrl(String role) {
        return switch (role) {
            case "ADMIN" -> "/jsp/admin/dashboard.jsp";
            case "TEACHER" -> "/jsp/teacher/dashboard.jsp";
            case "STUDENT" -> "/jsp/student/dashboard.jsp";
            case "PARENT" -> "/jsp/parent/dashboard.jsp";
            default -> "/jsp/login.jsp";
        };
    }
}
