import { Navigate, useLocation } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import type { ReactNode } from 'react'
import { useAdminAuth } from '../../features/admin/AdminAuthContext.tsx'

export function ProtectedRoute({ children }: { children: ReactNode }) {
  const { t } = useTranslation()
  const location = useLocation()
  const { status } = useAdminAuth()

  if (status === 'loading') {
    return (
      <section className="placeholder-page admin-page">
        <div className="container">
          <p className="form-notice" role="status">
            {t('admin.restoring')}
          </p>
        </div>
      </section>
    )
  }

  if (status !== 'authenticated') {
    return <Navigate to="/admin/login" replace state={{ from: location.pathname }} />
  }

  return children
}
