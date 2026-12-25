package com.riderrecruitment.application.submission;

public record StoredApplicationDocument(
        String originalFilename,
        String storedFilename,
        String fileExtension,
        String contentType,
        long size,
        String storageKey
) {
}
