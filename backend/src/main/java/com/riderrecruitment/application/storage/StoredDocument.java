package com.riderrecruitment.application.storage;

public record StoredDocument(String storageKey, String storedFilename, long size) {
}
