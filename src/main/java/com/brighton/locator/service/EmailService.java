package com.brighton.locator.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    public boolean sendPasswordResetEmail(String toEmail, String resetLink) {
        if (mailSender == null || fromEmail == null || fromEmail.isBlank()) {
            System.out.println("MAIL_USERNAME not configured. Reset link for " + toEmail + ": " + resetLink);
            return false;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Emergency Locator - Password Reset Request");
            message.setText(
                    "Hello,\n\n" +
                            "We received a request to reset your Emergency Locator password.\n" +
                            "Click the link below to set a new password (valid for 30 minutes):\n\n" +
                            resetLink + "\n\n" +
                            "If you did not request this, you can safely ignore this email."
            );
            mailSender.send(message);
            return true;
        } catch (Exception ex) {
            System.err.println("Failed to send reset email to " + toEmail + ": " + ex.getMessage());
            return false;
        }
    }
}
