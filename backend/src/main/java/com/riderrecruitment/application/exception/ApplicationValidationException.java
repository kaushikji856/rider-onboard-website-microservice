package com.riderrecruitment.application.exception;

import java.util.Map;

public class ApplicationValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public ApplicationValidationException(Map<String, String> errors) {
        super("The application could not be submitted because some fields are invalid.");
        this.errors = Map.copyOf(errors);
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
