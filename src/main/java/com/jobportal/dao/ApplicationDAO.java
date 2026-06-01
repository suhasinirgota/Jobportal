package com.jobportal.dao;

import com.jobportal.model.Application;
import com.jobportal.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDAO {

    // ─── APPLY FOR A JOB ────────────────────────────────────────
    // Called when a seeker clicks "Apply" on a job
    // Why check for duplicate? Our DB has a UNIQUE constraint but
    // we check here too for a friendlier error message
    public boolean applyForJob(Application application) {
        if (hasAlreadyApplied(application.getJobId(), application.getSeekerId())) {
            return false; // already applied
        }

        String sql = "INSERT INTO applications (job_id, seeker_id, cover_letter, status) VALUES (?, ?, ?, 'pending')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, application.getJobId());
            stmt.setInt(2, application.getSeekerId());
            stmt.setString(3, application.getCoverLetter());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Apply error: " + e.getMessage());
            return false;
        }
    }

    // ─── CHECK IF ALREADY APPLIED ────────────────────────────────
    // Prevents a seeker from applying to the same job twice
    public boolean hasAlreadyApplied(int jobId, int seekerId) {
        String sql = "SELECT app_id FROM applications WHERE job_id = ? AND seeker_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);
            stmt.setInt(2, seekerId);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // true means already applied

        } catch (SQLException e) {
            System.out.println("Check application error: " + e.getMessage());
            return false;
        }
    }

    // ─── GET APPLICATIONS BY SEEKER ─────────────────────────────
    // Called on seeker dashboard — shows all jobs they applied to
    // Why JOIN? We want job title and company name, not just the job_id
    public List<Application> getApplicationsBySeeker(int seekerId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT a.*, j.title, j.company FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.job_id " +
                     "WHERE a.seeker_id = ? ORDER BY a.applied_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, seekerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Application app = new Application();
                app.setAppId(rs.getInt("app_id"));
                app.setJobId(rs.getInt("job_id"));
                app.setSeekerId(rs.getInt("seeker_id"));
                app.setCoverLetter(rs.getString("cover_letter"));
                app.setStatus(rs.getString("status"));
                app.setAppliedAt(rs.getTimestamp("applied_at"));
                applications.add(app);
            }

        } catch (SQLException e) {
            System.out.println("Get seeker applications error: " + e.getMessage());
        }

        return applications;
    }

    // ─── GET APPLICATIONS BY JOB ─────────────────────────────────
    // Called on recruiter dashboard — shows who applied to their job
    // Why JOIN? We want the seeker's name and email, not just their id
    public List<Application> getApplicationsByJob(int jobId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT a.*, u.username, u.email FROM applications a " +
                     "JOIN users u ON a.seeker_id = u.user_id " +
                     "WHERE a.job_id = ? ORDER BY a.applied_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Application app = new Application();
                app.setAppId(rs.getInt("app_id"));
                app.setJobId(rs.getInt("job_id"));
                app.setSeekerId(rs.getInt("seeker_id"));
                app.setCoverLetter(rs.getString("cover_letter"));
                app.setStatus(rs.getString("status"));
                app.setAppliedAt(rs.getTimestamp("applied_at"));
                applications.add(app);
            }

        } catch (SQLException e) {
            System.out.println("Get job applications error: " + e.getMessage());
        }

        return applications;
    }

    // ─── UPDATE APPLICATION STATUS ───────────────────────────────
    // Called when a recruiter reviews an application and
    // changes status to "reviewed", "accepted", or "rejected"
    public boolean updateStatus(int appId, String status) {
        String sql = "UPDATE applications SET status = ? WHERE app_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, appId);

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Update status error: " + e.getMessage());
            return false;
        }
    }
}