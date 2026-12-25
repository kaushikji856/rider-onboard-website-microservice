import { useEffect, useMemo, useState, type FormEvent } from 'react'
import { useTranslation } from 'react-i18next'
import type { TFunction } from 'i18next'
import {
  FunnelChart,
  ProcessingChart,
  StatusChart,
  TrendChart,
} from '../../components/admin/AnalyticsCharts.tsx'
import {
  downloadAnalyticsExport,
  fetchAdminPerformance,
  fetchAnalyticsAdministrators,
  fetchAnalyticsApplications,
  fetchAnalyticsFunnel,
  fetchAnalyticsOverview,
  fetchAnalyticsProcessing,
  fetchAnalyticsStatus,
  fetchAnalyticsTrends,
  type AdminPerformancePage,
  type AnalyticsAdministrator,
  type AnalyticsApplicationPage,
  type AnalyticsFunnel,
  type AnalyticsGranularity,
  type AnalyticsOverview,
  type AnalyticsProcessing,
  type AnalyticsQuery,
  type AnalyticsStatus,
  type AnalyticsTrends,
  type MetricComparison,
} from '../../features/admin/adminAnalyticsApi.ts'
import type { ApplicationStatus } from '../../features/admin/adminDashboardApi.ts'

const STATUSES: Array<ApplicationStatus | ''> = [
  '',
  'SUBMITTED',
  'UNDER_REVIEW',
  'SHORTLISTED',
  'APPROVED',
  'REJECTED',
]
const GRANULARITIES: AnalyticsGranularity[] = ['DAY', 'WEEK', 'MONTH', 'YEAR']

function defaultRange() {
  const to = new Date()
  const from = new Date()
  from.setDate(to.getDate() - 29)
  return {
    from: formatLocalDate(from),
    to: formatLocalDate(to),
  }
}

