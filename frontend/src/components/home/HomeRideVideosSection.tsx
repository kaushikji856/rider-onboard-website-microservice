import { useTranslation } from 'react-i18next'
import { SectionHeading } from '../ui/SectionHeading.tsx'

const rideVideos = [
  { id: '7EHKabCrr3Y', titleKey: 'homeRideVideos.items.london' },
  { id: '2uVLDU-etws', titleKey: 'homeRideVideos.items.manhattan' },
  { id: 'ykXZ9muvMvE', titleKey: 'homeRideVideos.items.pov' },
] as const

export function HomeRideVideosSection() {
  const { t } = useTranslation()

  return (
    <section className="section section-mist" id="ride-videos" aria-labelledby="ride-videos-title">
      <div className="container">
        <SectionHeading
          id="ride-videos-title"
          eyebrow={t('homeRideVideos.eyebrow')}
          title={t('homeRideVideos.title')}
          text={t('homeRideVideos.text')}
        />
        <div className="ride-video-grid">
          {rideVideos.map((video) => (
            <article className="ride-video-card" key={video.id}>
              <div className="ride-video-frame">
                <iframe
                  src={`https://www.youtube-nocookie.com/embed/${video.id}`}
                  title={t(video.titleKey)}
                  loading="lazy"
                  allow="accelerometer; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                  referrerPolicy="strict-origin-when-cross-origin"
                  allowFullScreen
                />
              </div>
              <h3>{t(video.titleKey)}</h3>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
