package com.riderrecruitment.infrastructure.mail;

import com.riderrecruitment.application.notification.EmailMessage;
import com.riderrecruitment.application.notification.EmailSender;
import com.riderrecruitment.application.notification.PermanentEmailException;
import com.riderrecruitment.application.notification.TemporaryEmailException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@ConditionalOnProperty(name = "app.mail.transport", havingValue = "mock")
public class MockEmailSender implements EmailSender {

    private final List<EmailMessage> sent = new CopyOnWriteArrayList<>();
    private volatile int remainingTemporaryFailures;
    private volatile boolean permanentFailure;

    @Override
    public void send(EmailMessage message) {
        if (permanentFailure) {
            throw new PermanentEmailException("The recipient address was rejected.");
        }
        if (remainingTemporaryFailures > 0) {
            remainingTemporaryFailures--;
            throw new TemporaryEmailException("Temporary SMTP failure.");
        }
        sent.add(message);
    }

    public List<EmailMessage> sentMessages() {
        return new ArrayList<>(sent);
    }

    public void reset() {
        sent.clear();
        remainingTemporaryFailures = 0;
        permanentFailure = false;
    }

    public void failTemporarily(int times) {
        this.remainingTemporaryFailures = times;
        this.permanentFailure = false;
    }

    public void failPermanently() {
        this.permanentFailure = true;
        this.remainingTemporaryFailures = 0;
    }
}
