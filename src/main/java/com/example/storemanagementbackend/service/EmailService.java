package com.example.storemanagementbackend.service;

public interface EmailService {
        // Existing methods
        // void sendResetEmail(String toEmail, String resetLink); // (Commented out in
        // your version)
        void sendOtpEmail(String toEmail, String otp);

        void sendBreakViolationEmail(String employeeId, String employeeName, String breakType, int durationMinutes,
                        int maxAllowedMinutes);

        void sendBreakWindowViolationEmail(String employeeId, String employeeName, String breakType,
                        int durationMinutes, int minutesOverWindow, String startTime, String endTime);

        // NEW REQUIRED METHOD FOR PAYROLL DISTRIBUTION
        /**
         * Sends the employee payslip as a PDF attachment.
         * Arguments match the call in PayslipGenerationServiceImpl.
         * * @param recipientEmail The employee's email address.
         * 
         * @param pdfContent   The PDF file content as a byte array.
         * @param monthYear    The payslip period (e.g., "October 2025").
         * @param employeeName The name of the employee for personalization.
         */
        void sendPayslipEmail(String recipientEmail, byte[] pdfContent, String monthYear, String employeeName);
}