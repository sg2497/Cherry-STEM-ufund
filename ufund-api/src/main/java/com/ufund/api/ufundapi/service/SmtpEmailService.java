package com.ufund.api.ufundapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "ufund.mail.mode", havingValue = "smtp")
public class SmtpEmailService implements EmailService {

    // The java Mail sender and from address
    private final JavaMailSender mailSender;
    private final String from;

    /**
     * Constructor to initialize the mail sender and from address
     * @param mailSender the JavaMailSender instance
     * @param from the sender email address
     */
    public SmtpEmailService(JavaMailSender mailSender, @Value("${spring.mail.username}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    /**
     * Sends an email using SMTP.
     *
     * @param to the recipient email address
     * @param subject the email subject
     * @param body the email body
     */
    @Override
    public void send(String to, String subject, String body) {
        // Implement SMTP email sending logic here
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