function formatLocalDate(value: Date) {
  const year = value.getFullYear()
  const month = String(value.getMonth() + 1).padStart(2, '0')
  const day = String(value.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function AdminAnalyticsPage() {
  const { t, i18n } = useTranslation()
  const initialRange = useMemo(() => defaultRange(), [])
  const [from, setFrom] = useState(initialRange.from)
  const [to, setTo] = useState(initialRange.to)
  const [status, setStatus] = useState('')
  const [adminId, setAdminId] = useState('')
  const [applicationReference, setApplicationReference] = useState('')
  const [granularity, setGranularity] = useState<AnalyticsGranularity>('DAY')
  const [applied, setApplied] = useState<AnalyticsQuery>({
    from: initialRange.from,
    to: initialRange.to,
    granularity: 'DAY',
  })
  const [page, setPage] = useState(0)
  const [administrators, setAdministrators] = useState<AnalyticsAdministrator[]>([])
  const [overview, setOverview] = useState<AnalyticsOverview | null>(null)
  const [trends, setTrends] = useState<AnalyticsTrends | null>(null)
  const [funnel, setFunnel] = useState<AnalyticsFunnel | null>(null)
  const [statusData, setStatusData] = useState<AnalyticsStatus | null>(null)
  const [processing, setProcessing] = useState<AnalyticsProcessing | null>(null)
  const [performance, setPerformance] = useState<AdminPerformancePage | null>(null)
  const [applications, setApplications] = useState<AnalyticsApplicationPage | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [exporting, setExporting] = useState<'excel' | 'pdf' | null>(null)

  useEffect(() => {
    void fetchAnalyticsAdministrators()
      .then(setAdministrators)
      .catch(() => setAdministrators([]))
  }, [])

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    const query = { ...applied, page, size: 10 }
    void Promise.all([
      fetchAnalyticsOverview(query),
      fetchAnalyticsTrends(query),
      fetchAnalyticsFunnel(query),
      fetchAnalyticsStatus(query),
      fetchAnalyticsProcessing(query),
      fetchAdminPerformance(query),
      fetchAnalyticsApplications(query),
    ])
      .then(([nextOverview, nextTrends, nextFunnel, nextStatus, nextProcessing, nextPerformance, nextApplications]) => {
        if (cancelled) {
          return
        }
        setOverview(nextOverview)
        setTrends(nextTrends)
        setFunnel(nextFunnel)
        setStatusData(nextStatus)
        setProcessing(nextProcessing)
        setPerformance(nextPerformance)
        setApplications(nextApplications)
        setError(null)
      })
      .catch(() => {
        if (!cancelled) {
          setError(t('analytics.loadError'))
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false)
        }
      })
    return () => {
      cancelled = true
    }
  }, [applied, page, t])

  function applyFilters(event: FormEvent) {
    event.preventDefault()
    if (from && to && from > to) {
      setError(t('analytics.invalidRange'))
      return
    }
    setPage(0)
    setApplied({
      from,
      to,
      status: status || undefined,
      adminId: adminId || undefined,
      applicationReference: applicationReference.trim() || undefined,
      granularity,
    })
  }

  function resetFilters() {
    const range = defaultRange()
    setFrom(range.from)
    setTo(range.to)
    setStatus('')
    setAdminId('')
    setApplicationReference('')
    setGranularity('DAY')
    setPage(0)
    setApplied({ from: range.from, to: range.to, granularity: 'DAY' })
  }

  async function exportReport(kind: 'excel' | 'pdf') {
    setExporting(kind)
    try {
      await downloadAnalyticsExport(kind, { ...applied, lang: i18n.language === 'ar' ? 'ar' : 'en' })
    } catch {
      setError(t('analytics.exportError'))
    } finally {
      setExporting(null)
    }
  }

  const empty = overview !== null && overview.submittedInPeriod === 0 && overview.totalApplications === 0

  return (
    <section>
      <div className="admin-page-heading">
        <p className="section-eyebrow">{t('dashboard.eyebrow')}</p>
        <h1>{t('analytics.title')}</h1>
        <p>{t('analytics.intro')}</p>
      </div>

      <form className="admin-filters analytics-filters" onSubmit={applyFilters}>
        <label>
          {t('analytics.from')}
          <input type="date" value={from} onChange={(event) => setFrom(event.target.value)} />
        </label>
        <label>
          {t('analytics.to')}
          <input type="date" value={to} onChange={(event) => setTo(event.target.value)} />
        </label>
        <label>
          {t('analytics.status')}
          <select value={status} onChange={(event) => setStatus(event.target.value)}>
            {STATUSES.map((value) => (
              <option key={value || 'all'} value={value}>
                {value ? t(`analytics.statuses.${value}`) : t('analytics.allStatuses')}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t('analytics.administrator')}
          <select value={adminId} onChange={(event) => setAdminId(event.target.value)}>
            <option value="">{t('analytics.allAdministrators')}</option>
            {administrators.map((admin) => (
              <option key={admin.id} value={admin.id}>
                {admin.fullName}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t('analytics.reference')}
          <input
            value={applicationReference}
            onChange={(event) => setApplicationReference(event.target.value)}
            placeholder={t('analytics.referencePlaceholder')}
          />
        </label>
        <label>
          {t('analytics.granularity')}
          <select
            value={granularity}
            onChange={(event) => setGranularity(event.target.value as AnalyticsGranularity)}
          >
            {GRANULARITIES.map((value) => (
              <option key={value} value={value}>
                {t(`analytics.granularities.${value}`)}
              </option>
            ))}
          </select>
        </label>
        <div className="analytics-filter-actions">
          <button className="btn btn-apply" type="submit">
            {t('analytics.applyFilters')}
          </button>
          <button className="btn btn-secondary" type="button" onClick={resetFilters}>
            {t('analytics.resetFilters')}
          </button>
        </div>
      </form>

      <div className="analytics-export-bar">
        <button className="btn btn-apply" type="button" disabled={exporting !== null} onClick={() => void exportReport('excel')}>
          {exporting === 'excel' ? t('analytics.exporting') : t('analytics.exportExcel')}
        </button>
        <button className="btn btn-secondary" type="button" disabled={exporting !== null} onClick={() => void exportReport('pdf')}>
          {exporting === 'pdf' ? t('analytics.exporting') : t('analytics.exportPdf')}
        </button>
      </div>

      {loading ? <p role="status">{t('analytics.loading')}</p> : null}
      {error ? (
        <p className="form-notice" role="alert">
          {error}
        </p>
      ) : null}
      {empty ? <p>{t('analytics.empty')}</p> : null}

      {overview ? (
        <>
          <p className="analytics-period">
            {t('analytics.periodLabel', {
              from: overview.period.from,
              to: overview.period.to,
              previousFrom: overview.period.previousFrom,
              previousTo: overview.period.previousTo,
            })}
          </p>
          <div className="admin-kpi-grid analytics-kpi-grid">
            <KpiCard label={t('analytics.kpi.total')} value={overview.totalApplications} />
            <KpiCard
              label={t('analytics.kpi.submittedInPeriod')}
              value={overview.submittedInPeriod}
              comparison={overview.submittedInPeriodComparison}
            />
            <KpiCard label={t('analytics.kpi.submitted')} value={overview.submitted} comparison={overview.submittedComparison} />
            <KpiCard
              label={t('analytics.kpi.underReview')}
              value={overview.underReview}
              comparison={overview.underReviewComparison}
            />
            <KpiCard
              label={t('analytics.kpi.shortlisted')}
              value={overview.shortlisted}
              comparison={overview.shortlistedComparison}
            />
            <KpiCard label={t('analytics.kpi.approved')} value={overview.approved} comparison={overview.approvedComparison} />
            <KpiCard label={t('analytics.kpi.rejected')} value={overview.rejected} comparison={overview.rejectedComparison} />
            <KpiCard label={t('analytics.kpi.pending')} value={overview.pending} comparison={overview.pendingComparison} />
          </div>
        </>
      ) : null}

      <div className="analytics-chart-grid">
        {trends ? (
          <TrendChart
            title={t('analytics.charts.trends')}
            emptyLabel={t('analytics.emptyChart')}
            points={trends.current.map((point) => ({ label: point.bucketStart, value: point.count }))}
          />
        ) : null}
        {funnel ? (
          <FunnelChart
            title={t('analytics.charts.funnel')}
            emptyLabel={t('analytics.emptyChart')}
            stages={[
              ...funnel.stages.map((stage) => ({
                label: t(`analytics.statuses.${stage.stage}`),
                value: stage.reachedCount,
                hint:
                  stage.conversionFromPreviousPercent == null
                    ? undefined
                    : t('analytics.conversionHint', {
                        conversion: stage.conversionFromPreviousPercent.toFixed(1),
                        dropOff: (stage.dropOffFromPreviousPercent ?? 0).toFixed(1),
                      }),
              })),
              {
                label: t('analytics.statuses.REJECTED'),
                value: funnel.rejectedCount,
                hint: t('analytics.rejectionHint', { rate: funnel.rejectionRatePercent.toFixed(1) }),
              },
            ]}
          />
        ) : null}
        {statusData ? (
          <StatusChart
            title={t('analytics.charts.status')}
            emptyLabel={t('analytics.emptyChart')}
            items={statusData.currentDistribution.map((item) => ({
              label: t(`analytics.statuses.${item.status}`),
              value: item.count,
              hint: `${item.percentage.toFixed(1)}%`,
            }))}
          />
        ) : null}
        {processing ? (
          <ProcessingChart
            title={t('analytics.charts.processing')}
            emptyLabel={t('analytics.emptyChart')}
            items={[
              durationItem(t('analytics.processing.review'), processing.submissionToFirstReview, t),
              durationItem(t('analytics.processing.shortlist'), processing.submissionToShortlist, t),
              durationItem(t('analytics.processing.decision'), processing.submissionToDecision, t),
            ]}
          />
        ) : null}
      </div>

      {statusData ? (
        <section className="admin-panel analytics-history-panel">
          <h2>{t('analytics.historicalTitle')}</h2>
          <p>{t('analytics.historicalIntro')}</p>
          <ul>
            {statusData.historicalTransitions.map((item) => (
              <li key={item.status}>
                {t(`analytics.statuses.${item.status}`)}: {item.count} ({item.percentage.toFixed(1)}%)
              </li>
            ))}
          </ul>
        </section>
      ) : null}

      {performance ? (
        <section className="admin-panel analytics-history-panel">
          <h2>{t('analytics.charts.performance')}</h2>
          {performance.content.length === 0 ? (
            <p>{t('analytics.emptyPerformance')}</p>
          ) : (
            <div className="admin-table-wrap">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>{t('analytics.administrator')}</th>
                    <th>{t('analytics.performance.processed')}</th>
                    <th>{t('analytics.performance.changes')}</th>
                    <th>{t('analytics.performance.reviewed')}</th>
                    <th>{t('analytics.performance.averageDecision')}</th>
                  </tr>
                </thead>
                <tbody>
                  {performance.content.map((item) => (
                    <tr key={item.adminId}>
                      <td>{item.adminName}</td>
                      <td>{item.applicationsProcessed}</td>
                      <td>{item.statusChanges}</td>
                      <td>{item.applicationsReviewed}</td>
                      <td>{formatHours(item.averageDecisionHours, t)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      ) : null}

      {applications ? (
        <section className="admin-panel analytics-history-panel">
          <h2>{t('analytics.detailsTitle')}</h2>
          {applications.content.length === 0 ? (
            <p>{t('analytics.empty')}</p>
          ) : (
            <div className="admin-table-wrap">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>{t('analytics.columns.reference')}</th>
                    <th>{t('analytics.columns.submittedAt')}</th>
                    <th>{t('analytics.columns.status')}</th>
                    <th>{t('analytics.columns.reviewedAt')}</th>
                    <th>{t('analytics.columns.decidedAt')}</th>
                    <th>{t('analytics.columns.hoursToDecision')}</th>
                  </tr>
                </thead>
                <tbody>
                  {applications.content.map((item) => (
                    <tr key={item.applicationReference}>
                      <td>{item.applicationReference}</td>
                      <td>{formatDate(item.submittedAt, i18n.language)}</td>
                      <td>{t(`analytics.statuses.${item.currentStatus}`)}</td>
                      <td>{item.firstReviewedAt ? formatDate(item.firstReviewedAt, i18n.language) : t('analytics.notAvailable')}</td>
                      <td>{item.decidedAt ? formatDate(item.decidedAt, i18n.language) : t('analytics.notAvailable')}</td>
                      <td>{formatHours(item.hoursToDecision, t)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          <div className="admin-pagination">
            <button type="button" disabled={page === 0} onClick={() => setPage((current) => current - 1)}>
              {t('dashboard.previous')}
            </button>
            <span>
              {t('analytics.pageStatus', {
                page: applications.page + 1,
                pages: Math.max(applications.totalPages, 1),
                total: applications.totalElements,
              })}
            </span>
            <button
              type="button"
              disabled={applications.page + 1 >= applications.totalPages}
              onClick={() => setPage((current) => current + 1)}
            >
              {t('dashboard.next')}
            </button>
          </div>
        </section>
      ) : null}
    </section>
  )
}

function KpiCard({
  label,
  value,
  comparison,
}: {
  label: string
  value: number
  comparison?: MetricComparison
}) {
  const { t } = useTranslation()
  return (
    <article className="admin-kpi-card">
      <span>{label}</span>
      <strong>{value}</strong>
      {comparison ? (
        <small>
          {t('analytics.comparison', {
            absolute: comparison.absoluteChange,
            percent:
              comparison.percentageChange == null
                ? t('analytics.notAvailable')
                : `${comparison.percentageChange.toFixed(1)}%`,
          })}
        </small>
      ) : null}
    </article>
  )
}

function durationItem(
  label: string,
  metric: { sampleSize: number; averageHours: number | null; medianHours: number | null },
  t: TFunction,
) {
  return {
    label,
    value: metric.averageHours ?? 0,
    hint: t('analytics.processing.summary', {
      average: formatHours(metric.averageHours, t),
      median: formatHours(metric.medianHours, t),
      samples: metric.sampleSize,
    }),
  }
}

function formatHours(value: number | null, t: TFunction) {
  if (value == null) {
    return t('analytics.notAvailable')
  }
  return t('analytics.hoursValue', { value: value.toFixed(1) })
}

function formatDate(value: string, language: string) {
  return new Intl.DateTimeFormat(language === 'ar' ? 'ar' : 'en', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(value))
}
