package com.riderrecruitment.api.enquiry;

import com.riderrecruitment.application.enquiry.ServiceEnquirySubmissionCommand;
import com.riderrecruitment.application.enquiry.ServiceEnquirySubmissionService;
import com.riderrecruitment.application.enquiry.SubmittedEnquiry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/enquiries")
public class ServiceEnquiryController {

    private final ServiceEnquirySubmissionService submissionService;

    public ServiceEnquiryController(ServiceEnquirySubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    public ResponseEntity<ServiceEnquiryResponse> submit(@RequestBody ServiceEnquiryRequest request) {
        SubmittedEnquiry submitted = submissionService.submit(new ServiceEnquirySubmissionCommand(
                request.getServiceCategory(),
                request.getServiceItem(),
                request.getFullName(),
                request.getCompany(),
                request.getEmail(),
                request.getCountryCode(),
                request.getMobileNumber(),
                request.getMessage(),
                request.getPreferredLanguage(),
                request.getMobileVerificationToken()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(new ServiceEnquiryResponse(
                submitted.enquiryReference(),
                submitted.submittedAt()
        ));
    }
}
