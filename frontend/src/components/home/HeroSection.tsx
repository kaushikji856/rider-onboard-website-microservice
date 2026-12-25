import { useTranslation } from 'react-i18next'
import { ApplyLink } from '../ui/ApplyLink.tsx'

export function HeroSection() {
  const { t } = useTranslation()

  return (
    <section className="hero-section" aria-labelledby="hero-title">
      <div className="container hero-grid">
        <div className="hero-copy">
          <p className="section-eyebrow">{t('hero.eyebrow')}</p>
          <h1 id="hero-title">{t('hero.title')}</h1>
          <p className="hero-lead">{t('hero.lead')}</p>
          <div className="hero-actions">
            <ApplyLink />
            <a className="btn btn-ghost" href="#process">
              {t('hero.seeHow')}
            </a>
          </div>
          <ul className="hero-points">
            <li>{t('hero.points.shifts')}</li>
            <li>{t('hero.points.noFee')}</li>
            <li>{t('hero.points.onboarding')}</li>
          </ul>
        </div>
        <figure className="hero-media">
          <img
            src="/images/hero-rider.jpg"
            alt={t('hero.imageAlt')}
            width="1024"
            height="768"
          />
        </figure>
      </div>
    </section>
  )
}
