package com.riderrecruitment.api.admin.auth;

public record AdminLoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        AdminProfileResponse admin
) {
}
