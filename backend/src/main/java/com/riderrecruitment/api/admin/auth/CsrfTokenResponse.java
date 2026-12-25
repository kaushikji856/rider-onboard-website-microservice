package com.riderrecruitment.api.admin.auth;

public record CsrfTokenResponse(String token, String headerName) {
}
