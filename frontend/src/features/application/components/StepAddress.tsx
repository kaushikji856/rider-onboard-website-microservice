import { useTranslation } from 'react-i18next'
import { COUNTRIES } from '../options.ts'
import type { ApplicationErrors, ApplicationFormData } from '../types.ts'
import { FormField, fieldDescribedBy } from './FormField.tsx'

type StepProps = {
  data: ApplicationFormData
  errors: ApplicationErrors
  onChange: <K extends keyof ApplicationFormData>(field: K, value: ApplicationFormData[K]) => void
}

export function StepAddress({ data, errors, onChange }: StepProps) {
  const { t } = useTranslation()

  return (
    <div className="application-grid">
      <FormField id="country" label={t('form.country')} error={errors.country} required>
        <select
          id="country"
          className={`form-select ${errors.country ? 'is-invalid' : ''}`}
          value={data.country}
          autoComplete="country-name"
          aria-invalid={Boolean(errors.country)}
          aria-describedby={fieldDescribedBy('country', errors.country)}
          aria-required="true"
          onChange={(event) => onChange('country', event.target.value)}
        >
          <option value="">{t('form.selectCountry')}</option>
          {COUNTRIES.map((country) => (
            <option key={country} value={country}>
              {t(`options.countries.${country}`)}
            </option>
          ))}
        </select>
      </FormField>

      <FormField id="city" label={t('form.city')} error={errors.city} required>
        <input
          id="city"
          className={`form-control ${errors.city ? 'is-invalid' : ''}`}
          value={data.city}
          autoComplete="address-level2"
          aria-invalid={Boolean(errors.city)}
          aria-describedby={fieldDescribedBy('city', errors.city)}
          aria-required="true"
          onChange={(event) => onChange('city', event.target.value)}
        />
      </FormField>

      <FormField
        id="residentialAddress"
        label={t('form.residentialAddress')}
        error={errors.residentialAddress}
        required
      >
        <textarea
          id="residentialAddress"
          className={`form-control ${errors.residentialAddress ? 'is-invalid' : ''}`}
          rows={4}
          value={data.residentialAddress}
          autoComplete="street-address"
          aria-invalid={Boolean(errors.residentialAddress)}
          aria-describedby={fieldDescribedBy('residentialAddress', errors.residentialAddress)}
          aria-required="true"
          onChange={(event) => onChange('residentialAddress', event.target.value)}
        />
      </FormField>
    </div>
  )
}
