import { useTranslation } from 'react-i18next'
import type { ApplicationErrors, ApplicationFormData } from '../types.ts'
import { FormField, fieldDescribedBy } from './FormField.tsx'

type StepProps = {
  data: ApplicationFormData
  errors: ApplicationErrors
  onChange: <K extends keyof ApplicationFormData>(field: K, value: ApplicationFormData[K]) => void
}

export function StepProfessional({ data, errors, onChange }: StepProps) {
  const { t } = useTranslation()

  return (
    <div className="application-grid">
      <fieldset className="application-fieldset">
        <legend>
          {t('form.previousDeliveryExperience')} <span aria-hidden="true">*</span>
        </legend>
        <div className="application-choice">
          <label>
            <input
              type="radio"
              name="previousDeliveryExperience"
              checked={data.previousDeliveryExperience === 'yes'}
              onChange={() => onChange('previousDeliveryExperience', 'yes')}
            />
            {t('options.yes')}
          </label>
          <label>
            <input
              type="radio"
              name="previousDeliveryExperience"
              checked={data.previousDeliveryExperience === 'no'}
              onChange={() => {
                onChange('previousDeliveryExperience', 'no')
                onChange('yearsOfExperience', '')
              }}
            />
            {t('options.no')}
          </label>
        </div>
        {errors.previousDeliveryExperience ? (
          <p className="application-error" role="alert">
            {errors.previousDeliveryExperience}
          </p>
        ) : null}
      </fieldset>

      {data.previousDeliveryExperience === 'yes' ? (
        <FormField
          id="yearsOfExperience"
          label={t('form.yearsOfExperience')}
          error={errors.yearsOfExperience}
          required
        >
          <input
            id="yearsOfExperience"
            className={`form-control ${errors.yearsOfExperience ? 'is-invalid' : ''}`}
            inputMode="decimal"
            value={data.yearsOfExperience}
            aria-invalid={Boolean(errors.yearsOfExperience)}
            aria-describedby={fieldDescribedBy('yearsOfExperience', errors.yearsOfExperience)}
            aria-required="true"
            onChange={(event) => onChange('yearsOfExperience', event.target.value)}
          />
        </FormField>
      ) : null}

      <FormField
        id="preferredWorkArrangement"
        label={t('form.preferredWorkArrangement')}
        error={errors.preferredWorkArrangement}
        required
      >
        <select
          id="preferredWorkArrangement"
          className={`form-select ${errors.preferredWorkArrangement ? 'is-invalid' : ''}`}
          value={data.preferredWorkArrangement}
          aria-invalid={Boolean(errors.preferredWorkArrangement)}
          aria-describedby={fieldDescribedBy(
            'preferredWorkArrangement',
            errors.preferredWorkArrangement,
          )}
          aria-required="true"
          onChange={(event) =>
            onChange(
              'preferredWorkArrangement',
              event.target.value as ApplicationFormData['preferredWorkArrangement'],
            )
          }
        >
          <option value="">{t('form.selectArrangement')}</option>
          <option value="full-time">{t('options.fullTime')}</option>
          <option value="part-time">{t('options.partTime')}</option>
        </select>
      </FormField>

      <FormField id="vehicleType" label={t('form.vehicleType')} error={errors.vehicleType} required>
        <select
          id="vehicleType"
          className={`form-select ${errors.vehicleType ? 'is-invalid' : ''}`}
          value={data.vehicleType}
          aria-invalid={Boolean(errors.vehicleType)}
          aria-describedby={fieldDescribedBy('vehicleType', errors.vehicleType)}
          aria-required="true"
          onChange={(event) =>
            onChange('vehicleType', event.target.value as ApplicationFormData['vehicleType'])
          }
        >
          <option value="">{t('form.selectVehicle')}</option>
          <option value="bicycle">{t('options.bicycle')}</option>
          <option value="scooter">{t('options.scooter')}</option>
          <option value="motorcycle">{t('options.motorcycle')}</option>
        </select>
      </FormField>

      <FormField
        id="drivingLicenceAvailability"
        label={t('form.drivingLicenceAvailability')}
        error={errors.drivingLicenceAvailability}
        hint={t('form.licenceHint')}
        required
      >
        <select
          id="drivingLicenceAvailability"
          className={`form-select ${errors.drivingLicenceAvailability ? 'is-invalid' : ''}`}
          value={data.drivingLicenceAvailability}
          aria-invalid={Boolean(errors.drivingLicenceAvailability)}
          aria-describedby={fieldDescribedBy(
            'drivingLicenceAvailability',
            errors.drivingLicenceAvailability,
            t('form.licenceHint'),
          )}
          aria-required="true"
          onChange={(event) =>
            onChange(
              'drivingLicenceAvailability',
              event.target.value as ApplicationFormData['drivingLicenceAvailability'],
            )
          }
        >
          <option value="">{t('form.selectOption')}</option>
          <option value="yes">{t('options.yes')}</option>
          <option value="no">{t('options.no')}</option>
          <option value="not-applicable">{t('options.notApplicable')}</option>
        </select>
      </FormField>
    </div>
  )
}
