package com.task.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendResetPasswordEmail(String to, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Reset Request");
        // Here we put the frontend link that takes the token as a parameter
        String resetUrl = "http://localhost:3000/reset-password?token=" + token;
        message.setText("To reset your password, click the link below:\n\n" + resetUrl);

        mailSender.send(message);
    }
}
