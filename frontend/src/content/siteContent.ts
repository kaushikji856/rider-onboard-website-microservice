export const navItems = [
  { to: '/', labelKey: 'nav.home' },
  { to: '/about', labelKey: 'nav.about' },
  {
    to: '/services',
    labelKey: 'nav.services',
    children: [
      { to: '/services/delivery', labelKey: 'nav.deliveryServices' },
      { to: '/services/environmental', labelKey: 'nav.environmentalServices' },
      { to: '/services/pro', labelKey: 'nav.proServices' },
    ],
  },
  {
    to: '/careers',
    labelKey: 'nav.careers',
    children: [
      { to: '/careers/vacancies', labelKey: 'nav.vacancies' },
      { to: '/careers/delivery-driver-jobs', labelKey: 'nav.driverJobs' },
      { to: '/careers/requirements', labelKey: 'nav.jobRequirements' },
      { to: '/careers/upload-cv', labelKey: 'nav.uploadCv' },
      { to: '/apply', labelKey: 'nav.applyOnline' },
    ],
  },
  { to: '/partners', labelKey: 'nav.partners' },
  { to: '/contact', labelKey: 'nav.contact' },
] as const

export const serviceCategories = [
  {
    slug: 'delivery',
    titleKey: 'services.delivery.title',
    textKey: 'services.delivery.text',
    itemsKey: 'services.delivery.items',
    items: [
      { slug: 'fleet-management' },
      { slug: 'driver-supply', applyPath: '/apply' },
      { slug: 'last-mile' },
      { slug: 'b2b-supply' },
    ],
  },
  {
    slug: 'environmental',
    titleKey: 'services.environmental.title',
    textKey: 'services.environmental.text',
    itemsKey: 'services.environmental.items',
    items: [
      { slug: 'waste-permits' },
      { slug: 'environmental-approvals' },
      { slug: 'waste-management' },
      { slug: 'compliance-assistance' },
    ],
  },
  {
    slug: 'pro',
    titleKey: 'services.pro.title',
    textKey: 'services.pro.text',
    itemsKey: 'services.pro.items',
    items: [
      { slug: 'visa-services' },
      { slug: 'qid-services' },
      { slug: 'cr-renewal' },
      { slug: 'labour-approvals' },
      { slug: 'trade-licence' },
      { slug: 'documentation' },
    ],
  },
] as const

export function serviceActionPath(categorySlug: string, itemSlug: string, applyPath?: string) {
  return applyPath ?? `/services/${categorySlug}/enquire/${itemSlug}`
}

export const careerLinks = [
  { to: '/careers/vacancies', titleKey: 'careers.vacancies.title', textKey: 'careers.vacancies.summary' },
  { to: '/careers/delivery-driver-jobs', titleKey: 'careers.driverJobs.title', textKey: 'careers.driverJobs.summary' },
  { to: '/careers/requirements', titleKey: 'careers.requirements.title', textKey: 'careers.requirements.summary' },
  { to: '/careers/upload-cv', titleKey: 'careers.uploadCv.title', textKey: 'careers.uploadCv.summary' },
  { to: '/apply', titleKey: 'careers.applyOnline.title', textKey: 'careers.applyOnline.summary' },
] as const

export const contactDetails = {
  email: 'riders@riderrecruitment.example',
  phone: '+1 (555) 014-2280',
} as const
