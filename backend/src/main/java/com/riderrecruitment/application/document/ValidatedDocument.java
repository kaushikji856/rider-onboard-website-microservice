package com.riderrecruitment.application.document;

public record ValidatedDocument(
        String fieldName,
        String originalFilename,
        String fileExtension,
        String contentType,
        byte[] content
) {
    public long size() {
        return content.length;
    }
}
