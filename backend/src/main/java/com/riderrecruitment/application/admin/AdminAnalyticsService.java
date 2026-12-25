package com.riderrecruitment.application.admin;

import com.riderrecruitment.api.admin.analytics.AdminPerformanceItemResponse;
import com.riderrecruitment.api.admin.analytics.AdminPerformancePageResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsAdministratorResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsApplicationItemResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsApplicationPageResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsFunnelResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsOverviewResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsPeriodResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsProcessingResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsStatusResponse;
import com.riderrecruitment.api.admin.analytics.AnalyticsTrendsResponse;
import com.riderrecruitment.api.admin.analytics.DurationMetricResponse;
import com.riderrecruitment.api.admin.analytics.FunnelStageResponse;
import com.riderrecruitment.api.admin.analytics.MetricComparisonResponse;
import com.riderrecruitment.api.admin.analytics.StatusCountResponse;
import com.riderrecruitment.api.admin.analytics.TrendPointResponse;
import com.riderrecruitment.application.analytics.AnalyticsFilter;
import com.riderrecruitment.application.exception.AdminQueryException;
import com.riderrecruitment.domain.analytics.AnalyticsGranularity;
import com.riderrecruitment.domain.application.ApplicationStatus;
import com.riderrecruitment.infrastructure.persistence.repository.AnalyticsQueryRepository;
import com.riderrecruitment.infrastructure.persistence.repository.AnalyticsQueryRepository.ApplicationAnalyticsRow;
import com.riderrecruitment.infrastructure.persistence.repository.AnalyticsQueryRepository.DurationAggregate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class AdminAnalyticsService {

    static final int DEFAULT_PAGE_SIZE = 10;
    static final int MAX_PAGE_SIZE = 50;
    static final int MAX_RANGE_DAYS = 1826;
    static final int DEFAULT_RANGE_DAYS = 30;

    private final AnalyticsQueryRepository analyticsQueryRepository;
    private final Clock clock;

    public AdminAnalyticsService(AnalyticsQueryRepository analyticsQueryRepository, Clock clock) {
        this.analyticsQueryRepository = analyticsQueryRepository;
        this.clock = clock;
    }

    public AnalyticsFilter parseFilter(
            String from,
            String to,
            String granularity,
            String status,
            String adminId,
            String applicationReference,
            Integer page,
            Integer size,
            String language
    ) {
        LocalDate today = LocalDate.now(clock);
        LocalDate toDate = parseDateOrDefault(to, today);
        LocalDate fromDate = parseDateOrDefault(from, toDate.minusDays(DEFAULT_RANGE_DAYS - 1L));
        if (fromDate.isAfter(toDate)) {
            throw new AdminQueryException("The start date must be on or before the end date.");
        }
        long days = ChronoUnit.DAYS.between(fromDate, toDate) + 1;
        if (days > MAX_RANGE_DAYS) {
            throw new AdminQueryException("The selected date range is too large.");
        }
        LocalDate previousTo = fromDate.minusDays(1);
        LocalDate previousFrom = previousTo.minusDays(days - 1);
        int resolvedPage = page == null ? 0 : page;
        int resolvedSize = size == null ? DEFAULT_PAGE_SIZE : size;
        if (resolvedPage < 0) {
            throw new AdminQueryException("Page must be 0 or greater.");
        }
        if (resolvedSize < 1 || resolvedSize > MAX_PAGE_SIZE) {
            throw new AdminQueryException("Page size must be between 1 and 50.");
        }
        return new AnalyticsFilter(
                fromDate,
                toDate,
                fromDate.atStartOfDay().toInstant(ZoneOffset.UTC),
                toDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC),
                previousFrom,
                previousTo,
                previousFrom.atStartOfDay().toInstant(ZoneOffset.UTC),
                previousTo.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC),
                parseGranularity(granularity),
                parseStatus(status),
                parseAdminId(adminId),
                normalizeReference(applicationReference),
                resolvedPage,
                resolvedSize,
                parseLanguage(language)
        );
    }

    @Transactional(readOnly = true)
    public AnalyticsOverviewResponse overview(AnalyticsFilter filter) {
        Map<ApplicationStatus, Long> current = analyticsQueryRepository.countCurrentStatuses(
                filter, filter.fromInclusive(), filter.toExclusive()
        );
        Map<ApplicationStatus, Long> previous = analyticsQueryRepository.countCurrentStatuses(
                filter, filter.previousFromInclusive(), filter.previousToExclusive()
        );
        long submittedInPeriod = sum(current);
        long previousSubmitted = sum(previous);
        long pending = current.get(ApplicationStatus.SUBMITTED)
                + current.get(ApplicationStatus.UNDER_REVIEW)
                + current.get(ApplicationStatus.SHORTLISTED);
        long previousPending = previous.get(ApplicationStatus.SUBMITTED)
                + previous.get(ApplicationStatus.UNDER_REVIEW)
                + previous.get(ApplicationStatus.SHORTLISTED);
        return new AnalyticsOverviewResponse(
                period(filter),
                analyticsQueryRepository.countApplications(filter, null, null, false),
                submittedInPeriod,
                current.get(ApplicationStatus.SUBMITTED),
                current.get(ApplicationStatus.UNDER_REVIEW),
                current.get(ApplicationStatus.SHORTLISTED),
                current.get(ApplicationStatus.APPROVED),
                current.get(ApplicationStatus.REJECTED),
                pending,
                MetricComparisonResponse.of(submittedInPeriod, previousSubmitted),
                MetricComparisonResponse.of(current.get(ApplicationStatus.SUBMITTED), previous.get(ApplicationStatus.SUBMITTED)),
                MetricComparisonResponse.of(current.get(ApplicationStatus.UNDER_REVIEW), previous.get(ApplicationStatus.UNDER_REVIEW)),
                MetricComparisonResponse.of(current.get(ApplicationStatus.SHORTLISTED), previous.get(ApplicationStatus.SHORTLISTED)),
                MetricComparisonResponse.of(current.get(ApplicationStatus.APPROVED), previous.get(ApplicationStatus.APPROVED)),
                MetricComparisonResponse.of(current.get(ApplicationStatus.REJECTED), previous.get(ApplicationStatus.REJECTED)),
                MetricComparisonResponse.of(pending, previousPending)
        );
    }

    @Transactional(readOnly = true)
    public AnalyticsTrendsResponse trends(AnalyticsFilter filter) {
        List<TrendPointResponse> current = fillBuckets(
                filter.granularity(),
                filter.fromDate(),
                filter.toDate(),
                analyticsQueryRepository.countSubmissionsByBucket(filter, filter.fromInclusive(), filter.toExclusive())
        );
        List<TrendPointResponse> previous = fillBuckets(
                filter.granularity(),
                filter.previousFromDate(),
                filter.previousToDate(),
                analyticsQueryRepository.countSubmissionsByBucket(
                        filter, filter.previousFromInclusive(), filter.previousToExclusive()
                )
        );
        long currentTotal = current.stream().mapToLong(TrendPointResponse::count).sum();
        long previousTotal = previous.stream().mapToLong(TrendPointResponse::count).sum();
        return new AnalyticsTrendsResponse(
                period(filter),
                filter.granularity().name(),
                current,
                previous,
                MetricComparisonResponse.of(currentTotal, previousTotal)
        );
    }

    @Transactional(readOnly = true)
    public AnalyticsFunnelResponse funnel(AnalyticsFilter filter) {
        Map<ApplicationStatus, Long> reached = analyticsQueryRepository.countFunnelReached(filter);
        long submitted = reached.get(ApplicationStatus.SUBMITTED);
        List<FunnelStageResponse> stages = new ArrayList<>();
        stages.add(stage("SUBMITTED", submitted, null));
        stages.add(stage("UNDER_REVIEW", reached.get(ApplicationStatus.UNDER_REVIEW), submitted));
        stages.add(stage("SHORTLISTED", reached.get(ApplicationStatus.SHORTLISTED), reached.get(ApplicationStatus.UNDER_REVIEW)));
        stages.add(stage("APPROVED", reached.get(ApplicationStatus.APPROVED), reached.get(ApplicationStatus.SHORTLISTED)));
        long rejected = reached.get(ApplicationStatus.REJECTED);
        return new AnalyticsFunnelResponse(
                period(filter),
                stages,
                rejected,
                percent(rejected, submitted)
        );
    }

    @Transactional(readOnly = true)
    public AnalyticsStatusResponse status(AnalyticsFilter filter) {
        Map<ApplicationStatus, Long> current = analyticsQueryRepository.countCurrentStatuses(
                filter, filter.fromInclusive(), filter.toExclusive()
        );
        Map<ApplicationStatus, Long> historical = analyticsQueryRepository.countHistoricalTransitions(filter);
        long currentTotal = sum(current);
        long historicalTotal = sum(historical);
        return new AnalyticsStatusResponse(
                period(filter),
                currentTotal,
                toStatusCounts(current, currentTotal),
                historicalTotal,
                toStatusCounts(historical, historicalTotal)
        );
    }

    @Transactional(readOnly = true)
    public AnalyticsProcessingResponse processing(AnalyticsFilter filter) {
        DurationAggregate aggregate = analyticsQueryRepository.processingDurations(filter);
        DurationMetricResponse decision = toDuration(aggregate.submissionToDecision());
        return new AnalyticsProcessingResponse(
                period(filter),
                toDuration(aggregate.submissionToFirstReview()),
                toDuration(aggregate.submissionToShortlist()),
                decision,
                decision
        );
    }

    @Transactional(readOnly = true)
    public AdminPerformancePageResponse adminPerformance(AnalyticsFilter filter) {
        long total = analyticsQueryRepository.countAdminPerformance(filter);
        List<AdminPerformanceItemResponse> content = analyticsQueryRepository.adminPerformance(filter).stream()
                .map(row -> new AdminPerformanceItemResponse(
                        row.adminId(),
                        row.adminName(),
                        row.applicationsProcessed(),
                        row.statusChanges(),
                        row.applicationsReviewed(),
                        row.averageDecisionHours()
                ))
                .toList();
        return new AdminPerformancePageResponse(
                period(filter),
                content,
                filter.page(),
                filter.size(),
                total,
                totalPages(total, filter.size())
        );
    }

    @Transactional(readOnly = true)
    public List<AnalyticsAdministratorResponse> administrators() {
        return analyticsQueryRepository.administrators().stream()
                .map(row -> new AnalyticsAdministratorResponse(row.id(), row.fullName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public AnalyticsApplicationPageResponse applications(AnalyticsFilter filter) {
        long total = analyticsQueryRepository.countApplicationRows(filter);
        List<AnalyticsApplicationItemResponse> content = analyticsQueryRepository.applicationRows(filter, filter.size())
                .stream()
                .map(this::toApplicationItem)
                .toList();
        return new AnalyticsApplicationPageResponse(
                period(filter),
                content,
                filter.page(),
                filter.size(),
                total,
                totalPages(total, filter.size())
        );
    }

    @Transactional(readOnly = true)
    public List<ApplicationAnalyticsRow> exportRows(AnalyticsFilter filter, int maxRows) {
        AnalyticsFilter exportFilter = new AnalyticsFilter(
                filter.fromDate(),
                filter.toDate(),
                filter.fromInclusive(),
                filter.toExclusive(),
                filter.previousFromDate(),
                filter.previousToDate(),
                filter.previousFromInclusive(),
                filter.previousToExclusive(),
                filter.granularity(),
                filter.status(),
                filter.adminId(),
                filter.applicationReference(),
                0,
                maxRows,
                filter.language()
        );
        long total = analyticsQueryRepository.countApplicationRows(exportFilter);
        if (total > maxRows) {
            throw new AdminQueryException("The export exceeds the maximum of " + maxRows + " applications. Narrow the filters.");
        }
        return analyticsQueryRepository.applicationRows(exportFilter, maxRows);
    }

    public AnalyticsPeriodResponse period(AnalyticsFilter filter) {
        return new AnalyticsPeriodResponse(
                filter.fromDate().toString(),
                filter.toDate().toString(),
                filter.previousFromDate().toString(),
                filter.previousToDate().toString()
        );
    }

    private AnalyticsApplicationItemResponse toApplicationItem(ApplicationAnalyticsRow row) {
        return new AnalyticsApplicationItemResponse(
                row.applicationReference(),
                row.submittedAt(),
                row.currentStatus(),
                row.firstReviewedAt(),
                row.shortlistedAt(),
                row.decidedAt(),
                row.hoursToDecision()
        );
    }

    private List<TrendPointResponse> fillBuckets(
            AnalyticsGranularity granularity,
            LocalDate from,
            LocalDate to,
            Map<LocalDate, Long> counts
    ) {
        List<TrendPointResponse> points = new ArrayList<>();
        LocalDate cursor = bucketStart(granularity, from);
        LocalDate end = bucketStart(granularity, to);
        while (!cursor.isAfter(end)) {
            points.add(new TrendPointResponse(cursor.toString(), counts.getOrDefault(cursor, 0L)));
            cursor = nextBucket(granularity, cursor);
        }
        return points;
    }

    private LocalDate bucketStart(AnalyticsGranularity granularity, LocalDate date) {
        return switch (granularity) {
            case DAY -> date;
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.withDayOfMonth(1);
            case YEAR -> date.withDayOfYear(1);
        };
    }

    private LocalDate nextBucket(AnalyticsGranularity granularity, LocalDate date) {
        return switch (granularity) {
            case DAY -> date.plusDays(1);
            case WEEK -> date.plusWeeks(1);
            case MONTH -> date.plusMonths(1);
            case YEAR -> date.plusYears(1);
        };
    }

    private FunnelStageResponse stage(String name, long count, Long previous) {
        Double conversion = previous == null ? null : percent(count, previous);
        Double dropOff = conversion == null ? null : 100.0 - conversion;
        return new FunnelStageResponse(name, count, conversion, dropOff);
    }

    private List<StatusCountResponse> toStatusCounts(Map<ApplicationStatus, Long> counts, long total) {
        List<StatusCountResponse> items = new ArrayList<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            long count = counts.get(status);
            items.add(new StatusCountResponse(status.name(), count, total == 0 ? 0.0 : (count * 100.0) / total));
        }
        return items;
    }

    private DurationMetricResponse toDuration(AnalyticsQueryRepository.DurationMetric metric) {
        return new DurationMetricResponse(metric.sampleSize(), metric.averageHours(), metric.medianHours());
    }

    private long sum(Map<ApplicationStatus, Long> counts) {
        return counts.values().stream().mapToLong(Long::longValue).sum();
    }

    private Double percent(long part, long whole) {
        if (whole == 0) {
            return 0.0;
        }
        return (part * 100.0) / whole;
    }

    private int totalPages(long total, int size) {
        return size == 0 ? 0 : (int) Math.ceil((double) total / size);
    }

    private LocalDate parseDateOrDefault(String value, LocalDate fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (RuntimeException exception) {
            throw new AdminQueryException("Enter dates as YYYY-MM-DD.");
        }
    }

    private AnalyticsGranularity parseGranularity(String granularity) {
        if (granularity == null || granularity.isBlank()) {
            return AnalyticsGranularity.DAY;
        }
        try {
            return AnalyticsGranularity.valueOf(granularity.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new AdminQueryException("Select a supported trend granularity.");
        }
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

    private UUID parseAdminId(String adminId) {
        if (adminId == null || adminId.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(adminId.trim());
        } catch (IllegalArgumentException exception) {
            throw new AdminQueryException("Select a valid administrator.");
        }
    }

    private String normalizeReference(String applicationReference) {
        if (applicationReference == null || applicationReference.isBlank()) {
            return null;
        }
        String trimmed = applicationReference.trim();
        if (trimmed.length() > 32) {
            throw new AdminQueryException("Application reference must be 32 characters or fewer.");
        }
        return trimmed;
    }

    private String parseLanguage(String language) {
        if (language == null || language.isBlank()) {
            return "en";
        }
        String normalized = language.trim().toLowerCase(Locale.ROOT);
        if (!normalized.equals("en") && !normalized.equals("ar")) {
            throw new AdminQueryException("Select a supported report language.");
        }
        return normalized;
    }
}
