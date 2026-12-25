package com.riderrecruitment.infrastructure.storage;

import com.riderrecruitment.application.storage.DocumentStorage;
import com.riderrecruitment.application.storage.StoredDocument;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Component
public class LocalDocumentStorage implements DocumentStorage {

    private final Path rootDirectory;

    public LocalDocumentStorage(StorageProperties storageProperties) {
        this.rootDirectory = storageProperties.getLocalDirectory().toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootDirectory);
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to create the document storage directory.", exception);
        }
    }

    @Override
    public StoredDocument store(String applicationId, String storedFilename, InputStream content, long size) {
        Path applicationDirectory = resolveInsideRoot(applicationId);
        Path target = resolveInsideRoot(applicationId, storedFilename);
        try {
            Files.createDirectories(applicationDirectory);
            Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
            return new StoredDocument(rootDirectory.relativize(target).toString().replace('\\', '/'), storedFilename, size);
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to store the uploaded document.", exception);
        }
    }

    @Override
    public InputStream open(String storageKey) {
        Path target = resolveStorageKey(storageKey);
        if (!Files.isRegularFile(target)) {
            throw new IllegalArgumentException("Stored document was not found.");
        }
        try {
            return Files.newInputStream(target);
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to read the stored document.", exception);
        }
    }

    @Override
    public void delete(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) {
            return;
        }
        Path target = rootDirectory.resolve(storageKey).normalize();
        if (!target.startsWith(rootDirectory)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // Best-effort cleanup after a failed submission.
        }
    }

    private Path resolveStorageKey(String storageKey) {
        if (storageKey == null || storageKey.isBlank() || storageKey.contains("..")) {
            throw new IllegalArgumentException("Invalid document storage path.");
        }
        Path target = rootDirectory.resolve(storageKey).normalize();
        if (!target.startsWith(rootDirectory)) {
            throw new IllegalArgumentException("Invalid document storage path.");
        }
        return target;
    }

    private Path resolveInsideRoot(String... parts) {
        Path resolved = rootDirectory;
        for (String part : parts) {
            if (part == null || part.isBlank() || part.contains("..") || part.contains("/") || part.contains("\\")) {
                throw new IllegalArgumentException("Invalid document storage path.");
            }
            resolved = resolved.resolve(part);
        }
        resolved = resolved.normalize();
        if (!resolved.startsWith(rootDirectory)) {
            throw new IllegalArgumentException("Invalid document storage path.");
        }
        return resolved;
    }
}
