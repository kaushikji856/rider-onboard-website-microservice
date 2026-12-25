package com.riderrecruitment.api.admin.application;

import com.riderrecruitment.domain.application.ApplicationStatus;

import java.time.Instant;
import java.util.UUID;

public record AdminStatusHistoryResponse(
        UUID id,
        ApplicationStatus previousStatus,
        ApplicationStatus newStatus,
        String changedByName,
        String changedByEmail,
        Instant changedAt
) {
}
