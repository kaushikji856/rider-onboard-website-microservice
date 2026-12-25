package com.riderrecruitment.application.exception;

public class UnsupportedDocumentException extends RuntimeException {

    private final String fieldName;

    public UnsupportedDocumentException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
