package com.riderrecruitment.application.admin;

import com.riderrecruitment.api.admin.enquiry.AdminEnquiryDetailsResponse;
import com.riderrecruitment.api.admin.enquiry.AdminEnquiryListItemResponse;
import com.riderrecruitment.api.admin.enquiry.AdminEnquiryPageResponse;
import com.riderrecruitment.api.admin.enquiry.AdminEnquiryReplyResponse;
import com.riderrecruitment.api.admin.enquiry.AdminEnquirySummaryResponse;
import com.riderrecruitment.application.exception.AdminQueryException;
import com.riderrecruitment.application.exception.EnquiryNotFoundException;
import com.riderrecruitment.application.exception.EnquiryValidationException;
import com.riderrecruitment.application.notification.EmailMessage;
import com.riderrecruitment.application.notification.EmailSender;
import com.riderrecruitment.domain.enquiry.EnquiryReplyEmailStatus;
import com.riderrecruitment.domain.enquiry.ServiceEnquiryCatalog;
import com.riderrecruitment.domain.enquiry.ServiceEnquiryRules;
import com.riderrecruitment.domain.enquiry.ServiceEnquiryStatus;
import com.riderrecruitment.infrastructure.mail.MailProperties;
import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ServiceEnquiryEntity;
import com.riderrecruitment.infrastructure.persistence.entity.ServiceEnquiryReplyEntity;
import com.riderrecruitment.infrastructure.persistence.repository.AdminEnquiryQueryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AdminEnquiryQueryRepository.AdminEnquirySearchCriteria;
import com.riderrecruitment.infrastructure.persistence.repository.AdminEnquiryQueryRepository.AdminEnquirySearchResult;
import com.riderrecruitment.infrastructure.persistence.repository.AdminUserRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ServiceEnquiryReplyRepository;
import com.riderrecruitment.infrastructure.persistence.repository.ServiceEnquiryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class AdminEnquiryService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "createdAt",
            "enquiryReference",
            "fullName",
            "status"
    );
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;

    private final AdminEnquiryQueryRepository queryRepository;
    private final ServiceEnquiryRepository enquiryRepository;
    private final ServiceEnquiryReplyRepository replyRepository;
    private final AdminUserRepository adminUserRepository;
    private final EmailSender emailSender;
    private final MailProperties mailProperties;
    private final Clock clock;

    public AdminEnquiryService(
            AdminEnquiryQueryRepository queryRepository,
            ServiceEnquiryRepository enquiryRepository,
            ServiceEnquiryReplyRepository replyRepository,
            AdminUserRepository adminUserRepository,
            EmailSender emailSender,
            MailProperties mailProperties,
            Clock clock
    ) {
        this.queryRepository = queryRepository;
        this.enquiryRepository = enquiryRepository;
        this.replyRepository = replyRepository;
        this.adminUserRepository = adminUserRepository;
        this.emailSender = emailSender;
        this.mailProperties = mailProperties;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public AdminEnquirySummaryResponse summary() {
        return new AdminEnquirySummaryResponse(
                enquiryRepository.count(),
                enquiryRepository.countByStatus(ServiceEnquiryStatus.NEW),
                enquiryRepository.countByStatus(ServiceEnquiryStatus.REPLIED)
        );
    }

    @Transactional(readOnly = true)
    public AdminEnquiryPageResponse list(
            String search,
            String status,
            String serviceCategory,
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
        AdminEnquirySearchResult result = queryRepository.search(new AdminEnquirySearchCriteria(
                normalizeSearch(search),
                parseStatus(status),
                parseCategory(serviceCategory),
                parseStart(from),
                parseEndExclusive(to),
                resolvedPage,
                resolvedSize,
                sortSpec.field(),
                sortSpec.ascending()
        ));

        List<AdminEnquiryListItemResponse> content = result.content().stream()
                .map(this::toListItem)
                .toList();
        int totalPages = resolvedSize == 0 ? 0 : (int) Math.ceil((double) result.totalElements() / resolvedSize);
        return new AdminEnquiryPageResponse(
                content,
                resolvedPage,
                resolvedSize,
                result.totalElements(),
                totalPages
        );
    }

    @Transactional(readOnly = true)
    public AdminEnquiryDetailsResponse get(UUID enquiryId) {
        ServiceEnquiryEntity enquiry = enquiryRepository.findById(enquiryId)
                .orElseThrow(EnquiryNotFoundException::new);
        return toDetails(enquiry);
    }

    @Transactional
    public AdminEnquiryDetailsResponse reply(UUID enquiryId, UUID adminId, String replyBody) {
        Map<String, String> errors = ServiceEnquiryRules.validateReply(replyBody);
        if (!errors.isEmpty()) {
            throw new EnquiryValidationException(
                    "The reply could not be saved because some fields are invalid.",
                    errors
            );
        }

        ServiceEnquiryEntity enquiry = enquiryRepository.findById(enquiryId)
                .orElseThrow(EnquiryNotFoundException::new);
        AdminUserEntity admin = adminUserRepository.findById(adminId)
                .orElseThrow(EnquiryNotFoundException::new);

        String trimmedReply = replyBody.trim();
        EnquiryReplyEmailStatus emailStatus = sendReplyEmail(enquiry, trimmedReply);
        Instant now = Instant.now(clock);
        ServiceEnquiryReplyEntity reply = new ServiceEnquiryReplyEntity(
                UUID.randomUUID(),
                enquiry,
                admin,
                trimmedReply,
                emailStatus,
                now
        );
        replyRepository.save(reply);
        enquiry.markReplied(now);
        return toDetails(enquiry);
    }

    private EnquiryReplyEmailStatus sendReplyEmail(ServiceEnquiryEntity enquiry, String replyBody) {
        if (!mailProperties.isEnabled()) {
            return EnquiryReplyEmailStatus.SKIPPED;
        }
        try {
            emailSender.send(new EmailMessage(
                    enquiry.getEmail(),
                    "Re: Service enquiry " + enquiry.getEnquiryReference(),
                    replyHtml(enquiry, replyBody)
            ));
            return EnquiryReplyEmailStatus.SENT;
        } catch (RuntimeException exception) {
            return EnquiryReplyEmailStatus.FAILED;
        }
    }

    private String replyHtml(ServiceEnquiryEntity enquiry, String replyBody) {
        boolean arabic = "ar".equalsIgnoreCase(enquiry.getPreferredLanguage());
        String greeting = arabic ? "مرحباً " : "Hello ";
        String intro = arabic
                ? "رد فريق أوكتا فليتس على استفسارك:"
                : "The OctaFleets team replied to your service enquiry:";
        String original = arabic ? "رسالتك الأصلية:" : "Your original message:";
        return """
                <p>%s%s,</p>
                <p>%s</p>
                <p>%s</p>
                <p><strong>%s</strong></p>
                <p>%s</p>
                <p>%s</p>
                """.formatted(
                greeting,
                escape(enquiry.getFullName()),
                intro,
                escape(replyBody).replace("\n", "<br>"),
                original,
                escape(enquiry.getMessage()).replace("\n", "<br>"),
                escape(enquiry.getEnquiryReference())
        );
    }

    private AdminEnquiryDetailsResponse toDetails(ServiceEnquiryEntity enquiry) {
        List<AdminEnquiryReplyResponse> replies = replyRepository
                .findByEnquiry_IdOrderByCreatedAtAsc(enquiry.getId())
                .stream()
                .map(this::toReply)
                .toList();
        return new AdminEnquiryDetailsResponse(
                enquiry.getId(),
                enquiry.getEnquiryReference(),
                enquiry.getServiceCategory(),
                enquiry.getServiceItem(),
                enquiry.getFullName(),
                enquiry.getCompany(),
                enquiry.getEmail(),
                enquiry.getCountryCode(),
                enquiry.getMobileNumber(),
                enquiry.getMessage(),
                enquiry.getPreferredLanguage(),
                enquiry.getStatus(),
                enquiry.getCreatedAt(),
                enquiry.getUpdatedAt(),
                replies
        );
    }

    private AdminEnquiryListItemResponse toListItem(ServiceEnquiryEntity enquiry) {
        return new AdminEnquiryListItemResponse(
                enquiry.getId(),
                enquiry.getEnquiryReference(),
                enquiry.getFullName(),
                enquiry.getCompany(),
                enquiry.getEmail(),
                enquiry.getCountryCode(),
                enquiry.getMobileNumber(),
                enquiry.getServiceCategory(),
                enquiry.getServiceItem(),
                enquiry.getStatus(),
                enquiry.getCreatedAt()
        );
    }

    private AdminEnquiryReplyResponse toReply(ServiceEnquiryReplyEntity reply) {
        return new AdminEnquiryReplyResponse(
                reply.getId(),
                reply.getReplyBody(),
                reply.getAdminUser().getFullName(),
                reply.getAdminUser().getEmail(),
                reply.getEmailStatus(),
                reply.getCreatedAt()
        );
    }

    private String normalizeSearch(String search) {
        if (search == null || search.trim().isEmpty()) {
            return null;
        }
        String normalised = search.trim();
        if (normalised.length() > 120) {
            throw new AdminQueryException("Search must be 120 characters or fewer.");
        }
        return normalised;
    }

    private ServiceEnquiryStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return ServiceEnquiryStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new AdminQueryException("Select a valid enquiry status.");
        }
    }

    private String parseCategory(String serviceCategory) {
        if (serviceCategory == null || serviceCategory.isBlank()) {
            return null;
        }
        String normalised = serviceCategory.trim();
        if (!ServiceEnquiryCatalog.categories().contains(normalised)) {
            throw new AdminQueryException("Select a valid service.");
        }
        return normalised;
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
        } catch (DateTimeParseException exception) {
            throw new AdminQueryException("Enter a valid date.");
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
        boolean ascending = parts.length < 2 || !"desc".equalsIgnoreCase(parts[1].trim());
        if (parts.length == 2 && !"asc".equalsIgnoreCase(parts[1].trim())
                && !"desc".equalsIgnoreCase(parts[1].trim())) {
            throw new AdminQueryException("Select a supported sort direction.");
        }
        if (parts.length < 2) {
            ascending = !"createdAt".equals(field);
        }
        return new SortSpec(field, ascending);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private record SortSpec(String field, boolean ascending) {
    }
}
