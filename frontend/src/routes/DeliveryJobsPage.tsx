import { useTranslation } from 'react-i18next'
import { WhyRideSection } from '../components/home/WhyRideSection.tsx'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { ApplyLink } from '../components/ui/ApplyLink.tsx'

export function DeliveryJobsPage() {
  const { t } = useTranslation()
  const points = t('careers.driverJobs.points', { returnObjects: true }) as string[]

  return (
    <>
      <PageBanner
        eyebrow={t('careers.eyebrow')}
        title={t('careers.driverJobs.title')}
        text={t('careers.driverJobs.intro')}
      />
      <section className="section">
        <div className="container">
          <ul className="requirement-list">
            {points.map((point) => (
              <li key={point}>{point}</li>
            ))}
          </ul>
          <ApplyLink className="mt-4">{t('nav.applyOnline')}</ApplyLink>
        </div>
      </section>
      <WhyRideSection />
    </>
  )
}
