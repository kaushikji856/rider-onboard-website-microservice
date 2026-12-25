package com.riderrecruitment.application.notification;

import com.riderrecruitment.infrastructure.mail.NotificationProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.notifications.scheduler-enabled", havingValue = "true", matchIfMissing = true)
public class NotificationScheduler {

    private final NotificationProcessor notificationProcessor;

    public NotificationScheduler(NotificationProcessor notificationProcessor, NotificationProperties notificationProperties) {
        this.notificationProcessor = notificationProcessor;
    }

    @Scheduled(fixedDelayString = "${app.notifications.poll-interval-ms:5000}")
    public void poll() {
        notificationProcessor.processPending();
    }
}
