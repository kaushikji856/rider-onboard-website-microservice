package com.riderrecruitment.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

@Service
public class RefreshTokenCookieService {

    public static final String COOKIE_NAME = "rider_admin_refresh";
    public static final String COOKIE_PATH = "/api/v1/admin/auth";

    private final SecurityProperties securityProperties;

    public RefreshTokenCookieService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    public Optional<String> read(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(cookie -> COOKIE_NAME.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> value != null && !value.isBlank())
                .findFirst();
    }

    public void write(HttpHeaders headers, String refreshToken) {
        headers.add(HttpHeaders.SET_COOKIE, cookie(refreshToken, securityProperties.getRefreshTokenTtl()).toString());
    }

    public void clear(HttpHeaders headers) {
        headers.add(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString());
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(securityProperties.isCookieSecure())
                .sameSite(securityProperties.getCookieSameSite())
                .path(COOKIE_PATH)
                .maxAge(maxAge)
                .build();
    }
}
