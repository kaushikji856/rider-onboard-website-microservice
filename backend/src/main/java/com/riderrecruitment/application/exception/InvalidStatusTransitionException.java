package com.riderrecruitment.application.exception;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException() {
        super("This status change is not allowed.");
    }
}
