import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { LanguageSwitcher } from '../layout/LanguageSwitcher.tsx'
import { useAdminAuth } from '../../features/admin/AdminAuthContext.tsx'
import { markLoggedOutNotice } from '../../features/admin/adminSession.ts'

const NAV_ITEMS = [
  { to: '/admin', key: 'dashboard.nav.dashboard', end: true },
  { to: '/admin/applications', key: 'dashboard.nav.applications', end: true },
  { to: '/admin/enquiries', key: 'dashboard.nav.enquiries', end: true },
  { to: '/admin/applications?status=SUBMITTED', key: 'dashboard.nav.newApplications' },
  { to: '/admin/applications?status=UNDER_REVIEW', key: 'dashboard.nav.underReview' },
  { to: '/admin/applications?status=SHORTLISTED', key: 'dashboard.nav.shortlisted' },
  { to: '/admin/applications?status=APPROVED', key: 'dashboard.nav.approved' },
  { to: '/admin/applications?status=REJECTED', key: 'dashboard.nav.rejected' },
  { to: '/admin/notifications', key: 'dashboard.nav.notifications' },
  { to: '/admin/analytics', key: 'dashboard.nav.analytics' },
  { to: '/admin/settings', key: 'dashboard.nav.settings' },
] as const

export function AdminLayout() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const { admin, logout } = useAdminAuth()
  const [menuOpen, setMenuOpen] = useState(false)
  const [signingOut, setSigningOut] = useState(false)

  async function handleLogout() {
    setSigningOut(true)
    try {
      await logout()
      markLoggedOutNotice()
      navigate('/admin/login', { replace: true })
    } finally {
      setSigningOut(false)
    }
  }

  return (
    <div className="admin-shell">
      <aside className={`admin-sidebar ${menuOpen ? 'is-open' : ''}`}>
        <div className="admin-sidebar-brand">
          <img
            className="admin-sidebar-logo"
            src="/images/octafleets-logo-header.jpg"
            alt=""
            width="220"
            height="124"
          />
          <strong>{t('brand.name')}</strong>
        </div>
        <nav className="admin-nav" aria-label={t('dashboard.navLabel')}>
          {NAV_ITEMS.map((item) => (
            <NavLink
              key={item.key}
              to={item.to}
              end={'end' in item ? item.end : false}
              className={({ isActive }) => (isActive ? 'is-active' : undefined)}
              onClick={() => setMenuOpen(false)}
            >
              {t(item.key)}
            </NavLink>
          ))}
        </nav>
      </aside>

      <div className="admin-main">
        <header className="admin-header">
          <button
            className="admin-menu-toggle"
            type="button"
            aria-expanded={menuOpen}
            onClick={() => setMenuOpen((open) => !open)}
          >
            {menuOpen ? t('dashboard.closeMenu') : t('dashboard.openMenu')}
          </button>
          <div className="admin-header-brand">
            <strong>{t('dashboard.title')}</strong>
          </div>
          <div className="admin-header-tools">
            <LanguageSwitcher />
            <div className="admin-header-profile">
              <span>{admin?.fullName}</span>
              <small>{admin?.email}</small>
            </div>
            <button className="btn btn-apply" type="button" onClick={() => void handleLogout()} disabled={signingOut}>
              {signingOut ? t('admin.loggingOut') : t('admin.logout')}
            </button>
          </div>
        </header>
        <div className="admin-content">
          <Outlet />
        </div>
      </div>
    </div>
  )
}
