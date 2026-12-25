package com.riderrecruitment.api.admin.application;

import java.time.Instant;
import java.util.UUID;

public record AdminDocumentMetadataResponse(
        UUID id,
        String originalFilename,
        String fileExtension,
        String contentType,
        long fileSize,
        Instant uploadedAt
) {
}
