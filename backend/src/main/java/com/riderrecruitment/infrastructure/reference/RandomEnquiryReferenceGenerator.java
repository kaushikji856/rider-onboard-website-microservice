package com.riderrecruitment.infrastructure.reference;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class RandomEnquiryReferenceGenerator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;
    private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final int TOKEN_LENGTH = 8;

    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public RandomEnquiryReferenceGenerator(Clock clock) {
        this.clock = clock;
    }

    public String nextReference() {
        StringBuilder token = new StringBuilder(TOKEN_LENGTH);
        for (int index = 0; index < TOKEN_LENGTH; index++) {
            token.append(ALPHABET[random.nextInt(ALPHABET.length)]);
        }
        return "ENQ-" + LocalDate.now(clock).format(DATE_FORMAT) + "-" + token;
    }
}
