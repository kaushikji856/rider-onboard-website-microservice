import { useTranslation } from 'react-i18next'
import { ApplicationForm } from '../features/application/ApplicationForm.tsx'

export function ApplyPage() {
  const { t } = useTranslation()

  return (
    <section className="application-page">
      <div className="container">
        <div className="application-intro">
          <p className="section-eyebrow">{t('apply.eyebrow')}</p>
          <h1>{t('apply.title')}</h1>
          <p>{t('apply.intro')}</p>
        </div>
        <ApplicationForm />
      </div>
    </section>
  )
}
