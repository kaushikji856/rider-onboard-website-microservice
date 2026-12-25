import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, NavLink } from 'react-router-dom'
import { navItems } from '../../content/siteContent.ts'
import { ApplyLink } from '../ui/ApplyLink.tsx'
import { LanguageSwitcher } from './LanguageSwitcher.tsx'

export function SiteHeader() {
  const { t } = useTranslation()
  const [menuOpen, setMenuOpen] = useState(false)

  return (
    <header className="site-header">
      <div className="container site-header-inner">
        <Link className="brand" to="/" onClick={() => setMenuOpen(false)}>
          <span className="brand-mark" aria-hidden="true">
            {t('brand.mark')}
          </span>
          <span>{t('brand.name')}</span>
        </Link>

        <nav
          id="site-navigation"
          className={`site-nav ${menuOpen ? 'is-open' : ''}`}
          aria-label={t('nav.primary')}
        >
          {navItems.map((item) => (
            <a key={item.href} href={item.href} onClick={() => setMenuOpen(false)}>
              {t(item.labelKey)}
            </a>
          ))}
          <NavLink to="/apply" onClick={() => setMenuOpen(false)}>
            {t('nav.application')}
          </NavLink>
          <ApplyLink className="header-apply" />
        </nav>

        <div className="header-tools">
          <LanguageSwitcher />
          <button
            className="menu-toggle"
            type="button"
            aria-expanded={menuOpen}
            aria-controls="site-navigation"
            onClick={() => setMenuOpen((open) => !open)}
          >
            <span className="visually-hidden">
              {menuOpen ? t('nav.closeMenu') : t('nav.openMenu')}
            </span>
            <span aria-hidden="true" />
            <span aria-hidden="true" />
            <span aria-hidden="true" />
          </button>
        </div>
      </div>
    </header>
  )
}
