import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, NavLink, useLocation } from 'react-router-dom'
import { navItems } from '../../content/siteContent.ts'
import { ApplyLink } from '../ui/ApplyLink.tsx'
import { LanguageSwitcher } from './LanguageSwitcher.tsx'

export function SiteHeader() {
  const { t } = useTranslation()
  const location = useLocation()
  const [menuOpen, setMenuOpen] = useState(false)
  const [openGroup, setOpenGroup] = useState<string | null>(null)

  useEffect(() => {
    setMenuOpen(false)
    setOpenGroup(null)
  }, [location.pathname])

  function closeMenu() {
    setMenuOpen(false)
    setOpenGroup(null)
  }

  return (
    <header className="site-header">
      <div className="container site-header-inner">
        <Link className="brand" to="/" onClick={closeMenu}>
          <img
            className="brand-logo"
            src="/images/octafleets-logo-header.jpg"
            alt={t('brand.name')}
            width="168"
            height="56"
          />
        </Link>

        <nav
          id="site-navigation"
          className={`site-nav ${menuOpen ? 'is-open' : ''}`}
          aria-label={t('nav.primary')}
        >
          {navItems.map((item) =>
            'children' in item ? (
              <div
                key={item.to}
                className={`nav-group ${openGroup === item.to ? 'is-open' : ''}`}
              >
                <div className="nav-group-heading">
                  <NavLink to={item.to} onClick={closeMenu}>
                    {t(item.labelKey)}
                  </NavLink>
                  <button
                    className="nav-group-toggle"
                    type="button"
                    aria-expanded={openGroup === item.to}
                    aria-label={t('nav.openSubmenu', { section: t(item.labelKey) })}
                    onClick={() =>
                      setOpenGroup((current) => (current === item.to ? null : item.to))
                    }
                  >
                    <span aria-hidden="true" />
                  </button>
                </div>
                <div className="nav-submenu">
                  {item.children.map((child) => (
                    <NavLink key={child.to} to={child.to} onClick={closeMenu}>
                      {t(child.labelKey)}
                    </NavLink>
                  ))}
                </div>
              </div>
            ) : (
              <NavLink key={item.to} to={item.to} onClick={closeMenu}>
                {t(item.labelKey)}
              </NavLink>
            ),
          )}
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
