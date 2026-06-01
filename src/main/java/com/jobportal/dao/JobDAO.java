package com.jobportal.dao;

import com.jobportal.model.Job;
import com.jobportal.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JobDAO {

    // ─── POST A NEW JOB ─────────────────────────────────────────
    // Called when a recruiter submits the "Post Job" form
    // Why return boolean? So the Servlet knows if it succeeded or failed
    public boolean postJob(Job job) {
String sql = "INSERT INTO jobs (recruiter_id, title, company, location, " +
             "description, salary_range, job_type, status) " +
             "VALUES (?, ?, ?, ?, ?, ?, ?, 'open')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, job.getRecruiterId());
            stmt.setString(2, job.getTitle());
            stmt.setString(3, job.getCompany());
            stmt.setString(4, job.getLocation());
            stmt.setString(5, job.getDescription());
            stmt.setString(6, job.getSalaryRange());
stmt.setString(7, job.getJobType());
            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Post job error: " + e.getMessage());
            return false;
        }
    }

    // ─── GET ALL OPEN JOBS ───────────────────────────────────────
    // Called on the jobs listing page — shows all available jobs
    // Why List<Job>? Because there are many jobs, not just one
    public List<Job> getAllOpenJobs() {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE status = 'open' ORDER BY posted_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();

            // Loop through each row and create a Job object for each one
            while (rs.next()) {
                Job job = new Job();
                job.setJobId(rs.getInt("job_id"));
                job.setRecruiterId(rs.getInt("recruiter_id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setDescription(rs.getString("description"));
                job.setSalaryRange(rs.getString("salary_range"));
                job.setStatus(rs.getString("status"));
                job.setPostedAt(rs.getTimestamp("posted_at"));
                job.setJobType(rs.getString("job_type"));
                jobs.add(job);
            }

        } catch (SQLException e) {
            System.out.println("Get jobs error: " + e.getMessage());
        }

        return jobs;
    }

    // ─── GET JOBS BY RECRUITER ───────────────────────────────────
    // Called on recruiter dashboard — shows only THEIR jobs
    // Why filter by recruiterId? A recruiter should only manage their own jobs
    public List<Job> getJobsByRecruiter(int recruiterId) {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE recruiter_id = ? ORDER BY posted_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recruiterId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Job job = new Job();
                job.setJobId(rs.getInt("job_id"));
                job.setRecruiterId(rs.getInt("recruiter_id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setDescription(rs.getString("description"));
                job.setSalaryRange(rs.getString("salary_range"));
                job.setStatus(rs.getString("status"));
                job.setPostedAt(rs.getTimestamp("posted_at"));
                job.setJobType(rs.getString("job_type"));
                jobs.add(job);
            }

        } catch (SQLException e) {
            System.out.println("Get recruiter jobs error: " + e.getMessage());
        }

        return jobs;
    }

    // ─── GET SINGLE JOB BY ID ────────────────────────────────────
    // Called when a seeker clicks on a job to view its full details
    public Job getJobById(int jobId) {
        String sql = "SELECT * FROM jobs WHERE job_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Job job = new Job();
                job.setJobId(rs.getInt("job_id"));
                job.setRecruiterId(rs.getInt("recruiter_id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setDescription(rs.getString("description"));
                job.setSalaryRange(rs.getString("salary_range"));
                job.setStatus(rs.getString("status"));
                job.setPostedAt(rs.getTimestamp("posted_at"));
                job.setJobType(rs.getString("job_type"));
                return job;
            }

        } catch (SQLException e) {
            System.out.println("Get job by id error: " + e.getMessage());
        }

        return null;
    }

    // ─── CLOSE A JOB ────────────────────────────────────────────
    // Called when a recruiter marks a job as closed/filled
    // Why not delete? Keeping closed jobs preserves application history
    public boolean closeJob(int jobId, int recruiterId) {
        String sql = "UPDATE jobs SET status = 'closed' WHERE job_id = ? AND recruiter_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);
            stmt.setInt(2, recruiterId);

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Close job error: " + e.getMessage());
            return false;
        }
    }

    // ─── SEARCH JOBS ─────────────────────────────────────────────
    // Called when a seeker searches by keyword — checks title, company, location
    // Why LIKE %keyword%? It matches anything containing the keyword anywhere
    public List<Job> searchJobs(String keyword) {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE status = 'open' AND " +
                     "(title LIKE ? OR company LIKE ? OR location LIKE ?) " +
                     "ORDER BY posted_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String search = "%" + keyword + "%";
            stmt.setString(1, search);
            stmt.setString(2, search);
            stmt.setString(3, search);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Job job = new Job();
                job.setJobId(rs.getInt("job_id"));
                job.setRecruiterId(rs.getInt("recruiter_id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setDescription(rs.getString("description"));
                job.setSalaryRange(rs.getString("salary_range"));
                job.setStatus(rs.getString("status"));
                job.setPostedAt(rs.getTimestamp("posted_at"));
                job.setJobType(rs.getString("job_type"));
                jobs.add(job);
            }

        } catch (SQLException e) {
            System.out.println("Search jobs error: " + e.getMessage());
        }

        return jobs;
    }
    // ─── FILTER JOBS ─────────────────────────────────────────────
