import { ContactSection } from '../components/home/ContactSection.tsx'
import { useTranslation } from 'react-i18next'
import { PageBanner } from '../components/ui/PageBanner.tsx'

export function ContactPage() {
  const { t } = useTranslation()

  return (
    <>
      <PageBanner
        eyebrow={t('contact.eyebrow')}
        title={t('contact.pageTitle')}
        text={t('contact.pageIntro')}
      />
      <ContactSection />
    </>
  )
}
