package com.riderrecruitment.application.exception;

public class DocumentTooLargeException extends RuntimeException {

    private final String fieldName;

    public DocumentTooLargeException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
