package de.ostfale.qk;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@EmailQualifier
public class EmailNotificationService implements NotificationService {

    @Override
    public String sendNotification(String message) {
        // In real life: hand off to your mailer
        return "EMAIL sent: " + message;
    }
}
