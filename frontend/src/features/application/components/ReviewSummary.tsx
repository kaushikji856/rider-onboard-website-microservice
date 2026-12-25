import { useTranslation } from 'react-i18next'
import type { ApplicationFormData } from '../types.ts'

type ReviewSummaryProps = {
  data: ApplicationFormData
}

export function ReviewSummary({ data }: ReviewSummaryProps) {
  const { t } = useTranslation()

  function display(value: string): string {
    return value.trim() ? value : t('form.notProvided')
  }

  function optionLabel(value: string): string {
    const labels: Record<string, string> = {
      yes: t('options.yes'),
      no: t('options.no'),
      'not-applicable': t('options.notApplicable'),
      'full-time': t('options.fullTime'),
      'part-time': t('options.partTime'),
      bicycle: t('options.bicycle'),
      scooter: t('options.scooter'),
      motorcycle: t('options.motorcycle'),
    }
    return labels[value] ?? display(value)
  }

  function fileName(file: File | null): string {
    return file ? file.name : t('form.notUploaded')
  }

  return (
    <div className="application-review">
      <section>
        <h3>{t('apply.titles.personal')}</h3>
        <dl>
          <div>
            <dt>{t('form.fullLegalName')}</dt>
            <dd>{display(data.fullLegalName)}</dd>
          </div>
          <div>
            <dt>{t('form.dateOfBirth')}</dt>
            <dd>{display(data.dateOfBirth)}</dd>
          </div>
          <div>
            <dt>{t('form.nationality')}</dt>
            <dd>
              {data.nationality
                ? t(`options.nationalities.${data.nationality}`)
                : t('form.notProvided')}
            </dd>
          </div>
          <div>
            <dt>{t('form.mobileNumber')}</dt>
            <dd>
              {data.countryCode} {display(data.mobileNumber)}
            </dd>
          </div>
          <div>
            <dt>{t('form.email')}</dt>
            <dd>{display(data.email)}</dd>
          </div>
        </dl>
      </section>
      <section>
        <h3>{t('apply.titles.address')}</h3>
        <dl>
          <div>
            <dt>{t('form.country')}</dt>
            <dd>{data.country ? t(`options.countries.${data.country}`) : t('form.notProvided')}</dd>
          </div>
          <div>
            <dt>{t('form.city')}</dt>
            <dd>{display(data.city)}</dd>
          </div>
          <div>
            <dt>{t('form.residentialAddress')}</dt>
            <dd>{display(data.residentialAddress)}</dd>
          </div>
        </dl>
      </section>
      <section>
        <h3>{t('apply.titles.professional')}</h3>
        <dl>
          <div>
            <dt>{t('form.previousDeliveryExperience')}</dt>
            <dd>{optionLabel(data.previousDeliveryExperience)}</dd>
          </div>
          <div>
            <dt>{t('form.yearsOfExperience')}</dt>
            <dd>
              {data.previousDeliveryExperience === 'yes'
                ? display(data.yearsOfExperience)
                : t('form.notApplicable')}
            </dd>
          </div>
          <div>
            <dt>{t('form.preferredWorkArrangement')}</dt>
            <dd>{optionLabel(data.preferredWorkArrangement)}</dd>
          </div>
          <div>
            <dt>{t('form.vehicleType')}</dt>
            <dd>{optionLabel(data.vehicleType)}</dd>
          </div>
          <div>
            <dt>{t('form.drivingLicence')}</dt>
            <dd>{optionLabel(data.drivingLicenceAvailability)}</dd>
          </div>
        </dl>
      </section>
      <section>
        <h3>{t('apply.titles.documents')}</h3>
        <dl>
          <div>
            <dt>{t('form.resume')}</dt>
            <dd>{fileName(data.resume)}</dd>
          </div>
          <div>
            <dt>{t('form.profilePhoto')}</dt>
            <dd>{fileName(data.profilePhoto)}</dd>
          </div>
          <div>
            <dt>{t('form.drivingLicenceDocument')}</dt>
            <dd>{fileName(data.drivingLicenceDocument)}</dd>
          </div>
          <div>
            <dt>{t('form.personalDataConsent')}</dt>
            <dd>{data.consent ? t('form.consentGiven') : t('form.consentNotGiven')}</dd>
          </div>
        </dl>
      </section>
    </div>
  )
}
