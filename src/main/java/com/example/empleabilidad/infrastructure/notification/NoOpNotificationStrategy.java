package com.example.empleabilidad.infrastructure.notification;

import org.springframework.stereotype.Component;

@Component
public class NoOpNotificationStrategy implements NotificationStrategy {
    @Override
    public void notify(String message) {
    }
}
