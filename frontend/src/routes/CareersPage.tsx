import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { BenefitsSection } from '../components/home/BenefitsSection.tsx'
import { FaqSection } from '../components/home/FaqSection.tsx'
import { ProcessSection } from '../components/home/ProcessSection.tsx'
import { WhyRideSection } from '../components/home/WhyRideSection.tsx'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { careerLinks } from '../content/siteContent.ts'

export function CareersPage() {
  const { t } = useTranslation()

  return (
    <>
      <PageBanner
        eyebrow={t('careers.eyebrow')}
        title={t('careers.title')}
        text={t('careers.intro')}
      />
      <section className="section">
        <div className="container card-grid">
          {careerLinks.map((item) => (
            <article className="info-card" key={item.to}>
              <h3>{t(item.titleKey)}</h3>
              <p>{t(item.textKey)}</p>
              <Link to={item.to}>{t('careers.open')}</Link>
            </article>
          ))}
        </div>
      </section>
      <BenefitsSection />
      <WhyRideSection />
      <ProcessSection />
      <FaqSection />
    </>
  )
}
