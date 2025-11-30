package com.examportal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.email.from:noreply@examportal.com}")
    private String fromEmail;

    @Value("${app.email.base-url:http://localhost:3001}")
    private String baseUrl;

    public void sendVerificationEmail(String toEmail, String fullName, String verificationToken) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Verify Your Email - Exam Portal");
            
            String verificationLink = baseUrl + "/verify-email?token=" + verificationToken;
            
            String emailBody = String.format(
                "Hello %s,\n\n" +
                "Thank you for registering with Exam Portal!\n\n" +
                "Please click the link below to verify your email address:\n\n" +
                "%s\n\n" +
                "This link will expire in 24 hours.\n\n" +
                "If you didn't create an account, please ignore this email.\n\n" +
                "Best regards,\n" +
                "Exam Portal Team",
                fullName,
                verificationLink
            );
            
            message.setText(emailBody);
            
            mailSender.send(message);
            log.info("Verification email sent to: {}", toEmail);
            
        } catch (Exception e) {
            log.error("Failed to send verification email to: {}", toEmail, e);
            // Don't throw exception - registration should succeed even if email fails
        }
    }

    public void sendWelcomeEmail(String toEmail, String fullName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Welcome to Exam Portal!");
            
            String emailBody = String.format(
                "Hello %s,\n\n" +
                "Your email has been verified successfully!\n\n" +
                "You can now log in to your account and start using Exam Portal.\n\n" +
                "Login here: %s\n\n" +
                "Best regards,\n" +
                "Exam Portal Team",
                fullName,
                baseUrl
            );
            
            message.setText(emailBody);
            mailSender.send(message);
            log.info("Welcome email sent to: {}", toEmail);
            
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", toEmail, e);
        }
    }

    public void sendExamAssignmentEmail(com.examportal.entity.Assignment assignment) {
        try {
            String candidateEmail = assignment.getCandidate().getEmail();
            String candidateName = assignment.getCandidate().getFirstName() + " " + assignment.getCandidate().getLastName();
            String examTitle = assignment.getExam().getTitle();
            String accessToken = assignment.getAccessToken();
            String deadline = assignment.getDeadline().toString();
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(candidateEmail);
            message.setSubject("New Exam Assignment - " + examTitle);
            
            String examLink = baseUrl + "/exam/take?token=" + accessToken;
            
            String emailBody = String.format(
                "Hello %s,\n\n" +
                "You have been assigned a new exam: %s\n\n" +
                "Exam Details:\n" +
                "- Title: %s\n" +
                "- Deadline: %s\n\n" +
                "Click the link below to start the exam:\n\n" +
                "%s\n\n" +
                "Please complete the exam before the deadline.\n\n" +
                "Best regards,\n" +
                "Exam Portal Team",
                candidateName,
                examTitle,
                examTitle,
                deadline,
                examLink
            );
            
            message.setText(emailBody);
            mailSender.send(message);
            log.info("Exam assignment email sent to: {}", candidateEmail);
            
        } catch (Exception e) {
            log.error("Failed to send exam assignment email", e);
        }
    }
}
