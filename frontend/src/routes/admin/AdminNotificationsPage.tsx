import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import {
  fetchAdminNotifications,
  type AdminNotificationPage,
  type NotificationStatus,
} from '../../features/admin/adminDashboardApi.ts'

const STATUSES: Array<NotificationStatus | ''> = ['', 'PENDING', 'PROCESSING', 'SENT', 'FAILED']

export function AdminNotificationsPage() {
  const { t, i18n } = useTranslation()
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState<AdminNotificationPage | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    void fetchAdminNotifications({ status: status || undefined, page, size: 10 })
      .then((result) => {
        if (!cancelled) {
          setData(result)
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
  }, [page, status])

  return (
    <section>
      <div className="admin-page-heading">
        <p className="section-eyebrow">{t('dashboard.eyebrow')}</p>
        <h1>{t('notifications.title')}</h1>
        <p>{t('notifications.intro')}</p>
      </div>

      <div className="admin-filters">
        <label>
          {t('notifications.status')}
          <select
            value={status}
            onChange={(event) => {
              setStatus(event.target.value)
              setPage(0)
            }}
          >
            {STATUSES.map((value) => (
              <option key={value || 'all'} value={value}>
                {value ? t(`notifications.statuses.${value}`) : t('notifications.allStatuses')}
              </option>
            ))}
          </select>
        </label>
      </div>

      {loading ? <p role="status">{t('dashboard.loading')}</p> : null}
      {error ? (
        <p className="form-notice" role="alert">
          {t('notifications.loadError')}
        </p>
      ) : null}

      {data && data.content.length === 0 ? <p>{t('notifications.empty')}</p> : null}

      {data && data.content.length > 0 ? (
        <div className="admin-table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>{t('dashboard.columns.reference')}</th>
                <th>{t('notifications.event')}</th>
                <th>{t('notifications.recipient')}</th>
                <th>{t('notifications.status')}</th>
                <th>{t('notifications.attempts')}</th>
                <th>{t('notifications.lastAttempt')}</th>
              </tr>
            </thead>
            <tbody>
              {data.content.map((item) => (
                <tr key={item.id}>
                  <td>{item.applicationReference}</td>
                  <td>{t(`notifications.events.${item.eventType}`)}</td>
                  <td>{item.recipientEmail}</td>
                  <td>{t(`notifications.statuses.${item.status}`)}</td>
                  <td>{item.attemptCount}</td>
                  <td>{item.lastAttemptAt ? formatDate(item.lastAttemptAt, i18n.language) : t('notifications.notAttempted')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : null}

      {data ? (
        <div className="admin-pagination">
          <button type="button" disabled={page <= 0} onClick={() => setPage((current) => current - 1)}>
            {t('dashboard.previous')}
          </button>
          <p>{t('notifications.pageStatus', { page: data.page + 1, pages: Math.max(data.totalPages, 1), total: data.totalElements })}</p>
          <button
            type="button"
            disabled={page + 1 >= data.totalPages}
            onClick={() => setPage((current) => current + 1)}
          >
            {t('dashboard.next')}
          </button>
        </div>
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
