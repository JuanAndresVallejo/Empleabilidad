package com.example.empleabilidad.infrastructure.notification;

import com.example.empleabilidad.application.port.out.NotificationPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class NotificationAdapter implements NotificationPort {
    private final NotificationStrategy consoleStrategy;
    private final NotificationStrategy noOpStrategy;
    private final String selected;

    public NotificationAdapter(ConsoleNotificationStrategy consoleStrategy,
                               NoOpNotificationStrategy noOpStrategy,
                               @Value("${app.notification.strategy:console}") String selected) {
        this.consoleStrategy = consoleStrategy;
        this.noOpStrategy = noOpStrategy;
        this.selected = selected;
    }

    @Override
    public void notify(String message) {
        if ("noop".equalsIgnoreCase(selected)) {
            noOpStrategy.notify(message);
            return;
        }
        consoleStrategy.notify(message);
    }
}
