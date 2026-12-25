package com.riderrecruitment.api.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.domain.admin.AdminRole;
import com.riderrecruitment.infrastructure.persistence.entity.AdminRefreshTokenEntity;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminRefreshTokenRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationNoteRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationStatusHistoryRepository;
import com.riderrecruitment.security.RefreshTokenCookieService;
import com.riderrecruitment.security.TokenHasher;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminAuthApiTest extends AbstractPostgresIntegrationTest {

    private static final String ADMIN_EMAIL = "admin.auth@example.com";
    private static final String ADMIN_PASSWORD = "AdminPass1234";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private AdminRefreshTokenRepository refreshTokenRepository;

    @Autowired
    private ApplicationNoteRepository noteRepository;

    @Autowired
    private ApplicationStatusHistoryRepository statusHistoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenHasher tokenHasher;

    @Autowired
    private JwtEncoder jwtEncoder;

    private AdminUserEntity admin;

    @BeforeEach
    void setUpAdmin() {
        noteRepository.deleteAll();
        statusHistoryRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        adminUserRepository.deleteAll();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        admin = adminUserRepository.save(new AdminUserEntity(
                UUID.randomUUID(),
                "Portal Admin",
                ADMIN_EMAIL,
                passwordEncoder.encode(ADMIN_PASSWORD),
                AdminRole.ADMIN,
                true,
                now,
                now
        ));
    }

    @Test
    void successfulLoginReturnsAccessTokenAndRefreshCookie() throws Exception {
        MvcResult result = mockMvc.perform(loginRequest(ADMIN_EMAIL, ADMIN_PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.admin.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.admin.passwordHash").doesNotExist())
                .andExpect(cookie().httpOnly(RefreshTokenCookieService.COOKIE_NAME, true))
                .andReturn();

        Cookie refreshCookie = result.getResponse().getCookie(RefreshTokenCookieService.COOKIE_NAME);
        assertThat(refreshCookie).isNotNull();
        assertThat(refreshCookie.getValue()).isNotBlank();
        assertThat(refreshTokenRepository.findByTokenHash(tokenHasher.hash(refreshCookie.getValue()))).isPresent();
        assertThat(adminUserRepository.findById(admin.getId()).orElseThrow().getLastLoginAt()).isNotNull();
        assertThat(refreshTokenRepository.findAll())
                .allMatch(token -> !token.getTokenHash().equals(refreshCookie.getValue()));
    }

    @Test
    void rejectsIncorrectPasswordWithGenericMessage() throws Exception {
        mockMvc.perform(loginRequest(ADMIN_EMAIL, "WrongPass1234"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }

    @Test
    void rejectsUnknownAdminWithGenericMessage() throws Exception {
        mockMvc.perform(loginRequest("missing.admin@example.com", ADMIN_PASSWORD))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }

    @Test
    void rejectsDisabledAdminWithGenericMessage() throws Exception {
        admin.setEnabled(false);
        adminUserRepository.save(admin);

        mockMvc.perform(loginRequest(ADMIN_EMAIL, ADMIN_PASSWORD))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }

    @Test
    void acceptsAValidAccessToken() throws Exception {
        String accessToken = loginAndReadAccessToken();

        mockMvc.perform(get("/api/v1/admin/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void rejectsAnExpiredAccessToken() throws Exception {
        Instant now = Instant.now();
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .issuer("rider-recruitment-api")
                        .issuedAt(now.minusSeconds(600))
                        .expiresAt(now.minusSeconds(300))
                        .subject(admin.getId().toString())
                        .claim("role", "ADMIN")
                        .build()
        )).getTokenValue();

        mockMvc.perform(get("/api/v1/admin/auth/me").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rotatesRefreshTokens() throws Exception {
        Cookie original = loginAndReadRefreshCookie();

        MvcResult refreshResult = mockMvc.perform(post("/api/v1/admin/auth/refresh")
                        .with(csrf())
                        .cookie(original))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        Cookie rotated = refreshResult.getResponse().getCookie(RefreshTokenCookieService.COOKIE_NAME);
        assertThat(rotated).isNotNull();
        assertThat(rotated.getValue()).isNotEqualTo(original.getValue());

        AdminRefreshTokenEntity originalStored = refreshTokenRepository
                .findByTokenHash(tokenHasher.hash(original.getValue()))
                .orElseThrow();
        AdminRefreshTokenEntity rotatedStored = refreshTokenRepository
                .findByTokenHash(tokenHasher.hash(rotated.getValue()))
                .orElseThrow();
        assertThat(originalStored.isRevoked()).isTrue();
        assertThat(rotatedStored.isRevoked()).isFalse();
    }

    @Test
    void rejectsReuseOfARotatedRefreshToken() throws Exception {
        Cookie original = loginAndReadRefreshCookie();
        mockMvc.perform(post("/api/v1/admin/auth/refresh").with(csrf()).cookie(original))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/admin/auth/refresh").with(csrf()).cookie(original))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("The session could not be refreshed."));
    }

    @Test
    void logoutRevokesTheRefreshToken() throws Exception {
        Cookie refreshCookie = loginAndReadRefreshCookie();

        mockMvc.perform(post("/api/v1/admin/auth/logout").with(csrf()).cookie(refreshCookie))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge(RefreshTokenCookieService.COOKIE_NAME, 0));

        assertThat(refreshTokenRepository.findByTokenHash(tokenHasher.hash(refreshCookie.getValue()))
                .orElseThrow()
                .isRevoked()).isTrue();

        mockMvc.perform(post("/api/v1/admin/auth/refresh").with(csrf()).cookie(refreshCookie))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsUnauthenticatedAdminAccess() throws Exception {
        mockMvc.perform(get("/api/v1/admin/auth/me"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/applications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsAuthenticatedAdminAccess() throws Exception {
        String accessToken = loginAndReadAccessToken();

        mockMvc.perform(get("/api/v1/admin/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Portal Admin"));
    }

    @Test
    void rejectsRefreshWithoutCsrf() throws Exception {
        Cookie refreshCookie = loginAndReadRefreshCookie();

        mockMvc.perform(post("/api/v1/admin/auth/refresh").cookie(refreshCookie))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsLogoutWithoutCsrf() throws Exception {
        Cookie refreshCookie = loginAndReadRefreshCookie();

        mockMvc.perform(post("/api/v1/admin/auth/logout").cookie(refreshCookie))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsUnknownCorsOrigins() throws Exception {
        mockMvc.perform(options("/api/v1/admin/auth/login")
                        .header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void allowsCredentialedCorsForTheLocalFrontend() throws Exception {
        mockMvc.perform(options("/api/v1/admin/auth/login")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type,x-xsrf-token"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder loginRequest(
            String email,
            String password
    ) throws Exception {
        return post("/api/v1/admin/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginPayload(email, password)));
    }

    private String loginAndReadAccessToken() throws Exception {
        MvcResult result = mockMvc.perform(loginRequest(ADMIN_EMAIL, ADMIN_PASSWORD))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("accessToken").asText();
    }

    private Cookie loginAndReadRefreshCookie() throws Exception {
        MvcResult result = mockMvc.perform(loginRequest(ADMIN_EMAIL, ADMIN_PASSWORD))
                .andExpect(status().isOk())
                .andReturn();
        return result.getResponse().getCookie(RefreshTokenCookieService.COOKIE_NAME);
    }

    private record LoginPayload(String email, String password) {
    }
}
