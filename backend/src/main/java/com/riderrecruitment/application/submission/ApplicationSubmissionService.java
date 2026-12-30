package com.riderrecruitment.application.submission;

import com.riderrecruitment.application.document.DocumentContentValidator;
import com.riderrecruitment.application.document.ValidatedDocument;
import com.riderrecruitment.application.exception.ApplicationValidationException;
import com.riderrecruitment.application.exception.DuplicateApplicationReferenceException;
import com.riderrecruitment.application.exception.MobileOtpException;
import com.riderrecruitment.application.exception.UnsupportedDocumentException;
import com.riderrecruitment.application.otp.MobileOtpService;
import com.riderrecruitment.application.reference.ApplicationReferenceGenerator;
import com.riderrecruitment.application.storage.DocumentStorage;
import com.riderrecruitment.application.storage.StoredDocument;
import com.riderrecruitment.domain.application.ApplicationRules;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.infrastructure.persistence.repository.ApplicationRepository;
import com.riderrecruitment.infrastructure.storage.DocumentProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ApplicationSubmissionService {

    private static final int REFERENCE_ATTEMPTS = 8;

    private final ApplicationRepository applicationRepository;
    private final ApplicationPersistenceService persistenceService;
    private final ApplicationReferenceGenerator referenceGenerator;
    private final DocumentContentValidator documentContentValidator;
    private final DocumentStorage documentStorage;
    private final DocumentProperties documentProperties;
    private final MobileOtpService mobileOtpService;
    private final Clock clock;

    public ApplicationSubmissionService(
            ApplicationRepository applicationRepository,
            ApplicationPersistenceService persistenceService,
            ApplicationReferenceGenerator referenceGenerator,
            DocumentContentValidator documentContentValidator,
            DocumentStorage documentStorage,
            DocumentProperties documentProperties,
            MobileOtpService mobileOtpService,
            Clock clock
    ) {
        this.applicationRepository = applicationRepository;
        this.persistenceService = persistenceService;
        this.referenceGenerator = referenceGenerator;
        this.documentContentValidator = documentContentValidator;
        this.documentStorage = documentStorage;
        this.documentProperties = documentProperties;
        this.mobileOtpService = mobileOtpService;
        this.clock = clock;
    }

    public SubmittedApplication submit(ApplicationSubmissionCommand command) {
        Map<String, String> errors = new LinkedHashMap<>(ApplicationRules.validate(
                command.fullLegalName(),
                command.dateOfBirth(),
                command.nationality(),
                command.countryCode(),
                command.mobileNumber(),
                command.email(),
                command.country(),
                command.city(),
                command.residentialAddress(),
                command.previousDeliveryExperience(),
                command.yearsOfExperience(),
                command.preferredWorkArrangement(),
                command.vehicleType(),
                command.drivingLicenceAvailability(),
                command.consent(),
                LocalDate.now(clock)
        ));

        if (command.resume() == null || command.resume().isEmpty()) {
            errors.put("resume", "Upload your resume or CV as a PDF or Excel file.");
        }
        if (!errors.isEmpty()) {
            throw new ApplicationValidationException(errors);
        }

        List<ValidatedDocument> documents = validateDocuments(command);
        try {
            mobileOtpService.consume(
                    command.countryCode(),
                    command.mobileNumber(),
                    command.mobileVerificationToken()
            );
        } catch (MobileOtpException exception) {
            throw new ApplicationValidationException(exception.getErrors());
        }
        String applicationReference = allocateReference();
        UUID applicantId = UUID.randomUUID();
        UUID applicationId = UUID.randomUUID();
        Instant now = Instant.now(clock);

        List<StoredApplicationDocument> storedFiles = storeDocuments(applicationId, documents);
        try {
            persistenceService.saveSubmission(
                    command,
                    applicationReference,
                    applicantId,
                    applicationId,
                    now,
                    storedFiles
            );
        } catch (RuntimeException exception) {
            storedFiles.forEach(storedFile -> documentStorage.delete(storedFile.storageKey()));
            throw exception;
        }

        return new SubmittedApplication(applicationReference, ApplicationStatus.SUBMITTED, now);
    }

    private List<ValidatedDocument> validateDocuments(ApplicationSubmissionCommand command) {
        List<ValidatedDocument> documents = new ArrayList<>();
        documents.add(documentContentValidator.validate(command.resume(), "resume"));
        addOptionalDocument(documents, command.profilePhoto(), "profilePhoto");
        addOptionalDocument(documents, command.drivingLicenceDocument(), "drivingLicenceDocument");

        List<MultipartFile> additionalDocuments = command.additionalDocuments() == null
                ? List.of()
                : command.additionalDocuments();
        int additionalIndex = 0;
        for (MultipartFile additional : additionalDocuments) {
            if (additional == null || additional.isEmpty()) {
                continue;
            }
            documents.add(documentContentValidator.validate(additional, "documents[" + additionalIndex + "]"));
            additionalIndex++;
        }

        if (documents.size() > documentProperties.getMaxFilesPerApplication()) {
            throw new UnsupportedDocumentException(
                    "documents",
                    "A maximum of " + documentProperties.getMaxFilesPerApplication() + " documents can be uploaded."
            );
        }
        return documents;
    }

    private void addOptionalDocument(List<ValidatedDocument> documents, MultipartFile file, String fieldName) {
        if (file == null || file.isEmpty()) {
            return;
        }
        documents.add(documentContentValidator.validate(file, fieldName));
    }

    private List<StoredApplicationDocument> storeDocuments(UUID applicationId, List<ValidatedDocument> documents) {
        List<StoredApplicationDocument> storedFiles = new ArrayList<>();
        try {
            for (ValidatedDocument document : documents) {
                String storedFilename = UUID.randomUUID() + "." + document.fileExtension();
                StoredDocument stored = documentStorage.store(
                        applicationId.toString(),
                        storedFilename,
                        new ByteArrayInputStream(document.content()),
                        document.size()
                );
                storedFiles.add(new StoredApplicationDocument(
                        document.originalFilename(),
                        stored.storedFilename(),
                        document.fileExtension(),
                        document.contentType(),
                        stored.size(),
                        stored.storageKey()
                ));
            }
            return storedFiles;
        } catch (RuntimeException exception) {
            storedFiles.forEach(storedFile -> documentStorage.delete(storedFile.storageKey()));
            throw exception;
        }
    }

    String allocateReference() {
        for (int attempt = 0; attempt < REFERENCE_ATTEMPTS; attempt++) {
            String candidate = referenceGenerator.nextReference();
            if (!applicationRepository.existsByApplicationReference(candidate)) {
                return candidate;
            }
        }
        throw new DuplicateApplicationReferenceException("Unable to allocate a unique application reference.");
    }
}
