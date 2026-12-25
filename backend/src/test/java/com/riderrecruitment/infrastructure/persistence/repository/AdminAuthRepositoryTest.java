package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.domain.admin.AdminRole;
import com.riderrecruitment.infrastructure.persistence.entity.AdminRefreshTokenEntity;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AdminAuthRepositoryTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private AdminRefreshTokenRepository refreshTokenRepository;

    @Test
    void persistsHashedAdminCredentialsAndRefreshTokens() {
        Instant now = Instant.parse("2026-01-02T00:00:00Z");
        AdminUserEntity admin = adminUserRepository.save(new AdminUserEntity(
                UUID.randomUUID(),
                "Portal Admin",
                "persist.admin@example.com",
                "$2a$12$abcdefghijklmnopqrstuuJ8kYqKqKqKqKqKqKqKqKqKqKqKqKqKq",
                AdminRole.ADMIN,
                true,
                now,
                now
        ));

        AdminRefreshTokenEntity token = refreshTokenRepository.save(new AdminRefreshTokenEntity(
                UUID.randomUUID(),
                admin,
                "a".repeat(64),
                now.plusSeconds(3600),
                false,
                now
        ));

        assertThat(adminUserRepository.findByEmailIgnoreCase("persist.admin@example.com")).isPresent();
        assertThat(refreshTokenRepository.findByTokenHash(token.getTokenHash())).isPresent();
        assertThat(admin.getPasswordHash()).startsWith("$2a$");
    }

    @Test
    void rejectsDuplicateAdminEmails() {
        Instant now = Instant.parse("2026-01-02T00:00:00Z");
        adminUserRepository.saveAndFlush(new AdminUserEntity(
                UUID.randomUUID(),
                "Portal Admin",
                "unique.admin@example.com",
                "$2a$12$abcdefghijklmnopqrstuuJ8kYqKqKqKqKqKqKqKqKqKqKqKqKqKq",
                AdminRole.ADMIN,
                true,
                now,
                now
        ));

        assertThatThrownBy(() -> adminUserRepository.saveAndFlush(new AdminUserEntity(
                UUID.randomUUID(),
                "Other Admin",
                "unique.admin@example.com",
                "$2a$12$abcdefghijklmnopqrstuuJ8kYqKqKqKqKqKqKqKqKqKqKqKqKqKq",
                AdminRole.ADMIN,
                true,
                now,
                now
        ))).isInstanceOf(DataIntegrityViolationException.class);
    }
}
