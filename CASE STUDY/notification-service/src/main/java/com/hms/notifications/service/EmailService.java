package com.hms.notifications.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.hms.notifications.dto.NotificationMessage;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(NotificationMessage message) {
        if (!"EMAIL".equalsIgnoreCase(message.getType())) {
            logger.error("Invalid notification type: {}", message.getType());
            return;
        }

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(message.getTo());
        mailMessage.setSubject(message.getSubject());
        mailMessage.setText(message.getBody());
        mailSender.send(mailMessage);
        logger.info("Email sent to {} with subject: {}", message.getTo(), message.getSubject());
    }
}
