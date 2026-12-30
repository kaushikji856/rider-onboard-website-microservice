package com.riderrecruitment.infrastructure.sms;

import com.riderrecruitment.application.otp.SmsMessage;
import com.riderrecruitment.application.otp.SmsSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.sms.transport", havingValue = "log", matchIfMissing = true)
public class LoggingSmsSender implements SmsSender {

    private final SmsProperties smsProperties;

    public LoggingSmsSender(SmsProperties smsProperties) {
        this.smsProperties = smsProperties;
    }

    @Override
    public void send(SmsMessage message) {
        try {
            Path directory = Path.of(smsProperties.getLocalDirectory());
            Files.createDirectories(directory);
            Path file = directory.resolve(Instant.now().toEpochMilli() + "-" + UUID.randomUUID() + ".txt");
            Files.writeString(
                    file,
                    "to=" + message.to() + System.lineSeparator() + message.body() + System.lineSeparator(),
                    StandardCharsets.UTF_8
            );
        } catch (IOException exception) {
            throw new IllegalStateException("The mobile verification code could not be sent.", exception);
        }
    }
}
