package com.hms.notifications.dto;

import lombok.Data;

@Data
public class NotificationMessage {
    private String to;
    private String subject;
    private String body;
    private String type;

    public NotificationMessage() {}

    public NotificationMessage(String to, String subject, String body, String type) {
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.type = type;
    }
}