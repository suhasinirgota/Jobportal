package com.jobportal.dao;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    // ─── GET ALL USERS ───────────────────────────────────────────
    // Why? Admin needs to see every registered user
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                users.add(user);
            }

        } catch (SQLException e) {
            System.err.println("Get all users error: " + e.getMessage());
        }
        return users;
    }

    // ─── GET ALL JOBS ────────────────────────────────────────────
    // Admin sees ALL jobs including closed ones
    public List<Job> getAllJobs() {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs ORDER BY posted_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Job job = new Job();
                job.setJobId(rs.getInt("job_id"));
                job.setRecruiterId(rs.getInt("recruiter_id"));
                job.setTitle(rs.getString("title"));
                job.setCompany(rs.getString("company"));
                job.setLocation(rs.getString("location"));
                job.setSalaryRange(rs.getString("salary_range"));
                job.setStatus(rs.getString("status"));
                job.setJobType(rs.getString("job_type"));
                job.setPostedAt(rs.getTimestamp("posted_at"));
                jobs.add(job);
            }

        } catch (SQLException e) {
            System.err.println("Get all jobs error: " + e.getMessage());
        }
        return jobs;
    }

    // ─── DELETE USER ─────────────────────────────────────────────
    // Why CASCADE? When user is deleted, their jobs and
    // applications are automatically deleted too (set in DB schema)
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ? AND role != 'admin'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Delete user error: " + e.getMessage());
            return false;
        }
    }

    // ─── DELETE JOB ──────────────────────────────────────────────
    public boolean deleteJob(int jobId) {
        String sql = "DELETE FROM jobs WHERE job_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Delete job error: " + e.getMessage());
            return false;
        }
    }

    // ─── GET STATS ───────────────────────────────────────────────
    // Summary numbers for the admin dashboard header
    public int countUsers(String role) {
        String sql = role != null
            ? "SELECT COUNT(*) FROM users WHERE role = ?"
            : "SELECT COUNT(*) FROM users";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (role != null) stmt.setString(1, role);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.err.println("Count users error: " + e.getMessage());
        }
        return 0;
    }

    public int countJobs(String status) {
        String sql = status != null
            ? "SELECT COUNT(*) FROM jobs WHERE status = ?"
            : "SELECT COUNT(*) FROM jobs";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (status != null) stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.err.println("Count jobs error: " + e.getMessage());
        }
        return 0;
    }

    public int countApplications() {
        String sql = "SELECT COUNT(*) FROM applications";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.err.println("Count applications error: " + e.getMessage());
        }
        return 0;
    }
}