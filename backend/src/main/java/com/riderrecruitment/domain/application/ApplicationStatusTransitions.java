package com.riderrecruitment.domain.application;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class ApplicationStatusTransitions {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED = new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED.put(ApplicationStatus.SUBMITTED, EnumSet.of(
                ApplicationStatus.UNDER_REVIEW,
                ApplicationStatus.REJECTED
        ));
        ALLOWED.put(ApplicationStatus.UNDER_REVIEW, EnumSet.of(
                ApplicationStatus.SHORTLISTED,
                ApplicationStatus.APPROVED,
                ApplicationStatus.REJECTED
        ));
        ALLOWED.put(ApplicationStatus.SHORTLISTED, EnumSet.of(
                ApplicationStatus.APPROVED,
                ApplicationStatus.REJECTED
        ));
        ALLOWED.put(ApplicationStatus.APPROVED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED.put(ApplicationStatus.REJECTED, EnumSet.noneOf(ApplicationStatus.class));
    }

    private ApplicationStatusTransitions() {
    }

    public static boolean isAllowed(ApplicationStatus current, ApplicationStatus next) {
        return current != null && next != null && ALLOWED.getOrDefault(current, Set.of()).contains(next);
    }

    public static Set<ApplicationStatus> allowedNext(ApplicationStatus current) {
        return Set.copyOf(ALLOWED.getOrDefault(current, Set.of()));
    }
}
