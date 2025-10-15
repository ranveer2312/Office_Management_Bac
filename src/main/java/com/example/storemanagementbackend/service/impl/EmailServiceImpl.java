package com.example.storemanagementbackend.service.impl;

import com.example.storemanagementbackend.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}") // Reads sender email from application.properties
    private String fromEmail;

    @Autowired
    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // New helper method signature to support attachments (PDF)
    private void sendEmail(String toEmail, String subject, String body, boolean isHtml,
            byte[] attachmentBytes, String attachmentName) throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();
        // Set 'true' in MimeMessageHelper constructor to enable multipart mode (for
        // attachments)
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(body, isHtml);
        helper.setFrom(fromEmail);

        if (attachmentBytes != null && attachmentName != null) {
            ByteArrayDataSource dataSource = new ByteArrayDataSource(attachmentBytes, "application/pdf");
            helper.addAttachment(attachmentName, dataSource);
        }

        mailSender.send(message);
    }

    // =========================================================================
    // 🔑 NEW IMPLEMENTATION FOR PAYSLIP DISTRIBUTION
    // =========================================================================
    /**
     * Sends the employee payslip as a PDF attachment.
     */
    @Override
    public void sendPayslipEmail(String recipientEmail, byte[] pdfContent, String monthYear, String employeeName) {
        String subject = "Your Payslip for " + monthYear + " - " + employeeName;
        String attachmentFileName = employeeName.replace(" ", "_") + "_Payslip_" + monthYear.replace(" ", "_") + ".pdf";

        String body = "<div style='font-family:Arial,sans-serif;padding:20px;border:1px solid #ddd;border-radius:8px;'>"
                + "<h2 style='color:#148F77;'>Payslip Enclosed</h2>"
                + "<p>Dear <b>" + employeeName + "</b>,</p>"
                + "<p>Please find attached your salary payslip for the period of <b>" + monthYear + "</b>.</p>"
                + "<p>This is a system-generated document.</p>"
                + "<br><p>Thank you.</p>"
                + "<p style='font-size:12px;color:gray;'>Tiranga Aerospace Payroll System</p></div>";

        try {
            // Use the updated sendEmail method to include the PDF attachment
            sendEmail(recipientEmail, subject, body, true, pdfContent, attachmentFileName);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send payslip email: " + e.getMessage(), e);
        }
    }

    /**
     * ========= SEND GENERIC EMAIL (Updated to use new helper signature) =========
     */
    private void sendEmail(String toEmail, String subject, String body, boolean isHtml) {
        try {
            // Calls the core helper without attachment details
            sendEmail(toEmail, subject, body, isHtml, null, null);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    // NOTE: The rest of your existing methods (sendOtpEmail,
    // sendBreakViolationEmail, etc.)
    // will need a slight adjustment to call the simplified sendEmail(toEmail,
    // subject, body, isHtml)
    // helper method defined above, which handles the exception wrapping.

    /** ========= OTP EMAIL ========= */
    @Override
    public void sendOtpEmail(String toEmail, String otp) {
        // ... (body generation remains the same) ...
        String body = "<div style='font-family:Arial,sans-serif;padding:20px;border:1px solid #ddd;border-radius:8px;'>..."
                + otp + "...</div>";
        sendEmail(toEmail, "Your Password Reset OTP", body, true);
    }

    /** ========= BREAK TIME VIOLATION ========= */
    @Override
    public void sendBreakViolationEmail(String employeeId, String employeeName, String breakType,
            int durationMinutes, int maxAllowedMinutes) {
        // ... (body generation remains the same) ...
        String body = "<div style='font-family:Arial,sans-serif;padding:20px;border:1px solid #ddd;border-radius:8px;'>...Break Time Violation...</div>";
        sendEmail("swathin8088@gmail.com", "⚠ Break Time Violation Alert - " + employeeName, body, true);
    }

    /** ========= BREAK WINDOW VIOLATION ========= */
    @Override
    public void sendBreakWindowViolationEmail(String employeeId, String employeeName, String breakType,
            int durationMinutes, int minutesOverWindow,
            String startTime, String endTime) {
        // ... (body generation remains the same) ...
        String body = "<div style='font-family:Arial,sans-serif;padding:20px;border:1px solid #ddd;border-radius:8px;'>...Break Window Violation...</div>";
        sendEmail("swathin8088@gmail.com", "⚠ Break Window Violation Alert - " + employeeName, body, true);
    }
}