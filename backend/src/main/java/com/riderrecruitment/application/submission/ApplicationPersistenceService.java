package com.riderrecruitment.application.submission;

import com.riderrecruitment.application.exception.DuplicateApplicationReferenceException;
import com.riderrecruitment.application.notification.NotificationOutboxService;
import com.riderrecruitment.domain.application.ApplicationRules;
import com.riderrecruitment.domain.notification.PreferredLanguage;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.DrivingLicenceAvailability;
import com.riderrecruitment.domain.application.VehicleType;
import com.riderrecruitment.domain.application.WorkArrangement;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicantEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationStatusHistoryEntity;
import com.riderrecruitment.infrastructure.persistence.entity.DocumentEntity;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicantRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationStatusHistoryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ApplicationPersistenceService {

    private final ApplicantRepository applicantRepository;
    private final ApplicationRepository applicationRepository;
    private final DocumentRepository documentRepository;
    private final ApplicationStatusHistoryRepository statusHistoryRepository;
    private final NotificationOutboxService notificationOutboxService;

    public ApplicationPersistenceService(
            ApplicantRepository applicantRepository,
            ApplicationRepository applicationRepository,
            DocumentRepository documentRepository,
            ApplicationStatusHistoryRepository statusHistoryRepository,
            NotificationOutboxService notificationOutboxService
    ) {
        this.applicantRepository = applicantRepository;
        this.applicationRepository = applicationRepository;
        this.documentRepository = documentRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.notificationOutboxService = notificationOutboxService;
    }

    @Transactional
    public void saveSubmission(
            ApplicationSubmissionCommand command,
            String applicationReference,
            UUID applicantId,
            UUID applicationId,
            Instant now,
            List<StoredApplicationDocument> storedFiles
    ) {
        if (applicationRepository.existsByApplicationReference(applicationReference)) {
            throw new DuplicateApplicationReferenceException("Unable to allocate a unique application reference.");
        }

        try {
            ApplicantEntity applicant = new ApplicantEntity(
                    applicantId,
                    command.fullLegalName().trim(),
                    command.dateOfBirth(),
                    command.nationality().trim(),
                    ApplicationRules.combinedMobileNumber(command.countryCode(), command.mobileNumber()),
                    command.email().trim().toLowerCase(),
                    command.country().trim(),
                    command.city().trim(),
                    command.residentialAddress().trim(),
                    now,
                    PreferredLanguage.normalize(command.preferredLanguage())
            );
            applicantRepository.save(applicant);

            boolean deliveryExperience = Boolean.TRUE.equals(
                    ApplicationRules.parseYesNo(command.previousDeliveryExperience())
            );
            BigDecimal yearsOfExperience = deliveryExperience
                    ? new BigDecimal(command.yearsOfExperience().trim())
                    : null;

            ApplicationEntity application = new ApplicationEntity(
                    applicationId,
                    applicationReference,
                    applicant,
                    deliveryExperience,
                    yearsOfExperience,
                    WorkArrangement.fromFormValue(command.preferredWorkArrangement()),
                    VehicleType.fromFormValue(command.vehicleType()),
                    DrivingLicenceAvailability.fromFormValue(command.drivingLicenceAvailability()),
                    ApplicationStatus.SUBMITTED,
                    now,
                    now
            );
            applicationRepository.save(application);

            for (StoredApplicationDocument storedFile : storedFiles) {
                documentRepository.save(new DocumentEntity(
                        UUID.randomUUID(),
                        application,
                        storedFile.originalFilename(),
                        storedFile.storedFilename(),
                        storedFile.fileExtension(),
                        storedFile.contentType(),
                        storedFile.size(),
                        storedFile.storageKey(),
                        now
                ));
            }

            statusHistoryRepository.save(new ApplicationStatusHistoryEntity(
                    UUID.randomUUID(),
                    application,
                    null,
                    ApplicationStatus.SUBMITTED,
                    now
            ));

            applicationRepository.flush();
            notificationOutboxService.enqueueSubmission(application);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateApplicationReferenceException("Unable to allocate a unique application reference.");
        }
    }
}
