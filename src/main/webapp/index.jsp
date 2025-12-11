<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    // Redirect to login if not already logged in
    String sessionToken = (String) session.getAttribute("sessionToken");
    if (sessionToken == null) {
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
    } else {
        // Redirect to appropriate dashboard based on role
        String userRole = (String) session.getAttribute("userRole");
        String redirectUrl = "/jsp/login.jsp";
        
        if ("ADMIN".equals(userRole)) {
            redirectUrl = request.getContextPath() + "/admin/dashboard";
        } else if ("TEACHER".equals(userRole)) {
            redirectUrl = request.getContextPath() + "/jsp/teacher/dashboard.jsp";
        } else if ("STUDENT".equals(userRole)) {
            redirectUrl = request.getContextPath() + "/jsp/student/dashboard.jsp";
        } else if ("PARENT".equals(userRole)) {
            redirectUrl = request.getContextPath() + "/jsp/parent/dashboard.jsp";
        }
        
        response.sendRedirect(redirectUrl);
    }
%>
