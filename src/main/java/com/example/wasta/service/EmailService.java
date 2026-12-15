package com.example.wasta.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.username}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @Async
    public void sendFavorAccepted(String posterEmail, String posterName,
                                  String favorTitle, String helperName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(posterEmail);
            message.setSubject("Wasta: your favor was accepted");
            message.setText("Hi " + posterName + ",\n\n"
                    + helperName + " accepted your favor \"" + favorTitle + "\".\n"
                    + "Mark it as done on Wasta once it's finished.\n\nWasta");
            mailSender.send(message);
            System.out.println("Email sent on thread: " + Thread.currentThread().getName());
        } catch (Exception e) {
            System.out.println("Email failed: " + e.getMessage());
        }
    }
}