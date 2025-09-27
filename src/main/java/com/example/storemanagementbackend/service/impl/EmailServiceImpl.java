package com.example.storemanagementbackend.service.impl;

import com.example.storemanagementbackend.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}") // Reads sender email from application.properties
    private String fromEmail;

    @Autowired
    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /** ========= SEND GENERIC EMAIL ========= */
    private void sendEmail(String toEmail, String subject, String body, boolean isHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body, isHtml);
            helper.setFrom(fromEmail);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    /** ========= OTP EMAIL ========= */
    @Override
    public void sendOtpEmail(String toEmail, String otp) {
        String subject = "Your Password Reset OTP";
        String body = "<div style='font-family:Arial,sans-serif;padding:20px;border:1px solid #ddd;border-radius:8px;'>"
                + "<h2 style='color:#2E86C1;'>Password Reset Request</h2>"
                + "<p>Your OTP code is:</p>"
                + "<h1 style='color:#E74C3C;letter-spacing:4px;'>" + otp + "</h1>"
                + "<p>This code is valid for <b>5 minutes</b>. "
                + "If you did not request this, please ignore this email.</p>"
                + "<br><p style='font-size:12px;color:gray;'>Store Management System</p></div>";

        sendEmail(toEmail, subject, body, true);
    }

    /** ========= BREAK TIME VIOLATION ========= */
    @Override
    public void sendBreakViolationEmail(String employeeId, String employeeName, String breakType,
            int durationMinutes, int maxAllowedMinutes) {
        String subject = "⚠ Break Time Violation Alert - " + employeeName;
        String body = "<div style='font-family:Arial,sans-serif;padding:20px;border:1px solid #ddd;border-radius:8px;'>"
                + "<h2 style='color:#C0392B;'>Break Time Violation</h2>"
                + "<p><b>Employee ID:</b> " + employeeId + "<br>"
                + "<b>Name:</b> " + employeeName + "<br>"
                + "<b>Break Type:</b> " + breakType + "<br>"
                + "<b>Duration Taken:</b> " + durationMinutes + " mins<br>"
                + "<b>Max Allowed:</b> " + maxAllowedMinutes + " mins<br>"
                + "<b>Over Limit:</b> " + (durationMinutes - maxAllowedMinutes) + " mins</p>"
                + "<p>Please review this employee's break time management.</p>"
                + "</div>";

        sendEmail("swathin8088@gmail.com", subject, body, true);
    }

    /** ========= BREAK WINDOW VIOLATION ========= */
    @Override
    public void sendBreakWindowViolationEmail(String employeeId, String employeeName, String breakType,
            int durationMinutes, int minutesOverWindow,
            String startTime, String endTime) {
        String subject = "⚠ Break Window Violation Alert - " + employeeName;
        String body = "<div style='font-family:Arial,sans-serif;padding:20px;border:1px solid #ddd;border-radius:8px;'>"
                + "<h2 style='color:#D35400;'>Break Window Violation</h2>"
                + "<p><b>Employee ID:</b> " + employeeId + "<br>"
                + "<b>Name:</b> " + employeeName + "<br>"
                + "<b>Break Type:</b> " + breakType + "<br>"
                + "<b>Start Time:</b> " + startTime + "<br>"
                + "<b>End Time:</b> " + endTime + "<br>"
                + "<b>Duration Taken:</b> " + durationMinutes + " mins<br>"
                + "<b>Over Window:</b> " + minutesOverWindow + " mins</p>"
                + "<p>Please review this employee's break time usage.</p>"
                + "</div>";

        sendEmail("swathin8088@gmail.com", subject, body, true);
    }
}
