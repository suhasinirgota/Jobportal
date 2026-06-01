package com.jobportal.servlet;

import com.jobportal.dao.ProfileDAO;
import com.jobportal.model.Profile;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

public class ResumeDownloadServlet extends HttpServlet {

    private ProfileDAO profileDAO = new ProfileDAO();
    private static final String UPLOAD_DIR =
        "C:\\tomcat\\apache-tomcat-10.1.55\\uploads\\resumes\\";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Only recruiters can download resumes
        // Why? Privacy — only authorized people should access files
        HttpSession session = request.getSession(false);
        if (session == null || !"recruiter".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Get the seeker ID from URL parameter
        String seekerIdStr = request.getParameter("seekerId");
        if (seekerIdStr == null) {
            response.sendRedirect(request.getContextPath() + "/recruiter/dashboard");
            return;
        }

        int seekerId = Integer.parseInt(seekerIdStr);

        // Fetch their profile to get the filename
        Profile profile = profileDAO.getProfileByUserId(seekerId);

        if (profile == null || profile.getResumeFilename() == null
                || profile.getResumeFilename().isEmpty()) {
            // No resume found — redirect back with message
            response.sendRedirect(request.getContextPath()
                + "/recruiter/applicant?seekerId=" + seekerId
                + "&error=No resume found");
            return;
        }

        // Build the full file path
        File resumeFile = new File(UPLOAD_DIR + profile.getResumeFilename());

        // Security check — make sure file actually exists
        if (!resumeFile.exists()) {
            response.sendRedirect(request.getContextPath()
                + "/recruiter/applicant?seekerId=" + seekerId
                + "&error=Resume file not found");
            return;
        }

        // Determine content type based on file extension
        // Why? Tells the browser what kind of file it's receiving
        String filename = profile.getResumeFilename();
        String contentType;
        if (filename.endsWith(".pdf")) {
            contentType = "application/pdf";
        } else if (filename.endsWith(".doc")) {
            contentType = "application/msword";
        } else {
            contentType = "application/vnd.openxmlformats-officedocument"
                        + ".wordprocessingml.document";
        }

        // Set response headers to trigger download in browser
        // Content-Disposition: attachment forces download instead of opening
        response.setContentType(contentType);
        response.setContentLength((int) resumeFile.length());
        response.setHeader("Content-Disposition",
            "attachment; filename=\"resume_applicant_" + seekerId
            + "." + getExtension(filename) + "\"");

        // Stream the file to the browser
        // Why try-with-resources? Automatically closes stream when done
        try (FileInputStream fis = new FileInputStream(resumeFile);
             OutputStream out = response.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1).toLowerCase() : "pdf";
    }
}