import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { SectionHeading } from '../components/ui/SectionHeading.tsx'

type PartnerItem = {
  title: string
  text: string
}

export function PartnersPage() {
  const { t } = useTranslation()
  const items = t('partners.items', { returnObjects: true }) as PartnerItem[]

  return (
    <>
      <PageBanner
        eyebrow={t('partners.eyebrow')}
        title={t('partners.title')}
        text={t('partners.intro')}
      />
      <section className="section">
        <div className="container">
          <SectionHeading
            id="partners-title"
            eyebrow={t('partners.workEyebrow')}
            title={t('partners.workTitle')}
            text={t('partners.workText')}
          />
          <div className="card-grid">
            {items.map((item) => (
              <article className="info-card" key={item.title}>
                <h3>{item.title}</h3>
                <p>{item.text}</p>
              </article>
            ))}
          </div>
          <p className="page-back">
            <Link className="btn btn-apply" to="/contact">
              {t('partners.contact')}
            </Link>
          </p>
        </div>
      </section>
    </>
  )
}
