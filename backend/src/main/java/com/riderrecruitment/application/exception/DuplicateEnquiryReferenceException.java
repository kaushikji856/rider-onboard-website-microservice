package com.riderrecruitment.application.exception;

public class DuplicateEnquiryReferenceException extends RuntimeException {

    public DuplicateEnquiryReferenceException() {
        super("The enquiry could not be saved. Try again.");
    }
}
