import { useTranslation } from 'react-i18next'
import { Link, Navigate, useParams } from 'react-router-dom'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { serviceCategories } from '../content/siteContent.ts'

type ServiceItem = {
  title: string
  text: string
}

export function ServiceCategoryPage() {
  const { t } = useTranslation()
  const { category } = useParams()
  const match = serviceCategories.find((item) => item.slug === category)

  if (!match) {
    return <Navigate to="/services" replace />
  }

  const items = t(match.itemsKey, { returnObjects: true }) as ServiceItem[]

  return (
    <>
      <PageBanner
        eyebrow={t('services.eyebrow')}
        title={t(match.titleKey)}
        text={t(match.textKey)}
      />
      <section className="section">
        <div className="container">
          <div className="card-grid">
            {items.map((item) => (
              <article className="info-card" key={item.title}>
                <h3>{item.title}</h3>
                <p>{item.text}</p>
              </article>
            ))}
          </div>
          <p className="page-back">
            <Link to="/services">{t('services.back')}</Link>
          </p>
        </div>
      </section>
    </>
  )
}
