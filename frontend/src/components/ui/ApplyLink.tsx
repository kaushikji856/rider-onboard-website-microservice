import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'

type ApplyLinkProps = {
  className?: string
  children?: string
}

export function ApplyLink({ className = '', children }: ApplyLinkProps) {
  const { t } = useTranslation()

  return (
    <Link className={`btn btn-apply ${className}`.trim()} to="/apply">
      {children ?? t('nav.applyNow')}
    </Link>
  )
}
