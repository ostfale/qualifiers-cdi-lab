package de.ostfale.qk;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@SmsQualifier
public class SmsNotificationService implements NotificationService {

    @Override
    public String sendNotification(String message) {
        // In real life: call your SMS gateway
        return "SMS sent: " + message;
    }
}
