package com.riderrecruitment.api.admin.auth;

import com.riderrecruitment.application.auth.AdminAuthService;
import com.riderrecruitment.application.auth.AuthenticatedAdmin;
import com.riderrecruitment.application.auth.IssuedAdminSession;
import com.riderrecruitment.security.RefreshTokenCookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;
    private final RefreshTokenCookieService refreshTokenCookieService;

    public AdminAuthController(
            AdminAuthService adminAuthService,
            RefreshTokenCookieService refreshTokenCookieService
    ) {
        this.adminAuthService = adminAuthService;
        this.refreshTokenCookieService = refreshTokenCookieService;
    }

    @GetMapping("/csrf")
    public ResponseEntity<CsrfTokenResponse> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new CsrfTokenResponse(csrfToken.getToken(), csrfToken.getHeaderName()));
    }

    @PostMapping("/login")
    public ResponseEntity<AdminLoginResponse> login(
            @Valid @RequestBody AdminLoginRequest request,
            HttpServletRequest httpRequest
    ) {
        IssuedAdminSession session = adminAuthService.login(
                request.getEmail(),
                request.getPassword(),
                clientKey(httpRequest)
        );
        return sessionResponse(session, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AdminLoginResponse> refresh(HttpServletRequest httpRequest) {
        IssuedAdminSession session = adminAuthService.refresh(
                refreshTokenCookieService.read(httpRequest).orElse(null)
        );
        return sessionResponse(session, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
        adminAuthService.logout(refreshTokenCookieService.read(httpRequest).orElse(null));
        HttpHeaders headers = new HttpHeaders();
        headers.setCacheControl(CacheControl.noStore());
        refreshTokenCookieService.clear(headers);
        return new ResponseEntity<>(headers, HttpStatus.NO_CONTENT);
    }

    @GetMapping("/me")
    public ResponseEntity<AdminProfileResponse> me(@AuthenticationPrincipal Jwt jwt) {
        AuthenticatedAdmin admin = adminAuthService.currentAdmin(UUID.fromString(jwt.getSubject()));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(AdminProfileResponse.from(admin));
    }

    private ResponseEntity<AdminLoginResponse> sessionResponse(IssuedAdminSession session, HttpStatus status) {
        HttpHeaders headers = new HttpHeaders();
        headers.setCacheControl(CacheControl.noStore());
        refreshTokenCookieService.write(headers, session.refreshToken());
        return new ResponseEntity<>(
                new AdminLoginResponse(
                        session.accessToken(),
                        "Bearer",
                        session.expiresInSeconds(),
                        AdminProfileResponse.from(session.admin())
                ),
                headers,
                status
        );
    }

    private String clientKey(HttpServletRequest request) {
        return request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
    }
}
