package com.jobportal.servlet;

import com.jobportal.dao.UserDAO;
import com.jobportal.model.User;
import com.jobportal.util.EmailService;
import com.jobportal.util.InputValidator;
import com.jobportal.util.EmailService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


import java.io.IOException;

// @WebServlet tells Tomcat which URLs this Servlet handles
// /register handles registration, /login handles login, /logout handles logout
public class AuthServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    // ─── GET REQUESTS ────────────────────────────────────────────
    // Called when user types a URL or clicks a link
    // e.g. visiting /login shows the login page
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.equals("/login")) {
            // Show the login page
            request.getRequestDispatcher("/login.jsp").forward(request, response);

        } else if (path.equals("/register")) {
            // Show the registration page
            request.getRequestDispatcher("/register.jsp").forward(request, response);

        } else if (path.equals("/logout")) {
            // Destroy the session and redirect to home
            // Why invalidate? Clears all stored user data from the session
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/index.jsp");
        }
    }

    // ─── POST REQUESTS ───────────────────────────────────────────
    // Called when user submits a form
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.equals("/register")) {
            handleRegister(request, response);
        } else if (path.equals("/login")) {
            handleLogin(request, response);
        }
    }

    // ─── HANDLE REGISTRATION ─────────────────────────────────────
    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

    // Get and SANITIZE all inputs before using them
    // Why sanitize? Prevents XSS attacks from malicious input
    String username = InputValidator.sanitize(request.getParameter("username"));
    String email    = InputValidator.sanitize(request.getParameter("email"));
    String password = request.getParameter("password"); // don't sanitize password — hashed anyway
    String role     = request.getParameter("role");

    // ─── VALIDATE EACH FIELD ─────────────────────────────────────

    if (InputValidator.isEmpty(username)) {
        request.setAttribute("error", "Username is required.");
        request.getRequestDispatcher("/register.jsp").forward(request, response);
        return;
    }

    if (!InputValidator.isValidUsername(username)) {
        request.setAttribute("error", "Username can only contain letters, numbers and underscores (3-50 characters).");
        request.getRequestDispatcher("/register.jsp").forward(request, response);
        return;
    }

    if (!InputValidator.isValidEmail(email)) {
        request.setAttribute("error", "Please enter a valid email address.");
        request.getRequestDispatcher("/register.jsp").forward(request, response);
        return;
    }

    if (!InputValidator.isValidPassword(password)) {
        request.setAttribute("error", "Password must be at least 6 characters and contain both letters and numbers.");
        request.getRequestDispatcher("/register.jsp").forward(request, response);
        return;
    }

    if (role == null || (!role.equals("seeker") && !role.equals("recruiter"))) {
        request.setAttribute("error", "Please select a valid role.");
        request.getRequestDispatcher("/register.jsp").forward(request, response);
        return;
    }

    // ─── CHECK DUPLICATES ────────────────────────────────────────
    try {
        if (userDAO.emailExists(email)) {
            request.setAttribute("error", "This email is already registered.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        if (userDAO.usernameExists(username)) {
            request.setAttribute("error", "This username is already taken.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        // ─── SAVE USER ───────────────────────────────────────────
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);

        boolean success = userDAO.registerUser(user);

        if (success) {
    // Send welcome email in background thread
    // Why thread? Email sending can take 2-3 seconds — we don't
    // want the user to wait. Thread runs in background.
    final String finalEmail    = email;
    final String finalUsername = username;
    final String finalRole     = role;
    new Thread(() ->
        EmailService.sendWelcomeEmail(finalEmail, finalUsername, finalRole)
    ).start();

    request.setAttribute("success", "Account created successfully! Please log in.");
    request.getRequestDispatcher("/login.jsp").forward(request, response);
} else {
            request.setAttribute("error", "Registration failed. Please try again.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }

    } catch (Exception e) {
        // Catch any unexpected database or server error
        // Why log it? So you can debug it later without exposing
        // sensitive error details to the user
        System.err.println("Registration error: " + e.getMessage());
        request.setAttribute("error", "A server error occurred. Please try again later.");
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
}

    // ─── HANDLE LOGIN ────────────────────────────────────────────
    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email    = request.getParameter("email").trim();
        String password = request.getParameter("password");

        if (email.isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "Email and password are required.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // Try to log in using DAO
        User user = userDAO.loginUser(email, password);

        if (user != null) {
            // Login successful — create a session to remember who is logged in
            // Why session? HTTP is stateless — without a session, the server
            // forgets who you are after every single request
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());

            // Redirect based on role
            if (user.getRole().equals("recruiter")) {
                response.sendRedirect(request.getContextPath() + "/recruiter/dashboard");
            } else if (user.getRole().equals("admin")) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            } else {
                response.sendRedirect(request.getContextPath() + "/seeker/dashboard");
            }

        } else {
            // Login failed
            request.setAttribute("error", "Invalid email or password.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}