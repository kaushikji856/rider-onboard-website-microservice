package com.riderrecruitment.application.submission;

import com.riderrecruitment.application.document.DocumentContentValidator;
import com.riderrecruitment.application.document.ValidatedDocument;
import com.riderrecruitment.application.exception.DuplicateApplicationReferenceException;
import com.riderrecruitment.application.otp.MobileOtpService;
import com.riderrecruitment.application.reference.ApplicationReferenceGenerator;
import com.riderrecruitment.application.storage.DocumentStorage;
import com.riderrecruitment.application.storage.StoredDocument;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.storage.DocumentProperties;
import com.riderrecruitment.support.TestDocuments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationSubmissionServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private ApplicationPersistenceService persistenceService;
    @Mock
    private ApplicationReferenceGenerator referenceGenerator;
    @Mock
    private DocumentContentValidator documentContentValidator;
    @Mock
    private DocumentStorage documentStorage;
    @Mock
    private MobileOtpService mobileOtpService;

    private ApplicationSubmissionService submissionService;

    @BeforeEach
    void setUp() {
        submissionService = new ApplicationSubmissionService(
                applicationRepository,
                persistenceService,
                referenceGenerator,
                documentContentValidator,
                documentStorage,
                new DocumentProperties(),
                mobileOtpService,
                Clock.fixed(Instant.parse("2026-12-24T10:15:30Z"), ZoneOffset.UTC)
        );
    }

    @Test
    void retriesWhenTheGeneratedReferenceAlreadyExists() {
        when(documentContentValidator.validate(any(), anyString())).thenReturn(new ValidatedDocument(
                "resume",
                "cv.pdf",
                "pdf",
                "application/pdf",
                TestDocuments.pdfBytes()
        ));
        when(referenceGenerator.nextReference())
                .thenReturn("RR-20261224-EXISTING1")
                .thenReturn("RR-20261224-UNIQUE01");
        when(applicationRepository.existsByApplicationReference("RR-20261224-EXISTING1")).thenReturn(true);
        when(applicationRepository.existsByApplicationReference("RR-20261224-UNIQUE01")).thenReturn(false);
        when(documentStorage.store(anyString(), anyString(), any(), anyLong()))
                .thenReturn(new StoredDocument("app/stored.pdf", "stored.pdf", 1200));

        SubmittedApplication submitted = submissionService.submit(validCommand());

        assertThat(submitted.applicationReference()).isEqualTo("RR-20261224-UNIQUE01");
        verify(persistenceService).saveSubmission(any(), anyString(), any(), any(), any(), any());
    }

    @Test
    void failsWhenAUniqueReferenceCannotBeAllocated() {
        when(documentContentValidator.validate(any(), anyString())).thenReturn(new ValidatedDocument(
                "resume",
                "cv.pdf",
                "pdf",
                "application/pdf",
                TestDocuments.pdfBytes()
        ));
        when(referenceGenerator.nextReference()).thenReturn("RR-20261224-EXISTING1");
        when(applicationRepository.existsByApplicationReference("RR-20261224-EXISTING1")).thenReturn(true);

        assertThatThrownBy(() -> submissionService.submit(validCommand()))
                .isInstanceOf(DuplicateApplicationReferenceException.class);
        verify(persistenceService, never()).saveSubmission(any(), anyString(), any(), any(), any(), any());
    }

    private ApplicationSubmissionCommand validCommand() {
        return new ApplicationSubmissionCommand(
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
                null,
                null,
                null,
                "en",
                "verified-token"
        );
    }
}
