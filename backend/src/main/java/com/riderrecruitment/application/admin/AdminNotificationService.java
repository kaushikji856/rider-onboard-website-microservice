package com.riderrecruitment.application.admin;

import com.riderrecruitment.api.admin.notification.AdminNotificationPageResponse;
import com.riderrecruitment.api.admin.notification.AdminNotificationResponse;
import com.riderrecruitment.application.exception.AdminQueryException;
import com.riderrecruitment.domain.notification.NotificationStatus;
import com.riderrecruitment.infrastructure.persistence.entity.NotificationOutboxEntity;
import com.riderrecruitment.infrastructure.persistence.repository.NotificationOutboxRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AdminNotificationService {

    private final NotificationOutboxRepository outboxRepository;

    public AdminNotificationService(NotificationOutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    @Transactional(readOnly = true)
    public AdminNotificationPageResponse list(String status, Integer page, Integer size) {
        int resolvedPage = page == null ? 0 : page;
        int resolvedSize = size == null ? 10 : size;
        if (resolvedPage < 0) {
            throw new AdminQueryException("Page must be 0 or greater.");
        }
        if (resolvedSize < 1 || resolvedSize > 50) {
            throw new AdminQueryException("Page size must be between 1 and 50.");
        }
        PageRequest pageable = PageRequest.of(resolvedPage, resolvedSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        NotificationStatus parsedStatus = parseStatus(status);
        Page<NotificationOutboxEntity> result = parsedStatus == null
                ? outboxRepository.findAllWithApplication(pageable)
                : outboxRepository.findByStatus(parsedStatus, pageable);
        return new AdminNotificationPageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private AdminNotificationResponse toResponse(NotificationOutboxEntity notification) {
        return new AdminNotificationResponse(
                notification.getId(),
                notification.getApplication().getApplicationReference(),
                notification.getEventType(),
                notification.getRecipientEmail(),
                notification.getStatus(),
                notification.getAttemptCount(),
                notification.getLastAttemptAt(),
                notification.getCreatedAt(),
                notification.getSentAt(),
                notification.getLastError()
        );
    }

    private NotificationStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return NotificationStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new AdminQueryException("Select a supported notification status.");
        }
    }
}
