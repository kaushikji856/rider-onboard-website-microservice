package com.riderrecruitment.application.exception;

public class ApplicationNotFoundException extends RuntimeException {

    public ApplicationNotFoundException() {
        super("Application was not found.");
    }
}
