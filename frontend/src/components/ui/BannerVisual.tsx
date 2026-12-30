import { useTranslation } from 'react-i18next'

export type BannerVisualKey = 'about' | 'services' | 'partners'

const BANNER_VISUALS: Record<BannerVisualKey, { src: string; altKey: string }> = {
  about: {
    src: '/images/banner-about.jpg',
    altKey: 'banners.aboutAlt',
  },
  services: {
    src: '/images/banner-services.jpg',
    altKey: 'banners.servicesAlt',
  },
  partners: {
    src: '/images/banner-partners.jpg',
    altKey: 'banners.partnersAlt',
  },
}

export function visualForPath(pathname: string): BannerVisualKey {
  if (pathname.startsWith('/services')) {
    return 'services'
  }
  if (pathname.startsWith('/partners')) {
    return 'partners'
  }
  if (pathname.startsWith('/careers') || pathname.startsWith('/apply')) {
    return 'services'
  }
  return 'about'
}

export function BannerVisual({ visual }: { visual: BannerVisualKey }) {
  const { t } = useTranslation()
  const asset = BANNER_VISUALS[visual]

  return (
    <figure className="page-banner-visual">
      <img src={asset.src} alt={t(asset.altKey)} width="320" height="240" />
    </figure>
  )
}
