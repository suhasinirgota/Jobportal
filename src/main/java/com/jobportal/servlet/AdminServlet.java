package com.jobportal.servlet;

import com.jobportal.dao.AdminDAO;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class AdminServlet extends HttpServlet {

    private AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Only admin can access this
        if (!isAdmin(request, response)) return;

        String action = request.getParameter("action");

        if ("users".equals(action)) {
            // Show users tab
            List<User> users = adminDAO.getAllUsers();
            request.setAttribute("users", users);
            request.setAttribute("activeTab", "users");
        } else if ("jobs".equals(action)) {
            // Show jobs tab
            List<Job> jobs = adminDAO.getAllJobs();
            request.setAttribute("jobs", jobs);
            request.setAttribute("activeTab", "jobs");
        } else {
            // Default — show dashboard overview with stats
            request.setAttribute("activeTab", "overview");
        }

        // Always load stats for the header
        request.setAttribute("totalUsers",    adminDAO.countUsers(null));
        request.setAttribute("totalSeekers",  adminDAO.countUsers("seeker"));
        request.setAttribute("totalRecruiters", adminDAO.countUsers("recruiter"));
        request.setAttribute("totalJobs",     adminDAO.countJobs(null));
        request.setAttribute("openJobs",      adminDAO.countJobs("open"));
        request.setAttribute("totalApps",     adminDAO.countApplications());

        request.getRequestDispatcher("/admin-dashboard.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request, response)) return;

        String action = request.getParameter("action");

        if ("deleteUser".equals(action)) {
            int userId = Integer.parseInt(request.getParameter("userId"));
            adminDAO.deleteUser(userId);
            response.sendRedirect(request.getContextPath()
                + "/admin/dashboard?action=users&success=User deleted");

        } else if ("deleteJob".equals(action)) {
            int jobId = Integer.parseInt(request.getParameter("jobId"));
            adminDAO.deleteJob(jobId);
            response.sendRedirect(request.getContextPath()
                + "/admin/dashboard?action=jobs&success=Job deleted");
        }
    }

    // Only admin role can access — extra security check
    private boolean isAdmin(HttpServletRequest request,
                             HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}