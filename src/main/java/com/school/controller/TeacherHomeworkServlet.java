package com.school.controller;

import com.school.model.Homework;
import com.school.model.Submission;
import com.school.service.HomeworkService;
import com.school.storage.CacheManager;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Teacher Homework Management Servlet
 */
public class TeacherHomeworkServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final HomeworkService homeworkService = HomeworkService.getInstance();
    private final CacheManager cacheManager = CacheManager.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String teacherId = (String) request.getSession().getAttribute("userId");
        
        if ("list".equals(action)) {
            listHomeworks(request, response, teacherId);
        } else if ("view".equals(action)) {
            viewHomework(request, response);
        } else if ("submissions".equals(action)) {
            viewSubmissions(request, response);
        } else {
            listHomeworks(request, response, teacherId);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String teacherId = (String) request.getSession().getAttribute("userId");
        
        if ("create".equals(action)) {
            createHomework(request, response, teacherId);
        } else if ("grade".equals(action)) {
            gradeSubmission(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
    
    private void listHomeworks(HttpServletRequest request, HttpServletResponse response, String teacherId)
            throws ServletException, IOException {
        try {
            List<Homework> homeworks = homeworkService.getHomeworkByTeacher(teacherId);
            request.setAttribute("homeworks", homeworks);
            request.getRequestDispatcher("/jsp/teacher/homework-list.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void viewHomework(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String homeworkId = request.getParameter("homeworkId");
            Homework homework = homeworkService.getHomeworkById(homeworkId);
            
            if (homework == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            List<Submission> submissions = homeworkService.getSubmissionsByHomework(homeworkId);
            
            request.setAttribute("homework", homework);
            request.setAttribute("submissions", submissions);
            request.getRequestDispatcher("/jsp/teacher/homework-view.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void viewSubmissions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String homeworkId = request.getParameter("homeworkId");
            List<Submission> submissions = homeworkService.getSubmissionsByHomework(homeworkId);
            
            request.setAttribute("submissions", submissions);
            request.getRequestDispatcher("/jsp/teacher/submissions-list.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void createHomework(HttpServletRequest request, HttpServletResponse response, String teacherId)
            throws ServletException, IOException {
        try {
            String homeworkId = "HW_" + System.currentTimeMillis();
            String subject = request.getParameter("subject");
            String classSection = request.getParameter("classSection");
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String dueDateStr = request.getParameter("dueDate");
            String maxMarksStr = request.getParameter("maxMarks");
            
            LocalDateTime dueDate = LocalDateTime.parse(dueDateStr);
            int maxMarks = Integer.parseInt(maxMarksStr);
            
            Homework homework = new Homework(homeworkId, teacherId, subject, classSection, title, description, dueDate, maxMarks);
            
            homeworkService.createHomework(homework);
            
            response.sendRedirect(request.getContextPath() + "/teacher/homework?action=list");
        } catch (Exception e) {
            System.err.println("[TeacherHomework] Error: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void gradeSubmission(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String submissionId = request.getParameter("submissionId");
            String marksStr = request.getParameter("marks");
            String feedback = request.getParameter("feedback");
            String teacherId = (String) request.getSession().getAttribute("userId");
            
            int marks = Integer.parseInt(marksStr);
            
            homeworkService.gradeSubmission(submissionId, marks, feedback, teacherId);
            
            response.setStatus(HttpServletResponse.SC_OK);
            response.sendRedirect(request.getContextPath() + "/teacher/homework?action=list");
        } catch (Exception e) {
            System.err.println("[TeacherHomework] Grading error: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
