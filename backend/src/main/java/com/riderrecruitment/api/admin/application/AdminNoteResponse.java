package com.riderrecruitment.api.admin.application;

import java.time.Instant;
import java.util.UUID;

public record AdminNoteResponse(
        UUID id,
        String note,
        UUID adminUserId,
        String adminName,
        Instant createdAt,
        Instant updatedAt,
        boolean ownedByCurrentAdmin
) {
}
