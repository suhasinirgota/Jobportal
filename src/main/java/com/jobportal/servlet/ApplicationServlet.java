package com.jobportal.servlet;

import com.jobportal.dao.ApplicationDAO;
import com.jobportal.model.Application;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class ApplicationServlet extends HttpServlet {

    private ApplicationDAO applicationDAO = new ApplicationDAO();

    // ─── GET REQUESTS ────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.equals("/job/apply")) {
            // Show the apply form for a specific job
            // Why login check? Only logged in seekers can apply
            if (!isSeeker(request, response)) return;

            String jobId = request.getParameter("jobId");
            if (jobId == null) {
                response.sendRedirect(request.getContextPath() + "/jobs");
                return;
            }

            request.setAttribute("jobId", jobId);
            request.getRequestDispatcher("/apply.jsp").forward(request, response);
        }
    }

    // ─── POST REQUESTS ───────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.equals("/job/apply")) {
            handleApply(request, response);
        } else if (path.equals("/application/update")) {
            handleUpdateStatus(request, response);
        }
    }

    // ─── HANDLE APPLY ────────────────────────────────────────────
    private void handleApply(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Only seekers can apply
        if (!isSeeker(request, response)) return;

        HttpSession session = request.getSession(false);
        int seekerId = (int) session.getAttribute("userId");

        // Get form data
        int jobId = Integer.parseInt(request.getParameter("jobId"));
        String coverLetter = request.getParameter("coverLetter");

        // Check if already applied
        if (applicationDAO.hasAlreadyApplied(jobId, seekerId)) {
            request.setAttribute("error", "You have already applied for this job.");
            request.setAttribute("jobId", jobId);
            request.getRequestDispatcher("/apply.jsp").forward(request, response);
            return;
        }

        // Build application object
        Application application = new Application();
        application.setJobId(jobId);
        application.setSeekerId(seekerId);
        application.setCoverLetter(coverLetter);

        boolean success = applicationDAO.applyForJob(application);

        if (success) {
            // Application submitted — go to seeker dashboard
            // Why redirect instead of forward? Prevents resubmission
            // if user refreshes the page (Post/Redirect/Get pattern)
            request.getSession().setAttribute("success", "Application submitted successfully!");
            response.sendRedirect(request.getContextPath() + "/seeker/dashboard");
        } else {
            request.setAttribute("error", "Failed to submit application. Try again.");
            request.setAttribute("jobId", jobId);
            request.getRequestDispatcher("/apply.jsp").forward(request, response);
        }
    }

    // ─── HANDLE UPDATE STATUS ────────────────────────────────────
    // Called when recruiter clicks Accept/Reject on an application
    private void handleUpdateStatus(HttpServletRequest request,
                                  HttpServletResponse response)
        throws ServletException, IOException {

    if (!isRecruiter(request, response)) return;

    int appId     = Integer.parseInt(request.getParameter("appId"));
    String status = request.getParameter("status");

    if (!status.equals("reviewed") && !status.equals("accepted")
            && !status.equals("rejected")) {
        response.sendRedirect(request.getContextPath() + "/recruiter/dashboard");
        return;
    }

    applicationDAO.updateStatus(appId, status);

    // Send email notification to seeker
    // Why background thread? Email shouldn't slow down the response
    try {
        // Get application details to find seeker's email
        com.jobportal.dao.UserDAO userDAO = new com.jobportal.dao.UserDAO();
        com.jobportal.dao.JobDAO jobDAO   = new com.jobportal.dao.JobDAO();

        // Get seeker and job info from the application
        java.sql.Connection conn =
            com.jobportal.util.DBConnection.getConnection();
        String sql = "SELECT a.seeker_id, a.job_id, u.email, u.username, " +
                     "j.title, j.company " +
                     "FROM applications a " +
                     "JOIN users u ON a.seeker_id = u.user_id " +
                     "JOIN jobs j ON a.job_id = j.job_id " +
                     "WHERE a.app_id = ?";

        java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, appId);
        java.sql.ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            final String seekerEmail = rs.getString("email");
            final String seekerName  = rs.getString("username");
            final String jobTitle    = rs.getString("title");
            final String company     = rs.getString("company");
            final String finalStatus = status;

            // Send email in background thread
            new Thread(() ->
                com.jobportal.util.EmailService.sendStatusUpdateEmail(
                    seekerEmail, seekerName, jobTitle, company, finalStatus)
            ).start();
        }

        rs.close();
        stmt.close();
        conn.close();

    } catch (Exception e) {
        System.err.println("Email notification error: " + e.getMessage());
    }

    response.sendRedirect(request.getContextPath() + "/recruiter/dashboard");
}

    // ─── HELPER: CHECK IF USER IS SEEKER ─────────────────────────
    private boolean isSeeker(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || !"seeker".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    // ─── HELPER: CHECK IF USER IS RECRUITER ──────────────────────
    private boolean isRecruiter(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || !"recruiter".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}