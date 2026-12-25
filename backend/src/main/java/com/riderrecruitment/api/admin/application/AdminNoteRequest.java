package com.riderrecruitment.api.admin.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AdminNoteRequest {

    @NotBlank
    @Size(max = 2000)
    private String note;

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
