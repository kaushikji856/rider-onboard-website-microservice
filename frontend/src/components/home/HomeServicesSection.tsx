import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { serviceCategories } from '../../content/siteContent.ts'
import { SectionHeading } from '../ui/SectionHeading.tsx'

export function HomeServicesSection() {
  const { t } = useTranslation()

  return (
    <section className="section" id="services" aria-labelledby="home-services-title">
      <div className="container">
        <SectionHeading
          id="home-services-title"
          eyebrow={t('homeServices.eyebrow')}
          title={t('homeServices.title')}
          text={t('homeServices.text')}
        />
        <div className="card-grid">
          {serviceCategories.map((category) => (
            <article className="info-card" key={category.slug}>
              <h3>{t(category.titleKey)}</h3>
              <p>{t(category.textKey)}</p>
              <Link to={`/services/${category.slug}`}>{t('homeServices.view')}</Link>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
