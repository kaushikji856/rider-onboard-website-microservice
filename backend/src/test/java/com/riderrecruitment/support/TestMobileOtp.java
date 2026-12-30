package com.riderrecruitment.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.application.otp.MobileOtpService;
import com.riderrecruitment.application.otp.SmsMessage;
import com.riderrecruitment.infrastructure.sms.MockSmsSender;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public final class TestMobileOtp {

    private static final Pattern OTP_PATTERN = Pattern.compile("(\\d{6})");

    private TestMobileOtp() {
    }

    public static String verifiedToken(
            MockMvc mockMvc,
            ObjectMapper objectMapper,
            MockSmsSender smsSender,
            String countryCode,
            String mobileNumber
    ) throws Exception {
        smsSender.reset();
        mockMvc.perform(post("/api/v1/applications/mobile-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"%s","mobileNumber":"%s","preferredLanguage":"en"}
                                """.formatted(countryCode, mobileNumber)))
                .andExpect(status().isNoContent());

        String otp = extractOtp(smsSender.lastMessage());
        MvcResult result = mockMvc.perform(post("/api/v1/applications/mobile-otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"countryCode":"%s","mobileNumber":"%s","otp":"%s"}
                                """.formatted(countryCode, mobileNumber, otp)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("verificationToken").asText();
    }

    public static String verifiedToken(
            MobileOtpService mobileOtpService,
            MockSmsSender smsSender,
            String countryCode,
            String mobileNumber
    ) {
        smsSender.reset();
        mobileOtpService.send(countryCode, mobileNumber, "en");
        String otp = extractOtp(smsSender.lastMessage());
        return mobileOtpService.verify(countryCode, mobileNumber, otp).verificationToken();
    }

    public static String extractOtp(SmsMessage message) {
        Matcher matcher = OTP_PATTERN.matcher(message.body());
        if (!matcher.find()) {
            throw new IllegalStateException("The SMS body did not contain a verification code.");
        }
        return matcher.group(1);
    }
}
