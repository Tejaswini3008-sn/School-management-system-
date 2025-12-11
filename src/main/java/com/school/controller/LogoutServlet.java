package com.school.controller;

import com.school.security.SessionManager;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Logout Servlet for user session termination
 */
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final SessionManager sessionManager = SessionManager.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        try {
            // Get session token
            String sessionToken = (String) request.getSession().getAttribute("sessionToken");
            String userName = (String) request.getSession().getAttribute("userName");
            
            // Invalidate session in session manager
            if (sessionToken != null) {
                sessionManager.invalidateSession(sessionToken);
                System.out.println("[Logout] User logged out: " + userName);
            }
            
            // Invalidate HTTP session
            request.getSession().invalidate();
            
            // Redirect to login page
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        } catch (Exception e) {
            System.err.println("[LogoutServlet] Error: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        }
    }
}
