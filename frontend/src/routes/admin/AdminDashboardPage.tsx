import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { fetchDashboardSummary, type DashboardSummary } from '../../features/admin/adminDashboardApi.ts'

const KPI_CARDS: Array<{
  key: keyof DashboardSummary
  labelKey: string
  to: string
}> = [
  { key: 'totalApplications', labelKey: 'dashboard.kpi.total', to: '/admin/applications' },
  { key: 'newApplications', labelKey: 'dashboard.kpi.new', to: '/admin/applications?status=SUBMITTED' },
  { key: 'underReview', labelKey: 'dashboard.kpi.underReview', to: '/admin/applications?status=UNDER_REVIEW' },
  { key: 'shortlisted', labelKey: 'dashboard.kpi.shortlisted', to: '/admin/applications?status=SHORTLISTED' },
  { key: 'approved', labelKey: 'dashboard.kpi.approved', to: '/admin/applications?status=APPROVED' },
  { key: 'rejected', labelKey: 'dashboard.kpi.rejected', to: '/admin/applications?status=REJECTED' },
]

export function AdminDashboardPage() {
  const { t } = useTranslation()
  const [summary, setSummary] = useState<DashboardSummary | null>(null)
  const [error, setError] = useState(false)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    void fetchDashboardSummary()
      .then((data) => {
        if (!cancelled) {
          setSummary(data)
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
  }, [])

  return (
    <section>
      <div className="admin-page-heading">
        <p className="section-eyebrow">{t('dashboard.eyebrow')}</p>
        <h1>{t('dashboard.title')}</h1>
        <p>{t('dashboard.intro')}</p>
      </div>

      {loading ? <p role="status">{t('dashboard.loading')}</p> : null}
      {error ? (
        <p className="form-notice" role="alert">
          {t('dashboard.loadError')}
        </p>
      ) : null}

      {summary ? (
        <div className="admin-kpi-grid">
          {KPI_CARDS.map((card) => (
            <Link key={card.key} className="admin-kpi-card" to={card.to}>
              <span>{t(card.labelKey)}</span>
              <strong>{summary[card.key]}</strong>
            </Link>
          ))}
        </div>
      ) : null}
    </section>
  )
}
