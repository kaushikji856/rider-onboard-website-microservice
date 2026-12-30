package com.riderrecruitment.api.admin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.application.notification.NotificationProcessor;
import com.riderrecruitment.domain.admin.AdminRole;
import com.riderrecruitment.domain.notification.NotificationEventType;
import com.riderrecruitment.domain.notification.NotificationStatus;
import com.riderrecruitment.infrastructure.mail.MockEmailSender;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminRefreshTokenRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicantRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationNoteRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationStatusHistoryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
import com.riderrecruitment.infrastructure.persistence.repository.NotificationOutboxRepository;
import com.riderrecruitment.infrastructure.sms.MockSmsSender;
import com.riderrecruitment.support.TestDocuments;
import com.riderrecruitment.support.TestMobileOtp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminNotificationApiTest extends AbstractPostgresIntegrationTest {

    private static final String ADMIN_EMAIL = "notify.admin@example.com";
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
    private NotificationOutboxRepository outboxRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private NotificationProcessor notificationProcessor;

    @Autowired
    private MockEmailSender mockEmailSender;

    @Autowired
    private MockSmsSender mockSmsSender;

    @BeforeEach
    void setUp() {
        mockEmailSender.reset();
        outboxRepository.deleteAll();
        noteRepository.deleteAll();
        documentRepository.deleteAll();
        statusHistoryRepository.deleteAll();
        applicationRepository.deleteAll();
        applicantRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        adminUserRepository.deleteAll();

        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        adminUserRepository.save(new AdminUserEntity(
                UUID.randomUUID(),
                "Notify Admin",
                ADMIN_EMAIL,
                passwordEncoder.encode(ADMIN_PASSWORD),
                AdminRole.ADMIN,
                true,
                now,
                now
        ));
    }

    @Test
    void createsApplicantAndAdminEventsWhenAnApplicationIsSubmitted() throws Exception {
        String reference = submitApplication("ar");
        ApplicationEntity application = applicationRepository.findByApplicationReference(reference).orElseThrow();

        assertThat(application.getApplicant().getPreferredLanguage()).isEqualTo("ar");
        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()))
                .extracting(event -> event.getEventType())
                .containsExactly(
                        NotificationEventType.APPLICATION_RECEIVED_APPLICANT,
                        NotificationEventType.APPLICATION_RECEIVED_ADMIN
                );

        notificationProcessor.processPending();

        assertThat(mockEmailSender.sentMessages()).hasSize(2);
        assertThat(mockEmailSender.sentMessages().getFirst().htmlBody()).contains("dir=\"rtl\"");
        assertThat(mockEmailSender.sentMessages().getFirst().htmlBody()).doesNotContain("resume.pdf");
        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()))
                .allMatch(event -> event.getStatus() == NotificationStatus.SENT);
    }

    @Test
    void keepsSubmissionWhenEmailDeliveryFails() throws Exception {
        mockEmailSender.failPermanently();
        String reference = submitApplication("en");
        ApplicationEntity application = applicationRepository.findByApplicationReference(reference).orElseThrow();

        notificationProcessor.processPending();

        assertThat(applicationRepository.findById(application.getId())).isPresent();
        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()))
                .allMatch(event -> event.getStatus() == NotificationStatus.FAILED);
    }

    @Test
    void retriesTemporaryFailuresAndPreventsDuplicateSends() throws Exception {
        String reference = submitApplication(null);
        ApplicationEntity application = applicationRepository.findByApplicationReference(reference).orElseThrow();
        mockEmailSender.failTemporarily(1);

        notificationProcessor.processPending();
        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()).getFirst().getStatus())
                .isEqualTo(NotificationStatus.PENDING);
        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()).getFirst().getAttemptCount())
                .isEqualTo(1);

        outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()).stream()
                .filter(event -> event.getStatus() == NotificationStatus.PENDING)
                .forEach(event -> {
                    event.markRetry(Instant.now(), Instant.now().minusSeconds(1), "retry-now");
                    outboxRepository.save(event);
                });
        mockEmailSender.reset();
        notificationProcessor.processPending();
        notificationProcessor.processPending();

        assertThat(mockEmailSender.sentMessages()).hasSize(1);
        assertThat(mockEmailSender.sentMessages().getFirst().htmlBody()).contains("dir=\"ltr\"").contains("dir=\"rtl\"");
        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()))
                .allMatch(event -> event.getStatus() == NotificationStatus.SENT);
    }

    @Test
    void sendsStatusApprovalAndRejectionNotifications() throws Exception {
        String reference = submitApplication("en");
        ApplicationEntity application = applicationRepository.findByApplicationReference(reference).orElseThrow();
        String token = bearer();

        mockMvc.perform(patch("/api/v1/admin/applications/" + application.getId() + "/status")
                        .with(csrf())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\",\"version\":0}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/admin/applications/" + application.getId() + "/status")
                        .with(csrf())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHORTLISTED\",\"version\":1}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/admin/applications/" + application.getId() + "/status")
                        .with(csrf())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"version\":2}"))
                .andExpect(status().isOk());

        notificationProcessor.processPending();

        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()))
                .extracting(event -> event.getEventType())
                .contains(
                        NotificationEventType.APPLICATION_STATUS_CHANGED,
                        NotificationEventType.APPLICATION_APPROVED
                );
        assertThat(mockEmailSender.sentMessages())
                .anyMatch(message -> message.subject().contains("approved"));
    }

    @Test
    void sendsRejectionNotificationAndIgnoresNotes() throws Exception {
        String reference = submitApplication("en");
        ApplicationEntity application = applicationRepository.findByApplicationReference(reference).orElseThrow();
        String token = bearer();

        mockMvc.perform(patch("/api/v1/admin/applications/" + application.getId() + "/status")
                        .with(csrf())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\",\"version\":0}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/applications/" + application.getId() + "/notes")
                        .with(csrf())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"Internal only.\"}"))
                .andExpect(status().isCreated());

        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId()))
                .extracting(event -> event.getEventType())
                .contains(NotificationEventType.APPLICATION_REJECTED)
                .doesNotContainNull();
        assertThat(outboxRepository.findByApplication_IdOrderByCreatedAtAsc(application.getId())).hasSize(3);
    }

    @Test
    void listsNotificationStatusForAdminsOnly() throws Exception {
        submitApplication("en");

        mockMvc.perform(get("/api/v1/admin/notifications"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/notifications"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/admin/notifications").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].applicationReference").isNotEmpty())
                .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.content[0].attemptCount").value(0))
                .andExpect(jsonPath("$.content[0].payload").doesNotExist())
                .andExpect(jsonPath("$.content[0].htmlBody").doesNotExist());
    }

    private String submitApplication(String language) throws Exception {
        MockMultipartHttpServletRequestBuilder request = multipart("/api/v1/applications");
        request.param("fullLegalName", "Amina Rahman");
        request.param("dateOfBirth", "1994-05-12");
        request.param("nationality", "Emirati");
        request.param("countryCode", "+971");
        request.param("mobileNumber", "501234567");
        request.param("email", "amina.notify@example.com");
        request.param("country", "United Arab Emirates");
        request.param("city", "Dubai");
        request.param("residentialAddress", "Marina Walk");
        request.param("previousDeliveryExperience", "yes");
        request.param("yearsOfExperience", "2.5");
        request.param("preferredWorkArrangement", "full-time");
        request.param("vehicleType", "scooter");
        request.param("drivingLicenceAvailability", "yes");
        request.param("consent", "true");
        request.param("mobileVerificationToken", TestMobileOtp.verifiedToken(
                mockMvc,
                objectMapper,
                mockSmsSender,
                "+971",
                "501234567"
        ));
        if (language != null) {
            request.param("preferredLanguage", language);
        }
        MvcResult result = mockMvc.perform(request.file(TestDocuments.pdf("resume", "cv.pdf")))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("applicationReference").asText();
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

    private record LoginPayload(String email, String password) {
    }
}
