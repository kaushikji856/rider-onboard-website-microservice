package com.riderrecruitment.application.exception;

import java.util.Map;

public class EnquiryValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public EnquiryValidationException(Map<String, String> errors) {
        super("The enquiry could not be submitted because some fields are invalid.");
        this.errors = Map.copyOf(errors);
    }

    public EnquiryValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = Map.copyOf(errors);
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
