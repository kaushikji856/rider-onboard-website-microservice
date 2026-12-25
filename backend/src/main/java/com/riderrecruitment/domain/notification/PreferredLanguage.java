package com.riderrecruitment.domain.notification;

import java.util.Locale;

public final class PreferredLanguage {

    private PreferredLanguage() {
    }

    public static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if ("en".equals(normalized) || "ar".equals(normalized)) {
            return normalized;
        }
        return null;
    }

    public static String renderingLanguage(String stored) {
        String normalized = normalize(stored);
        return normalized == null ? "bilingual" : normalized;
    }
}
