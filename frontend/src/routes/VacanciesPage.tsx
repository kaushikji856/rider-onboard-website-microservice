import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { ApplyLink } from '../components/ui/ApplyLink.tsx'

export function VacanciesPage() {
  const { t } = useTranslation()

  return (
    <>
      <PageBanner
        eyebrow={t('careers.eyebrow')}
        title={t('careers.vacancies.title')}
        text={t('careers.vacancies.intro')}
      />
      <section className="section">
        <div className="container">
          <article className="vacancy-card">
            <p className="section-eyebrow">{t('careers.vacancies.openRole')}</p>
            <h2>{t('careers.driverJobs.title')}</h2>
            <p>{t('careers.vacancies.roleText')}</p>
            <div className="hero-actions">
              <ApplyLink>{t('nav.applyOnline')}</ApplyLink>
              <Link className="btn btn-ghost-dark" to="/careers/delivery-driver-jobs">
                {t('careers.vacancies.viewRole')}
              </Link>
            </div>
          </article>
        </div>
      </section>
    </>
  )
}
