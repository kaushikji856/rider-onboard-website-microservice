package com.riderrecruitment.application.exception;

public class EnquiryNotFoundException extends RuntimeException {

    public EnquiryNotFoundException() {
        super("Enquiry was not found.");
    }
}
