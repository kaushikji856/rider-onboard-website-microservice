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
import com.riderrecruitment.infrastructure.persistence.entity.DocumentEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminRefreshTokenRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicantRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationNoteRepository;
import com.riderrecruitment.infrastructure.persistence.repository.NotificationOutboxRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationStatusHistoryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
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
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminDashboardApiTest extends AbstractPostgresIntegrationTest {

    private static final String ADMIN_EMAIL = "dashboard.admin@example.com";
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

    private ApplicationEntity submittedApplication;

    @BeforeEach
    void setUp() {
        noteRepository.deleteAll();
        notificationOutboxRepository.deleteAll();
        documentRepository.deleteAll();
        statusHistoryRepository.deleteAll();
        applicationRepository.deleteAll();
        applicantRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        adminUserRepository.deleteAll();

        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        adminUserRepository.save(new AdminUserEntity(
                UUID.randomUUID(),
                "Portal Admin",
                ADMIN_EMAIL,
                passwordEncoder.encode(ADMIN_PASSWORD),
                AdminRole.ADMIN,
                true,
                created,
                created
        ));

        submittedApplication = saveApplication(
                "RR-20260301-AAAA1111",
                "Amina Rahman",
                "501111111",
                "Emirati",
                "Dubai",
                "amina.rahman@example.com",
                ApplicationStatus.SUBMITTED,
                Instant.parse("2026-03-01T10:00:00Z")
        );
        saveApplication(
                "RR-20260302-BBBB2222",
                "Omar Haddad",
                "502222222",
                "Jordanian",
                "Abu Dhabi",
                "omar.haddad@example.com",
                ApplicationStatus.UNDER_REVIEW,
                Instant.parse("2026-03-02T10:00:00Z")
        );
        saveApplication(
                "RR-20260303-CCCC3333",
                "Lina Nasser",
                "503333333",
                "Egyptian",
                "Sharjah",
                "lina.nasser@example.com",
                ApplicationStatus.SHORTLISTED,
                Instant.parse("2026-03-03T10:00:00Z")
        );
        saveApplication(
                "RR-20260304-DDDD4444",
                "Yousef Karim",
                "504444444",
                "Emirati",
                "Dubai",
                "yousef.karim@example.com",
                ApplicationStatus.APPROVED,
                Instant.parse("2026-03-04T10:00:00Z")
        );
        saveApplication(
                "RR-20260305-EEEE5555",
                "Maya Saleh",
                "505555555",
                "Lebanese",
                "Ajman",
                "maya.saleh@example.com",
                ApplicationStatus.REJECTED,
                Instant.parse("2026-03-05T10:00:00Z")
        );

        documentRepository.save(new DocumentEntity(
                UUID.randomUUID(),
                submittedApplication,
                "cv.pdf",
                "stored-cv.pdf",
                "pdf",
                "application/pdf",
                2048,
                "private/storage/key-should-not-leak",
                Instant.parse("2026-03-01T10:05:00Z")
        ));
    }

    @Test
    void dashboardSummaryRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard/summary"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/applications"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/applications/" + submittedApplication.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void dashboardSummaryReturnsDatabaseAggregates() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard/summary").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(5))
                .andExpect(jsonPath("$.newApplications").value(1))
                .andExpect(jsonPath("$.underReview").value(1))
                .andExpect(jsonPath("$.shortlisted").value(1))
                .andExpect(jsonPath("$.approved").value(1))
                .andExpect(jsonPath("$.rejected").value(1));
    }

    @Test
    void listsApplicationsWithPagination() throws Exception {
        mockMvc.perform(get("/api/v1/admin/applications")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "createdAt,desc")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].applicationReference").value("RR-20260305-EEEE5555"))
                .andExpect(jsonPath("$.content[0].applicantName").value("Maya Saleh"));
    }

    @Test
    void searchesAndFiltersApplications() throws Exception {
        mockMvc.perform(get("/api/v1/admin/applications")
                        .param("search", "Dubai")
                        .param("status", "SUBMITTED")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-01")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].applicantName").value("Amina Rahman"))
                .andExpect(jsonPath("$.content[0].city").value("Dubai"));
    }

    @Test
    void returnsApplicationDetailsWithoutStoragePaths() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/admin/applications/" + submittedApplication.getId())
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationReference").value("RR-20260301-AAAA1111"))
                .andExpect(jsonPath("$.applicant.fullName").value("Amina Rahman"))
                .andExpect(jsonPath("$.documents[0].originalFilename").value("cv.pdf"))
                .andExpect(jsonPath("$.documents[0].storageKey").doesNotExist())
                .andExpect(jsonPath("$.documents[0].storedFilename").doesNotExist())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertThat(body).doesNotContain("private/storage/key-should-not-leak");
        assertThat(body).doesNotContain("stored-cv.pdf");
        assertThat(body).doesNotContain("password");
    }

    @Test
    void rejectsUnknownApplication() throws Exception {
        mockMvc.perform(get("/api/v1/admin/applications/" + UUID.randomUUID())
                        .header("Authorization", bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Application was not found."));
    }

    private String bearer() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/admin/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginPayload(ADMIN_EMAIL, ADMIN_PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return "Bearer " + body.get("accessToken").asText();
    }

    private ApplicationEntity saveApplication(
            String reference,
            String fullName,
            String mobile,
            String nationality,
            String city,
            String email,
            ApplicationStatus status,
            Instant createdAt
    ) {
        ApplicantEntity applicant = applicantRepository.save(new ApplicantEntity(
                UUID.randomUUID(),
                fullName,
                LocalDate.of(1994, 5, 12),
                nationality,
                mobile,
                email,
                "United Arab Emirates",
                city,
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

    private record LoginPayload(String email, String password) {
    }
}
