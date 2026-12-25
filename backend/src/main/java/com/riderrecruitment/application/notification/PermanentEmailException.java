package com.riderrecruitment.application.notification;

public class PermanentEmailException extends RuntimeException {

    public PermanentEmailException(String message) {
        super(message);
    }

    public PermanentEmailException(String message, Throwable cause) {
        super(message, cause);
    }
}
