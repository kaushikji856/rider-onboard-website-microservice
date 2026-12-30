import { useEffect, useMemo, useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import {
  fetchAdminEnquiries,
  fetchAdminEnquirySummary,
  type AdminEnquiryPage,
  type AdminEnquirySummary,
  type EnquiryStatus,
} from '../../features/admin/adminEnquiryApi.ts'
import { enquiryServiceLabel } from '../../features/enquiry/enquiryServiceLabel.ts'

const STATUSES: EnquiryStatus[] = ['NEW', 'REPLIED']
const CATEGORIES = ['delivery', 'environmental', 'pro'] as const

export function AdminEnquiriesPage() {
  const { t, i18n } = useTranslation()
  const [searchParams, setSearchParams] = useSearchParams()
  const [summary, setSummary] = useState<AdminEnquirySummary | null>(null)
  const [result, setResult] = useState<AdminEnquiryPage | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [search, setSearch] = useState(searchParams.get('search') ?? '')
  const [from, setFrom] = useState(searchParams.get('from') ?? '')
  const [to, setTo] = useState(searchParams.get('to') ?? '')

  const status = searchParams.get('status') ?? ''
  const serviceCategory = searchParams.get('serviceCategory') ?? ''
  const page = Number(searchParams.get('page') ?? '0')
  const sort = searchParams.get('sort') ?? 'createdAt,desc'

  const query = useMemo(
    () => ({
      search: searchParams.get('search') ?? undefined,
      status: status || undefined,
      serviceCategory: serviceCategory || undefined,
      from: searchParams.get('from') ?? undefined,
      to: searchParams.get('to') ?? undefined,
      page,
      size: 10,
      sort,
    }),
    [page, searchParams, serviceCategory, sort, status],
  )

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    void Promise.all([fetchAdminEnquirySummary(), fetchAdminEnquiries(query)])
      .then(([summaryData, pageData]) => {
        if (!cancelled) {
          setSummary(summaryData)
          setResult(pageData)
          setError(false)
        }
      })
      .catch(() => {
        if (!cancelled) {
          setError(true)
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
  }, [query])

  function updateParams(next: Record<string, string | undefined>) {
    const params = new URLSearchParams(searchParams)
    for (const [key, value] of Object.entries(next)) {
      if (!value) {
        params.delete(key)
      } else {
        params.set(key, value)
      }
    }
    if (!('page' in next)) {
      params.delete('page')
    }
    setSearchParams(params)
  }

  function handleFilter(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    updateParams({
      search: search.trim() || undefined,
      from: from || undefined,
      to: to || undefined,
      status: status || undefined,
      serviceCategory: serviceCategory || undefined,
    })
  }

  return (
    <section>
      <div className="admin-page-heading">
        <p className="section-eyebrow">{t('dashboard.eyebrow')}</p>
        <h1>{t('enquiries.title')}</h1>
        <p>{t('enquiries.intro')}</p>
      </div>

      {summary ? (
        <div className="admin-kpi-grid enquiry-kpi-grid">
          <button
            className="admin-kpi-card"
            type="button"
            onClick={() => updateParams({ status: undefined })}
          >
            <span>{t('enquiries.kpi.total')}</span>
            <strong>{summary.totalEnquiries}</strong>
          </button>
          <button
            className="admin-kpi-card"
            type="button"
            onClick={() => updateParams({ status: 'NEW' })}
          >
            <span>{t('enquiries.kpi.new')}</span>
            <strong>{summary.newEnquiries}</strong>
          </button>
          <button
            className="admin-kpi-card"
            type="button"
            onClick={() => updateParams({ status: 'REPLIED' })}
          >
            <span>{t('enquiries.kpi.replied')}</span>
            <strong>{summary.repliedEnquiries}</strong>
          </button>
        </div>
      ) : null}

      <form className="admin-filters enquiry-filters" onSubmit={handleFilter}>
        <label>
          {t('dashboard.search')}
          <input
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder={t('enquiries.searchPlaceholder')}
          />
        </label>
        <label>
          {t('dashboard.status')}
          <select
            value={status}
            onChange={(event) => updateParams({ status: event.target.value || undefined })}
          >
            <option value="">{t('dashboard.allStatuses')}</option>
            {STATUSES.map((value) => (
              <option key={value} value={value}>
                {t(`enquiries.status.${value}`)}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t('enquiries.service')}
          <select
            value={serviceCategory}
            onChange={(event) => updateParams({ serviceCategory: event.target.value || undefined })}
          >
            <option value="">{t('enquiries.allServices')}</option>
            {CATEGORIES.map((value) => (
              <option key={value} value={value}>
                {t(`services.${value}.title`)}
              </option>
            ))}
          </select>
        </label>
        <label>
          {t('dashboard.from')}
          <input type="date" value={from} onChange={(event) => setFrom(event.target.value)} />
        </label>
        <label>
          {t('dashboard.to')}
          <input type="date" value={to} onChange={(event) => setTo(event.target.value)} />
        </label>
        <label>
          {t('dashboard.sort')}
          <select value={sort} onChange={(event) => updateParams({ sort: event.target.value, page: '0' })}>
            <option value="createdAt,desc">{t('dashboard.sortNewest')}</option>
            <option value="createdAt,asc">{t('dashboard.sortOldest')}</option>
            <option value="fullName,asc">{t('enquiries.sortName')}</option>
            <option value="enquiryReference,asc">{t('enquiries.sortReference')}</option>
          </select>
        </label>
        <button className="btn btn-apply" type="submit">
          {t('dashboard.applyFilters')}
        </button>
      </form>

      {loading ? <p role="status">{t('dashboard.loading')}</p> : null}
      {error ? (
        <p className="form-notice" role="alert">
          {t('enquiries.loadError')}
        </p>
      ) : null}

      {result ? (
        <>
          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>{t('enquiries.columns.reference')}</th>
                  <th>{t('enquiries.columns.contact')}</th>
                  <th>{t('enquiries.columns.service')}</th>
                  <th>{t('enquiries.columns.received')}</th>
                  <th>{t('dashboard.status')}</th>
                  <th>{t('dashboard.columns.action')}</th>
                </tr>
              </thead>
              <tbody>
                {result.content.length === 0 ? (
                  <tr>
                    <td colSpan={6}>{t('enquiries.empty')}</td>
                  </tr>
                ) : (
                  result.content.map((enquiry) => (
                    <tr key={enquiry.id}>
                      <td>{enquiry.enquiryReference}</td>
                      <td>
                        <strong>{enquiry.fullName}</strong>
                        <div className="enquiry-contact-meta">
                          {enquiry.email}
                          <br />
                          {enquiry.countryCode} {enquiry.mobileNumber}
                        </div>
                      </td>
                      <td>{enquiryServiceLabel(enquiry.serviceCategory, enquiry.serviceItem, t)}</td>
                      <td>{formatDate(enquiry.submittedAt, i18n.language)}</td>
                      <td>
                        <span className={`status-pill status-${enquiry.status.toLowerCase()}`}>
                          {t(`enquiries.status.${enquiry.status}`)}
                        </span>
                      </td>
                      <td>
                        <Link to={`/admin/enquiries/${enquiry.id}`}>{t('enquiries.open')}</Link>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>

          <div className="admin-pagination">
            <button
              type="button"
              disabled={result.page <= 0}
              onClick={() => updateParams({ page: String(result.page - 1) })}
            >
              {t('dashboard.previous')}
            </button>
            <span>
              {t('enquiries.pageStatus', {
                page: result.page + 1,
                pages: Math.max(result.totalPages, 1),
                total: result.totalElements,
              })}
            </span>
            <button
              type="button"
              disabled={result.page + 1 >= result.totalPages}
              onClick={() => updateParams({ page: String(result.page + 1) })}
            >
              {t('dashboard.next')}
            </button>
          </div>
        </>
      ) : null}
    </section>
  )
}

function formatDate(value: string, language: string) {
  return new Intl.DateTimeFormat(language === 'ar' ? 'ar' : 'en', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(value))
}
