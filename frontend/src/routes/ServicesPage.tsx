import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { serviceActionPath, serviceCategories } from '../content/siteContent.ts'

type ServiceItem = {
  title: string
  text: string
}

export function ServicesPage() {
  const { t } = useTranslation()

  return (
    <>
      <PageBanner
        eyebrow={t('services.eyebrow')}
        title={t('services.title')}
        text={t('services.intro')}
      />
      <section className="section">
        <div className="container service-stack">
          {serviceCategories.map((category) => {
            const items = t(category.itemsKey, { returnObjects: true }) as ServiceItem[]
            return (
              <article className="service-panel" key={category.slug}>
                <div>
                  <h2>{t(category.titleKey)}</h2>
                  <p>{t(category.textKey)}</p>
                  <Link to={`/services/${category.slug}`}>{t('services.viewCategory')}</Link>
                </div>
                <ul>
                  {items.map((item, index) => {
                    const meta = category.items[index]
                    const applyPath = meta && 'applyPath' in meta ? meta.applyPath : undefined
                    return (
                      <li key={item.title}>
                        <strong>{item.title}</strong>
                        <span>{item.text}</span>
                        {meta ? (
                          <Link to={serviceActionPath(category.slug, meta.slug, applyPath)}>
                            {applyPath ? t('services.applyOnline') : t('services.enquire')}
                          </Link>
                        ) : null}
                      </li>
                    )
                  })}
                </ul>
              </article>
            )
          })}
        </div>
      </section>
    </>
  )
}
