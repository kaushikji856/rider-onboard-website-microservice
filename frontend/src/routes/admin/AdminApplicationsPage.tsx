import { useEffect, useMemo, useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import {
  fetchAdminApplications,
  type AdminApplicationPage,
  type ApplicationStatus,
} from '../../features/admin/adminDashboardApi.ts'

const STATUSES: ApplicationStatus[] = [
  'SUBMITTED',
  'UNDER_REVIEW',
  'SHORTLISTED',
  'APPROVED',
  'REJECTED',
]

export function AdminApplicationsPage() {
  const { t, i18n } = useTranslation()
  const [searchParams, setSearchParams] = useSearchParams()
  const [result, setResult] = useState<AdminApplicationPage | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [search, setSearch] = useState(searchParams.get('search') ?? '')
  const [from, setFrom] = useState(searchParams.get('from') ?? '')
  const [to, setTo] = useState(searchParams.get('to') ?? '')

  const status = searchParams.get('status') ?? ''
  const page = Number(searchParams.get('page') ?? '0')
  const sort = searchParams.get('sort') ?? 'createdAt,desc'

  const query = useMemo(
    () => ({
      search: searchParams.get('search') ?? undefined,
      status: status || undefined,
      from: searchParams.get('from') ?? undefined,
      to: searchParams.get('to') ?? undefined,
      page,
      size: 10,
      sort,
    }),
    [page, searchParams, sort, status],
  )

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    void fetchAdminApplications(query)
      .then((data) => {
        if (!cancelled) {
          setResult(data)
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
    })
  }

  return (
    <section>
      <div className="admin-page-heading">
        <p className="section-eyebrow">{t('dashboard.eyebrow')}</p>
        <h1>{t('dashboard.applicationsTitle')}</h1>
        <p>{t('dashboard.applicationsIntro')}</p>
      </div>

      <form className="admin-filters" onSubmit={handleFilter}>
        <label>
          {t('dashboard.search')}
          <input
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder={t('dashboard.searchPlaceholder')}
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
                {t(`status.${value}`)}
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
            <option value="applicantName,asc">{t('dashboard.sortName')}</option>
            <option value="applicationReference,asc">{t('dashboard.sortReference')}</option>
          </select>
        </label>
        <button className="btn btn-apply" type="submit">
          {t('dashboard.applyFilters')}
        </button>
      </form>

      {loading ? <p role="status">{t('dashboard.loading')}</p> : null}
      {error ? (
        <p className="form-notice" role="alert">
          {t('dashboard.loadError')}
        </p>
      ) : null}

      {result ? (
        <>
          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>{t('dashboard.columns.reference')}</th>
                  <th>{t('dashboard.columns.name')}</th>
                  <th>{t('dashboard.columns.mobile')}</th>
                  <th>{t('dashboard.columns.nationality')}</th>
                  <th>{t('dashboard.columns.city')}</th>
                  <th>{t('dashboard.columns.date')}</th>
                  <th>{t('dashboard.columns.status')}</th>
                  <th>{t('dashboard.columns.action')}</th>
                </tr>
              </thead>
              <tbody>
                {result.content.length === 0 ? (
                  <tr>
                    <td colSpan={8}>{t('dashboard.empty')}</td>
                  </tr>
                ) : (
                  result.content.map((application) => (
                    <tr key={application.id}>
                      <td>{application.applicationReference}</td>
                      <td>{application.applicantName}</td>
                      <td>{application.mobileNumber}</td>
                      <td>{application.nationality}</td>
                      <td>{application.city}</td>
                      <td>{formatDate(application.submittedAt, i18n.language)}</td>
                      <td>
                        <span className={`status-pill status-${application.applicationStatus.toLowerCase()}`}>
                          {t(`status.${application.applicationStatus}`)}
                        </span>
                      </td>
                      <td>
                        <Link to={`/admin/applications/${application.id}`}>{t('dashboard.viewDetails')}</Link>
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
              {t('dashboard.pageStatus', {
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
