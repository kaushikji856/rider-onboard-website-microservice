package com.riderrecruitment.application.exception;

import java.util.Map;

public class MobileOtpException extends RuntimeException {

    private final Map<String, String> errors;
    private final boolean rateLimited;

    public MobileOtpException(String message, Map<String, String> errors) {
        this(message, errors, false);
    }

    public MobileOtpException(String message, Map<String, String> errors, boolean rateLimited) {
        super(message);
        this.errors = Map.copyOf(errors);
        this.rateLimited = rateLimited;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public boolean isRateLimited() {
        return rateLimited;
    }
}
