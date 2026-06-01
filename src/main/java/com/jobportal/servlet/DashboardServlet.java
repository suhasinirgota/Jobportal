package com.jobportal.servlet;

import com.jobportal.dao.ApplicationDAO;
import com.jobportal.dao.JobDAO;
import com.jobportal.model.Application;
import com.jobportal.model.Job;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

// Handles both seeker and recruiter dashboards
public class DashboardServlet extends HttpServlet {

    private JobDAO jobDAO = new JobDAO();
    private ApplicationDAO applicationDAO = new ApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        HttpSession session = request.getSession(false);

        // If not logged in at all — send to login
        // Why? Dashboards are private pages
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (path.equals("/seeker/dashboard")) {
            // Only seekers can see seeker dashboard
            if (!"seeker".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            // Fetch all applications this seeker has submitted
            // Why? So they can track status of all their applications
            List<Application> applications = applicationDAO.getApplicationsBySeeker(userId);
            request.setAttribute("applications", applications);
            request.getRequestDispatcher("/seeker-dashboard.jsp").forward(request, response);

        } else if (path.equals("/recruiter/dashboard")) {
            // Only recruiters can see recruiter dashboard
            if (!"recruiter".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            // Fetch all jobs this recruiter has posted
            List<Job> jobs = jobDAO.getJobsByRecruiter(userId);
            request.setAttribute("jobs", jobs);

            // Also fetch applications for each job
            // Why? Recruiter needs to see who applied to their jobs
            for (Job job : jobs) {
                List<Application> apps = applicationDAO.getApplicationsByJob(job.getJobId());
                job.setApplications(apps);
            }

            request.getRequestDispatcher("/recruiter-dashboard.jsp").forward(request, response);
        }
    }
}