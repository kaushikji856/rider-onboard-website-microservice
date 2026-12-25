package com.riderrecruitment.infrastructure.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    private Path localDirectory = Path.of("./var/documents");

    public Path getLocalDirectory() {
        return localDirectory;
    }

    public void setLocalDirectory(Path localDirectory) {
        this.localDirectory = localDirectory;
    }
}
