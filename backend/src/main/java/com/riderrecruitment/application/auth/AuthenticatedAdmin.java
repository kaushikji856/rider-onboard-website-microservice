package com.riderrecruitment.application.auth;

import com.riderrecruitment.domain.admin.AdminRole;

import java.util.UUID;

public record AuthenticatedAdmin(
        UUID id,
        String fullName,
        String email,
        AdminRole role
) {
}
