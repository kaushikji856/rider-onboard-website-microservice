package com.riderrecruitment.application.admin;

import com.riderrecruitment.api.admin.application.AdminApplicantResponse;
import com.riderrecruitment.api.admin.application.AdminApplicationDetailsResponse;
import com.riderrecruitment.api.admin.application.AdminApplicationListItemResponse;
import com.riderrecruitment.api.admin.application.AdminApplicationPageResponse;
import com.riderrecruitment.api.admin.application.AdminDocumentMetadataResponse;
import com.riderrecruitment.api.admin.dashboard.DashboardSummaryResponse;
import com.riderrecruitment.application.exception.AdminQueryException;
import com.riderrecruitment.application.exception.ApplicationNotFoundException;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.domain.application.ApplicationStatusTransitions;
import com.riderrecruitment.infrastructure.persistence.entity.ApplicationEntity;
import com.riderrecruitment.infrastructure.persistence.entity.DocumentEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminApplicationQueryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminApplicationQueryRepository.AdminApplicationSearchCriteria;
import com.riderrecruitment.infrastructure.persistence.repository.AdminApplicationQueryRepository.AdminApplicationSearchResult;
import com.riderrecruitment.infrastructure.persistence.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class AdminApplicationService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "createdAt",
            "applicationReference",
            "applicationStatus",
            "applicantName",
            "city",
            "nationality"
    );
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;

    private final AdminApplicationQueryRepository queryRepository;
    private final DocumentRepository documentRepository;

    public AdminApplicationService(
            AdminApplicationQueryRepository queryRepository,
            DocumentRepository documentRepository
    ) {
        this.queryRepository = queryRepository;
        this.documentRepository = documentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse dashboardSummary() {
        Map<ApplicationStatus, Long> counts = queryRepository.countByStatus();
        return new DashboardSummaryResponse(
                queryRepository.countAll(),
                counts.get(ApplicationStatus.SUBMITTED),
                counts.get(ApplicationStatus.UNDER_REVIEW),
                counts.get(ApplicationStatus.SHORTLISTED),
                counts.get(ApplicationStatus.APPROVED),
                counts.get(ApplicationStatus.REJECTED)
        );
    }

    @Transactional(readOnly = true)
    public AdminApplicationPageResponse listApplications(
            String search,
            String status,
            String from,
            String to,
            Integer page,
            Integer size,
            String sort
    ) {
        int resolvedPage = page == null ? 0 : page;
        int resolvedSize = size == null ? DEFAULT_PAGE_SIZE : size;
        if (resolvedPage < 0) {
            throw new AdminQueryException("Page must be 0 or greater.");
        }
        if (resolvedSize < 1 || resolvedSize > MAX_PAGE_SIZE) {
            throw new AdminQueryException("Page size must be between 1 and 50.");
        }

        SortSpec sortSpec = parseSort(sort);
        AdminApplicationSearchResult result = queryRepository.search(new AdminApplicationSearchCriteria(
                normalizeSearch(search),
                parseStatus(status),
                parseStart(from),
                parseEndExclusive(to),
                resolvedPage,
                resolvedSize,
                sortSpec.field(),
                sortSpec.ascending()
        ));

        List<AdminApplicationListItemResponse> content = result.content().stream()
                .map(this::toListItem)
                .toList();
        int totalPages = resolvedSize == 0 ? 0 : (int) Math.ceil((double) result.totalElements() / resolvedSize);
        return new AdminApplicationPageResponse(
                content,
                resolvedPage,
                resolvedSize,
                result.totalElements(),
                totalPages
        );
    }

    @Transactional(readOnly = true)
    public AdminApplicationDetailsResponse getApplication(UUID applicationId) {
        ApplicationEntity application = queryRepository.findDetails(applicationId);
        if (application == null) {
            throw new ApplicationNotFoundException();
        }
        List<AdminDocumentMetadataResponse> documents = documentRepository.findByApplication_Id(applicationId)
                .stream()
                .map(this::toDocument)
                .toList();
        return new AdminApplicationDetailsResponse(
                application.getId(),
                application.getApplicationReference(),
                application.getApplicationStatus(),
                application.isDeliveryExperience(),
                application.getYearsOfExperience(),
                application.getWorkArrangement(),
                application.getVehicleType(),
                application.getDrivingLicenceAvailable(),
                application.getCreatedAt(),
                application.getUpdatedAt(),
                application.getVersion(),
                ApplicationStatusTransitions.allowedNext(application.getApplicationStatus()),
                new AdminApplicantResponse(
                        application.getApplicant().getFullName(),
                        application.getApplicant().getDateOfBirth(),
                        application.getApplicant().getNationality(),
                        application.getApplicant().getMobileNumber(),
                        application.getApplicant().getEmail(),
                        application.getApplicant().getCountry(),
                        application.getApplicant().getCity(),
                        application.getApplicant().getResidentialAddress()
                ),
                documents
        );
    }

    private AdminApplicationListItemResponse toListItem(ApplicationEntity application) {
        return new AdminApplicationListItemResponse(
                application.getId(),
                application.getApplicationReference(),
                application.getApplicant().getFullName(),
                application.getApplicant().getMobileNumber(),
                application.getApplicant().getNationality(),
                application.getApplicant().getCity(),
                application.getCreatedAt(),
                application.getApplicationStatus()
        );
    }

    private AdminDocumentMetadataResponse toDocument(DocumentEntity document) {
        return new AdminDocumentMetadataResponse(
                document.getId(),
                document.getOriginalFilename(),
                document.getFileExtension(),
                document.getContentType(),
                document.getFileSize(),
                document.getUploadedAt()
        );
    }

    private String normalizeSearch(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        return search.trim();
    }

    private ApplicationStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return ApplicationStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new AdminQueryException("Select a supported application status.");
        }
    }

    private Instant parseStart(String from) {
        if (from == null || from.isBlank()) {
            return null;
        }
        return parseDate(from).atStartOfDay().toInstant(ZoneOffset.UTC);
    }

    private Instant parseEndExclusive(String to) {
        if (to == null || to.isBlank()) {
            return null;
        }
        return parseDate(to).plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
    }

    private LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value.trim());
        } catch (RuntimeException exception) {
            throw new AdminQueryException("Enter dates as YYYY-MM-DD.");
        }
    }

    private SortSpec parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return new SortSpec("createdAt", false);
        }
        String[] parts = sort.split(",", 2);
        String field = parts[0].trim();
        if (!SORT_FIELDS.contains(field)) {
            throw new AdminQueryException("Select a supported sort field.");
        }
        boolean ascending = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim());
        if (parts.length > 1
                && !"asc".equalsIgnoreCase(parts[1].trim())
                && !"desc".equalsIgnoreCase(parts[1].trim())) {
            throw new AdminQueryException("Sort direction must be asc or desc.");
        }
        return new SortSpec(field, ascending);
    }

    private record SortSpec(String field, boolean ascending) {
    }
}
