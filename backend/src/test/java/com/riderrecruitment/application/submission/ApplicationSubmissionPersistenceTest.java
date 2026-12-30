package com.riderrecruitment.application.submission;

import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.application.otp.MobileOtpService;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicantRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationStatusHistoryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
import com.riderrecruitment.infrastructure.sms.MockSmsSender;
import com.riderrecruitment.support.TestDocuments;
import com.riderrecruitment.support.TestMobileOtp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ApplicationSubmissionPersistenceTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private ApplicationSubmissionService submissionService;

    @Autowired
    private ApplicantRepository applicantRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ApplicationStatusHistoryRepository statusHistoryRepository;

    @Autowired
    private MobileOtpService mobileOtpService;

    @Autowired
    private MockSmsSender mockSmsSender;

    @Test
    void savesApplicantApplicationDocumentsAndHistoryTransactionally() {
        long applicantsBefore = applicantRepository.count();
        long applicationsBefore = applicationRepository.count();

        String verificationToken = TestMobileOtp.verifiedToken(
                mobileOtpService,
                mockSmsSender,
                "+971",
                "501234567"
        );

        SubmittedApplication submitted = submissionService.submit(new ApplicationSubmissionCommand(
                "Amina Rahman",
                LocalDate.of(1994, 5, 12),
                "Emirati",
                "+971",
                "501234567",
                "amina.rahman@example.com",
                "United Arab Emirates",
                "Dubai",
                "Marina Walk",
                "yes",
                "2.5",
                "full-time",
                "scooter",
                "yes",
                true,
                TestDocuments.pdf("resume", "cv.pdf"),
                TestDocuments.png("profilePhoto", "profile.png"),
                TestDocuments.xls("drivingLicenceDocument", "licence.xls"),
                null,
                "ar",
                verificationToken
        ));

        ApplicationEntity application = applicationRepository
                .findByApplicationReference(submitted.applicationReference())
                .orElseThrow();

        assertThat(submitted.applicationStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(applicantRepository.count()).isEqualTo(applicantsBefore + 1);
        assertThat(applicationRepository.count()).isEqualTo(applicationsBefore + 1);
        assertThat(application.getApplicant().getEmail()).isEqualTo("amina.rahman@example.com");
        assertThat(documentRepository.findByApplication_Id(application.getId())).hasSize(3);
        assertThat(statusHistoryRepository.findByApplication_IdOrderByChangedAtAsc(application.getId()))
                .hasSize(1);
    }
}
