import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'

type SuccessConfirmationProps = {
  applicationReference: string
}

export function SuccessConfirmation({ applicationReference }: SuccessConfirmationProps) {
  const { t } = useTranslation()

  return (
    <section className="application-success" aria-labelledby="application-success-title">
      <p className="section-eyebrow">{t('submission.successEyebrow')}</p>
      <h2 id="application-success-title">{t('submission.successTitle')}</h2>
      <p>{t('submission.successText')}</p>
      <p className="application-reference">
        {t('submission.reference')}
        <strong>{applicationReference}</strong>
      </p>
      <Link className="btn btn-apply" to="/">
        {t('submission.returnHome')}
      </Link>
    </section>
  )
}
