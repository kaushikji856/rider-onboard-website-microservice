package com.riderrecruitment.api.application;

import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.infrastructure.sms.MockSmsSender;
import com.riderrecruitment.support.TestMobileOtp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.sms.dev-bypass-enabled=false")
class MobileOtpApiTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockSmsSender mockSmsSender;

    @BeforeEach
    void resetSms() {
        mockSmsSender.reset();
    }

    @Test
    void rejectsAnInvalidQatarMobileNumber() throws Exception {
        mockMvc.perform(post("/api/v1/applications/mobile-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"+974","mobileNumber":"123","preferredLanguage":"en"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.mobileNumber").value("Enter an 8-digit Qatar mobile number."));
    }

    @Test
    void verifiesAValidQatarMobileNumber() throws Exception {
        mockMvc.perform(post("/api/v1/applications/mobile-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"+974","mobileNumber":"55123456","preferredLanguage":"en"}
                                """))
                .andExpect(status().isNoContent());

        String otp = TestMobileOtp.extractOtp(mockSmsSender.lastMessage());
        mockMvc.perform(post("/api/v1/applications/mobile-otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"+974","mobileNumber":"55123456","otp":"%s"}
                                """.formatted(otp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationToken").isNotEmpty());
    }

    @Test
    void rejectsTheDeveloperBypassCodeWhenBypassIsDisabled() throws Exception {
        mockMvc.perform(post("/api/v1/applications/mobile-otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"+974","mobileNumber":"77123456","otp":"000000"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.mobileOtp").value("Request a verification code first."));
    }
}
