package com.school.controller;

import com.school.model.Attendance;
import com.school.model.Student;
import com.school.service.AttendanceService;
import com.school.service.StudentService;
import com.school.storage.CacheManager;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Teacher Attendance Management Servlet
 */
@WebServlet("/teacher/attendance")
public class TeacherAttendanceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final AttendanceService attendanceService = AttendanceService.getInstance();
    private final StudentService studentService = StudentService.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("mark".equals(action)) {
            showAttendanceForm(request, response);
        } else if ("view".equals(action)) {
            viewAttendance(request, response);
        } else {
            showAttendanceForm(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("save".equals(action)) {
            saveAttendance(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
    
    private void showAttendanceForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String classSection = request.getParameter("classSection");
            
            if (classSection != null && !classSection.isEmpty()) {
                List<Student> students = studentService.getStudentsByClass(classSection);
                request.setAttribute("students", students);
                request.setAttribute("classSection", classSection);
                request.setAttribute("attendanceDate", LocalDate.now());
            }
            
            request.getRequestDispatcher("/jsp/teacher/attendance-mark.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void saveAttendance(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String classSection = request.getParameter("classSection");
            String attendanceDateStr = request.getParameter("attendanceDate");
            String teacherId = (String) request.getSession().getAttribute("userId");
            
            LocalDate attendanceDate = LocalDate.parse(attendanceDateStr);
            List<Student> students = studentService.getStudentsByClass(classSection);
            
            for (Student student : students) {
                String attendanceStatus = request.getParameter("attendance_" + student.getUserId());
                
                if (attendanceStatus != null && !attendanceStatus.isEmpty()) {
                    String attendanceId = "ATT_" + student.getUserId() + "_" + attendanceDate;
                    Attendance attendance = new Attendance(attendanceId, student.getUserId(), classSection, attendanceDate);
                    attendance.setStatus(attendanceStatus);
                    attendance.setMarkedBy(teacherId);
                    
                    attendanceService.recordAttendance(attendance);
                }
            }
            
            System.out.println("[Attendance] Saved for class: " + classSection + " date: " + attendanceDate);
            
            response.sendRedirect(request.getContextPath() + "/teacher/attendance?action=view&classSection=" + classSection);
        } catch (Exception e) {
            System.err.println("[TeacherAttendance] Error: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void viewAttendance(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String classSection = request.getParameter("classSection");
            String dateStr = request.getParameter("date");
            
            LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : LocalDate.now();
            List<Attendance> attendanceRecords = attendanceService.getAttendanceByClassDate(classSection, date);
            
            request.setAttribute("attendanceRecords", attendanceRecords);
            request.setAttribute("classSection", classSection);
            request.setAttribute("date", date);
            
            request.getRequestDispatcher("/jsp/teacher/attendance-view.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
