import { useTranslation } from 'react-i18next'
import { useAdminAuth } from '../../features/admin/AdminAuthContext.tsx'

export function AdminSettingsPage() {
  const { t } = useTranslation()
  const { admin } = useAdminAuth()

  return (
    <section>
      <div className="admin-page-heading">
        <p className="section-eyebrow">{t('dashboard.eyebrow')}</p>
        <h1>{t('dashboard.settingsTitle')}</h1>
        <p>{t('dashboard.settingsIntro')}</p>
      </div>
      <article className="admin-panel">
        <h2>{t('dashboard.profileSection')}</h2>
        <dl>
          <div>
            <dt>{t('admin.profileName')}</dt>
            <dd>{admin?.fullName}</dd>
          </div>
          <div>
            <dt>{t('admin.email')}</dt>
            <dd>{admin?.email}</dd>
          </div>
          <div>
            <dt>{t('admin.profileRole')}</dt>
            <dd>{admin?.role}</dd>
          </div>
        </dl>
      </article>
    </section>
  )
}
