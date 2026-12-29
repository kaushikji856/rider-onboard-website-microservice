import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { ApplyLink } from '../ui/ApplyLink.tsx'
import { SectionHeading } from '../ui/SectionHeading.tsx'

export function HomeCareersSection() {
  const { t } = useTranslation()

  return (
    <section className="section section-mist" id="careers" aria-labelledby="home-careers-title">
      <div className="container careers-teaser">
        <SectionHeading
          id="home-careers-title"
          eyebrow={t('homeCareers.eyebrow')}
          title={t('homeCareers.title')}
          text={t('homeCareers.text')}
        />
        <div className="hero-actions">
          <ApplyLink>{t('nav.applyOnline')}</ApplyLink>
          <Link className="btn btn-ghost-dark" to="/careers">
            {t('homeCareers.view')}
          </Link>
        </div>
      </div>
    </section>
  )
}
