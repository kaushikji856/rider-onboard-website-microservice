package com.riderrecruitment.application.exception;

public class DocumentNotFoundException extends RuntimeException {

    public DocumentNotFoundException() {
        super("The document was not found.");
    }
}