// Dynamically builds SQL based on which filters are active
// Why StringBuilder? We don't know which filters are active —
// we build the WHERE clause dynamically based on what user selected
public List<Job> filterJobs(String location, String jobType, 
                             String minSalary, String keyword) {
    List<Job> jobs = new ArrayList<>();

    // Start with base query
    StringBuilder sql = new StringBuilder(
        "SELECT * FROM jobs WHERE status = 'open'");

    // Add filters only if they have values
    if (location != null && !location.trim().isEmpty()) {
        sql.append(" AND location LIKE ?");
    }
    if (jobType != null && !jobType.trim().isEmpty()) {
        sql.append(" AND job_type = ?");
    }
    if (keyword != null && !keyword.trim().isEmpty()) {
        sql.append(" AND (title LIKE ? OR company LIKE ?)");
    }

    sql.append(" ORDER BY posted_at DESC");

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

        // Set parameters in the same order we added them
        int paramIndex = 1;

        if (location != null && !location.trim().isEmpty()) {
            stmt.setString(paramIndex++, "%" + location.trim() + "%");
        }
        if (jobType != null && !jobType.trim().isEmpty()) {
            stmt.setString(paramIndex++, jobType.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            stmt.setString(paramIndex++, "%" + keyword.trim() + "%");
            stmt.setString(paramIndex++, "%" + keyword.trim() + "%");
        }

        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            Job job = new Job();
            job.setJobId(rs.getInt("job_id"));
            job.setRecruiterId(rs.getInt("recruiter_id"));
            job.setTitle(rs.getString("title"));
            job.setCompany(rs.getString("company"));
            job.setLocation(rs.getString("location"));
            job.setDescription(rs.getString("description"));
            job.setSalaryRange(rs.getString("salary_range"));
            job.setStatus(rs.getString("status"));
            job.setJobType(rs.getString("job_type"));
            job.setPostedAt(rs.getTimestamp("posted_at"));
            jobs.add(job);
        }

    } catch (SQLException e) {
        System.err.println("Filter jobs error: " + e.getMessage());
    }

    return jobs;
}
// ─── GET JOBS WITH PAGINATION ────────────────────────────────
// LIMIT = how many per page, OFFSET = how many to skip
// e.g. Page 2 with 6 per page → LIMIT 6 OFFSET 6
public List<Job> getJobsWithPagination(int page, int pageSize,
                                        String location, String jobType,
                                        String keyword) {
    List<Job> jobs = new ArrayList<>();
    int offset = (page - 1) * pageSize;

    StringBuilder sql = new StringBuilder(
        "SELECT * FROM jobs WHERE status = 'open'");

    if (location != null && !location.trim().isEmpty()) {
        sql.append(" AND location LIKE ?");
    }
    if (jobType != null && !jobType.trim().isEmpty()) {
        sql.append(" AND job_type = ?");
    }
    if (keyword != null && !keyword.trim().isEmpty()) {
        sql.append(" AND (title LIKE ? OR company LIKE ?)");
    }

    sql.append(" ORDER BY posted_at DESC LIMIT ? OFFSET ?");

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

        int paramIndex = 1;

        if (location != null && !location.trim().isEmpty()) {
            stmt.setString(paramIndex++, "%" + location.trim() + "%");
        }
        if (jobType != null && !jobType.trim().isEmpty()) {
            stmt.setString(paramIndex++, jobType.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            stmt.setString(paramIndex++, "%" + keyword.trim() + "%");
            stmt.setString(paramIndex++, "%" + keyword.trim() + "%");
        }

        stmt.setInt(paramIndex++, pageSize);
        stmt.setInt(paramIndex, offset);

        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            Job job = new Job();
            job.setJobId(rs.getInt("job_id"));
            job.setRecruiterId(rs.getInt("recruiter_id"));
            job.setTitle(rs.getString("title"));
            job.setCompany(rs.getString("company"));
            job.setLocation(rs.getString("location"));
            job.setDescription(rs.getString("description"));
            job.setSalaryRange(rs.getString("salary_range"));
            job.setStatus(rs.getString("status"));
            job.setJobType(rs.getString("job_type"));
            job.setPostedAt(rs.getTimestamp("posted_at"));
            jobs.add(job);
        }

    } catch (SQLException e) {
        System.err.println("Pagination error: " + e.getMessage());
    }

    return jobs;
}

// ─── COUNT TOTAL JOBS ────────────────────────────────────────
// Why? We need total count to calculate how many pages exist
// e.g. 25 jobs / 6 per page = 5 pages (ceil)
public int countJobs(String location, String jobType, String keyword) {
    StringBuilder sql = new StringBuilder(
        "SELECT COUNT(*) FROM jobs WHERE status = 'open'");

    if (location != null && !location.trim().isEmpty()) {
        sql.append(" AND location LIKE ?");
    }
    if (jobType != null && !jobType.trim().isEmpty()) {
        sql.append(" AND job_type = ?");
    }
    if (keyword != null && !keyword.trim().isEmpty()) {
        sql.append(" AND (title LIKE ? OR company LIKE ?)");
    }

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

        int paramIndex = 1;

        if (location != null && !location.trim().isEmpty()) {
            stmt.setString(paramIndex++, "%" + location.trim() + "%");
        }
        if (jobType != null && !jobType.trim().isEmpty()) {
            stmt.setString(paramIndex++, jobType.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            stmt.setString(paramIndex++, "%" + keyword.trim() + "%");
            stmt.setString(paramIndex++, "%" + keyword.trim() + "%");
        }

        ResultSet rs = stmt.executeQuery();
        if (rs.next()) return rs.getInt(1);

    } catch (SQLException e) {
        System.err.println("Count jobs error: " + e.getMessage());
    }

    return 0;
}
}
