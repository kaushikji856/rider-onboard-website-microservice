package com.riderrecruitment.infrastructure.persistence.entity;

import com.riderrecruitment.domain.notification.NotificationEventType;
import com.riderrecruitment.domain.notification.NotificationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_outbox")
public class NotificationOutboxEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 64)
    private NotificationEventType eventType;

    @Column(name = "recipient_email", nullable = false, length = 320)
    private String recipientEmail;

    @Column(length = 16)
    private String language;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private NotificationStatus status;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "last_attempt_at")
    private Instant lastAttemptAt;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 180)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    protected NotificationOutboxEntity() {
    }

    public NotificationOutboxEntity(
            UUID id,
            ApplicationEntity application,
            NotificationEventType eventType,
            String recipientEmail,
            String language,
            String payload,
            NotificationStatus status,
            int maxAttempts,
            Instant nextAttemptAt,
            String idempotencyKey,
            Instant createdAt
    ) {
        this.id = id;
        this.application = application;
        this.eventType = eventType;
        this.recipientEmail = recipientEmail;
        this.language = language;
        this.payload = payload;
        this.status = status;
        this.attemptCount = 0;
        this.maxAttempts = maxAttempts;
        this.nextAttemptAt = nextAttemptAt;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public ApplicationEntity getApplication() {
        return application;
    }

    public NotificationEventType getEventType() {
        return eventType;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getLanguage() {
        return language;
    }

    public String getPayload() {
        return payload;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public Instant getLastAttemptAt() {
        return lastAttemptAt;
    }

    public String getLastError() {
        return lastError;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public void markProcessing(Instant now) {
        this.status = NotificationStatus.PROCESSING;
        this.lastAttemptAt = now;
        this.updatedAt = now;
    }

    public void markSent(Instant now) {
        this.status = NotificationStatus.SENT;
        this.attemptCount += 1;
        this.lastAttemptAt = now;
        this.sentAt = now;
        this.lastError = null;
        this.updatedAt = now;
    }

    public void markRetry(Instant now, Instant nextAttemptAt, String error) {
        this.status = NotificationStatus.PENDING;
        this.attemptCount += 1;
        this.lastAttemptAt = now;
        this.nextAttemptAt = nextAttemptAt;
        this.lastError = error;
        this.updatedAt = now;
    }

    public void markFailed(Instant now, String error) {
        this.status = NotificationStatus.FAILED;
        this.attemptCount += 1;
        this.lastAttemptAt = now;
        this.lastError = error;
        this.updatedAt = now;
    }

    public boolean attemptsExhausted() {
        return attemptCount + 1 >= maxAttempts;
    }
}
