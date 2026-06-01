package com.jobportal.servlet;

import com.jobportal.dao.ProfileDAO;
import com.jobportal.model.Profile;
import com.jobportal.util.InputValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

//@MultipartConfig(maxFileSize    = 5242880,maxRequestSize = 6291456)
public class ProfileServlet extends HttpServlet {

    private ProfileDAO profileDAO = new ProfileDAO();
    private static final String UPLOAD_DIR =
        "C:\\tomcat\\apache-tomcat-10.1.55\\uploads\\resumes\\";
    private static final long MIN_FILE_SIZE = 10 * 1024;
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"seeker".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        Profile profile = profileDAO.getProfileByUserId(userId);
        request.setAttribute("profile", profile);
        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"seeker".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String fullName   = InputValidator.sanitize(request.getParameter("fullName"));
        String skills     = InputValidator.sanitize(request.getParameter("skills"));
        String experience = InputValidator.sanitize(request.getParameter("experience"));

        if (InputValidator.isEmpty(fullName)) {
            setError(request, response, userId, "Full name is required.", fullName, skills, experience);
            return;
        }

        // Handle file upload
        String savedFilename = null;
        try {
            Part filePart = request.getPart("resume");
            boolean hasUpload = filePart != null && filePart.getSize() > 0
                                && !getFileName(filePart).isEmpty();

            if (hasUpload) {
                String ext = getExtension(getFileName(filePart));
                if (!ext.equals("pdf") && !ext.equals("doc") && !ext.equals("docx")) {
                    setError(request, response, userId,
                        "Only PDF, DOC or DOCX files allowed.",
                        fullName, skills, experience);
                    return;
                }
                if (filePart.getSize() < MIN_FILE_SIZE) {
                    setError(request, response, userId,
                        "File too small. Minimum 10 KB.",
                        fullName, skills, experience);
                    return;
                }
                if (filePart.getSize() > MAX_FILE_SIZE) {
                    setError(request, response, userId,
                        "File too large. Maximum 5 MB.",
                        fullName, skills, experience);
                    return;
                }

                savedFilename = "resume_" + userId + "_"
                              + UUID.randomUUID().toString().substring(0, 8)
                              + "." + ext;

                File uploadDir = new File(UPLOAD_DIR);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                try (InputStream input = filePart.getInputStream()) {
                    Files.copy(input, Paths.get(UPLOAD_DIR + savedFilename),
                               StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (Exception e) {
            System.err.println("File upload error: " + e.getMessage());
        }

        Profile profile = new Profile();
        profile.setUserId(userId);
        profile.setFullName(fullName);
        profile.setSkills(skills);
        profile.setExperience(experience);
        profile.setResumeFilename(savedFilename);

        boolean success = profileDAO.saveOrUpdateProfile(profile);
        if (success) {
            session.setAttribute("success", "Profile updated successfully!");
            response.sendRedirect(request.getContextPath() + "/seeker/dashboard");
        } else {
            setError(request, response, userId,
                "Failed to save profile. Please try again.",
                fullName, skills, experience);
        }
    }

    private void setError(HttpServletRequest req, HttpServletResponse res,
                          int userId, String error,
                          String fullName, String skills, String experience)
            throws ServletException, IOException {
        Profile p = new Profile();
        p.setFullName(fullName);
        p.setSkills(skills);
        p.setExperience(experience);
        req.setAttribute("error", error);
        req.setAttribute("profile", p);
        req.getRequestDispatcher("/profile.jsp").forward(req, res);
    }

    private String getFileName(Part part) {
        for (String token : part.getHeader("content-disposition").split(";")) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return "";
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1).toLowerCase() : "";
    }
}