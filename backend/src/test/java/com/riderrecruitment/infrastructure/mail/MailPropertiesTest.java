package com.riderrecruitment.infrastructure.mail;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MailPropertiesTest {

    @Test
    void acceptsCompleteSmtpConfiguration() {
        MailProperties properties = validSmtp();
        assertThatCode(properties::validateSmtpConfiguration).doesNotThrowAnyException();
    }

    @Test
    void rejectsMissingSmtpCredentialsWithoutRevealingSecrets() {
        MailProperties properties = validSmtp();
        properties.setPassword("");
        assertThatThrownBy(properties::validateSmtpConfiguration)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("SMTP credentials must be configured.")
                .hasMessageNotContaining("secret-password");
    }

    @Test
    void skipsSmtpValidationForMockTransport() {
        MailProperties properties = new MailProperties();
        properties.setEnabled(true);
        properties.setTransport("mock");
        assertThatCode(properties::validateSmtpConfiguration).doesNotThrowAnyException();
    }

    private MailProperties validSmtp() {
        MailProperties properties = new MailProperties();
        properties.setEnabled(true);
        properties.setTransport("smtp");
        properties.setHost("smtp.gmail.com");
        properties.setPort(587);
        properties.setUsername("recruitment@example.com");
        properties.setPassword("secret-password");
        properties.setFrom("noreply@example.com");
        return properties;
    }
}
