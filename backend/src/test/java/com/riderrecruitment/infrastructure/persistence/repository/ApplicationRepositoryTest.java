package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.DrivingLicenceAvailability;
import com.riderrecruitment.domain.application.VehicleType;
import com.riderrecruitment.domain.application.WorkArrangement;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicantEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationStatusHistoryEntity;
import com.riderrecruitment.infrastructure.persistence.entity.DocumentEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ApplicationRepositoryTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private ApplicantRepository applicantRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ApplicationStatusHistoryRepository statusHistoryRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void persistsApplicantApplicationDocumentAndStatusHistory() {
        Instant now = Instant.parse("2026-12-24T10:15:30Z");
        ApplicantEntity applicant = applicantRepository.save(newApplicant(now));
        ApplicationEntity application = applicationRepository.save(newApplication(
                applicant,
                "RR-20261224-TESTREF1",
                now
        ));
        documentRepository.save(new DocumentEntity(
                UUID.randomUUID(),
                application,
                "cv.pdf",
                "stored.pdf",
                "pdf",
                "application/pdf",
                1200,
                application.getId() + "/stored.pdf",
                now
        ));
        statusHistoryRepository.save(new ApplicationStatusHistoryEntity(
                UUID.randomUUID(),
                application,
                null,
                ApplicationStatus.SUBMITTED,
                now
        ));

        assertThat(applicationRepository.findByApplicationReference("RR-20261224-TESTREF1")).isPresent();
        assertThat(documentRepository.findByApplication_Id(application.getId())).hasSize(1);
        assertThat(statusHistoryRepository.findByApplication_IdOrderByChangedAtAsc(application.getId()))
                .extracting(ApplicationStatusHistoryEntity::getNewStatus)
                .containsExactly(ApplicationStatus.SUBMITTED);
    }

    @Test
    void rejectsDuplicateApplicationReferences() {
        Instant now = Instant.parse("2026-12-24T10:15:30Z");
        ApplicantEntity firstApplicant = applicantRepository.save(newApplicant(now));
        applicationRepository.saveAndFlush(newApplication(firstApplicant, "RR-20261224-DUPLICATE", now));

        ApplicantEntity secondApplicant = applicantRepository.save(newApplicant(now));
        ApplicationEntity duplicate = newApplication(secondApplicant, "RR-20261224-DUPLICATE", now);

        assertThatThrownBy(() -> applicationRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void documentsTableDoesNotStoreFileBinaries() {
        List<String> columns = jdbcTemplate.queryForList(
                """
                        SELECT column_name
                        FROM information_schema.columns
                        WHERE table_name = 'documents'
                        """,
                String.class
        );

        assertThat(columns).contains(
                "original_filename",
                "stored_filename",
                "file_extension",
                "content_type",
                "file_size",
                "storage_key"
        );
        assertThat(columns).doesNotContain("content", "file_bytes", "binary_content", "data");
    }

    private ApplicantEntity newApplicant(Instant now) {
        return new ApplicantEntity(
                UUID.randomUUID(),
                "Amina Rahman",
                LocalDate.of(1994, 5, 12),
                "Emirati",
                "+971501234567",
                "amina.rahman@example.com",
                "United Arab Emirates",
                "Dubai",
                "Marina Walk",
                now
        );
    }

    private ApplicationEntity newApplication(ApplicantEntity applicant, String reference, Instant now) {
        return new ApplicationEntity(
                UUID.randomUUID(),
                reference,
                applicant,
                true,
                new BigDecimal("2.5"),
                WorkArrangement.FULL_TIME,
                VehicleType.SCOOTER,
                DrivingLicenceAvailability.YES,
                ApplicationStatus.SUBMITTED,
                now,
                now
        );
    }
}
