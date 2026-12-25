package com.riderrecruitment.api.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.application.admin.AdminAnalyticsExportService;
import com.riderrecruitment.domain.admin.AdminRole;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.DrivingLicenceAvailability;
import com.riderrecruitment.domain.application.VehicleType;
import com.riderrecruitment.domain.application.WorkArrangement;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicantEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationStatusHistoryEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminRefreshTokenRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicantRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationNoteRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationStatusHistoryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
import com.riderrecruitment.infrastructure.persistence.repository.NotificationOutboxRepository;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;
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
class AdminAnalyticsApiTest extends AbstractPostgresIntegrationTest {

    private static final String ADMIN_EMAIL = "analytics.admin@example.com";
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

    private AdminUserEntity reviewer;
    private AdminUserEntity secondAdmin;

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
        reviewer = adminUserRepository.save(admin("Reviewer One", ADMIN_EMAIL, created));
        secondAdmin = adminUserRepository.save(admin("Reviewer Two", "second.admin@example.com", created));

        ApplicationEntity previous = saveApplication(
                "RR-20260210-PREV0001", ApplicationStatus.SUBMITTED, Instant.parse("2026-02-10T10:00:00Z")
        );
        history(previous, null, ApplicationStatus.SUBMITTED, Instant.parse("2026-02-10T10:00:00Z"), null);

        ApplicationEntity submitted = saveApplication(
                "RR-20260301-AAAA1111", ApplicationStatus.SUBMITTED, Instant.parse("2026-03-01T10:00:00Z")
        );
        history(submitted, null, ApplicationStatus.SUBMITTED, Instant.parse("2026-03-01T10:00:00Z"), null);

        ApplicationEntity reviewed = saveApplication(
                "RR-20260302-BBBB2222", ApplicationStatus.UNDER_REVIEW, Instant.parse("2026-03-02T10:00:00Z")
        );
        history(reviewed, null, ApplicationStatus.SUBMITTED, Instant.parse("2026-03-02T10:00:00Z"), null);
        history(reviewed, ApplicationStatus.SUBMITTED, ApplicationStatus.UNDER_REVIEW, Instant.parse("2026-03-02T12:00:00Z"), reviewer);

        ApplicationEntity shortlisted = saveApplication(
                "RR-20260303-CCCC3333", ApplicationStatus.SHORTLISTED, Instant.parse("2026-03-03T10:00:00Z")
        );
        history(shortlisted, null, ApplicationStatus.SUBMITTED, Instant.parse("2026-03-03T10:00:00Z"), null);
        history(shortlisted, ApplicationStatus.SUBMITTED, ApplicationStatus.UNDER_REVIEW, Instant.parse("2026-03-03T14:00:00Z"), reviewer);
        history(shortlisted, ApplicationStatus.UNDER_REVIEW, ApplicationStatus.SHORTLISTED, Instant.parse("2026-03-04T10:00:00Z"), reviewer);

        ApplicationEntity approved = saveApplication(
                "RR-20260304-DDDD4444", ApplicationStatus.APPROVED, Instant.parse("2026-03-04T10:00:00Z")
        );
        history(approved, null, ApplicationStatus.SUBMITTED, Instant.parse("2026-03-04T10:00:00Z"), null);
        history(approved, ApplicationStatus.SUBMITTED, ApplicationStatus.UNDER_REVIEW, Instant.parse("2026-03-04T12:00:00Z"), reviewer);
        history(approved, ApplicationStatus.UNDER_REVIEW, ApplicationStatus.SHORTLISTED, Instant.parse("2026-03-05T10:00:00Z"), reviewer);
        history(approved, ApplicationStatus.SHORTLISTED, ApplicationStatus.APPROVED, Instant.parse("2026-03-06T10:00:00Z"), reviewer);

