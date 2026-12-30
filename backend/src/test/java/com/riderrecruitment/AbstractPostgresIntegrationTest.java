package com.riderrecruitment;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

public abstract class AbstractPostgresIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("rider_recruitment")
            .withUsername("rider_admin")
            .withPassword("test-password");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void registerDatasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add(
                "app.storage.local-directory",
                () -> System.getProperty("java.io.tmpdir") + "/rider-recruitment-test-docs"
        );
        registry.add("app.security.jwt-secret", () -> "test-jwt-secret-key-32bytes-min!");
        registry.add("app.security.bootstrap-email", () -> "");
        registry.add("app.security.bootstrap-password", () -> "");
        registry.add("app.security.bootstrap-name", () -> "");
        registry.add("app.mail.enabled", () -> "true");
        registry.add("app.mail.transport", () -> "mock");
        registry.add("app.mail.from", () -> "noreply@riderrecruitment.test");
        registry.add("app.mail.from-name", () -> "Rider Recruitment");
        registry.add("app.notifications.scheduler-enabled", () -> "false");
        registry.add("app.sms.enabled", () -> "true");
        registry.add("app.sms.transport", () -> "mock");
        registry.add("app.sms.resend-cooldown", () -> "0s");
        registry.add("app.sms.max-sends-per-hour", () -> "1000");
    }
}
