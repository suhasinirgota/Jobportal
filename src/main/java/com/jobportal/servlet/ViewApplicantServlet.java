package com.jobportal.servlet;

import com.jobportal.dao.ProfileDAO;
import com.jobportal.dao.UserDAO;
import com.jobportal.model.Profile;
import com.jobportal.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class ViewApplicantServlet extends HttpServlet {

    private ProfileDAO profileDAO = new ProfileDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Only recruiters can view applicant profiles
        HttpSession session = request.getSession(false);
        if (session == null || !"recruiter".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String seekerIdStr = request.getParameter("seekerId");
        if (seekerIdStr == null) {
            response.sendRedirect(request.getContextPath() + "/recruiter/dashboard");
            return;
        }

        int seekerId = Integer.parseInt(seekerIdStr);

        // Fetch profile and user details
        Profile profile = profileDAO.getProfileByUserId(seekerId);
        User user = userDAO.getUserById(seekerId);

        request.setAttribute("profile", profile);
        request.setAttribute("applicant", user);
        request.getRequestDispatcher("/view-applicant.jsp").forward(request, response);
    }
}