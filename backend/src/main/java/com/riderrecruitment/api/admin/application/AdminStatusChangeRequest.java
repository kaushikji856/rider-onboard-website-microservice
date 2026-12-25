package com.riderrecruitment.api.admin.application;

import com.riderrecruitment.domain.application.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public class AdminStatusChangeRequest {

    @NotNull
    private ApplicationStatus status;

    @NotNull
    private Long version;

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
