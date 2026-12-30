import { useEffect, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import {
  fetchAdminEnquiry,
  replyToAdminEnquiry,
  type AdminEnquiryDetails,
} from '../../features/admin/adminEnquiryApi.ts'
import { enquiryServiceLabel } from '../../features/enquiry/enquiryServiceLabel.ts'

export function AdminEnquiryDetailsPage() {
  const { t, i18n } = useTranslation()
  const { id } = useParams()
  const [enquiry, setEnquiry] = useState<AdminEnquiryDetails | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [reply, setReply] = useState('')
  const [replyError, setReplyError] = useState<string | null>(null)
  const [replyBusy, setReplyBusy] = useState(false)
  const [replyNotice, setReplyNotice] = useState<string | null>(null)

  useEffect(() => {
    if (!id) {
      setError(true)
      setLoading(false)
      return
    }
    let cancelled = false
    setLoading(true)
    void fetchAdminEnquiry(id)
      .then((details) => {
        if (!cancelled) {
          setEnquiry(details)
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
  }, [id])

  async function handleReply(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!id) {
      return
    }
    const trimmed = reply.trim()
    if (!trimmed) {
      setReplyError(t('enquiries.replyRequired'))
      return
    }
    if (trimmed.length > 4000) {
      setReplyError(t('enquiries.replyTooLong'))
      return
    }
    setReplyBusy(true)
    setReplyError(null)
    setReplyNotice(null)
    try {
      const updated = await replyToAdminEnquiry(id, trimmed)
      setEnquiry(updated)
      setReply('')
      const latest = updated.replies[updated.replies.length - 1]
      if (latest?.emailStatus === 'SENT') {
        setReplyNotice(t('enquiries.replySent'))
      } else if (latest?.emailStatus === 'FAILED') {
        setReplyNotice(t('enquiries.replySavedEmailFailed'))
      } else {
        setReplyNotice(t('enquiries.replySavedEmailSkipped'))
      }
    } catch {
      setReplyError(t('enquiries.replyError'))
    } finally {
      setReplyBusy(false)
    }
  }

  return (
    <section>
      <div className="admin-page-heading">
        <p className="section-eyebrow">{t('dashboard.eyebrow')}</p>
        <h1>{t('enquiries.detailsTitle')}</h1>
        <Link to="/admin/enquiries">{t('enquiries.backToList')}</Link>
      </div>

      {loading ? <p role="status">{t('dashboard.loading')}</p> : null}
      {error ? (
        <p className="form-notice" role="alert">
          {t('enquiries.detailsError')}
        </p>
      ) : null}

      {enquiry ? (
        <>
          <div className="admin-review-banner">
            <div>
              <p className="section-eyebrow">{t('enquiries.columns.reference')}</p>
              <p className="admin-reference">{enquiry.enquiryReference}</p>
            </div>
            <span className={`status-pill status-${enquiry.status.toLowerCase()}`}>
              {t(`enquiries.status.${enquiry.status}`)}
            </span>
          </div>

          <div className="admin-details-grid">
            <article className="admin-panel">
              <h2>{t('enquiries.contactSection')}</h2>
              <dl>
                <div>
                  <dt>{t('services.enquiry.fullName')}</dt>
                  <dd>{enquiry.fullName}</dd>
                </div>
                <div>
                  <dt>{t('services.enquiry.company')}</dt>
                  <dd>{enquiry.company || t('enquiries.notProvided')}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.email')}</dt>
                  <dd>
                    <a href={`mailto:${enquiry.email}`}>{enquiry.email}</a>
                  </dd>
                </div>
                <div>
                  <dt>{t('services.enquiry.mobile')}</dt>
                  <dd>
                    {enquiry.countryCode} {enquiry.mobileNumber}
                  </dd>
                </div>
              </dl>
            </article>

            <article className="admin-panel">
              <h2>{t('enquiries.enquirySection')}</h2>
              <dl>
                <div>
                  <dt>{t('enquiries.service')}</dt>
                  <dd>{enquiryServiceLabel(enquiry.serviceCategory, enquiry.serviceItem, t)}</dd>
                </div>
                <div>
                  <dt>{t('enquiries.columns.received')}</dt>
                  <dd>{formatDate(enquiry.submittedAt, i18n.language)}</dd>
                </div>
                <div>
                  <dt>{t('enquiries.language')}</dt>
                  <dd>{enquiry.preferredLanguage === 'ar' ? t('language.arabic') : t('language.english')}</dd>
                </div>
              </dl>
            </article>

            <article className="admin-panel admin-panel-wide">
              <h2>{t('enquiries.messageSection')}</h2>
              <p className="enquiry-original-message">{enquiry.message}</p>
            </article>

            <article className="admin-panel admin-panel-wide">
              <h2>{t('enquiries.threadSection')}</h2>
              {enquiry.replies.length === 0 ? (
                <p className="admin-private-note">{t('enquiries.noReplies')}</p>
              ) : (
                <ol className="enquiry-thread">
                  {enquiry.replies.map((item) => (
                    <li key={item.id} className="enquiry-bubble">
                      <div className="enquiry-bubble-meta">
                        <strong>{item.repliedByName}</strong>
                        <span>{formatDate(item.repliedAt, i18n.language)}</span>
                        <span>{t(`enquiries.emailStatus.${item.emailStatus}`)}</span>
                      </div>
                      <p>{item.replyBody}</p>
                    </li>
                  ))}
                </ol>
              )}

              <form className="enquiry-composer" onSubmit={(event) => void handleReply(event)}>
                <label>
                  {t('enquiries.replyLabel')}
                  <textarea
                    rows={5}
                    value={reply}
                    onChange={(event) => setReply(event.target.value)}
                    placeholder={t('enquiries.replyPlaceholder')}
                  />
                </label>
                {replyError ? (
                  <p className="application-error" role="alert">
                    {replyError}
                  </p>
                ) : null}
                {replyNotice ? (
                  <p className="form-notice" role="status">
                    {replyNotice}
                  </p>
                ) : null}
                <button className="btn btn-apply" type="submit" disabled={replyBusy}>
                  {replyBusy ? t('enquiries.replying') : t('enquiries.sendReply')}
                </button>
              </form>
            </article>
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