        ApplicationEntity rejected = saveApplication(
                "RR-20260305-EEEE5555", ApplicationStatus.REJECTED, Instant.parse("2026-03-05T10:00:00Z")
        );
        history(rejected, null, ApplicationStatus.SUBMITTED, Instant.parse("2026-03-05T10:00:00Z"), null);
        history(rejected, ApplicationStatus.SUBMITTED, ApplicationStatus.UNDER_REVIEW, Instant.parse("2026-03-05T16:00:00Z"), secondAdmin);
        history(rejected, ApplicationStatus.UNDER_REVIEW, ApplicationStatus.REJECTED, Instant.parse("2026-03-07T10:00:00Z"), secondAdmin);
    }

    @Test
    void analyticsEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/admin/analytics/overview")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/analytics/export/excel")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/analytics/export/pdf")).andExpect(status().isUnauthorized());
    }

    @Test
    void overviewUsesDatabaseAggregatesAndPreviousPeriod() throws Exception {
        mockMvc.perform(get("/api/v1/admin/analytics/overview")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(6))
                .andExpect(jsonPath("$.submittedInPeriod").value(5))
                .andExpect(jsonPath("$.submitted").value(1))
                .andExpect(jsonPath("$.underReview").value(1))
                .andExpect(jsonPath("$.shortlisted").value(1))
                .andExpect(jsonPath("$.approved").value(1))
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.pending").value(3))
                .andExpect(jsonPath("$.submittedInPeriodComparison.previous").value(1))
                .andExpect(jsonPath("$.submittedInPeriodComparison.absoluteChange").value(4));
    }

    @Test
    void emptyDatabaseReturnsZeroMetrics() throws Exception {
        statusHistoryRepository.deleteAll();
        applicationRepository.deleteAll();
        applicantRepository.deleteAll();

        mockMvc.perform(get("/api/v1/admin/analytics/overview")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(0))
                .andExpect(jsonPath("$.submittedInPeriod").value(0))
                .andExpect(jsonPath("$.pending").value(0));
        mockMvc.perform(get("/api/v1/admin/analytics/funnel")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stages[0].reachedCount").value(0))
                .andExpect(jsonPath("$.rejectedCount").value(0));
    }

    @Test
    void trendsFunnelStatusAndProcessingUseHistory() throws Exception {
        String token = bearer();
        mockMvc.perform(get("/api/v1/admin/analytics/trends")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-05")
                        .param("granularity", "DAY")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current.length()").value(5))
                .andExpect(jsonPath("$.current[0].count").value(1))
                .andExpect(jsonPath("$.comparison.current").value(5));

        mockMvc.perform(get("/api/v1/admin/analytics/funnel")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stages[0].reachedCount").value(5))
                .andExpect(jsonPath("$.stages[1].reachedCount").value(4))
                .andExpect(jsonPath("$.stages[2].reachedCount").value(2))
                .andExpect(jsonPath("$.stages[3].reachedCount").value(1))
                .andExpect(jsonPath("$.rejectedCount").value(1));

        mockMvc.perform(get("/api/v1/admin/analytics/status")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStatusTotal").value(5))
                .andExpect(jsonPath("$.historicalTransitionTotal").value(13));

        mockMvc.perform(get("/api/v1/admin/analytics/processing")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.submissionToFirstReview.sampleSize").value(4))
                .andExpect(jsonPath("$.submissionToShortlist.sampleSize").value(2))
                .andExpect(jsonPath("$.submissionToDecision.sampleSize").value(2))
                .andExpect(jsonPath("$.submissionToDecision.averageHours").isNumber())
                .andExpect(jsonPath("$.submissionToDecision.medianHours").isNumber());
    }

    @Test
    void adminPerformanceIgnoresSystemEvents() throws Exception {
        mockMvc.perform(get("/api/v1/admin/analytics/admin-performance")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].adminName").value("Reviewer One"))
                .andExpect(jsonPath("$.content[0].applicationsReviewed").value(3))
                .andExpect(jsonPath("$.content[1].adminName").value("Reviewer Two"));
    }

    @Test
    void rejectsInvalidDateRangeAndGranularity() throws Exception {
        mockMvc.perform(get("/api/v1/admin/analytics/overview")
                        .param("from", "2026-03-31")
                        .param("to", "2026-03-01")
                        .header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The start date must be on or before the end date."));
        mockMvc.perform(get("/api/v1/admin/analytics/trends")
                        .param("granularity", "HOUR")
                        .header("Authorization", bearer()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exportsFollowFiltersAndOmitPersonalData() throws Exception {
        String token = bearer();
        MvcResult excel = mockMvc.perform(get("/api/v1/admin/analytics/export/excel")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .param("status", "APPROVED")
                        .param("lang", "en")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andReturn();
        byte[] excelBytes = excel.getResponse().getContentAsByteArray();
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(excelBytes))) {
            assertThat(workbook.getSheet("Summary")).isNotNull();
            assertThat(workbook.getSheet("Applications").getRow(1).getCell(0).getStringCellValue())
                    .isEqualTo("RR-20260304-DDDD4444");
            assertThat(workbook.getSheet("Applications").getLastRowNum()).isEqualTo(1);
        }
        String excelText = new String(excelBytes);
        assertThat(excelText).doesNotContain("Amina");
        assertThat(excel.getResponse().getContentAsString()).doesNotContain("password");

        MvcResult pdf = mockMvc.perform(get("/api/v1/admin/analytics/export/pdf")
                        .param("from", "2026-03-01")
                        .param("to", "2026-03-31")
                        .param("lang", "ar")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(pdf.getResponse().getContentAsByteArray().length).isGreaterThan(100);
        assertThat(new String(pdf.getResponse().getContentAsByteArray(), 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void spreadsheetSanitizerNeutralizesFormulas() {
        assertThat(AdminAnalyticsExportService.sanitizeSpreadsheet("=CMD()")).isEqualTo("'=CMD()");
        assertThat(AdminAnalyticsExportService.sanitizeSpreadsheet("RR-1")).isEqualTo("RR-1");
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

    private AdminUserEntity admin(String name, String email, Instant created) {
        return new AdminUserEntity(
                UUID.randomUUID(),
                name,
                email,
                passwordEncoder.encode(ADMIN_PASSWORD),
                AdminRole.ADMIN,
                true,
                created,
                created
        );
    }

    private ApplicationEntity saveApplication(String reference, ApplicationStatus status, Instant createdAt) {
        ApplicantEntity applicant = applicantRepository.save(new ApplicantEntity(
                UUID.randomUUID(),
                "Amina Rahman",
                LocalDate.of(1994, 5, 12),
                "Emirati",
                "501111111",
                reference.toLowerCase() + "@example.com",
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

    private void history(
            ApplicationEntity application,
            ApplicationStatus previous,
            ApplicationStatus next,
            Instant changedAt,
            AdminUserEntity admin
    ) {
        statusHistoryRepository.save(new ApplicationStatusHistoryEntity(
                UUID.randomUUID(),
                application,
                previous,
                next,
                changedAt,
                admin
        ));
    }

    private record LoginPayload(String email, String password) {
    }
}
