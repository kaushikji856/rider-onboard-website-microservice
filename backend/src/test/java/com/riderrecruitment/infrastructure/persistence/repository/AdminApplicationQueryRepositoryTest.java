package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.DrivingLicenceAvailability;
import com.riderrecruitment.domain.application.VehicleType;
import com.riderrecruitment.domain.application.WorkArrangement;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicantEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AdminApplicationQueryRepositoryTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private AdminApplicationQueryRepository queryRepository;

    @Autowired
    private ApplicantRepository applicantRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ApplicationStatusHistoryRepository statusHistoryRepository;

    @Autowired
    private ApplicationNoteRepository noteRepository;

    @Autowired
    private NotificationOutboxRepository notificationOutboxRepository;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
        notificationOutboxRepository.deleteAll();
        documentRepository.deleteAll();
        statusHistoryRepository.deleteAll();
        applicationRepository.deleteAll();
        applicantRepository.deleteAll();

        save("RR-AGG-0001", ApplicationStatus.SUBMITTED);
        save("RR-AGG-0002", ApplicationStatus.SUBMITTED);
        save("RR-AGG-0003", ApplicationStatus.APPROVED);
    }

    @Test
    void aggregatesApplicationCountsFromTheDatabase() {
        Map<ApplicationStatus, Long> counts = queryRepository.countByStatus();

        assertThat(queryRepository.countAll()).isEqualTo(3);
        assertThat(counts.get(ApplicationStatus.SUBMITTED)).isEqualTo(2);
        assertThat(counts.get(ApplicationStatus.APPROVED)).isEqualTo(1);
        assertThat(counts.get(ApplicationStatus.UNDER_REVIEW)).isZero();
        assertThat(counts.get(ApplicationStatus.SHORTLISTED)).isZero();
        assertThat(counts.get(ApplicationStatus.REJECTED)).isZero();
    }

    private void save(String reference, ApplicationStatus status) {
        Instant now = Instant.parse("2026-04-01T00:00:00Z");
        ApplicantEntity applicant = applicantRepository.save(new ApplicantEntity(
                UUID.randomUUID(),
                "Test Applicant",
                LocalDate.of(1990, 1, 1),
                "Emirati",
                "509999999",
                reference.toLowerCase() + "@example.com",
                "United Arab Emirates",
                "Dubai",
                "Test Street",
                now
        ));
        applicationRepository.save(new ApplicationEntity(
                UUID.randomUUID(),
                reference,
                applicant,
                false,
                null,
                WorkArrangement.PART_TIME,
                VehicleType.BICYCLE,
                DrivingLicenceAvailability.NOT_APPLICABLE,
                status,
                now,
                now
        ));
    }
}
