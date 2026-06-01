package com.jobportal.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class EmailService {

    // ─── EMAIL CONFIGURATION ─────────────────────────────────────
    // Using Gmail SMTP — change these to your Gmail credentials
    // Why Gmail? Free, reliable, easy to set up for development
    private static final String FROM_EMAIL    = "suhasinigota@gmail.com";
    private static final String FROM_PASSWORD = "vjexebnpivxfcfzt";
    private static final String FROM_NAME     = "JobPortal";

    // ─── SEND EMAIL ──────────────────────────────────────────────
    // Why static? Utility method — no need to create an instance
    public static void sendEmail(String toEmail, String subject, String body) {

        // Configure Gmail SMTP properties
        Properties props = new Properties();
        props.put("mail.smtp.host",            "smtp.gmail.com");
        props.put("mail.smtp.port",            "587");
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");

        // Create authenticated session
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL, FROM_NAME));
            message.setRecipients(Message.RecipientType.TO,
                                  InternetAddress.parse(toEmail));
            message.setSubject(subject);

            // HTML email body — looks professional
            message.setContent(body, "text/html; charset=utf-8");

            Transport.send(message);
            System.out.println("Email sent to: " + toEmail);

        } catch (Exception e) {
            // Why just log and not throw? Email failure shouldn't
            // crash the main application flow
            System.err.println("Email send error: " + e.getMessage());
        }
    }

    // ─── APPLICATION STATUS EMAIL ─────────────────────────────────
    // Called when recruiter updates application status
    public static void sendStatusUpdateEmail(String toEmail,
                                              String seekerName,
                                              String jobTitle,
                                              String company,
                                              String status) {

        String subject = "Application Update — " + jobTitle + " at " + company;

        // Status specific message
        String statusMessage;
        String statusColor;
        switch (status) {
            case "accepted":
                statusMessage = "Congratulations! Your application has been accepted.";
                statusColor   = "#27ae60";
                break;
            case "rejected":
                statusMessage = "Thank you for applying. Unfortunately your application was not selected this time.";
                statusColor   = "#e74c3c";
                break;
            case "reviewed":
                statusMessage = "Your application is currently under review by the recruiter.";
                statusColor   = "#3498db";
                break;
            default:
                statusMessage = "Your application status has been updated.";
                statusColor   = "#666";
        }

        // Professional HTML email template
        String body = "<!DOCTYPE html>" +
            "<html><body style='font-family:Arial,sans-serif; max-width:600px; margin:0 auto;'>" +
            "<div style='background:linear-gradient(135deg,#1a1a2e,#e94560);" +
            "     padding:30px; text-align:center; border-radius:8px 8px 0 0;'>" +
            "<h1 style='color:white; margin:0;'>JobPortal</h1>" +
            "</div>" +
            "<div style='background:#f9f9f9; padding:30px; border-radius:0 0 8px 8px;" +
            "     border:1px solid #eee;'>" +
            "<h2 style='color:#1a1a2e;'>Hello " + seekerName + "!</h2>" +
            "<p style='color:#555; font-size:16px;'>We have an update on your application:</p>" +
            "<div style='background:white; border-left:4px solid " + statusColor + ";" +
            "     padding:20px; margin:20px 0; border-radius:4px;'>" +
            "<h3 style='color:#1a1a2e; margin:0 0 8px;'>" + jobTitle + "</h3>" +
            "<p style='color:#666; margin:0 0 12px;'>at " + company + "</p>" +
            "<p style='color:" + statusColor + "; font-weight:bold; font-size:16px;" +
            "   margin:0;'>" + statusMessage + "</p>" +
            "</div>" +
            "<p style='color:#888; font-size:14px;'>Login to JobPortal to view full details.</p>" +
            "<a href='http://localhost:8080/JobPortal/login'" +
            "   style='background:#e94560; color:white; padding:12px 24px;" +
            "   border-radius:25px; text-decoration:none; font-weight:bold;" +
            "   display:inline-block; margin-top:10px;'>View Dashboard</a>" +
            "</div>" +
            "<p style='text-align:center; color:#aaa; font-size:12px; margin-top:20px;'>" +
            "JobPortal — Find Your Dream Job</p>" +
            "</body></html>";

        sendEmail(toEmail, subject, body);
    }

    // ─── WELCOME EMAIL ────────────────────────────────────────────
    // Sent when a new user registers
    public static void sendWelcomeEmail(String toEmail, String username,
                                         String role) {
        String subject = "Welcome to JobPortal!";

        String roleMessage = role.equals("recruiter")
            ? "You can now post jobs and find the best talent."
            : "You can now browse jobs and apply with one click.";

        String body = "<!DOCTYPE html>" +
            "<html><body style='font-family:Arial,sans-serif; max-width:600px; margin:0 auto;'>" +
            "<div style='background:linear-gradient(135deg,#1a1a2e,#e94560);" +
            "     padding:30px; text-align:center; border-radius:8px 8px 0 0;'>" +
            "<h1 style='color:white; margin:0;'>Welcome to JobPortal!</h1>" +
            "</div>" +
            "<div style='background:#f9f9f9; padding:30px; border-radius:0 0 8px 8px;" +
            "     border:1px solid #eee;'>" +
            "<h2 style='color:#1a1a2e;'>Hi " + username + "!</h2>" +
            "<p style='color:#555; font-size:16px;'>Your account has been created successfully.</p>" +
            "<p style='color:#555;'>" + roleMessage + "</p>" +
            "<a href='http://localhost:8080/JobPortal/login'" +
            "   style='background:#e94560; color:white; padding:12px 24px;" +
            "   border-radius:25px; text-decoration:none; font-weight:bold;" +
            "   display:inline-block; margin-top:10px;'>Get Started</a>" +
            "</div>" +
            "</body></html>";

        sendEmail(toEmail, subject, body);
    }
}