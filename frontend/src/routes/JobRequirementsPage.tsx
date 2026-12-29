import { RequirementsSection } from '../components/home/RequirementsSection.tsx'
import { useTranslation } from 'react-i18next'
import { PageBanner } from '../components/ui/PageBanner.tsx'

export function JobRequirementsPage() {
  const { t } = useTranslation()

  return (
    <>
      <PageBanner
        eyebrow={t('careers.eyebrow')}
        title={t('careers.requirements.title')}
        text={t('careers.requirements.intro')}
      />
      <RequirementsSection />
    </>
  )
}
