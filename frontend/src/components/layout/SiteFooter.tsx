import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { contactDetails, navItems } from '../../content/siteContent.ts'

export function SiteFooter() {
  const { t } = useTranslation()

  return (
    <footer className="site-footer">
      <div className="container footer-grid">
        <div>
          <img
            className="footer-logo"
            src="/images/octafleets-logo-header.jpg"
            alt={t('brand.name')}
            width="180"
            height="60"
          />
          <p>{t('footer.summary')}</p>
        </div>
        <div>
          <p className="footer-heading">{t('footer.explore')}</p>
          <ul>
            {navItems.map((item) => (
              <li key={item.to}>
                <Link to={item.to}>{t(item.labelKey)}</Link>
              </li>
            ))}
            <li>
              <Link to="/apply">{t('nav.applyOnline')}</Link>
            </li>
          </ul>
        </div>
        <div>
          <p className="footer-heading">{t('footer.desk')}</p>
          <ul>
            <li>
              <a href={`mailto:${contactDetails.email}`}>{contactDetails.email}</a>
            </li>
            <li>{contactDetails.phone}</li>
            <li>{t('contact.hoursValue')}</li>
            <li>
              <Link to="/admin/login">{t('footer.staffLogin')}</Link>
            </li>
          </ul>
        </div>
      </div>
      <div className="container footer-base">
        <p>{t('footer.rights', { year: new Date().getFullYear(), brand: t('brand.name') })}</p>
      </div>
    </footer>
  )
}
