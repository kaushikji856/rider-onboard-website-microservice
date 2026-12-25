package com.riderrecruitment.application.exception;

public class ApplicationNoteNotFoundException extends RuntimeException {

    public ApplicationNoteNotFoundException() {
        super("The note was not found.");
    }
}
