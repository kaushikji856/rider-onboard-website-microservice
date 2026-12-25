import { useTranslation } from 'react-i18next'
import { SectionHeading } from '../ui/SectionHeading.tsx'

type ReasonItem = {
  title: string
  text: string
}

export function WhyRideSection() {
  const { t } = useTranslation()
  const items = t('whyRide.items', { returnObjects: true }) as ReasonItem[]

  return (
    <section className="section section-navy" id="why-ride" aria-labelledby="why-ride-title">
      <div className="container why-grid">
        <figure className="why-media">
          <img
            src="/images/rider-city.jpg"
            alt={t('whyRide.imageAlt')}
            width="1280"
            height="720"
          />
        </figure>
        <div>
          <SectionHeading
            id="why-ride-title"
            eyebrow={t('whyRide.eyebrow')}
            title={t('whyRide.title')}
            text={t('whyRide.text')}
          />
          <div className="reason-list">
            {items.map((reason) => (
              <article key={reason.title}>
                <h3>{reason.title}</h3>
                <p>{reason.text}</p>
              </article>
            ))}
          </div>
        </div>
      </div>
    </section>
  )
}
