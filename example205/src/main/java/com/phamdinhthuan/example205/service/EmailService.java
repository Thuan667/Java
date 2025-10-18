package com.phamdinhthuan.example205.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

 

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendSimpleMessage(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("cauca2805@gmail.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    public void sendResetPasswordEmail(String to, String token) {
        String subject = "Password Reset";

        // Địa chỉ frontend của bạn, thay thế localhost bằng domain thật nếu cần
        String frontendUrl = "http://localhost:3000/reset-password?token=" + token;

        String text = "To reset your password, please click the link below:\n\n" + frontendUrl;

        sendSimpleMessage(to, subject, text);
    }
}
