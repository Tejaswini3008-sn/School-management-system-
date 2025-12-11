<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.Map" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - School Management System</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #f5f5f5;
            color: #333;
        }
        
        .header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }
        
        .header h1 {
            font-size: 24px;
        }
        
        .user-info {
            display: flex;
            align-items: center;
            gap: 20px;
        }
        
        .logout-btn {
            background-color: #ff6b6b;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
            font-size: 14px;
        }
        
        .logout-btn:hover {
            background-color: #ff5252;
        }
        
        .container {
            max-width: 1200px;
            margin: 30px auto;
            padding: 0 20px;
        }
        
        .dashboard-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }
        
        .stat-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
            transition: transform 0.2s, box-shadow 0.2s;
        }
        
        .stat-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
        }
        
        .stat-card h3 {
            font-size: 14px;
            color: #666;
            margin-bottom: 10px;
            text-transform: uppercase;
        }
        
        .stat-number {
            font-size: 36px;
            font-weight: bold;
            color: #667eea;
        }
        
        .menu-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 15px;
            margin-bottom: 30px;
        }
        
        .menu-item {
            background: white;
            padding: 20px;
            border-radius: 10px;
            text-align: center;
            text-decoration: none;
            color: #333;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
            transition: all 0.2s;
            border-left: 4px solid #667eea;
        }
        
        .menu-item:hover {
            transform: translateY(-5px);
            box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
            background-color: #f9f9f9;
        }
        
        .menu-item h4 {
            font-size: 18px;
            margin-bottom: 10px;
        }
        
        .menu-item p {
            font-size: 12px;
            color: #666;
        }
        
        table {
            width: 100%;
            border-collapse: collapse;
            background: white;
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
        }
        
        table th {
            background-color: #f5f5f5;
            padding: 15px;
            text-align: left;
            font-weight: 600;
            border-bottom: 2px solid #e0e0e0;
        }
        
        table td {
            padding: 12px 15px;
            border-bottom: 1px solid #e0e0e0;
        }
        
        table tr:last-child td {
            border-bottom: none;
        }
    </style>
</head>
<body>
    <div class="header">
        <h1>Admin Dashboard</h1>
        <div class="user-info">
            <span>Welcome, <%= session.getAttribute("userName") %></span>
            <a href="${pageContext.request.contextPath}/logout" class="logout-btn">Logout</a>
        </div>
    </div>
    
    <div class="container">
        <h2 style="margin-bottom: 20px;">System Statistics</h2>
        
        <div class="dashboard-grid">
            <%
                @SuppressWarnings("unchecked")
                Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("statistics");
                if (stats != null) {
            %>
                <div class="stat-card">
                    <h3>Total Users</h3>
                    <div class="stat-number"><%= stats.getOrDefault("totalUsers", 0) %></div>
                </div>
                
                <div class="stat-card">
                    <h3>Total Students</h3>
                    <div class="stat-number"><%= stats.getOrDefault("totalStudents", 0) %></div>
                </div>
                
                <div class="stat-card">
                    <h3>Total Teachers</h3>
                    <div class="stat-number"><%= stats.getOrDefault("totalTeachers", 0) %></div>
                </div>
                
                <div class="stat-card">
                    <h3>Total Parents</h3>
                    <div class="stat-number"><%= stats.getOrDefault("totalParents", 0) %></div>
                </div>
                
                <div class="stat-card">
                    <h3>Active Homeworks</h3>
                    <div class="stat-number"><%= stats.getOrDefault("totalHomework", 0) %></div>
                </div>
                
                <div class="stat-card">
                    <h3>Submissions</h3>
                    <div class="stat-number"><%= stats.getOrDefault("totalSubmissions", 0) %></div>
                </div>
            <% } %>
        </div>
        
        <h2 style="margin-bottom: 20px;">Management Options</h2>
        
        <div class="menu-grid">
            <a href="${pageContext.request.contextPath}/admin/users" class="menu-item">
                <h4>👥 User Management</h4>
                <p>Create, update, and manage all users</p>
            </a>
            
            <a href="${pageContext.request.contextPath}/admin/backup" class="menu-item">
                <h4>💾 Backup & Restore</h4>
                <p>Create backups and restore system data</p>
            </a>
            
            <a href="#" class="menu-item">
                <h4>📚 Classes & Subjects</h4>
                <p>Manage academic classes and subjects</p>
            </a>
            
            <a href="#" class="menu-item">
                <h4>📅 Academic Year</h4>
                <p>Manage academic year settings</p>
            </a>
            
            <a href="#" class="menu-item">
                <h4>📊 Analytics</h4>
                <p>View system analytics and reports</p>
            </a>
            
            <a href="#" class="menu-item">
                <h4>⚙️ System Settings</h4>
                <p>Configure system settings</p>
            </a>
        </div>
    </div>
</body>
</html>
