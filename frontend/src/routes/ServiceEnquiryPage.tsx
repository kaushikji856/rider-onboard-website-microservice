import { type FormEvent, useMemo, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, Navigate, useParams } from 'react-router-dom'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { contactDetails, serviceCategories } from '../content/siteContent.ts'

type ServiceItem = {
  title: string
  text: string
}

type EnquiryForm = {
  fullName: string
  company: string
  email: string
  mobile: string
  message: string
}

const EMPTY_FORM: EnquiryForm = {
  fullName: '',
  company: '',
  email: '',
  mobile: '',
  message: '',
}

export function ServiceEnquiryPage() {
  const { t } = useTranslation()
  const { category, item } = useParams()
  const match = serviceCategories.find((entry) => entry.slug === category)
  const itemIndex = match?.items.findIndex((entry) => entry.slug === item) ?? -1
  const items = match ? (t(match.itemsKey, { returnObjects: true }) as ServiceItem[]) : []
  const selected = itemIndex >= 0 ? items[itemIndex] : undefined
  const selectedMeta = itemIndex >= 0 ? match?.items[itemIndex] : undefined
  const [form, setForm] = useState<EnquiryForm>(EMPTY_FORM)
  const [errors, setErrors] = useState<Partial<Record<keyof EnquiryForm, string>>>({})
  const [submitted, setSubmitted] = useState(false)

  const mailtoHref = useMemo(() => {
    if (!selected) {
      return `mailto:${contactDetails.email}`
    }
    const subject = encodeURIComponent(`${t('services.enquiry.subject')}: ${selected.title}`)
    const body = encodeURIComponent(
      [
        `${t('services.enquiry.service')}: ${selected.title}`,
        `${t('services.enquiry.fullName')}: ${form.fullName}`,
        `${t('services.enquiry.company')}: ${form.company}`,
        `${t('services.enquiry.email')}: ${form.email}`,
        `${t('services.enquiry.mobile')}: ${form.mobile}`,
        '',
        form.message,
      ].join('\n'),
    )
    return `mailto:${contactDetails.email}?subject=${subject}&body=${body}`
  }, [form, selected, t])

  if (!match || !selected || !selectedMeta) {
    return <Navigate to="/services" replace />
  }

  if ('applyPath' in selectedMeta && selectedMeta.applyPath) {
    return <Navigate to={selectedMeta.applyPath} replace />
  }

  function updateField<K extends keyof EnquiryForm>(field: K, value: EnquiryForm[K]) {
    setForm((current) => ({ ...current, [field]: value }))
    setErrors((current) => {
      if (!current[field]) {
        return current
      }
      const next = { ...current }
      delete next[field]
      return next
    })
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const nextErrors: Partial<Record<keyof EnquiryForm, string>> = {}
    if (!form.fullName.trim()) {
      nextErrors.fullName = t('services.enquiry.fullNameRequired')
    }
    if (!form.email.trim()) {
      nextErrors.email = t('services.enquiry.emailRequired')
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
      nextErrors.email = t('services.enquiry.emailInvalid')
    }
    if (!form.mobile.trim()) {
      nextErrors.mobile = t('services.enquiry.mobileRequired')
    }
    if (!form.message.trim()) {
      nextErrors.message = t('services.enquiry.messageRequired')
    }
    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors)
      return
    }
    setSubmitted(true)
    window.location.href = mailtoHref
  }

  return (
    <>
      <PageBanner
        eyebrow={t(match.titleKey)}
        title={t('services.enquiry.title', { service: selected.title })}
        text={selected.text}
      />
      <section className="section">
        <div className="container vacancy-card">
          {submitted ? (
            <>
              <h2>{t('services.enquiry.readyTitle')}</h2>
              <p>{t('services.enquiry.readyText')}</p>
              <p>
                <a href={mailtoHref}>{t('services.enquiry.openEmail')}</a>
              </p>
            </>
          ) : (
            <form className="application-form" noValidate onSubmit={handleSubmit}>
              <h2>{t('services.enquiry.formTitle')}</h2>
              <p className="application-hint">{t('services.enquiry.formIntro')}</p>
              <div className="application-grid">
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.fullName')} *</span>
                  <input
                    className={`form-control ${errors.fullName ? 'is-invalid' : ''}`}
                    value={form.fullName}
                    onChange={(event) => updateField('fullName', event.target.value)}
                  />
                  {errors.fullName ? <p className="application-error">{errors.fullName}</p> : null}
                </label>
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.company')}</span>
                  <input
                    className="form-control"
                    value={form.company}
                    onChange={(event) => updateField('company', event.target.value)}
                  />
                </label>
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.email')} *</span>
                  <input
                    className={`form-control ${errors.email ? 'is-invalid' : ''}`}
                    type="email"
                    value={form.email}
                    onChange={(event) => updateField('email', event.target.value)}
                  />
                  {errors.email ? <p className="application-error">{errors.email}</p> : null}
                </label>
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.mobile')} *</span>
                  <input
                    className={`form-control ${errors.mobile ? 'is-invalid' : ''}`}
                    value={form.mobile}
                    onChange={(event) => updateField('mobile', event.target.value)}
                  />
                  {errors.mobile ? <p className="application-error">{errors.mobile}</p> : null}
                </label>
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.message')} *</span>
                  <textarea
                    className={`form-control ${errors.message ? 'is-invalid' : ''}`}
                    rows={5}
                    value={form.message}
                    onChange={(event) => updateField('message', event.target.value)}
                  />
                  {errors.message ? <p className="application-error">{errors.message}</p> : null}
                </label>
              </div>
              <div className="application-actions">
                <button className="btn btn-apply" type="submit">
                  {t('services.enquiry.submit')}
                </button>
              </div>
            </form>
          )}
          <p className="page-back">
            <Link to={`/services/${match.slug}`}>{t('services.backToCategory')}</Link>
          </p>
        </div>
      </section>
    </>
  )
}
