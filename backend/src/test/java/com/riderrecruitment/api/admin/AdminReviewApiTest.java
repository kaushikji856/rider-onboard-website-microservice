package com.riderrecruitment.api.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.domain.admin.AdminRole;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.DrivingLicenceAvailability;
import com.riderrecruitment.domain.application.VehicleType;
import com.riderrecruitment.domain.application.WorkArrangement;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicantEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationStatusHistoryEntity;
import com.riderrecruitment.infrastructure.persistence.entity.DocumentEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminRefreshTokenRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicantRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationNoteRepository;
import com.riderrecruitment.infrastructure.persistence.repository.NotificationOutboxRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationStatusHistoryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
import com.riderrecruitment.support.TestDocuments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminReviewApiTest extends AbstractPostgresIntegrationTest {

    private static final String ADMIN_EMAIL = "review.admin@example.com";
    private static final String SECOND_ADMIN_EMAIL = "review.second@example.com";
    private static final String ADMIN_PASSWORD = "AdminPass1234";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private AdminRefreshTokenRepository refreshTokenRepository;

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

    @Autowired
    private PasswordEncoder passwordEncoder;

    private AdminUserEntity admin;
    private ApplicationEntity submittedApplication;
    private ApplicationEntity otherApplication;
    private DocumentEntity submittedDocument;
    private DocumentEntity otherDocument;
    private byte[] submittedDocumentBytes;

    @BeforeEach
    void setUp() throws Exception {
        noteRepository.deleteAll();
        notificationOutboxRepository.deleteAll();
        documentRepository.deleteAll();
        statusHistoryRepository.deleteAll();
        applicationRepository.deleteAll();
        applicantRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        adminUserRepository.deleteAll();

        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        admin = adminUserRepository.save(new AdminUserEntity(
                UUID.randomUUID(),
                "Review Admin",
                ADMIN_EMAIL,
                passwordEncoder.encode(ADMIN_PASSWORD),
                AdminRole.ADMIN,
                true,
                created,
                created
        ));
        adminUserRepository.save(new AdminUserEntity(
                UUID.randomUUID(),
                "Second Admin",
                SECOND_ADMIN_EMAIL,
                passwordEncoder.encode(ADMIN_PASSWORD),
                AdminRole.ADMIN,
                true,
                created,
                created
        ));

        submittedApplication = saveApplication(
                "RR-20260401-REVW1111",
                "Amina Rahman",
                "501111111",
                "amina.review@example.com",
                ApplicationStatus.SUBMITTED
        );
        otherApplication = saveApplication(
                "RR-20260402-REVW2222",
                "Omar Haddad",
                "502222222",
                "omar.review@example.com",
                ApplicationStatus.SUBMITTED
        );

        submittedDocumentBytes = TestDocuments.pdfBytes();
        submittedDocument = storeDocument(submittedApplication, "cv.pdf", "stored-cv.pdf", submittedDocumentBytes);
        otherDocument = storeDocument(otherApplication, "other.pdf", "stored-other.pdf", TestDocuments.pdfBytes());
        statusHistoryRepository.save(new ApplicationStatusHistoryEntity(
                UUID.randomUUID(),
                submittedApplication,
                null,
                ApplicationStatus.SUBMITTED,
                Instant.parse("2026-04-01T10:00:00Z")
        ));
    }

    @Test
    void changesStatusRecordsHistoryAndAdminIdentity() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/applications/" + submittedApplication.getId() + "/status")
                        .with(csrf())
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\",\"version\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationStatus").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.allowedTransitions").isArray());

        ApplicationEntity persisted = applicationRepository.findById(submittedApplication.getId()).orElseThrow();
        assertThat(persisted.getApplicationStatus()).isEqualTo(ApplicationStatus.UNDER_REVIEW);
        assertThat(persisted.getUpdatedAt()).isAfter(persisted.getCreatedAt());

        mockMvc.perform(get("/api/v1/admin/applications/" + submittedApplication.getId() + "/history")
                        .header("Authorization", bearer(ADMIN_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1].previousStatus").value("SUBMITTED"))
                .andExpect(jsonPath("$[1].newStatus").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$[1].changedByName").value("Review Admin"))
                .andExpect(jsonPath("$[1].changedByEmail").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$[1].changedAt").isNotEmpty());

        ApplicationStatusHistoryEntity latest = statusHistoryRepository
                .findByApplication_IdOrderByChangedAtAsc(submittedApplication.getId())
                .getLast();
        assertThat(latest.getChangedByAdmin().getId()).isEqualTo(admin.getId());
        assertThat(latest.getPreviousStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(latest.getNewStatus()).isEqualTo(ApplicationStatus.UNDER_REVIEW);
    }

    @Test
    void rejectsInvalidStatusTransitions() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/applications/" + submittedApplication.getId() + "/status")
                        .with(csrf())
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"version\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This status change is not allowed."));

        ApplicationEntity persisted = applicationRepository.findById(submittedApplication.getId()).orElseThrow();
        assertThat(persisted.getApplicationStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(persisted.getVersion()).isZero();
    }

    @Test
    void rejectsUnauthorizedStatusChanges() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/applications/" + submittedApplication.getId() + "/status")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\",\"version\":0}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/applications/" + submittedApplication.getId() + "/history"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsStaleConcurrentStatusUpdates() throws Exception {
        mockMvc.perform(patch("/api/v1/admin/applications/" + submittedApplication.getId() + "/status")
                        .with(csrf())
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\",\"version\":0}"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/admin/applications/" + submittedApplication.getId() + "/status")
                        .with(csrf())
                        .header("Authorization", bearer(SECOND_ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\",\"version\":0}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "The application was updated by another administrator. Reload and try again."
                ));

        ApplicationEntity persisted = applicationRepository.findById(submittedApplication.getId()).orElseThrow();
        assertThat(persisted.getApplicationStatus()).isEqualTo(ApplicationStatus.UNDER_REVIEW);
    }

    @Test
    void managesNotesAndRejectsUnauthorizedAccess() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/admin/applications/" + submittedApplication.getId() + "/notes")
                        .with(csrf())
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"Called the applicant to confirm documents.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.note").value("Called the applicant to confirm documents."))
                .andExpect(jsonPath("$.adminName").value("Review Admin"))
                .andExpect(jsonPath("$.ownedByCurrentAdmin").value(true))
                .andReturn();
        String noteId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/admin/applications/" + submittedApplication.getId() + "/notes")
                        .header("Authorization", bearer(ADMIN_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(patch("/api/v1/admin/applications/" + submittedApplication.getId() + "/notes/" + noteId)
                        .with(csrf())
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"Documents confirmed.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value("Documents confirmed."));

        mockMvc.perform(patch("/api/v1/admin/applications/" + submittedApplication.getId() + "/notes/" + noteId)
                        .with(csrf())
                        .header("Authorization", bearer(SECOND_ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"Attempted overwrite.\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/applications/" + submittedApplication.getId() + "/notes"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/admin/applications/" + submittedApplication.getId() + "/notes")
                        .with(csrf())
                        .header("Authorization", bearer(ADMIN_EMAIL))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/v1/admin/applications/" + submittedApplication.getId() + "/notes/" + noteId)
                        .with(csrf())
                        .header("Authorization", bearer(ADMIN_EMAIL)))
                .andExpect(status().isNoContent());

        assertThat(noteRepository.findByApplication_IdOrderByCreatedAtAsc(submittedApplication.getId())).isEmpty();
    }

    @Test
    void downloadsOwnedDocumentsAndRejectsCrossApplicationAccess() throws Exception {
        MvcResult download = mockMvc.perform(get("/api/v1/admin/applications/"
                        + submittedApplication.getId()
                        + "/documents/"
                        + submittedDocument.getId()
                        + "/download")
                        .header("Authorization", bearer(ADMIN_EMAIL)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("cv.pdf")))
                .andExpect(content().bytes(submittedDocumentBytes))
                .andReturn();
        assertThat(download.getResponse().getHeader("Content-Disposition")).doesNotContain("stored-cv.pdf");
        assertThat(download.getResponse().getContentAsString()).doesNotContain("rider-recruitment-test-docs");

        mockMvc.perform(get("/api/v1/admin/applications/"
                        + submittedApplication.getId()
                        + "/documents/"
                        + otherDocument.getId()
                        + "/download")
                        .header("Authorization", bearer(ADMIN_EMAIL)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("The document was not found."));

        mockMvc.perform(get("/api/v1/admin/applications/"
                        + submittedApplication.getId()
                        + "/documents/"
                        + submittedDocument.getId()
                        + "/download"))
                .andExpect(status().isUnauthorized());
    }

    private String bearer(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/admin/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginPayload(email, ADMIN_PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return "Bearer " + body.get("accessToken").asText();
    }

    private ApplicationEntity saveApplication(
            String reference,
            String fullName,
            String mobile,
            String email,
            ApplicationStatus status
    ) {
        Instant createdAt = Instant.parse("2026-04-01T10:00:00Z");
        ApplicantEntity applicant = applicantRepository.save(new ApplicantEntity(
                UUID.randomUUID(),
                fullName,
                LocalDate.of(1994, 5, 12),
                "Emirati",
                mobile,
                email,
                "United Arab Emirates",
                "Dubai",
                "Marina Walk",
                createdAt
        ));
        return applicationRepository.save(new ApplicationEntity(
                UUID.randomUUID(),
                reference,
                applicant,
                true,
                new BigDecimal("2.5"),
                WorkArrangement.FULL_TIME,
                VehicleType.SCOOTER,
                DrivingLicenceAvailability.YES,
                status,
                createdAt,
                createdAt
        ));
    }

    private DocumentEntity storeDocument(
            ApplicationEntity application,
            String originalFilename,
            String storedFilename,
            byte[] content
    ) throws Exception {
        Path directory = Path.of(System.getProperty("java.io.tmpdir"), "rider-recruitment-test-docs", application.getId().toString());
        Files.createDirectories(directory);
        Files.write(directory.resolve(storedFilename), content);
        return documentRepository.save(new DocumentEntity(
                UUID.randomUUID(),
                application,
                originalFilename,
                storedFilename,
                "pdf",
                "application/pdf",
                content.length,
                application.getId() + "/" + storedFilename,
                Instant.parse("2026-04-01T10:05:00Z")
        ));
    }

    private record LoginPayload(String email, String password) {
    }
}
