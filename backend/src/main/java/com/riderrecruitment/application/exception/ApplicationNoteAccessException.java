package com.riderrecruitment.application.exception;

public class ApplicationNoteAccessException extends RuntimeException {

    public ApplicationNoteAccessException() {
        super("You can only change notes that you created.");
    }
}
