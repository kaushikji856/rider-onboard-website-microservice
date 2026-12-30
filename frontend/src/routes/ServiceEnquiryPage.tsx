import { type FormEvent, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, Navigate, useParams } from 'react-router-dom'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { serviceCategories } from '../content/siteContent.ts'
import { sendMobileOtp, verifyMobileOtp } from '../features/application/mobileOtpApi.ts'
import {
  DEFAULT_COUNTRY_CODE,
  isValidMobileNumber,
  mobileHintKey,
  mobileMaxLength,
  normaliseMobileNumber,
} from '../features/application/mobileRules.ts'
import { COUNTRY_CODES } from '../features/application/options.ts'
import {
  readEnquiryFailure,
  submitServiceEnquiry,
  type EnquiryErrors,
} from '../features/enquiry/enquiryApi.ts'
import { translateErrors, translateMessage } from '../i18n/translateMessage.ts'

type ServiceItem = {
  title: string
  text: string
}

type EnquiryForm = {
  fullName: string
  company: string
  email: string
  countryCode: string
  mobileNumber: string
  message: string
}

const EMPTY_FORM: EnquiryForm = {
  fullName: '',
  company: '',
  email: '',
  countryCode: DEFAULT_COUNTRY_CODE,
  mobileNumber: '',
  message: '',
}

