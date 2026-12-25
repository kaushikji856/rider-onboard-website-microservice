package com.riderrecruitment.security;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private final SecurityProperties securityProperties;
    private final Clock clock;
    private final Map<String, AttemptWindow> attempts = new ConcurrentHashMap<>();

    public LoginRateLimiter(SecurityProperties securityProperties, Clock clock) {
        this.securityProperties = securityProperties;
        this.clock = clock;
    }

    public boolean isBlocked(String key) {
        AttemptWindow window = attempts.get(key);
        if (window == null) {
            return false;
        }
        if (window.lockedUntil != null && clock.instant().isBefore(window.lockedUntil)) {
            return true;
        }
        if (window.lockedUntil != null && !clock.instant().isBefore(window.lockedUntil)) {
            attempts.remove(key);
        }
        return false;
    }

    public void recordFailure(String key) {
        Instant now = clock.instant();
        attempts.compute(key, (ignored, current) -> {
            AttemptWindow window = current == null ? new AttemptWindow() : current;
            if (window.windowStartedAt == null
                    || now.isAfter(window.windowStartedAt.plus(securityProperties.getLoginLockDuration()))) {
                window.windowStartedAt = now;
                window.failures = 0;
                window.lockedUntil = null;
            }
            window.failures += 1;
            if (window.failures >= securityProperties.getLoginMaxAttempts()) {
                window.lockedUntil = now.plus(securityProperties.getLoginLockDuration());
            }
            return window;
        });
    }

    public void reset(String key) {
        attempts.remove(key);
    }

    private static final class AttemptWindow {
        private Instant windowStartedAt;
        private Instant lockedUntil;
        private int failures;
    }
}
