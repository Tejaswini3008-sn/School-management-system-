package com.school.controller;

import com.school.model.Homework;
import com.school.model.Submission;
import com.school.service.HomeworkService;
import com.school.storage.CacheManager;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Student Homework Submission Servlet
 */
@WebServlet("/student/homework")
public class StudentHomeworkServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final HomeworkService homeworkService = HomeworkService.getInstance();
    private final CacheManager cacheManager = CacheManager.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String studentId = (String) request.getSession().getAttribute("userId");
        
        if ("list".equals(action)) {
            listHomeworks(request, response, studentId);
        } else if ("view".equals(action)) {
            viewHomework(request, response);
        } else if ("mySubmissions".equals(action)) {
            viewMySubmissions(request, response, studentId);
        } else {
            listHomeworks(request, response, studentId);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String studentId = (String) request.getSession().getAttribute("userId");
        
        if ("submit".equals(action)) {
            submitHomework(request, response, studentId);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
    
    private void listHomeworks(HttpServletRequest request, HttpServletResponse response, String studentId)
            throws ServletException, IOException {
        try {
            // Get student's class section
            Object obj = cacheManager.get("students", studentId);
            
            List<Homework> homeworks = null;
            if (obj != null && obj instanceof com.school.model.Student) {
                com.school.model.Student student = (com.school.model.Student) obj;
                homeworks = homeworkService.getHomeworkByClass(student.getClassSection());
            }
            
            request.setAttribute("homeworks", homeworks);
            request.getRequestDispatcher("/jsp/student/homework-list.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void viewHomework(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String homeworkId = request.getParameter("homeworkId");
            String studentId = (String) request.getSession().getAttribute("userId");
            
            Homework homework = homeworkService.getHomeworkById(homeworkId);
            if (homework == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            // Get student's submission for this homework (if any)
            List<Submission> studentSubmissions = homeworkService.getSubmissionsByStudent(studentId);
            Submission mySubmission = null;
            for (Submission sub : studentSubmissions) {
                if (sub.getHomeworkId().equals(homeworkId)) {
                    mySubmission = sub;
                    break;
                }
            }
            
            request.setAttribute("homework", homework);
            request.setAttribute("submission", mySubmission);
            request.getRequestDispatcher("/jsp/student/homework-view.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void viewMySubmissions(HttpServletRequest request, HttpServletResponse response, String studentId)
            throws ServletException, IOException {
        try {
            List<Submission> submissions = homeworkService.getSubmissionsByStudent(studentId);
            request.setAttribute("submissions", submissions);
            request.getRequestDispatcher("/jsp/student/my-submissions.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void submitHomework(HttpServletRequest request, HttpServletResponse response, String studentId)
            throws ServletException, IOException {
        try {
            String homeworkId = request.getParameter("homeworkId");
            String submissionContent = request.getParameter("submissionContent");
            
            // Create submission
            String submissionId = "SUB_" + studentId + "_" + homeworkId + "_" + System.currentTimeMillis();
            Submission submission = new Submission(submissionId, homeworkId, studentId);
            submission.setSubmissionFilePath(submissionContent);
            
            homeworkService.submitHomework(submission);
            
            System.out.println("[StudentHomework] Submitted: " + submissionId);
            
            response.sendRedirect(request.getContextPath() + "/student/homework?action=view&homeworkId=" + homeworkId);
        } catch (Exception e) {
            System.err.println("[StudentHomework] Error: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