export function ServiceEnquiryPage() {
  const { t, i18n } = useTranslation()
  const { category, item } = useParams()
  const match = serviceCategories.find((entry) => entry.slug === category)
  const itemIndex = match?.items.findIndex((entry) => entry.slug === item) ?? -1
  const items = match ? (t(match.itemsKey, { returnObjects: true }) as ServiceItem[]) : []
  const selected = itemIndex >= 0 ? items[itemIndex] : undefined
  const selectedMeta = itemIndex >= 0 ? match?.items[itemIndex] : undefined
  const [form, setForm] = useState<EnquiryForm>(EMPTY_FORM)
  const [errors, setErrors] = useState<EnquiryErrors>({})
  const [otp, setOtp] = useState('')
  const [otpSent, setOtpSent] = useState(false)
  const [otpBusy, setOtpBusy] = useState(false)
  const [mobileVerified, setMobileVerified] = useState(false)
  const [verificationToken, setVerificationToken] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [submitMessage, setSubmitMessage] = useState('')
  const [enquiryReference, setEnquiryReference] = useState('')
  const preferredLanguage = i18n.language === 'ar' ? 'ar' : 'en'
  const visibleErrors = translateErrors(t, errors)
  const mobileHint = t('form.mobileHint', { rule: t(mobileHintKey(form.countryCode)) })

  if (!match || !selected || !selectedMeta) {
    return <Navigate to="/services" replace />
  }

  if ('applyPath' in selectedMeta && selectedMeta.applyPath) {
    return <Navigate to={selectedMeta.applyPath} replace />
  }

  const categorySlug = match.slug
  const itemSlug = selectedMeta.slug

  function resetMobileVerification() {
    setOtp('')
    setOtpSent(false)
    setMobileVerified(false)
    setVerificationToken('')
  }

  function updateField<K extends keyof EnquiryForm>(field: K, value: EnquiryForm[K]) {
    setForm((current) => ({ ...current, [field]: value }))
    if (field === 'countryCode' || field === 'mobileNumber') {
      resetMobileVerification()
    }
    setErrors((current) => {
      if (!current[field as keyof EnquiryErrors] && current.mobileOtp === undefined) {
        return current
      }
      const next = { ...current }
      delete next[field as keyof EnquiryErrors]
      if (field === 'countryCode' || field === 'mobileNumber') {
        delete next.mobileOtp
      }
      return next
    })
    setSubmitMessage('')
  }

  async function handleSendOtp() {
    if (!isValidMobileNumber(form.countryCode, form.mobileNumber)) {
      setErrors((current) => ({
        ...current,
        mobileNumber: form.mobileNumber.trim() ? mobileHintKey(form.countryCode) : 'validation.mobileRequired',
      }))
      return
    }
    setOtpBusy(true)
    setSubmitMessage('')
    try {
      await sendMobileOtp(form.countryCode, normaliseMobileNumber(form.mobileNumber), preferredLanguage)
      setOtp('')
      setOtpSent(true)
      setMobileVerified(false)
      setVerificationToken('')
      setErrors((current) => {
        const next = { ...current }
        delete next.mobileNumber
        delete next.mobileOtp
        return next
      })
    } catch (error) {
      const failure = readEnquiryFailure(error)
      setErrors((current) => ({ ...current, ...failure.errors }))
      setSubmitMessage(translateMessage(t, failure.message))
    } finally {
      setOtpBusy(false)
    }
  }

  async function verifyCurrentOtp(): Promise<string | null> {
    if (!/^\d{6}$/.test(otp)) {
      setErrors((current) => ({ ...current, mobileOtp: 'validation.mobileOtpInvalid' }))
      return null
    }
    setOtpBusy(true)
    try {
      const verified = await verifyMobileOtp(
        form.countryCode,
        normaliseMobileNumber(form.mobileNumber),
        otp,
      )
      setMobileVerified(true)
      setVerificationToken(verified.verificationToken)
      setErrors((current) => {
        const next = { ...current }
        delete next.mobileOtp
        return next
      })
      return verified.verificationToken
    } catch (error) {
      const failure = readEnquiryFailure(error)
      setErrors((current) => ({
        ...current,
        ...failure.errors,
        mobileOtp: failure.errors.mobileOtp ?? 'validation.mobileOtpIncorrect',
      }))
      setSubmitMessage(translateMessage(t, failure.message))
      return null
    } finally {
      setOtpBusy(false)
    }
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const nextErrors: EnquiryErrors = {}
    if (!form.fullName.trim()) {
      nextErrors.fullName = 'services.enquiry.fullNameRequired'
    }
    if (!form.email.trim()) {
      nextErrors.email = 'services.enquiry.emailRequired'
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
      nextErrors.email = 'services.enquiry.emailInvalid'
    }
    if (!form.mobileNumber.trim()) {
      nextErrors.mobileNumber = 'validation.mobileRequired'
    } else if (!isValidMobileNumber(form.countryCode, form.mobileNumber)) {
      nextErrors.mobileNumber = mobileHintKey(form.countryCode)
    }
    if (!form.message.trim()) {
      nextErrors.message = 'services.enquiry.messageRequired'
    }

    let token = verificationToken
    if (!mobileVerified || !token) {
      if (!nextErrors.mobileNumber && /^\d{6}$/.test(otp)) {
        token = (await verifyCurrentOtp()) ?? ''
      }
      if (!token) {
        nextErrors.mobileOtp = nextErrors.mobileOtp ?? 'validation.mobileOtpRequired'
      }
    }

    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors)
      return
    }

    setSubmitting(true)
    setSubmitMessage('')
    try {
      const submitted = await submitServiceEnquiry({
        serviceCategory: categorySlug,
        serviceItem: itemSlug,
        fullName: form.fullName.trim(),
        company: form.company.trim(),
        email: form.email.trim(),
        countryCode: form.countryCode,
        mobileNumber: normaliseMobileNumber(form.mobileNumber),
        message: form.message.trim(),
        preferredLanguage,
        mobileVerificationToken: token,
      })
      setEnquiryReference(submitted.enquiryReference)
    } catch (error) {
      const failure = readEnquiryFailure(error)
      setErrors(failure.errors)
      setSubmitMessage(translateMessage(t, failure.message))
    } finally {
      setSubmitting(false)
    }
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
          {enquiryReference ? (
            <>
              <h2>{t('services.enquiry.savedTitle')}</h2>
              <p>{t('services.enquiry.savedText')}</p>
              <p className="enquiry-reference">
                {t('services.enquiry.reference')}: <strong>{enquiryReference}</strong>
              </p>
            </>
          ) : (
            <form className="application-form" noValidate onSubmit={(event) => void handleSubmit(event)}>
              <h2>{t('services.enquiry.formTitle')}</h2>
              <p className="application-hint">{t('services.enquiry.formIntro')}</p>
              <div className="application-grid">
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.fullName')} *</span>
                  <input
                    className={`form-control ${visibleErrors.fullName ? 'is-invalid' : ''}`}
                    value={form.fullName}
                    autoComplete="name"
                    onChange={(event) => updateField('fullName', event.target.value)}
                  />
                  {visibleErrors.fullName ? <p className="application-error">{visibleErrors.fullName}</p> : null}
                </label>
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.company')}</span>
                  <input
                    className="form-control"
                    value={form.company}
                    autoComplete="organization"
                    onChange={(event) => updateField('company', event.target.value)}
                  />
                </label>
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.email')} *</span>
                  <input
                    className={`form-control ${visibleErrors.email ? 'is-invalid' : ''}`}
                    type="email"
                    autoComplete="email"
                    value={form.email}
                    onChange={(event) => updateField('email', event.target.value)}
                  />
                  {visibleErrors.email ? <p className="application-error">{visibleErrors.email}</p> : null}
                </label>
                <div className="application-phone">
                  <label className="application-field">
                    <span className="form-label">{t('form.countryCode')} *</span>
                    <select
                      className={`form-select ${visibleErrors.countryCode ? 'is-invalid' : ''}`}
                      value={form.countryCode}
                      onChange={(event) => updateField('countryCode', event.target.value)}
                    >
                      {COUNTRY_CODES.map((code) => (
                        <option key={code.value} value={code.value}>
                          {code.value} {t(`options.countries.${code.country}`)}
                        </option>
                      ))}
                    </select>
                  </label>
                  <label className="application-field">
                    <span className="form-label">{t('services.enquiry.mobile')} *</span>
                    <input
                      className={`form-control ${visibleErrors.mobileNumber ? 'is-invalid' : ''}`}
                      type="tel"
                      inputMode="numeric"
                      autoComplete="tel-national"
                      maxLength={mobileMaxLength(form.countryCode)}
                      value={form.mobileNumber}
                      onChange={(event) =>
                        updateField(
                          'mobileNumber',
                          normaliseMobileNumber(event.target.value).slice(0, mobileMaxLength(form.countryCode)),
                        )
                      }
                    />
                    <p className="application-hint">{mobileHint}</p>
                    {visibleErrors.mobileNumber ? (
                      <p className="application-error">{visibleErrors.mobileNumber}</p>
                    ) : null}
                  </label>
                </div>
                <div className="application-otp">
                  <div className="application-otp-actions">
                    <button
                      className="btn btn-ghost-dark"
                      type="button"
                      onClick={() => void handleSendOtp()}
                      disabled={otpBusy || mobileVerified}
                    >
                      {otpSent ? t('apply.resendOtp') : t('apply.sendOtp')}
                    </button>
                    {mobileVerified ? (
                      <p className="application-otp-verified">{t('apply.mobileVerified')}</p>
                    ) : null}
                  </div>
                  {!mobileVerified ? (
                    <>
                      {import.meta.env.DEV ? <p className="application-hint">{t('apply.otpDevHint')}</p> : null}
                      <label className="application-field">
                        <span className="form-label">{t('form.mobileOtp')} *</span>
                        <div className="application-otp-verify">
                          <input
                            className={`form-control ${visibleErrors.mobileOtp ? 'is-invalid' : ''}`}
                            inputMode="numeric"
                            autoComplete="one-time-code"
                            maxLength={6}
                            value={otp}
                            onChange={(event) =>
                              setOtp(normaliseMobileNumber(event.target.value).slice(0, 6))
                            }
                          />
                          <button
                            className="btn btn-apply"
                            type="button"
                            onClick={() => void verifyCurrentOtp()}
                            disabled={otpBusy}
                          >
                            {t('apply.verifyOtp')}
                          </button>
                        </div>
                        {visibleErrors.mobileOtp ? (
                          <p className="application-error">{visibleErrors.mobileOtp}</p>
                        ) : (
                          <p className="application-hint">{t('apply.otpRequiredHint')}</p>
                        )}
                      </label>
                    </>
                  ) : null}
                </div>
                <label className="application-field">
                  <span className="form-label">{t('services.enquiry.message')} *</span>
                  <textarea
                    className={`form-control ${visibleErrors.message ? 'is-invalid' : ''}`}
                    rows={5}
                    value={form.message}
                    onChange={(event) => updateField('message', event.target.value)}
                  />
                  {visibleErrors.message ? <p className="application-error">{visibleErrors.message}</p> : null}
                </label>
              </div>
              {submitMessage ? (
                <p className="form-notice" role="alert">
                  {submitMessage}
                </p>
              ) : null}
              <div className="application-actions">
                <button className="btn btn-apply" type="submit" disabled={submitting || otpBusy}>
                  {submitting ? t('services.enquiry.submitting') : t('services.enquiry.submit')}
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
