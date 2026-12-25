package com.riderrecruitment.application.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.notification.NotificationEventType;
import com.riderrecruitment.domain.notification.NotificationStatus;
import com.riderrecruitment.domain.notification.PreferredLanguage;
import com.riderrecruitment.infrastructure.mail.MailProperties;
import com.riderrecruitment.infrastructure.mail.NotificationProperties;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.entity.NotificationOutboxEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.NotificationOutboxRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class NotificationOutboxService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final NotificationOutboxRepository outboxRepository;
    private final AdminUserRepository adminUserRepository;
    private final MailProperties mailProperties;
    private final NotificationProperties notificationProperties;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public NotificationOutboxService(
            NotificationOutboxRepository outboxRepository,
            AdminUserRepository adminUserRepository,
            MailProperties mailProperties,
            NotificationProperties notificationProperties,
            ObjectMapper objectMapper,
            Clock clock
    ) {
        this.outboxRepository = outboxRepository;
        this.adminUserRepository = adminUserRepository;
        this.mailProperties = mailProperties;
        this.notificationProperties = notificationProperties;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public void enqueueSubmission(ApplicationEntity application) {
        String applicantLanguage = PreferredLanguage.renderingLanguage(
                application.getApplicant().getPreferredLanguage()
        );
        Map<String, String> payload = basePayload(application, ApplicationStatus.SUBMITTED, null);
        enqueue(
                application,
                NotificationEventType.APPLICATION_RECEIVED_APPLICANT,
                application.getApplicant().getEmail(),
                applicantLanguage,
                payload,
                application.getId() + ":APPLICATION_RECEIVED_APPLICANT"
        );
        for (String adminEmail : adminRecipients()) {
            enqueue(
                    application,
                    NotificationEventType.APPLICATION_RECEIVED_ADMIN,
                    adminEmail,
                    "en",
                    payload,
                    application.getId() + ":APPLICATION_RECEIVED_ADMIN:" + adminEmail.toLowerCase()
            );
        }
    }

    public void enqueueStatusChange(
            ApplicationEntity application,
            ApplicationStatus previousStatus,
            ApplicationStatus newStatus,
            UUID historyId
    ) {
        NotificationEventType eventType = switch (newStatus) {
            case APPROVED -> NotificationEventType.APPLICATION_APPROVED;
            case REJECTED -> NotificationEventType.APPLICATION_REJECTED;
            default -> NotificationEventType.APPLICATION_STATUS_CHANGED;
        };
        enqueue(
                application,
                eventType,
                application.getApplicant().getEmail(),
                PreferredLanguage.renderingLanguage(application.getApplicant().getPreferredLanguage()),
                basePayload(application, newStatus, previousStatus),
                historyId + ":" + eventType.name()
        );
    }

    private void enqueue(
            ApplicationEntity application,
            NotificationEventType eventType,
            String recipient,
            String language,
            Map<String, String> payload,
            String idempotencyKey
    ) {
        if (outboxRepository.existsByIdempotencyKey(idempotencyKey)) {
            return;
        }
        Instant now = clock.instant();
        NotificationStatus status = NotificationStatus.PENDING;
        String error = null;
        if (!isValidEmail(recipient)) {
            status = NotificationStatus.FAILED;
            error = "Recipient email address is invalid.";
        }
        outboxRepository.save(new NotificationOutboxEntity(
                UUID.randomUUID(),
                application,
                eventType,
                recipient == null ? "" : recipient.trim().toLowerCase(),
                language,
                writePayload(payload),
                status,
                notificationProperties.getMaxAttempts(),
                now,
                idempotencyKey,
                now
        ));
        if (error != null) {
            NotificationOutboxEntity saved = outboxRepository.findByIdempotencyKey(idempotencyKey).orElseThrow();
            saved.markFailed(now, error);
        }
    }

    private Set<String> adminRecipients() {
        Set<String> recipients = new LinkedHashSet<>();
        for (AdminUserEntity admin : adminUserRepository.findAll()) {
            if (admin.isEnabled() && isValidEmail(admin.getEmail())) {
                recipients.add(admin.getEmail().trim().toLowerCase());
            }
        }
        if (isValidEmail(mailProperties.getAdminRecipient())) {
            recipients.add(mailProperties.getAdminRecipient().trim().toLowerCase());
        }
        return recipients;
    }

    private Map<String, String> basePayload(
            ApplicationEntity application,
            ApplicationStatus status,
            ApplicationStatus previousStatus
    ) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("applicationReference", application.getApplicationReference());
        payload.put("applicantName", application.getApplicant().getFullName());
        payload.put("status", status.name());
        payload.put("previousStatus", previousStatus == null ? "" : previousStatus.name());
        return payload;
    }

    private String writePayload(Map<String, String> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize notification payload.");
        }
    }

    static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches() && email.trim().length() <= 320;
    }
}
