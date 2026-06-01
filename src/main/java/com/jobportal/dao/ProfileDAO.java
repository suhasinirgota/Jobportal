package com.jobportal.dao;

import com.jobportal.model.Profile;
import com.jobportal.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfileDAO {

    public Profile getProfileByUserId(int userId) {
        String sql = "SELECT * FROM profiles WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Profile profile = new Profile();
                profile.setProfileId(rs.getInt("profile_id"));
                profile.setUserId(rs.getInt("user_id"));
                profile.setFullName(rs.getString("full_name"));
                profile.setSkills(rs.getString("skills"));
                profile.setExperience(rs.getString("experience"));
                profile.setResumeFilename(rs.getString("resume_filename"));
                return profile;
            }
        } catch (SQLException e) {
            System.err.println("Get profile error: " + e.getMessage());
        }
        return null;
    }

    public boolean saveOrUpdateProfile(Profile profile) {
        Profile existing = getProfileByUserId(profile.getUserId());
        return existing == null ? insertProfile(profile) : updateProfile(profile);
    }

    private boolean insertProfile(Profile profile) {
        String sql = "INSERT INTO profiles (user_id, full_name, skills, experience, resume_filename) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, profile.getUserId());
            stmt.setString(2, profile.getFullName());
            stmt.setString(3, profile.getSkills());
            stmt.setString(4, profile.getExperience());
            stmt.setString(5, profile.getResumeFilename());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Insert profile error: " + e.getMessage());
            return false;
        }
    }

    private boolean updateProfile(Profile profile) {
        boolean hasNewResume = profile.getResumeFilename() != null &&
                               !profile.getResumeFilename().isEmpty();
        String sql = hasNewResume
            ? "UPDATE profiles SET full_name=?, skills=?, experience=?, resume_filename=? WHERE user_id=?"
            : "UPDATE profiles SET full_name=?, skills=?, experience=? WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, profile.getFullName());
            stmt.setString(2, profile.getSkills());
            stmt.setString(3, profile.getExperience());
            if (hasNewResume) {
                stmt.setString(4, profile.getResumeFilename());
                stmt.setInt(5, profile.getUserId());
            } else {
                stmt.setInt(4, profile.getUserId());
            }
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update profile error: " + e.getMessage());
            return false;
        }
    }
}