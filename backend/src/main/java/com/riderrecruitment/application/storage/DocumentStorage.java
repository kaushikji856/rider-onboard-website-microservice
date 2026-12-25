package com.riderrecruitment.application.storage;

import java.io.InputStream;

/**
 * Persistence port for uploaded documents. Implementations may use local disk
 * or cloud object storage. Callers never receive a public URL.
 */
public interface DocumentStorage {

    StoredDocument store(String applicationId, String storedFilename, InputStream content, long size);

    InputStream open(String storageKey);

    void delete(String storageKey);
}
