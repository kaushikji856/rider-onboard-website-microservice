import { useTranslation } from 'react-i18next'
import { COUNTRY_CODES, NATIONALITIES } from '../options.ts'
import type { ApplicationErrors, ApplicationFormData } from '../types.ts'
import { FormField, fieldDescribedBy } from './FormField.tsx'

type StepProps = {
  data: ApplicationFormData
  errors: ApplicationErrors
  onChange: <K extends keyof ApplicationFormData>(field: K, value: ApplicationFormData[K]) => void
}

export function StepPersonal({ data, errors, onChange }: StepProps) {
  const { t } = useTranslation()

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
        <FormField id="countryCode" label={t('form.countryCode')} required>
          <select
            id="countryCode"
            className="form-select"
            value={data.countryCode}
            aria-required="true"
            onChange={(event) => onChange('countryCode', event.target.value)}
          >
            {COUNTRY_CODES.map((code) => (
              <option key={code.value} value={code.value}>
                {code.label}
              </option>
            ))}
          </select>
        </FormField>
        <FormField id="mobileNumber" label={t('form.mobileNumber')} error={errors.mobileNumber} required>
          <input
            id="mobileNumber"
            className={`form-control ${errors.mobileNumber ? 'is-invalid' : ''}`}
            type="tel"
            inputMode="tel"
            autoComplete="tel-national"
            value={data.mobileNumber}
            aria-invalid={Boolean(errors.mobileNumber)}
            aria-describedby={fieldDescribedBy('mobileNumber', errors.mobileNumber)}
            aria-required="true"
            onChange={(event) => onChange('mobileNumber', event.target.value)}
          />
        </FormField>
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
