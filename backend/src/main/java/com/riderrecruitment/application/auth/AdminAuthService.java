package com.riderrecruitment.application.auth;

import com.riderrecruitment.infrastructure.persistence.entity.AdminRefreshTokenEntity;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminRefreshTokenRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.security.AdminJwtService;
import com.riderrecruitment.security.LoginRateLimiter;
import com.riderrecruitment.security.SecurityProperties;
import com.riderrecruitment.security.TokenHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AdminAuthService {

    static final String GENERIC_LOGIN_FAILURE = "Invalid email or password.";
    static final String GENERIC_REFRESH_FAILURE = "The session could not be refreshed.";
    static final String LOGIN_LOCKED = "Too many sign-in attempts. Try again later.";

    private final AdminUserRepository adminUserRepository;
    private final AdminRefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminJwtService adminJwtService;
    private final TokenHasher tokenHasher;
    private final LoginRateLimiter loginRateLimiter;
    private final SecurityProperties securityProperties;
    private final Clock clock;
    private final String dummyPasswordHash;

    public AdminAuthService(
            AdminUserRepository adminUserRepository,
            AdminRefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            AdminJwtService adminJwtService,
            TokenHasher tokenHasher,
            LoginRateLimiter loginRateLimiter,
            SecurityProperties securityProperties,
            Clock clock
    ) {
        this.adminUserRepository = adminUserRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminJwtService = adminJwtService;
        this.tokenHasher = tokenHasher;
        this.loginRateLimiter = loginRateLimiter;
        this.securityProperties = securityProperties;
        this.clock = clock;
        this.dummyPasswordHash = passwordEncoder.encode("unused-dummy-password-value");
    }

    @Transactional
    public IssuedAdminSession login(String email, String password, String clientKey) {
        String rateLimitKey = clientKey + "|" + normalizeEmail(email);
        if (loginRateLimiter.isBlocked(rateLimitKey)) {
            throw new AdminLoginLockedException(LOGIN_LOCKED);
        }

        AdminUserEntity admin = adminUserRepository.findByEmailIgnoreCase(normalizeEmail(email)).orElse(null);
        String passwordHash = admin == null ? dummyPasswordHash : admin.getPasswordHash();
        boolean passwordMatches = passwordEncoder.matches(password == null ? "" : password, passwordHash);

        if (admin == null || !passwordMatches || !admin.isEnabled()) {
            loginRateLimiter.recordFailure(rateLimitKey);
            throw new AdminAuthenticationException(GENERIC_LOGIN_FAILURE);
        }

        loginRateLimiter.reset(rateLimitKey);
        Instant now = clock.instant();
        admin.recordLogin(now);
        return issueSession(admin, now);
    }

    @Transactional
    public IssuedAdminSession refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new AdminAuthenticationException(GENERIC_REFRESH_FAILURE);
        }

        AdminRefreshTokenEntity stored = refreshTokenRepository.findByTokenHash(tokenHasher.hash(rawRefreshToken))
                .orElseThrow(() -> new AdminAuthenticationException(GENERIC_REFRESH_FAILURE));

        Instant now = clock.instant();
        if (stored.isRevoked()) {
            refreshTokenRepository.revokeAllActiveForAdmin(stored.getAdminUser().getId());
            throw new AdminAuthenticationException(GENERIC_REFRESH_FAILURE);
        }
        if (!stored.getExpiresAt().isAfter(now) || !stored.getAdminUser().isEnabled()) {
            stored.revoke();
            throw new AdminAuthenticationException(GENERIC_REFRESH_FAILURE);
        }

        stored.revoke();
        return issueSession(stored.getAdminUser(), now);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(tokenHasher.hash(rawRefreshToken))
                .ifPresent(AdminRefreshTokenEntity::revoke);
    }

    @Transactional(readOnly = true)
    public AuthenticatedAdmin currentAdmin(UUID adminId) {
        AdminUserEntity admin = adminUserRepository.findById(adminId)
                .orElseThrow(() -> new AdminAuthenticationException("Authentication is required."));
        if (!admin.isEnabled()) {
            throw new AdminAuthenticationException("Authentication is required.");
        }
        return toProfile(admin);
    }

    private IssuedAdminSession issueSession(AdminUserEntity admin, Instant now) {
        String refreshToken = tokenHasher.newRefreshToken();
        refreshTokenRepository.save(new AdminRefreshTokenEntity(
                UUID.randomUUID(),
                admin,
                tokenHasher.hash(refreshToken),
                now.plus(securityProperties.getRefreshTokenTtl()),
                false,
                now
        ));
        return new IssuedAdminSession(
                adminJwtService.issueAccessToken(admin),
                adminJwtService.accessTokenExpiresInSeconds(),
                refreshToken,
                toProfile(admin)
        );
    }

    private AuthenticatedAdmin toProfile(AdminUserEntity admin) {
        return new AuthenticatedAdmin(admin.getId(), admin.getFullName(), admin.getEmail(), admin.getRole());
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
