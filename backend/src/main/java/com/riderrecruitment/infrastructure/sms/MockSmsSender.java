package com.riderrecruitment.infrastructure.sms;

import com.riderrecruitment.application.otp.SmsMessage;
import com.riderrecruitment.application.otp.SmsSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@ConditionalOnProperty(name = "app.sms.transport", havingValue = "mock")
public class MockSmsSender implements SmsSender {

    private final List<SmsMessage> sent = new CopyOnWriteArrayList<>();

    @Override
    public void send(SmsMessage message) {
        sent.add(message);
    }

    public List<SmsMessage> sentMessages() {
        return new ArrayList<>(sent);
    }

    public SmsMessage lastMessage() {
        if (sent.isEmpty()) {
            throw new IllegalStateException("No SMS messages have been sent.");
        }
        return sent.getLast();
    }

    public void reset() {
        sent.clear();
    }
}
