<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Teacher Dashboard - School Management System</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #f5f5f5;
        }
        
        .header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        
        .header h1 {
            font-size: 24px;
        }
        
        .logout-btn {
            background-color: #ff6b6b;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
        }
        
        .container {
            max-width: 1200px;
            margin: 30px auto;
            padding: 0 20px;
        }
        
        .menu-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 15px;
        }
        
        .menu-item {
            background: white;
            padding: 25px;
            border-radius: 10px;
            text-decoration: none;
            color: #333;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
            transition: all 0.2s;
            border-left: 4px solid #667eea;
            text-align: center;
        }
        
        .menu-item:hover {
            transform: translateY(-5px);
            box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
        }
        
        .menu-item h3 {
            font-size: 18px;
            margin-bottom: 10px;
        }
    </style>
</head>
<body>
    <div class="header">
        <h1>Teacher Dashboard</h1>
        <div style="display: flex; gap: 20px; align-items: center;">
            <span>Welcome, <%= session.getAttribute("userName") %></span>
            <a href="${pageContext.request.contextPath}/logout" class="logout-btn">Logout</a>
        </div>
    </div>
    
    <div class="container">
        <h2 style="margin-bottom: 20px;">Teacher Tools</h2>
        
        <div class="menu-grid">
            <a href="${pageContext.request.contextPath}/teacher/homework" class="menu-item">
                <h3>📝 Homework Management</h3>
                <p>Create and manage homework assignments</p>
            </a>
            
            <a href="${pageContext.request.contextPath}/teacher/attendance" class="menu-item">
                <h3>✓ Mark Attendance</h3>
                <p>Mark attendance for your classes</p>
            </a>
            
            <a href="#" class="menu-item">
                <h3>📊 My Performance</h3>
                <p>View analytics for your classes</p>
            </a>
            
            <a href="#" class="menu-item">
                <h3>👥 My Classes</h3>
                <p>Manage assigned classes</p>
            </a>
        </div>
    </div>
</body>
</html>
