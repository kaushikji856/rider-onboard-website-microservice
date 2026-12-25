package com.riderrecruitment.application.admin;

import java.io.InputStream;

public record AdminDocumentDownload(
        String originalFilename,
        String contentType,
        long fileSize,
        InputStream content
) {
}
