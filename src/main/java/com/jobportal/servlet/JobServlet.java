package com.jobportal.servlet;

import com.jobportal.dao.JobDAO;
import com.jobportal.dao.ApplicationDAO;
import com.jobportal.model.Job;
import com.jobportal.util.InputValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class JobServlet extends HttpServlet {

    private JobDAO jobDAO = new JobDAO();
    private ApplicationDAO applicationDAO = new ApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.equals("/jobs")) {

    // Get filter parameters
    String location = request.getParameter("location");
    String jobType  = request.getParameter("jobType");
    String keyword  = request.getParameter("q");

    // Get current page — default to page 1 if not specified
    // Why parseInt with default? URL param is a String,
    // could be null or invalid
    int page = 1;
    String pageParam = request.getParameter("page");
    if (pageParam != null) {
        try { page = Integer.parseInt(pageParam); }
        catch (NumberFormatException e) { page = 1; }
    }
    if (page < 1) page = 1;

    int pageSize = 6; // jobs per page

    // Get paginated jobs and total count
    List<Job> jobs = jobDAO.getJobsWithPagination(
        page, pageSize, location, jobType, keyword);
    int totalJobs  = jobDAO.countJobs(location, jobType, keyword);

    // Calculate total pages
    // Why Math.ceil? 7 jobs / 6 per page = 1.16 → rounds up to 2 pages
    int totalPages = (int) Math.ceil((double) totalJobs / pageSize);

    // Pass everything to JSP
    request.setAttribute("jobs", jobs);
    request.setAttribute("currentPage", page);
    request.setAttribute("totalPages", totalPages);
    request.setAttribute("totalJobs", totalJobs);
    request.setAttribute("filterLocation", location);
    request.setAttribute("filterJobType", jobType);
    request.setAttribute("keyword", keyword);

    request.getRequestDispatcher("/jobs.jsp").forward(request, response);
} else if (path.equals("/job/view")) {

            int jobId = Integer.parseInt(request.getParameter("id"));
            Job job = jobDAO.getJobById(jobId);

            if (job == null) {
                response.sendRedirect(request.getContextPath() + "/jobs");
                return;
            }

            HttpSession session = request.getSession(false);
            if (session != null && "seeker".equals(session.getAttribute("role"))) {
                int seekerId = (int) session.getAttribute("userId");
                boolean alreadyApplied = applicationDAO.hasAlreadyApplied(jobId, seekerId);
                request.setAttribute("alreadyApplied", alreadyApplied);
            }

            request.setAttribute("job", job);
            request.getRequestDispatcher("/job-detail.jsp").forward(request, response);

        } else if (path.equals("/job/post")) {

            if (!isRecruiter(request, response)) return;
            request.getRequestDispatcher("/post-job.jsp").forward(request, response);

        } else if (path.equals("/job/search")) {

            String keyword = request.getParameter("q");
            if (keyword == null || keyword.trim().isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/jobs");
                return;
            }
            List<Job> results = jobDAO.searchJobs(keyword.trim());
            request.setAttribute("jobs", results);
            request.setAttribute("keyword", keyword);
            request.getRequestDispatcher("/jobs.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.equals("/job/post")) {
            handlePostJob(request, response);
        } else if (path.equals("/job/close")) {
            handleCloseJob(request, response);
        }
    }

    private void handlePostJob(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isRecruiter(request, response)) return;

        HttpSession session = request.getSession(false);
        int recruiterId = (int) session.getAttribute("userId");

        String title       = InputValidator.sanitize(request.getParameter("title"));
        String company     = InputValidator.sanitize(request.getParameter("company"));
        String location    = InputValidator.sanitize(request.getParameter("location"));
        String description = InputValidator.sanitize(request.getParameter("description"));
        String salaryRange = InputValidator.sanitize(request.getParameter("salaryRange"));
        String jobType     = InputValidator.sanitize(request.getParameter("jobType"));

        if (InputValidator.isEmpty(title)) {
            request.setAttribute("error", "Job title is required.");
            request.getRequestDispatcher("/post-job.jsp").forward(request, response);
            return;
        }
        if (!InputValidator.isValidLength(title, 3, 100)) {
            request.setAttribute("error", "Job title must be 3-100 characters.");
            request.getRequestDispatcher("/post-job.jsp").forward(request, response);
            return;
        }
        if (InputValidator.isEmpty(company)) {
            request.setAttribute("error", "Company name is required.");
            request.getRequestDispatcher("/post-job.jsp").forward(request, response);
            return;
        }
        if (InputValidator.isEmpty(description)) {
            request.setAttribute("error", "Job description is required.");
            request.getRequestDispatcher("/post-job.jsp").forward(request, response);
            return;
        }
        if (!InputValidator.isValidLength(description, 20, 5000)) {
            request.setAttribute("error", "Description must be 20-5000 characters.");
            request.getRequestDispatcher("/post-job.jsp").forward(request, response);
            return;
        }

        try {
            Job job = new Job();
            job.setRecruiterId(recruiterId);
            job.setTitle(title);
            job.setCompany(company);
            job.setLocation(location);
            job.setDescription(description);
            job.setSalaryRange(salaryRange);
            job.setJobType(jobType != null && !jobType.isEmpty() ? jobType : "full-time");

            boolean success = jobDAO.postJob(job);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/recruiter/dashboard");
            } else {
                request.setAttribute("error", "Failed to post job. Please try again.");
                request.getRequestDispatcher("/post-job.jsp").forward(request, response);
            }

        } catch (Exception e) {
            System.err.println("Post job error: " + e.getMessage());
            request.setAttribute("error", "A server error occurred. Please try again.");
            request.getRequestDispatcher("/post-job.jsp").forward(request, response);
        }
    }

    private void handleCloseJob(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isRecruiter(request, response)) return;

        HttpSession session = request.getSession(false);
        int recruiterId = (int) session.getAttribute("userId");
        int jobId = Integer.parseInt(request.getParameter("jobId"));

        jobDAO.closeJob(jobId, recruiterId);
        response.sendRedirect(request.getContextPath() + "/recruiter/dashboard");
    }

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