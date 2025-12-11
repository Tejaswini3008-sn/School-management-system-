package com.school.controller;

import com.school.security.SessionManager;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Session Authorization Filter
 * Validates user session and enforces role-based access control
 */
public class AuthorizationFilter implements Filter {
    private final SessionManager sessionManager = SessionManager.getInstance();
    private static final String[] PUBLIC_PAGES = {"/login", "/jsp/login.jsp", "/index.jsp"};
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("[AuthorizationFilter] Initialized");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        
        // Get requested URI
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());
        
        // Check if page is public
        boolean isPublicPage = false;
        for (String publicPage : PUBLIC_PAGES) {
            if (path.contains(publicPage)) {
                isPublicPage = true;
                break;
            }
        }
        
        if (isPublicPage) {
            chain.doFilter(request, response);
            return;
        }
        
        // Check if session exists and is valid
        if (session == null || session.getAttribute("sessionToken") == null) {
            System.out.println("[AuthFilter] No valid session, redirecting to login: " + path);
            httpResponse.sendRedirect(contextPath + "/jsp/login.jsp");
            return;
        }
        
        // Validate session token
        String sessionToken = (String) session.getAttribute("sessionToken");
        if (!sessionManager.isValidToken(sessionToken)) {
            System.out.println("[AuthFilter] Invalid session token, redirecting to login");
            session.invalidate();
            httpResponse.sendRedirect(contextPath + "/jsp/login.jsp");
            return;
        }
        
        // Check role-based access
        String userRole = (String) session.getAttribute("userRole");
        
        if (path.startsWith("/admin") || path.contains("/admin/")) {
            if (!"ADMIN".equals(userRole)) {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                return;
            }
        } else if (path.startsWith("/teacher") || path.contains("/teacher/")) {
            if (!"TEACHER".equals(userRole)) {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                return;
            }
        } else if (path.startsWith("/student") || path.contains("/student/")) {
            if (!"STUDENT".equals(userRole)) {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                return;
            }
        } else if (path.startsWith("/parent") || path.contains("/parent/")) {
            if (!"PARENT".equals(userRole)) {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                return;
            }
        }
        
        // Continue with the request
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        System.out.println("[AuthorizationFilter] Destroyed");
    }
}
