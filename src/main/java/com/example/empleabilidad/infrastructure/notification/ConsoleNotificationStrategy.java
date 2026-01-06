package com.example.empleabilidad.infrastructure.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ConsoleNotificationStrategy implements NotificationStrategy {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleNotificationStrategy.class);

    @Override
    public void notify(String message) {
        logger.info("Notification: {}", message);
    }
}
