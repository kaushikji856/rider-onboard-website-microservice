package com.riderrecruitment.infrastructure.persistence.repository;

import com.riderrecruitment.application.analytics.AnalyticsFilter;
import com.riderrecruitment.domain.analytics.AnalyticsGranularity;
import com.riderrecruitment.domain.application.ApplicationStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class AnalyticsQueryRepository {

    private final EntityManager entityManager;

    public AnalyticsQueryRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public long countApplications(AnalyticsFilter filter, Instant fromInclusive, Instant toExclusive, boolean applyDates) {
        StringBuilder sql = new StringBuilder("select count(*) from applications a where 1=1");
        Map<String, Object> params = new LinkedHashMap<>();
        appendApplicationFilters(sql, params, filter, fromInclusive, toExclusive, applyDates);
        return number(nativeQuery(sql.toString(), params).getSingleResult());
    }

    public Map<ApplicationStatus, Long> countCurrentStatuses(
            AnalyticsFilter filter,
            Instant fromInclusive,
            Instant toExclusive
    ) {
        StringBuilder sql = new StringBuilder(
                "select a.application_status, count(*) from applications a where 1=1"
        );
        Map<String, Object> params = new LinkedHashMap<>();
        appendApplicationFilters(sql, params, filter, fromInclusive, toExclusive, true);
        sql.append(" group by a.application_status");
        Map<ApplicationStatus, Long> counts = emptyStatusCounts();
        for (Object row : nativeQuery(sql.toString(), params).getResultList()) {
            Object[] columns = (Object[]) row;
            counts.put(ApplicationStatus.valueOf(columns[0].toString()), number(columns[1]));
        }
        return counts;
    }

    public Map<ApplicationStatus, Long> countHistoricalTransitions(AnalyticsFilter filter) {
        StringBuilder sql = new StringBuilder("""
                select h.new_status, count(*)
                from application_status_history h
                join applications a on a.id = h.application_id
                where h.changed_at >= :fromInclusive
                  and h.changed_at < :toExclusive
                """);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("fromInclusive", Timestamp.from(filter.fromInclusive()));
        params.put("toExclusive", Timestamp.from(filter.toExclusive()));
        appendSharedFilters(sql, params, filter, "a");
        if (filter.adminId() != null) {
            sql.append(" and h.changed_by_admin_id = :historyAdminId");
            params.put("historyAdminId", filter.adminId());
        }
        sql.append(" group by h.new_status");
        Map<ApplicationStatus, Long> counts = emptyStatusCounts();
        for (Object row : nativeQuery(sql.toString(), params).getResultList()) {
            Object[] columns = (Object[]) row;
            counts.put(ApplicationStatus.valueOf(columns[0].toString()), number(columns[1]));
        }
        return counts;
    }

    public Map<LocalDate, Long> countSubmissionsByBucket(
            AnalyticsFilter filter,
            Instant fromInclusive,
            Instant toExclusive
    ) {
        String trunc = switch (filter.granularity()) {
            case DAY -> "day";
            case WEEK -> "week";
            case MONTH -> "month";
            case YEAR -> "year";
        };
        StringBuilder sql = new StringBuilder(
                "select cast(date_trunc('" + trunc + "', a.created_at at time zone 'UTC') as date) as bucket, count(*) "
                        + "from applications a where 1=1"
        );
        Map<String, Object> params = new LinkedHashMap<>();
        appendApplicationFilters(sql, params, filter, fromInclusive, toExclusive, true);
        sql.append(" group by bucket order by bucket");
        Map<LocalDate, Long> counts = new LinkedHashMap<>();
        for (Object row : nativeQuery(sql.toString(), params).getResultList()) {
            Object[] columns = (Object[]) row;
            counts.put(toLocalDate(columns[0]), number(columns[1]));
        }
        return counts;
    }

    public Map<ApplicationStatus, Long> countFunnelReached(AnalyticsFilter filter) {
        StringBuilder sql = new StringBuilder("""
                select
                    count(*) as submitted_count,
                    count(*) filter (
                        where exists (
                            select 1 from application_status_history h
                            where h.application_id = a.id and h.new_status = 'UNDER_REVIEW'
                        )
                    ) as review_count,
                    count(*) filter (
                        where exists (
                            select 1 from application_status_history h
                            where h.application_id = a.id and h.new_status = 'SHORTLISTED'
                        )
                    ) as shortlisted_count,
                    count(*) filter (
                        where exists (
                            select 1 from application_status_history h
                            where h.application_id = a.id and h.new_status = 'APPROVED'
                        )
                    ) as approved_count,
                    count(*) filter (
                        where exists (
                            select 1 from application_status_history h
                            where h.application_id = a.id and h.new_status = 'REJECTED'
                        )
                    ) as rejected_count
                from applications a
                where 1=1
                """);
        Map<String, Object> params = new LinkedHashMap<>();
        appendApplicationFilters(sql, params, filter, filter.fromInclusive(), filter.toExclusive(), true);
        Object[] columns = (Object[]) nativeQuery(sql.toString(), params).getSingleResult();
        Map<ApplicationStatus, Long> counts = emptyStatusCounts();
        counts.put(ApplicationStatus.SUBMITTED, number(columns[0]));
        counts.put(ApplicationStatus.UNDER_REVIEW, number(columns[1]));
        counts.put(ApplicationStatus.SHORTLISTED, number(columns[2]));
        counts.put(ApplicationStatus.APPROVED, number(columns[3]));
        counts.put(ApplicationStatus.REJECTED, number(columns[4]));
        return counts;
    }

    public DurationAggregate processingDurations(AnalyticsFilter filter) {
        StringBuilder sql = new StringBuilder("""
                with scoped as (
                    select a.id, a.created_at
                    from applications a
                    where 1=1
                """);
        Map<String, Object> params = new LinkedHashMap<>();
        appendApplicationFilters(sql, params, filter, filter.fromInclusive(), filter.toExclusive(), true);
        sql.append("""
                ),
                milestones as (
                    select
                        s.id,
                        s.created_at,
                        min(h.changed_at) filter (where h.new_status = 'UNDER_REVIEW') as first_review,
                        min(h.changed_at) filter (where h.new_status = 'SHORTLISTED') as first_shortlist,
                        min(h.changed_at) filter (where h.new_status in ('APPROVED', 'REJECTED')) as first_decision
                    from scoped s
                    left join application_status_history h on h.application_id = s.id
                    group by s.id, s.created_at
                )
                select
                    count(first_review) as review_samples,
                    avg(extract(epoch from (first_review - created_at))) as review_avg,
                    percentile_cont(0.5) within group (order by extract(epoch from (first_review - created_at))) as review_median,
                    count(first_shortlist) as shortlist_samples,
                    avg(extract(epoch from (first_shortlist - created_at))) as shortlist_avg,
                    percentile_cont(0.5) within group (order by extract(epoch from (first_shortlist - created_at))) as shortlist_median,
                    count(first_decision) as decision_samples,
                    avg(extract(epoch from (first_decision - created_at))) as decision_avg,
                    percentile_cont(0.5) within group (order by extract(epoch from (first_decision - created_at))) as decision_median
                from milestones
                """);
        Object[] columns = (Object[]) nativeQuery(sql.toString(), params).getSingleResult();
        return new DurationAggregate(
                durationMetric(columns[0], columns[1], columns[2]),
                durationMetric(columns[3], columns[4], columns[5]),
                durationMetric(columns[6], columns[7], columns[8])
        );
    }

    public long countAdminPerformance(AnalyticsFilter filter) {
        StringBuilder sql = new StringBuilder("""
                select count(*) from (
                    select h.changed_by_admin_id
                    from application_status_history h
                    join applications a on a.id = h.application_id
                    where h.changed_by_admin_id is not null
                      and h.changed_at >= :fromInclusive
                      and h.changed_at < :toExclusive
                """);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("fromInclusive", Timestamp.from(filter.fromInclusive()));
        params.put("toExclusive", Timestamp.from(filter.toExclusive()));
        appendSharedFilters(sql, params, filter, "a");
        if (filter.adminId() != null) {
            sql.append(" and h.changed_by_admin_id = :historyAdminId");
            params.put("historyAdminId", filter.adminId());
        }
        sql.append(" group by h.changed_by_admin_id) counted");
        return number(nativeQuery(sql.toString(), params).getSingleResult());
    }

    public List<AdminPerformanceRow> adminPerformance(AnalyticsFilter filter) {
        StringBuilder sql = new StringBuilder("""
                select
                    u.id,
                    u.full_name,
                    count(distinct h.application_id) as applications_processed,
                    count(*) as status_changes,
                    count(distinct h.application_id) filter (where h.new_status = 'UNDER_REVIEW') as applications_reviewed,
                    avg(extract(epoch from (h.changed_at - a.created_at)))
                        filter (where h.new_status in ('APPROVED', 'REJECTED')) as avg_decision_seconds
                from application_status_history h
                join applications a on a.id = h.application_id
                join admin_users u on u.id = h.changed_by_admin_id
                where h.changed_by_admin_id is not null
                  and h.changed_at >= :fromInclusive
                  and h.changed_at < :toExclusive
                """);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("fromInclusive", Timestamp.from(filter.fromInclusive()));
        params.put("toExclusive", Timestamp.from(filter.toExclusive()));
        appendSharedFilters(sql, params, filter, "a");
        if (filter.adminId() != null) {
            sql.append(" and h.changed_by_admin_id = :historyAdminId");
            params.put("historyAdminId", filter.adminId());
        }
        sql.append(" group by u.id, u.full_name order by status_changes desc, u.full_name asc");
        Query query = nativeQuery(sql.toString(), params);
        query.setFirstResult(filter.page() * filter.size());
        query.setMaxResults(filter.size());
        List<AdminPerformanceRow> rows = new ArrayList<>();
        for (Object row : query.getResultList()) {
            Object[] columns = (Object[]) row;
            rows.add(new AdminPerformanceRow(
                    toUuid(columns[0]),
                    columns[1].toString(),
                    number(columns[2]),
                    number(columns[3]),
                    number(columns[4]),
                    hours(columns[5])
            ));
        }
        return rows;
    }

    public List<AdministratorRow> administrators() {
        Query query = entityManager.createNativeQuery(
                "select id, full_name from admin_users where enabled = true order by full_name asc"
        );
        List<AdministratorRow> rows = new ArrayList<>();
        for (Object row : query.getResultList()) {
            Object[] columns = (Object[]) row;
            rows.add(new AdministratorRow(toUuid(columns[0]), columns[1].toString()));
        }
        return rows;
    }

    public long countApplicationRows(AnalyticsFilter filter) {
        return countApplications(filter, filter.fromInclusive(), filter.toExclusive(), true);
    }

    public List<ApplicationAnalyticsRow> applicationRows(AnalyticsFilter filter, int limit) {
        StringBuilder sql = new StringBuilder("""
                select
                    a.application_reference,
                    a.created_at,
                    a.application_status,
                    min(h.changed_at) filter (where h.new_status = 'UNDER_REVIEW') as first_review,
                    min(h.changed_at) filter (where h.new_status = 'SHORTLISTED') as first_shortlist,
                    min(h.changed_at) filter (where h.new_status in ('APPROVED', 'REJECTED')) as first_decision
                from applications a
                left join application_status_history h on h.application_id = a.id
                where 1=1
                """);
        Map<String, Object> params = new LinkedHashMap<>();
        appendApplicationFilters(sql, params, filter, filter.fromInclusive(), filter.toExclusive(), true);
        sql.append(" group by a.id, a.application_reference, a.created_at, a.application_status");
        sql.append(" order by a.created_at desc, a.application_reference asc");
        Query query = nativeQuery(sql.toString(), params);
        query.setFirstResult(filter.page() * filter.size());
        query.setMaxResults(limit);
        List<ApplicationAnalyticsRow> rows = new ArrayList<>();
        for (Object row : query.getResultList()) {
            Object[] columns = (Object[]) row;
            Instant submittedAt = toInstant(columns[1]);
            Instant decidedAt = toInstant(columns[5]);
            Double hoursToDecision = decidedAt == null
                    ? null
                    : (decidedAt.toEpochMilli() - submittedAt.toEpochMilli()) / 3_600_000.0;
            rows.add(new ApplicationAnalyticsRow(
                    columns[0].toString(),
                    submittedAt,
                    columns[2].toString(),
                    toInstant(columns[3]),
                    toInstant(columns[4]),
                    decidedAt,
                    hoursToDecision
            ));
        }
        return rows;
    }

    private void appendApplicationFilters(
            StringBuilder sql,
            Map<String, Object> params,
            AnalyticsFilter filter,
            Instant fromInclusive,
            Instant toExclusive,
            boolean applyDates
    ) {
        if (applyDates) {
            sql.append(" and a.created_at >= :fromInclusive and a.created_at < :toExclusive");
            params.put("fromInclusive", Timestamp.from(fromInclusive));
            params.put("toExclusive", Timestamp.from(toExclusive));
        }
        appendSharedFilters(sql, params, filter, "a");
        if (filter.adminId() != null) {
            sql.append("""
                     and exists (
                        select 1 from application_status_history hx
                        where hx.application_id = a.id
                          and hx.changed_by_admin_id = :adminId
                    )
                    """);
            params.put("adminId", filter.adminId());
        }
    }

    private void appendSharedFilters(
            StringBuilder sql,
            Map<String, Object> params,
            AnalyticsFilter filter,
            String alias
    ) {
        if (filter.status() != null) {
            sql.append(" and ").append(alias).append(".application_status = :status");
            params.put("status", filter.status().name());
        }
        if (filter.applicationReference() != null) {
            sql.append(" and lower(").append(alias).append(".application_reference) like :applicationReference");
            params.put("applicationReference", "%" + filter.applicationReference().toLowerCase() + "%");
        }
    }

    private Query nativeQuery(String sql, Map<String, Object> params) {
        Query query = entityManager.createNativeQuery(sql);
        params.forEach(query::setParameter);
        return query;
    }

    private Map<ApplicationStatus, Long> emptyStatusCounts() {
        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            counts.put(status, 0L);
        }
        return counts;
    }

    private DurationMetric durationMetric(Object samples, Object averageSeconds, Object medianSeconds) {
        return new DurationMetric(number(samples), hours(averageSeconds), hours(medianSeconds));
    }

    private long number(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private Double hours(Object seconds) {
        if (seconds == null) {
            return null;
        }
        return ((Number) seconds).doubleValue() / 3600.0;
    }

    private UUID toUuid(Object value) {
        return value instanceof UUID uuid ? uuid : UUID.fromString(value.toString());
    }

    private Instant toInstant(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Instant instant) {
            return instant;
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toInstant();
        }
        return Instant.parse(value.toString());
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        return LocalDate.parse(value.toString());
    }

    public record DurationMetric(long sampleSize, Double averageHours, Double medianHours) {
    }

    public record DurationAggregate(
            DurationMetric submissionToFirstReview,
            DurationMetric submissionToShortlist,
            DurationMetric submissionToDecision
    ) {
    }

    public record AdminPerformanceRow(
            UUID adminId,
            String adminName,
            long applicationsProcessed,
            long statusChanges,
            long applicationsReviewed,
            Double averageDecisionHours
    ) {
    }

    public record AdministratorRow(UUID id, String fullName) {
    }

    public record ApplicationAnalyticsRow(
            String applicationReference,
            Instant submittedAt,
            String currentStatus,
            Instant firstReviewedAt,
            Instant shortlistedAt,
            Instant decidedAt,
            Double hoursToDecision
    ) {
    }
}
