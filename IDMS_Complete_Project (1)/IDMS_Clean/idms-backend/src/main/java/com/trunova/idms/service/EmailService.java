package com.trunova.idms.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendOtp(String toEmail, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("IDMS — Password Reset OTP");
            message.setText(
                "Hello,\n\n" +
                "Your IDMS password reset OTP is: " + otp + "\n\n" +
                "This OTP is valid for 15 minutes.\n\n" +
                "If you did not request a password reset, please ignore this email.\n\n" +
                "Regards,\nIDMS Team\nTrunova Technologies Pvt. Ltd."
            );
            mailSender.send(message);
            log.info("OTP email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send OTP email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendWelcome(String toEmail, String fullName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Welcome to IDMS — Trunova Technologies");
            message.setText(
                "Hello " + fullName + ",\n\n" +
                "Your IDMS account has been created successfully.\n\n" +
                "You can now log in at http://localhost:3000 using your registered email.\n\n" +
                "Regards,\nIDMS Team\nTrunova Technologies Pvt. Ltd."
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send welcome email to {}: {}", toEmail, e.getMessage());
        }
    }
}
