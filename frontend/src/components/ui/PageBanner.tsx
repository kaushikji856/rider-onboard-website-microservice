import { useLocation } from 'react-router-dom'
import { BannerVisual, visualForPath, type BannerVisualKey } from './BannerVisual.tsx'

type PageBannerProps = {
  eyebrow: string
  title: string
  text: string
  visual?: BannerVisualKey
}

export function PageBanner({ eyebrow, title, text, visual }: PageBannerProps) {
  const location = useLocation()
  const bannerVisual = visual ?? visualForPath(location.pathname)

  return (
    <section className="page-banner">
      <div className="container page-banner-inner">
        <div className="page-banner-copy">
          <p className="section-eyebrow">{eyebrow}</p>
          <h1>{title}</h1>
          <p>{text}</p>
        </div>
        <BannerVisual visual={bannerVisual} />
      </div>
    </section>
  )
}
