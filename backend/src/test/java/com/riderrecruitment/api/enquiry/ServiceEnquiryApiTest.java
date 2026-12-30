package com.riderrecruitment.api.enquiry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.domain.admin.AdminRole;
import com.riderrecruitment.infrastructure.mail.MockEmailSender;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminRefreshTokenRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ServiceEnquiryReplyRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ServiceEnquiryRepository;
import com.riderrecruitment.infrastructure.sms.MockSmsSender;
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

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ServiceEnquiryApiTest extends AbstractPostgresIntegrationTest {

    private static final String ADMIN_EMAIL = "enquiry.admin@example.com";
    private static final String ADMIN_PASSWORD = "AdminPass1234";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockSmsSender mockSmsSender;

    @Autowired
    private MockEmailSender mockEmailSender;

    @Autowired
    private ServiceEnquiryRepository enquiryRepository;

    @Autowired
    private ServiceEnquiryReplyRepository replyRepository;

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private AdminRefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        replyRepository.deleteAll();
        enquiryRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        adminUserRepository.deleteAll();
        mockEmailSender.reset();
        mockSmsSender.reset();

        Instant now = Instant.now();
        adminUserRepository.save(new AdminUserEntity(
                UUID.randomUUID(),
                "Enquiry Admin",
                ADMIN_EMAIL,
                passwordEncoder.encode(ADMIN_PASSWORD),
                AdminRole.ADMIN,
                true,
                now,
                now
        ));
    }

    @Test
    void rejectsEnquiryWithoutVerifiedMobile() throws Exception {
        mockMvc.perform(post("/api/v1/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(enquiryJson("55110001", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.mobileOtp").value(
                        "Verify your mobile number with the OTP before continuing."
                ));
        assertThat(enquiryRepository.count()).isZero();
    }

    @Test
    void submitsVerifiedEnquiryAndLetsAdminReply() throws Exception {
        String token = TestMobileOtp.verifiedToken(mockMvc, objectMapper, mockSmsSender, "+974", "55110002");
        MvcResult created = mockMvc.perform(post("/api/v1/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(enquiryJson("55110002", token)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enquiryReference").isNotEmpty())
                .andReturn();

        JsonNode body = objectMapper.readTree(created.getResponse().getContentAsString());
        String reference = body.get("enquiryReference").asText();
        UUID enquiryId = enquiryRepository.findAll().getFirst().getId();

        mockMvc.perform(get("/api/v1/admin/enquiries"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/admin/enquiries/summary").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEnquiries").value(1))
                .andExpect(jsonPath("$.newEnquiries").value(1));

        mockMvc.perform(get("/api/v1/admin/enquiries")
                        .param("search", "Fleet")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].enquiryReference").value(reference))
                .andExpect(jsonPath("$.content[0].fullName").value("Lina Haddad"));

        mockMvc.perform(get("/api/v1/admin/enquiries/" + enquiryId).header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("We need fleet support next month."))
                .andExpect(jsonPath("$.replies.length()").value(0));

        mockMvc.perform(post("/api/v1/admin/enquiries/" + enquiryId + "/replies")
                        .with(csrf())
                        .header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reply\":\"Thank you. We will call you tomorrow.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REPLIED"))
                .andExpect(jsonPath("$.replies[0].replyBody").value("Thank you. We will call you tomorrow."))
                .andExpect(jsonPath("$.replies[0].emailStatus").value("SENT"));

        assertThat(mockEmailSender.sentMessages()).hasSize(1);
        assertThat(mockEmailSender.sentMessages().getFirst().recipient()).isEqualTo("lina@example.com");
        assertThat(enquiryRepository.findById(enquiryId).orElseThrow().getStatus().name()).isEqualTo("REPLIED");
    }

    @Test
    void rejectsDriverSupplyAsAnEnquiryService() throws Exception {
        String token = TestMobileOtp.verifiedToken(mockMvc, objectMapper, mockSmsSender, "+974", "55110003");
        mockMvc.perform(post("/api/v1/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "serviceCategory":"delivery",
                                  "serviceItem":"driver-supply",
                                  "fullName":"Lina Haddad",
                                  "email":"lina@example.com",
                                  "countryCode":"+974",
                                  "mobileNumber":"55110003",
                                  "message":"Need drivers",
                                  "preferredLanguage":"en",
                                  "mobileVerificationToken":"%s"
                                }
                                """.formatted(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.serviceItem").value("Select a valid service."));
    }

    private String enquiryJson(String mobileNumber, String token) {
        String tokenJson = token == null ? "null" : "\"" + token + "\"";
        return """
                {
                  "serviceCategory":"delivery",
                  "serviceItem":"fleet-management",
                  "fullName":"Lina Haddad",
                  "company":"Fleet Co",
                  "email":"lina@example.com",
                  "countryCode":"+974",
                  "mobileNumber":"%s",
                  "message":"We need fleet support next month.",
                  "preferredLanguage":"en",
                  "mobileVerificationToken":%s
                }
                """.formatted(mobileNumber, tokenJson);
    }

    private String bearer() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/admin/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginPayload(ADMIN_EMAIL, ADMIN_PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();
        return "Bearer " + objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accessToken")
                .asText();
    }

    private record LoginPayload(String email, String password) {
    }
}
