package com.riderrecruitment.api.admin.auth;

import com.riderrecruitment.application.auth.AuthenticatedAdmin;
import com.riderrecruitment.domain.admin.AdminRole;

import java.util.UUID;

public record AdminProfileResponse(
        UUID id,
        String fullName,
        String email,
        AdminRole role
) {
    public static AdminProfileResponse from(AuthenticatedAdmin admin) {
        return new AdminProfileResponse(admin.id(), admin.fullName(), admin.email(), admin.role());
    }
}
