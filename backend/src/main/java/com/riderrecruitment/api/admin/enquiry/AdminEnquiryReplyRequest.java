package com.riderrecruitment.api.admin.enquiry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AdminEnquiryReplyRequest {

    @NotBlank
    @Size(max = 4000)
    private String reply;

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }
}
