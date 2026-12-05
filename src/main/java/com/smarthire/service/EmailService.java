
package com.smarthire.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private static final Logger logger =
            LoggerFactory.getLogger(EmailService.class);
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // 1. Password reset email
    public void sendPasswordResetEmail(String email, String token) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("SmartHire - Password Reset");

        message.setText(
                "Hello,\n\n"
                + "We received a request to reset your SmartHire password.\n\n"
                + "Your password reset token is:\n"
                + token + "\n\n"
                + "This token is valid for 15 minutes.\n\n"
                + "If you did not request this reset, please ignore this email.\n\n"
                + "Regards,\nSmartHire Team"
        );

        mailSender.send(message);
        logger.info("Password reset email sent successfully");
    }

    // 2. Notify recruiter when a candidate applies
    public void sendApplicationSubmittedEmail(
            String recruiterEmail,
            String candidateName,
            String jobTitle,
            Long applicationId) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(recruiterEmail);
        message.setSubject("SmartHire - New Job Application");

        message.setText(
                "Hello,\n\n"
                + "A new candidate has applied for your job.\n\n"
                + "Candidate: " + candidateName + "\n"
                + "Job: " + jobTitle + "\n"
                + "Application ID: " + applicationId + "\n\n"
                + "Please log in to SmartHire to review the application.\n\n"
                + "Regards,\nSmartHire Team"
        );

        mailSender.send(message);
        logger.info("Application submission notification sent successfully");
        logger.info("Application status notification sent successfully");
    }

    // 3. Notify candidate when application status changes
    public void sendApplicationStatusEmail(
            String candidateEmail,
            String candidateName,
            String jobTitle,
            String status,
            String feedback) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(candidateEmail);
        message.setSubject(
                "SmartHire - Application Status: " + status
        );

        message.setText(
                "Hello " + candidateName + ",\n\n"
                + "Your application status has been updated.\n\n"
                + "Job: " + jobTitle + "\n"
                + "Current Status: " + status + "\n"
                + (feedback != null && !feedback.isBlank()
                    ? "Recruiter Feedback: " + feedback + "\n\n"
                    : "\n")
                + "Please log in to SmartHire for more details.\n\n"
                + "Regards,\nSmartHire Team"
        );

        mailSender.send(message);
    }
}
