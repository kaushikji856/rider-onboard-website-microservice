import { useTranslation } from 'react-i18next'
import { PageBanner } from '../components/ui/PageBanner.tsx'
import { ApplyLink } from '../components/ui/ApplyLink.tsx'

export function UploadCvPage() {
  const { t } = useTranslation()

  return (
    <>
      <PageBanner
        eyebrow={t('careers.eyebrow')}
        title={t('careers.uploadCv.title')}
        text={t('careers.uploadCv.intro')}
      />
      <section className="section">
        <div className="container vacancy-card">
          <h2>{t('careers.uploadCv.howTitle')}</h2>
          <p>{t('careers.uploadCv.howText')}</p>
          <ApplyLink>{t('nav.applyOnline')}</ApplyLink>
        </div>
      </section>
    </>
  )
}
