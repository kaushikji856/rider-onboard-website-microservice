import { useTranslation } from 'react-i18next'
import { SectionHeading } from '../ui/SectionHeading.tsx'

type BenefitItem = {
  title: string
  text: string
}

export function BenefitsSection() {
  const { t } = useTranslation()
  const items = t('benefits.items', { returnObjects: true }) as BenefitItem[]

  return (
    <section className="section" id="benefits" aria-labelledby="benefits-title">
      <div className="container">
        <SectionHeading
          id="benefits-title"
          eyebrow={t('benefits.eyebrow')}
          title={t('benefits.title')}
          text={t('benefits.text')}
        />
        <div className="row g-4">
          {items.map((benefit) => (
            <div className="col-md-6 col-xl-3" key={benefit.title}>
              <article className="info-card">
                <h3>{benefit.title}</h3>
                <p>{benefit.text}</p>
              </article>
            </div>
          ))}
        </div>
      </div>
    </section>
  )
}
