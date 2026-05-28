package org.example.model.util;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * Utility class for sending emails via SMTP.
 *
 * Configuration placeholders (set via environment variables):
 * - SMTP_HOST: SMTP server hostname (default: smtp.gmail.com)
 * - SMTP_PORT: SMTP port (default: 587)
 * - SMTP_USER: SMTP authentication username (placeholder)
 * - SMTP_PASSWORD: SMTP authentication password (placeholder)
 * - NOTIFICATION_EMAIL_FROM: Source email address (placeholder)
 *
 * Example setup with Gmail:
 * 1. Create a Gmail app password: https://myaccount.google.com/apppasswords
 * 2. Set environment variables:
 *    export SMTP_HOST=smtp.gmail.com
 *    export SMTP_PORT=587
 *    export SMTP_USER=your-email@gmail.com
 *    export SMTP_PASSWORD=your-app-password
 *    export NOTIFICATION_EMAIL_FROM=your-email@gmail.com
 */
public class EmailSender {

    // Configuration placeholders
    private static final String SMTP_HOST = System.getenv("SMTP_HOST") != null
        ? System.getenv("SMTP_HOST") : "smtp.gmail.com";
    private static final String SMTP_PORT = System.getenv("SMTP_PORT") != null
        ? System.getenv("SMTP_PORT") : "587";
    private static final String SMTP_USER = System.getenv("SMTP_USER") != null
        ? System.getenv("SMTP_USER") : "PLACEHOLDER_SMTP_USER";
    private static final String SMTP_PASSWORD = System.getenv("SMTP_PASSWORD") != null
        ? System.getenv("SMTP_PASSWORD") : "PLACEHOLDER_SMTP_PASSWORD";
    private static final String EMAIL_FROM = System.getenv("NOTIFICATION_EMAIL_FROM") != null
        ? System.getenv("NOTIFICATION_EMAIL_FROM") : "noreply@library.local";

    /**
     * Send an email notification
     * @param toEmail recipient email address
     * @param subject email subject
     * @param body email body
     */
    public static void sendEmail(String toEmail, String subject, String body) {
        if (SMTP_USER.equals("PLACEHOLDER_SMTP_USER")) {
            System.out.println("[WARN] Email placeholders not configured. Skipping email send to: " + toEmail);
            System.out.println("[WARN] Subject: " + subject);
            System.out.println("[WARN] Body: " + body);
            return;
        }

        try {
            // Setup SMTP properties
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.connectiontimeout", "5000");
            props.put("mail.smtp.timeout", "5000");

            // Create authenticator
            Authenticator auth = new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SMTP_USER, SMTP_PASSWORD);
                }
            };

            // Create session
            Session session = Session.getInstance(props, auth);

            // Create message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_FROM));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(body);

            // Send message
            Transport.send(message);
            System.out.println("[INFO] Email sent to: " + toEmail + " | Subject: " + subject);

        } catch (MessagingException e) {
            System.err.println("[ERROR] Failed to send email to " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
