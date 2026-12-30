import { useTranslation } from 'react-i18next'
import { mobileHintKey, mobileMaxLength, normaliseMobileNumber } from '../mobileRules.ts'
import { COUNTRY_CODES, NATIONALITIES } from '../options.ts'
import type { ApplicationErrors, ApplicationFormData } from '../types.ts'
import { FormField, fieldDescribedBy } from './FormField.tsx'

type StepProps = {
  data: ApplicationFormData
  errors: ApplicationErrors
  otp: string
  otpSent: boolean
  mobileVerified: boolean
  otpBusy: boolean
  onChange: <K extends keyof ApplicationFormData>(field: K, value: ApplicationFormData[K]) => void
  onOtpChange: (value: string) => void
  onSendOtp: () => void
  onVerifyOtp: () => void
}

export function StepPersonal({
  data,
  errors,
  otp,
  otpSent,
  mobileVerified,
  otpBusy,
  onChange,
  onOtpChange,
  onSendOtp,
  onVerifyOtp,
}: StepProps) {
  const { t } = useTranslation()
  const mobileHint = t('form.mobileHint', { rule: t(mobileHintKey(data.countryCode)) })

  return (
    <div className="application-grid">
      <FormField id="fullLegalName" label={t('form.fullLegalName')} error={errors.fullLegalName} required>
        <input
          id="fullLegalName"
          className={`form-control ${errors.fullLegalName ? 'is-invalid' : ''}`}
          value={data.fullLegalName}
          autoComplete="name"
          aria-invalid={Boolean(errors.fullLegalName)}
          aria-describedby={fieldDescribedBy('fullLegalName', errors.fullLegalName)}
          aria-required="true"
          onChange={(event) => onChange('fullLegalName', event.target.value)}
        />
      </FormField>

      <FormField id="dateOfBirth" label={t('form.dateOfBirth')} error={errors.dateOfBirth} required>
        <input
          id="dateOfBirth"
          className={`form-control ${errors.dateOfBirth ? 'is-invalid' : ''}`}
          type="date"
          value={data.dateOfBirth}
          autoComplete="bday"
          aria-invalid={Boolean(errors.dateOfBirth)}
          aria-describedby={fieldDescribedBy('dateOfBirth', errors.dateOfBirth)}
          aria-required="true"
          onChange={(event) => onChange('dateOfBirth', event.target.value)}
        />
      </FormField>

      <FormField id="nationality" label={t('form.nationality')} error={errors.nationality} required>
        <select
          id="nationality"
          className={`form-select ${errors.nationality ? 'is-invalid' : ''}`}
          value={data.nationality}
          aria-invalid={Boolean(errors.nationality)}
          aria-describedby={fieldDescribedBy('nationality', errors.nationality)}
          aria-required="true"
          onChange={(event) => onChange('nationality', event.target.value)}
        >
          <option value="">{t('form.selectNationality')}</option>
          {NATIONALITIES.map((nationality) => (
            <option key={nationality} value={nationality}>
              {t(`options.nationalities.${nationality}`)}
            </option>
          ))}
        </select>
      </FormField>

      <div className="application-phone">
        <FormField id="countryCode" label={t('form.countryCode')} error={errors.countryCode} required>
          <select
            id="countryCode"
            className={`form-select ${errors.countryCode ? 'is-invalid' : ''}`}
            value={data.countryCode}
            aria-required="true"
            onChange={(event) => onChange('countryCode', event.target.value)}
          >
            {COUNTRY_CODES.map((code) => (
              <option key={code.value} value={code.value}>
                {code.value} {t(`options.countries.${code.country}`)}
              </option>
            ))}
          </select>
        </FormField>
        <FormField
          id="mobileNumber"
          label={t('form.mobileNumber')}
          error={errors.mobileNumber}
          hint={mobileHint}
          required
        >
          <input
            id="mobileNumber"
            className={`form-control ${errors.mobileNumber ? 'is-invalid' : ''}`}
            type="tel"
            inputMode="numeric"
            autoComplete="tel-national"
            maxLength={mobileMaxLength(data.countryCode)}
            value={data.mobileNumber}
            aria-invalid={Boolean(errors.mobileNumber)}
            aria-describedby={fieldDescribedBy('mobileNumber', errors.mobileNumber, mobileHint)}
            aria-required="true"
            onChange={(event) =>
              onChange(
                'mobileNumber',
                normaliseMobileNumber(event.target.value).slice(0, mobileMaxLength(data.countryCode)),
              )
            }
          />
        </FormField>
      </div>

      <div className="application-otp">
        <div className="application-otp-actions">
          <button
            className="btn btn-ghost-dark"
            type="button"
            onClick={onSendOtp}
            disabled={otpBusy || mobileVerified}
          >
            {otpSent ? t('apply.resendOtp') : t('apply.sendOtp')}
          </button>
          {mobileVerified ? <p className="application-otp-verified">{t('apply.mobileVerified')}</p> : null}
        </div>
        {!mobileVerified ? (
          <>
          {import.meta.env.DEV ? <p className="application-hint">{t('apply.otpDevHint')}</p> : null}
          <FormField id="mobileOtp" label={t('form.mobileOtp')} error={errors.mobileOtp} required>
            <div className="application-otp-verify">
              <input
                id="mobileOtp"
                className={`form-control ${errors.mobileOtp ? 'is-invalid' : ''}`}
                inputMode="numeric"
                autoComplete="one-time-code"
                maxLength={6}
                value={otp}
                aria-invalid={Boolean(errors.mobileOtp)}
                aria-describedby={fieldDescribedBy('mobileOtp', errors.mobileOtp)}
                aria-required="true"
                onChange={(event) => onOtpChange(normaliseMobileNumber(event.target.value).slice(0, 6))}
              />
              <button className="btn btn-apply" type="button" onClick={onVerifyOtp} disabled={otpBusy}>
                {t('apply.verifyOtp')}
              </button>
            </div>
          </FormField>
          </>
        ) : errors.mobileOtp ? (
          <p className="application-error" id="mobileOtp-error" role="alert">
            {errors.mobileOtp}
          </p>
        ) : mobileVerified ? null : (
          <p className="application-hint">{t('apply.otpRequiredHint')}</p>
        )}
      </div>

      <FormField id="email" label={t('form.email')} error={errors.email} required>
        <input
          id="email"
          className={`form-control ${errors.email ? 'is-invalid' : ''}`}
          type="email"
          autoComplete="email"
          value={data.email}
          aria-invalid={Boolean(errors.email)}
          aria-describedby={fieldDescribedBy('email', errors.email)}
          aria-required="true"
          onChange={(event) => onChange('email', event.target.value)}
        />
      </FormField>
    </div>
  )
}
