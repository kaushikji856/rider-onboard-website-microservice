package com.riderrecruitment.api.enquiry;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.infrastructure.persistence.repository.ServiceEnquiryReplyRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ServiceEnquiryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.sms.dev-bypass-enabled=true")
class ServiceEnquiryOtpBypassApiTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ServiceEnquiryRepository enquiryRepository;

    @Autowired
    private ServiceEnquiryReplyRepository replyRepository;

    @BeforeEach
    void setUp() {
        replyRepository.deleteAll();
        enquiryRepository.deleteAll();
    }

    @Test
    void acceptsAnyEnquiryWhenTheMobileIsVerifiedWithTheBypassCode() throws Exception {
        MvcResult verified = mockMvc.perform(post("/api/v1/applications/mobile-otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"+974","mobileNumber":"66123456","otp":"000000"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationToken").isNotEmpty())
                .andReturn();

        JsonNode tokenBody = objectMapper.readTree(verified.getResponse().getContentAsString());
        mockMvc.perform(post("/api/v1/enquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "serviceCategory":"environmental",
                                  "serviceItem":"waste-permits",
                                  "fullName":"Lina Haddad",
                                  "email":"lina@example.com",
                                  "countryCode":"+974",
                                  "mobileNumber":"66123456",
                                  "message":"Need help with a waste permit.",
                                  "preferredLanguage":"en",
                                  "mobileVerificationToken":"%s"
                                }
                                """.formatted(tokenBody.get("verificationToken").asText())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enquiryReference").isNotEmpty());

        assertThat(enquiryRepository.count()).isEqualTo(1);
    }
}
