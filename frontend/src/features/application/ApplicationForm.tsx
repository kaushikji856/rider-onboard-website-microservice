import { useEffect, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { translateErrors, translateMessage } from '../../i18n/translateMessage.ts'
import { ProgressIndicator } from './components/ProgressIndicator.tsx'
import { ReviewSummary } from './components/ReviewSummary.tsx'
import { StepAddress } from './components/StepAddress.tsx'
import { StepDocuments } from './components/StepDocuments.tsx'
import { StepPersonal } from './components/StepPersonal.tsx'
import { StepProfessional } from './components/StepProfessional.tsx'
import { SuccessConfirmation } from './components/SuccessConfirmation.tsx'
import { readSubmissionFailure, submitApplication } from './submitApplication.ts'
import {
  APPLICATION_STEPS,
  EMPTY_APPLICATION,
  type ApplicationErrors,
  type ApplicationField,
  type ApplicationFormData,
  type ApplicationStepId,
} from './types.ts'
import { validateApplication, validateStep } from './validation.ts'

const STEP_FIELDS: Record<ApplicationStepId, ApplicationField[]> = {
  personal: ['fullLegalName', 'dateOfBirth', 'nationality', 'countryCode', 'mobileNumber', 'email'],
  address: ['country', 'city', 'residentialAddress'],
  professional: [
    'previousDeliveryExperience',
    'yearsOfExperience',
    'preferredWorkArrangement',
    'vehicleType',
    'drivingLicenceAvailability',
  ],
  documents: ['resume', 'profilePhoto', 'drivingLicenceDocument', 'consent'],
  review: [],
}

export function ApplicationForm() {
  const { t, i18n } = useTranslation()
  const [stepIndex, setStepIndex] = useState(0)
  const [data, setData] = useState<ApplicationFormData>(EMPTY_APPLICATION)
  const [errors, setErrors] = useState<ApplicationErrors>({})
  const [submitting, setSubmitting] = useState(false)
  const [submissionMessage, setSubmissionMessage] = useState('')
  const [applicationReference, setApplicationReference] = useState('')
  const headingRef = useRef<HTMLHeadingElement>(null)
  const submittingRef = useRef(false)

  const currentStep = APPLICATION_STEPS[stepIndex]?.id ?? 'personal'
  const completed = applicationReference.length > 0
  const visibleErrors = translateErrors(t, errors)

  useEffect(() => {
    headingRef.current?.focus()
  }, [stepIndex, completed])

  function updateField<K extends keyof ApplicationFormData>(
    field: K,
    value: ApplicationFormData[K],
  ) {
    setData((current) => ({ ...current, [field]: value }))
    setErrors((current) => {
      if (!current[field]) {
        return current
      }
      const next = { ...current }
      delete next[field]
      return next
    })
    setSubmissionMessage('')
  }

  function goBack() {
    if (submittingRef.current) {
      return
    }
    setErrors({})
    setSubmissionMessage('')
    setStepIndex((current) => Math.max(0, current - 1))
  }

  async function goForward() {
    if (submittingRef.current) {
      return
    }

    const stepErrors =
      currentStep === 'review' ? validateApplication(data) : validateStep(currentStep, data)

    if (Object.keys(stepErrors).length > 0) {
      setErrors(stepErrors)
      setSubmissionMessage('')
      focusStepWithErrors(stepErrors)
      return
    }

    if (currentStep !== 'review') {
      setErrors({})
      setSubmissionMessage('')
      setStepIndex((current) => current + 1)
      return
    }

    submittingRef.current = true
    setSubmitting(true)
    setErrors({})
    setSubmissionMessage('')
    try {
      const submitted = await submitApplication(data, i18n.language === 'ar' ? 'ar' : 'en')
      if (!submitted.applicationReference) {
        setSubmissionMessage('submission.unconfirmed')
        return
      }
      setApplicationReference(submitted.applicationReference)
    } catch (error) {
      const failure = readSubmissionFailure(error)
      setErrors(failure.errors)
      setSubmissionMessage(failure.message)
      focusStepWithErrors(failure.errors)
    } finally {
      submittingRef.current = false
      setSubmitting(false)
    }
  }

  function focusStepWithErrors(nextErrors: ApplicationErrors) {
    const fields = Object.keys(nextErrors) as ApplicationField[]
    if (fields.length === 0) {
      return
    }
    const stepIndexWithError = APPLICATION_STEPS.findIndex((step) =>
      STEP_FIELDS[step.id].some((field) => fields.includes(field)),
    )
    if (stepIndexWithError >= 0 && APPLICATION_STEPS[stepIndexWithError]?.id !== 'review') {
      setStepIndex(stepIndexWithError)
    }
  }

  if (completed) {
    return <SuccessConfirmation applicationReference={applicationReference} />
  }

  return (
    <form
      className="application-form"
      noValidate
      aria-busy={submitting}
      onSubmit={(event) => {
        event.preventDefault()
        void goForward()
      }}
    >
      <ProgressIndicator currentStep={currentStep} />
      <h2 ref={headingRef} tabIndex={-1}>
        {t(`apply.titles.${currentStep}`)}
      </h2>
      <p className="application-hint">{t('apply.requiredHint')}</p>

      {currentStep === 'personal' ? (
        <StepPersonal data={data} errors={visibleErrors} onChange={updateField} />
      ) : null}
      {currentStep === 'address' ? (
        <StepAddress data={data} errors={visibleErrors} onChange={updateField} />
      ) : null}
      {currentStep === 'professional' ? (
        <StepProfessional data={data} errors={visibleErrors} onChange={updateField} />
      ) : null}
      {currentStep === 'documents' ? (
        <StepDocuments data={data} errors={visibleErrors} onChange={updateField} />
      ) : null}
      {currentStep === 'review' ? <ReviewSummary data={data} /> : null}

      {submissionMessage ? (
        <p className="application-error" role="alert">
          {translateMessage(t, submissionMessage)}
        </p>
      ) : null}
      {Object.keys(errors).length > 0 ? (
        <p className="application-error" role="alert">
          {t('apply.checkFields')}
        </p>
      ) : null}

      <div className="application-actions">
        {stepIndex > 0 ? (
          <button className="btn btn-ghost-dark" type="button" onClick={goBack} disabled={submitting}>
            {t('apply.back')}
          </button>
        ) : null}
        <button className="btn btn-apply" type="submit" disabled={submitting}>
          {submitting
            ? t('apply.submitting')
            : currentStep === 'review'
              ? t('apply.submit')
              : t('apply.continue')}
        </button>
      </div>
    </form>
  )
}
