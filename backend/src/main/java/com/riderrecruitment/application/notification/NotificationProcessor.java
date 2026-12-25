package com.riderrecruitment.application.notification;

import com.riderrecruitment.domain.notification.NotificationStatus;
import com.riderrecruitment.infrastructure.mail.MailProperties;
import com.riderrecruitment.infrastructure.mail.NotificationProperties;
import com.riderrecruitment.infrastructure.persistence.entity.NotificationOutboxEntity;
import com.riderrecruitment.infrastructure.persistence.repository.NotificationOutboxRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class NotificationProcessor {

    private final NotificationOutboxRepository outboxRepository;
    private final NotificationTemplateRenderer templateRenderer;
    private final EmailSender emailSender;
    private final MailProperties mailProperties;
    private final NotificationProperties notificationProperties;
    private final Clock clock;
    private final NotificationProcessor self;

    public NotificationProcessor(
            NotificationOutboxRepository outboxRepository,
            NotificationTemplateRenderer templateRenderer,
            EmailSender emailSender,
            MailProperties mailProperties,
            NotificationProperties notificationProperties,
            Clock clock,
            @org.springframework.context.annotation.Lazy NotificationProcessor self
    ) {
        this.outboxRepository = outboxRepository;
        this.templateRenderer = templateRenderer;
        this.emailSender = emailSender;
        this.mailProperties = mailProperties;
        this.notificationProperties = notificationProperties;
        this.clock = clock;
        this.self = self;
    }

    public int processPending() {
        if (!mailProperties.isEnabled()) {
            return 0;
        }
        List<NotificationOutboxEntity> claimed = self.claimBatch();
        int processed = 0;
        for (NotificationOutboxEntity notification : claimed) {
            self.processOne(notification.getId());
            processed++;
        }
        return processed;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<NotificationOutboxEntity> claimBatch() {
        Instant now = clock.instant();
        recoverStaleProcessing(now);
        List<NotificationOutboxEntity> claimable = outboxRepository.findClaimable(
                NotificationStatus.PENDING,
                now,
                PageRequest.of(0, notificationProperties.getBatchSize())
        );
        for (NotificationOutboxEntity notification : claimable) {
            notification.markProcessing(now);
        }
        return claimable;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processOne(java.util.UUID notificationId) {
        NotificationOutboxEntity notification = outboxRepository.findById(notificationId).orElse(null);
        if (notification == null || notification.getStatus() == NotificationStatus.SENT) {
            return;
        }
        Instant now = clock.instant();
        try {
            if (!NotificationOutboxService.isValidEmail(notification.getRecipientEmail())) {
                notification.markFailed(now, "Recipient email address is invalid.");
                return;
            }
            NotificationTemplateRenderer.RenderedEmail rendered = templateRenderer.render(
                    notification.getEventType(),
                    notification.getLanguage(),
                    notification.getPayload()
            );
            emailSender.send(new EmailMessage(
                    notification.getRecipientEmail(),
                    rendered.subject(),
                    rendered.htmlBody()
            ));
            notification.markSent(now);
        } catch (PermanentEmailException exception) {
            notification.markFailed(now, sanitize(exception.getMessage()));
        } catch (RuntimeException exception) {
            if (notification.attemptsExhausted()) {
                notification.markFailed(now, sanitize(exception.getMessage()));
            } else {
                notification.markRetry(now, now.plus(backoff(notification.getAttemptCount() + 1)), sanitize(exception.getMessage()));
            }
        }
    }

    private void recoverStaleProcessing(Instant now) {
        Instant staleBefore = now.minus(Duration.ofMinutes(2));
        for (NotificationOutboxEntity notification : outboxRepository.findAll()) {
            if (notification.getStatus() == NotificationStatus.PROCESSING
                    && notification.getLastAttemptAt() != null
                    && notification.getLastAttemptAt().isBefore(staleBefore)) {
                notification.markRetry(now, now, "Recovered a stalled notification.");
            }
        }
    }

    private Duration backoff(int attempt) {
        long seconds = (long) Math.min(300, Math.pow(2, Math.max(attempt, 1)) * 15);
        return Duration.ofSeconds(seconds);
    }

    private String sanitize(String message) {
        if (message == null || message.isBlank()) {
            return "Email delivery failed.";
        }
        String cleaned = message.replaceAll("(?i)(password|secret|credential)[^\\s]*", "[redacted]");
        return cleaned.length() > 500 ? cleaned.substring(0, 500) : cleaned;
    }
}
