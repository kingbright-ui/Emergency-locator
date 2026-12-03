package com.brighton.locator.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class EmailService {

    @Value("${RESEND_API_KEY:}")
    private String resendApiKey;

    public boolean sendPasswordResetEmail(String toEmail, String resetLink) {
        if (resendApiKey == null || resendApiKey.isBlank()) {
            System.err.println("RESEND_API_KEY is not set on Render.");
            return false;
        }
        try {
            String jsonBody = "{"
                    + "\"from\":\"Emergency Locator <onboarding@resend.dev>\","
                    + "\"to\":[\"" + toEmail + "\"],"
                    + "\"subject\":\"Emergency Locator - Password Reset Request\","
                    + "\"text\":\"Hello,\\n\\nClick the link below to reset your Emergency Locator password (valid for 30 minutes):\\n\\n" + resetLink + "\""
                    + "}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://resend.com"))
                    .header("Authorization", "Bearer " + resendApiKey.trim())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return true;
            } else {
                System.err.println("Resend API error (" + response.statusCode() + "): " + response.body());
                return false;
            }
        } catch (Exception ex) {
            System.err.println("Failed to send reset email: " + ex.getMessage());
            return false;
        }
    }
}
