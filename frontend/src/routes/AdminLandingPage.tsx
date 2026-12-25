import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useNavigate } from 'react-router-dom'
import { fetchCurrentAdmin } from '../features/admin/adminAuth.ts'
import { markLoggedOutNotice } from '../features/admin/adminSession.ts'
import { useAdminAuth } from '../features/admin/AdminAuthContext.tsx'

export function AdminLandingPage() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const { admin, logout } = useAdminAuth()
  const [signingOut, setSigningOut] = useState(false)

  useEffect(() => {
    void fetchCurrentAdmin()
  }, [])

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
    <section className="placeholder-page admin-page">
      <div className="container">
        <div className="admin-card">
          <p className="section-eyebrow">{t('admin.eyebrow')}</p>
          <h1>{t('admin.landingTitle')}</h1>
          <p>{t('admin.landingIntro')}</p>
          {admin ? (
            <dl className="admin-profile">
              <div>
                <dt>{t('admin.profileName')}</dt>
                <dd>{admin.fullName}</dd>
              </div>
              <div>
                <dt>{t('admin.email')}</dt>
                <dd>{admin.email}</dd>
              </div>
              <div>
                <dt>{t('admin.profileRole')}</dt>
                <dd>{admin.role}</dd>
              </div>
            </dl>
          ) : null}
          <button className="btn btn-apply" type="button" onClick={() => void handleLogout()} disabled={signingOut}>
            {signingOut ? t('admin.loggingOut') : t('admin.logout')}
          </button>
          <Link to="/">{t('admin.returnToSite')}</Link>
        </div>
      </div>
    </section>
  )
}
