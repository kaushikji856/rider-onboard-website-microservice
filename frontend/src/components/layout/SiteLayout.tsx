import type { ReactNode } from 'react'
import { useTranslation } from 'react-i18next'
import { SiteAssistant } from '../assistant/SiteAssistant.tsx'
import { SiteFooter } from './SiteFooter.tsx'
import { SiteHeader } from './SiteHeader.tsx'

type SiteLayoutProps = {
  children: ReactNode
}

export function SiteLayout({ children }: SiteLayoutProps) {
  const { t } = useTranslation()

  return (
    <div className="site-shell">
      <a className="skip-link" href="#main-content">
        {t('nav.skipToContent')}
      </a>
      <SiteHeader />
      <main id="main-content">{children}</main>
      <SiteFooter />
      <SiteAssistant />
    </div>
  )
}
