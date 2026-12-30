package com.riderrecruitment.api.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riderrecruitment.AbstractPostgresIntegrationTest;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
import com.riderrecruitment.infrastructure.sms.MockSmsSender;
import com.riderrecruitment.support.TestDocuments;
import com.riderrecruitment.support.TestMobileOtp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApplicationSubmissionApiTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private MockSmsSender mockSmsSender;

    @Test
    void submitsAValidApplicationAndPersistsIt() throws Exception {
        MvcResult result = mockMvc.perform(validSubmission()
                        .file(TestDocuments.pdf("resume", "cv.pdf"))
                        .file(TestDocuments.jpeg("profilePhoto", "profile.jpg")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationReference").isNotEmpty())
                .andExpect(jsonPath("$.applicationStatus").value("SUBMITTED"))
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        String reference = body.get("applicationReference").asText();

        ApplicationEntity application = applicationRepository.findByApplicationReference(reference).orElseThrow();
        assertThat(application.getApplicant().getFullName()).isEqualTo("Amina Rahman");
        assertThat(documentRepository.findByApplication_Id(application.getId())).hasSize(2);
    }

    @Test
    void rejectsUnsupportedFiles() throws Exception {
        MockMultipartFile textFile = new MockMultipartFile(
                "resume",
                "cv.txt",
                "text/plain",
                "not a document".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(validSubmission().file(textFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.resume").isNotEmpty());
    }

    @Test
    void rejectsPdfProfilePhotograph() throws Exception {
        mockMvc.perform(validSubmission()
                        .file(TestDocuments.pdf("resume", "cv.pdf"))
                        .file(TestDocuments.pdf("profilePhoto", "profile.pdf")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.profilePhoto").isNotEmpty());
    }

    @Test
    void rejectsOversizedFiles() throws Exception {
        MockMultipartFile oversized = new MockMultipartFile(
                "resume",
                "cv.pdf",
                "application/pdf",
                TestDocuments.oversizedPdfBytes()
        );

        mockMvc.perform(validSubmission().file(oversized))
                .andExpect(status().isPayloadTooLarge());
    }

    @Test
    void doesNotExposeApplicationRecordsPublicly() throws Exception {
        mockMvc.perform(get("/api/v1/applications"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/applications/RR-20261224-TESTREF1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/applications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsTheLocalFrontendOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/applications")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void rejectsSubmissionWithoutMobileOtpVerification() throws Exception {
        mockMvc.perform(submissionWithoutOtp()
                        .file(TestDocuments.pdf("resume", "cv.pdf")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.mobileOtp").isNotEmpty());
    }

    private MockMultipartHttpServletRequestBuilder validSubmission() throws Exception {
        MockMultipartHttpServletRequestBuilder request = submissionWithoutOtp();
        request.param("mobileVerificationToken", TestMobileOtp.verifiedToken(
                mockMvc,
                objectMapper,
                mockSmsSender,
                "+971",
                "501234567"
        ));
        return request;
    }

    private MockMultipartHttpServletRequestBuilder submissionWithoutOtp() {
        MockMultipartHttpServletRequestBuilder request = multipart("/api/v1/applications");
        request.param("fullLegalName", "Amina Rahman");
        request.param("dateOfBirth", "1994-05-12");
        request.param("nationality", "Emirati");
        request.param("countryCode", "+971");
        request.param("mobileNumber", "501234567");
        request.param("email", "amina.rahman@example.com");
        request.param("country", "United Arab Emirates");
        request.param("city", "Dubai");
        request.param("residentialAddress", "Marina Walk");
        request.param("previousDeliveryExperience", "yes");
        request.param("yearsOfExperience", "2.5");
        request.param("preferredWorkArrangement", "full-time");
        request.param("vehicleType", "scooter");
        request.param("drivingLicenceAvailability", "yes");
        request.param("consent", "true");
        return request;
    }
}
