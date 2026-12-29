import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import { ApplyLink } from '../ui/ApplyLink.tsx'

function usePrefersReducedMotion() {
  const [reducedMotion, setReducedMotion] = useState(false)

  useEffect(() => {
    const media = window.matchMedia('(prefers-reduced-motion: reduce)')
    const update = () => setReducedMotion(media.matches)
    update()
    media.addEventListener('change', update)
    return () => media.removeEventListener('change', update)
  }, [])

  return reducedMotion
}

export function HeroSection() {
  const { t } = useTranslation()
  const reducedMotion = usePrefersReducedMotion()

  return (
    <section className="hero-section" aria-labelledby="hero-title">
      <div className="container hero-grid">
        <div className="hero-copy">
          <p className="section-eyebrow">{t('hero.eyebrow')}</p>
          <h1 id="hero-title">{t('hero.title')}</h1>
          <p className="hero-lead">{t('hero.lead')}</p>
          <div className="hero-actions">
            <ApplyLink>{t('nav.applyOnline')}</ApplyLink>
            <Link className="btn btn-ghost" to="/services">
              {t('hero.seeHow')}
            </Link>
          </div>
          <ul className="hero-points">
            <li>{t('hero.points.shifts')}</li>
            <li>{t('hero.points.noFee')}</li>
            <li>{t('hero.points.onboarding')}</li>
          </ul>
        </div>
        <figure className="hero-media">
          {reducedMotion ? (
            <img
              src="/images/hero-rider.jpg"
              alt={t('hero.imageAlt')}
              width="1024"
              height="768"
            />
          ) : (
            <video
              autoPlay
              muted
              loop
              playsInline
              poster="/images/hero-rider.jpg"
              aria-label={t('hero.videoAlt')}
            >
              <source src="/videos/hero-rider.mp4" type="video/mp4" />
            </video>
          )}
        </figure>
      </div>
    </section>
  )
}
