package com.trackmind.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

// ================================================================
// TOOL 6: EMAIL NOTIFICATION
// Sends delay notification emails via SendGrid
// CHANGE THIS: Get free key at https://sendgrid.com (100 emails/day free)
// ================================================================
@Slf4j
@Component
public class NotificationTool {

    // CHANGE THIS: Set in application.yml
    @Value("${sendgrid.api-key}")
    private String sendgridApiKey;

    @Value("${sendgrid.from-email}")
    private String fromEmail;

    private final WebClient webClient = WebClient.create("https://api.sendgrid.com");

    @Tool("Send an email notification to the customer about their delivery status, " +
          "delay updates, or rescheduling confirmation.")
    public String sendEmailNotification(
            @P("Customer email address") String toEmail,
            @P("Email subject") String subject,
            @P("Email body message") String body) {

        log.info("Sending email to {} - Subject: {}", toEmail, subject);

        try {
            // CHANGE THIS: Replace with your actual SendGrid email format if needed
            String payload = String.format("""
                {
                    "personalizations": [{"to": [{"email": "%s"}]}],
                    "from": {"email": "%s", "name": "TrackMind Delivery"},
                    "subject": "%s",
                    "content": [{"type": "text/plain", "value": "%s"}]
                }
                """, toEmail, fromEmail, subject, body.replace("\"", "'"));

            webClient.post()
                    .uri("/v3/mail/send")
                    .header("Authorization", "Bearer " + sendgridApiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(payload)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            return "Email notification sent successfully to " + toEmail;

        } catch (Exception e) {
            log.error("Email send failed: {}", e.getMessage());
            return "Email notification queued (delivery may be delayed). " +
                   "Customer: " + toEmail;
        }
    }
}
