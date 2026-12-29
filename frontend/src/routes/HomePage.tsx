import { ContactSection } from '../components/home/ContactSection.tsx'
import { HeroSection } from '../components/home/HeroSection.tsx'
import { HomeCareersSection } from '../components/home/HomeCareersSection.tsx'
import { HomeRideVideosSection } from '../components/home/HomeRideVideosSection.tsx'
import { HomeServicesSection } from '../components/home/HomeServicesSection.tsx'
import { WhyRideSection } from '../components/home/WhyRideSection.tsx'

export function HomePage() {
  return (
    <>
      <HeroSection />
      <HomeRideVideosSection />
      <HomeServicesSection />
      <WhyRideSection />
      <HomeCareersSection />
      <ContactSection />
    </>
  )
}
