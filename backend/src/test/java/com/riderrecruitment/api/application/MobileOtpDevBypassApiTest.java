package com.riderrecruitment.api.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.application.otp.MobileOtpService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.sms.dev-bypass-enabled=true")
class MobileOtpDevBypassApiTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MobileOtpService mobileOtpService;

    @Test
    void acceptsTheDeveloperBypassCodeWithoutSendingAnSms() throws Exception {
        mockMvc.perform(post("/api/v1/applications/mobile-otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"+974","mobileNumber":"66123456","otp":"000000"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationToken").isNotEmpty());
    }

    @Test
    void storesAConsumableVerificationTokenForTheDeveloperBypassCode() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/applications/mobile-otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"+974","mobileNumber":"66123457","otp":"000000"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationToken").isNotEmpty())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        mobileOtpService.consume("+974", "66123457", body.get("verificationToken").asText());
    }
}
