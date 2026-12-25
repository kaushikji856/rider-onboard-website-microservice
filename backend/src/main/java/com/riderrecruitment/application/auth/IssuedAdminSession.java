package com.riderrecruitment.application.auth;

public record IssuedAdminSession(
        String accessToken,
        long expiresInSeconds,
        String refreshToken,
        AuthenticatedAdmin admin
) {
}
