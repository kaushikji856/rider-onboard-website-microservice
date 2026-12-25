package com.riderrecruitment.infrastructure.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.documents")
public class DocumentProperties {

    private long maxFileSizeBytes = 5 * 1024 * 1024;
    private int maxFilesPerApplication = 10;

    public long getMaxFileSizeBytes() {
        return maxFileSizeBytes;
    }

    public void setMaxFileSizeBytes(long maxFileSizeBytes) {
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    public int getMaxFilesPerApplication() {
        return maxFilesPerApplication;
    }

    public void setMaxFilesPerApplication(int maxFilesPerApplication) {
        this.maxFilesPerApplication = maxFilesPerApplication;
    }
}
