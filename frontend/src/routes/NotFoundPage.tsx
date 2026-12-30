import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { PageBanner } from '../components/ui/PageBanner.tsx'

export function NotFoundPage() {
  const { t } = useTranslation()

  return (
    <>
      <PageBanner
        eyebrow={t('notFound.eyebrow')}
        title={t('notFound.title')}
        text={t('notFound.text')}
      />
      <section className="section">
        <div className="container">
          <p className="page-back">
            <Link className="btn btn-apply" to="/">
              {t('notFound.home')}
            </Link>
          </p>
        </div>
      </section>
    </>
  )
}
