package com.riderrecruitment.security;

import com.riderrecruitment.domain.admin.AdminRole;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityProperties securityProperties;
    private final Clock clock;

    public AdminBootstrap(
            AdminUserRepository adminUserRepository,
            PasswordEncoder passwordEncoder,
            SecurityProperties securityProperties,
            Clock clock
    ) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityProperties = securityProperties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (adminUserRepository.count() > 0) {
            log.info("Admin account already exists. Bootstrap credentials were not applied.");
            return;
        }

        String email = trim(securityProperties.getBootstrapEmail());
        String password = securityProperties.getBootstrapPassword();
        String name = trim(securityProperties.getBootstrapName());
        boolean anyPresent = !email.isEmpty() || (password != null && !password.isBlank()) || !name.isEmpty();
        boolean allPresent = !email.isEmpty() && password != null && !password.isBlank() && !name.isEmpty();

        if (!anyPresent) {
            log.warn("No admin account exists and bootstrap environment variables are not set.");
            return;
        }
        if (!allPresent) {
            throw new IllegalStateException("Admin bootstrap configuration is incomplete.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalStateException("Admin bootstrap email is invalid.");
        }
        if (!AdminPasswordPolicy.isAcceptable(password)) {
            throw new IllegalStateException("Admin bootstrap password does not meet the password policy.");
        }

        Instant now = clock.instant();
        adminUserRepository.save(new AdminUserEntity(
                UUID.randomUUID(),
                name,
                email.toLowerCase(Locale.ROOT),
                passwordEncoder.encode(password),
                AdminRole.ADMIN,
                true,
                now,
                now
        ));
        log.info("Initial admin account created.");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
