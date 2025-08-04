package com.hms.notifications.consumer;

import com.hms.notifications.dto.NotificationMessage;
import com.hms.notifications.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class NotificationConsumer {

    private static final Logger logger = LoggerFactory.getLogger(NotificationConsumer.class);

    private final EmailService emailService;

    @Autowired
    public NotificationConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = "notification_queue")
    public void processNotification(NotificationMessage message) {
        logger.info("Received notification for {} | Subject: {}", message.getTo(), message.getSubject());
        try {
            emailService.sendEmail(message);
        } catch (Exception e) {
            logger.error("Failed to send email to {}: {}", message.getTo(), e.getMessage(), e);
        }
    }
}
