import { useTranslation } from 'react-i18next'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { SectionHeading } from '../components/ui/SectionHeading.tsx'

type AboutItem = {
  title: string
  text: string
}

export function AboutPage() {
  const { t } = useTranslation()
  const items = t('about.items', { returnObjects: true }) as AboutItem[]

  return (
    <>
      <PageBanner
        eyebrow={t('about.eyebrow')}
        title={t('about.title')}
        text={t('about.intro')}
      />
      <section className="section">
        <div className="container">
          <SectionHeading
            id="about-focus-title"
            eyebrow={t('about.focusEyebrow')}
            title={t('about.focusTitle')}
            text={t('about.focusText')}
          />
          <div className="card-grid">
            {items.map((item) => (
              <article className="info-card" key={item.title}>
                <h3>{item.title}</h3>
                <p>{item.text}</p>
              </article>
            ))}
          </div>
        </div>
      </section>
    </>
  )
}
