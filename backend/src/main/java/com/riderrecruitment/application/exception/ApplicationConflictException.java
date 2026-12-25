package com.riderrecruitment.application.exception;

public class ApplicationConflictException extends RuntimeException {

    public ApplicationConflictException() {
        super("The application was updated by another administrator. Reload and try again.");
    }
}
