package com.riderrecruitment.api.admin.notification;

import com.riderrecruitment.domain.notification.NotificationEventType;
import com.riderrecruitment.domain.notification.NotificationStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminNotificationResponse(
        UUID id,
        String applicationReference,
        NotificationEventType eventType,
        String recipientEmail,
        NotificationStatus status,
        int attemptCount,
        Instant lastAttemptAt,
        Instant createdAt,
        Instant sentAt,
        String lastError
) {
}
