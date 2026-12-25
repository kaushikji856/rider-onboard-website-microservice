import { BenefitsSection } from '../components/home/BenefitsSection.tsx'
import { ContactSection } from '../components/home/ContactSection.tsx'
import { FaqSection } from '../components/home/FaqSection.tsx'
import { HeroSection } from '../components/home/HeroSection.tsx'
import { ProcessSection } from '../components/home/ProcessSection.tsx'
import { RequirementsSection } from '../components/home/RequirementsSection.tsx'
import { WhyRideSection } from '../components/home/WhyRideSection.tsx'

export function HomePage() {
  return (
    <>
      <HeroSection />
      <BenefitsSection />
      <WhyRideSection />
      <RequirementsSection />
      <ProcessSection />
      <FaqSection />
      <ContactSection />
    </>
  )
}
