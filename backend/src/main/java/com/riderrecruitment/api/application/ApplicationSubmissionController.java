package com.riderrecruitment.api.application;

import com.riderrecruitment.application.submission.ApplicationSubmissionCommand;
import com.riderrecruitment.application.submission.ApplicationSubmissionService;
import com.riderrecruitment.application.submission.SubmittedApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationSubmissionController {

    private final ApplicationSubmissionService submissionService;

    public ApplicationSubmissionController(ApplicationSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApplicationSubmissionResponse> submit(
            @ModelAttribute ApplicationSubmissionRequest request,
            @RequestPart(value = "resume", required = false) MultipartFile resume,
            @RequestPart(value = "profilePhoto", required = false) MultipartFile profilePhoto,
            @RequestPart(value = "drivingLicenceDocument", required = false) MultipartFile drivingLicenceDocument,
            @RequestPart(value = "documents", required = false) List<MultipartFile> documents
    ) {
        SubmittedApplication submitted = submissionService.submit(new ApplicationSubmissionCommand(
                request.getFullLegalName(),
                request.getDateOfBirth(),
                request.getNationality(),
                request.getCountryCode(),
                request.getMobileNumber(),
                request.getEmail(),
                request.getCountry(),
                request.getCity(),
                request.getResidentialAddress(),
                request.getPreviousDeliveryExperience(),
                request.getYearsOfExperience(),
                request.getPreferredWorkArrangement(),
                request.getVehicleType(),
                request.getDrivingLicenceAvailability(),
                request.getConsent(),
                resume,
                profilePhoto,
                drivingLicenceDocument,
                documents,
                request.getPreferredLanguage(),
                request.getMobileVerificationToken()
        ));

        return ResponseEntity.status(HttpStatus.CREATED).body(new ApplicationSubmissionResponse(
                submitted.applicationReference(),
                submitted.applicationStatus(),
                submitted.submittedAt()
        ));
    }
}
