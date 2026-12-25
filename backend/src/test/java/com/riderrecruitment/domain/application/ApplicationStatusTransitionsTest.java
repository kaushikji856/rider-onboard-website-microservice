package com.riderrecruitment.domain.application;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationStatusTransitionsTest {

    @Test
    void allowsTheRecruitmentWorkflowAndBlocksTerminalChanges() {
        assertThat(ApplicationStatusTransitions.isAllowed(ApplicationStatus.SUBMITTED, ApplicationStatus.UNDER_REVIEW)).isTrue();
        assertThat(ApplicationStatusTransitions.isAllowed(ApplicationStatus.SUBMITTED, ApplicationStatus.REJECTED)).isTrue();
        assertThat(ApplicationStatusTransitions.isAllowed(ApplicationStatus.SUBMITTED, ApplicationStatus.APPROVED)).isFalse();
        assertThat(ApplicationStatusTransitions.isAllowed(ApplicationStatus.UNDER_REVIEW, ApplicationStatus.SHORTLISTED)).isTrue();
        assertThat(ApplicationStatusTransitions.isAllowed(ApplicationStatus.SHORTLISTED, ApplicationStatus.APPROVED)).isTrue();
        assertThat(ApplicationStatusTransitions.isAllowed(ApplicationStatus.APPROVED, ApplicationStatus.REJECTED)).isFalse();
        assertThat(ApplicationStatusTransitions.isAllowed(ApplicationStatus.REJECTED, ApplicationStatus.UNDER_REVIEW)).isFalse();
        assertThat(ApplicationStatusTransitions.allowedNext(ApplicationStatus.APPROVED)).isEmpty();
    }
}
