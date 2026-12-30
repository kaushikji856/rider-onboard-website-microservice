import { copyFileSync, existsSync, mkdirSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const distDir = join(dirname(fileURLToPath(import.meta.url)), '..', 'dist')
const indexHtml = join(distDir, 'index.html')

if (!existsSync(indexHtml)) {
  throw new Error('dist/index.html is missing. Run the Vite build before writing SPA fallbacks.')
}

const serviceEnquiries = {
  delivery: ['fleet-management', 'last-mile', 'b2b-supply'],
  environmental: [
    'waste-permits',
    'environmental-approvals',
    'waste-management',
    'compliance-assistance',
  ],
  pro: [
    'visa-services',
    'qid-services',
    'cr-renewal',
    'labour-approvals',
    'trade-licence',
    'documentation',
  ],
}

const routes = [
  'about',
  'services',
  'careers',
  'careers/vacancies',
  'careers/delivery-driver-jobs',
  'careers/requirements',
  'careers/upload-cv',
  'partners',
  'contact',
  'apply',
  'admin',
  'admin/login',
  'admin/applications',
  'admin/enquiries',
  'admin/notifications',
  'admin/analytics',
  'admin/settings',
  ...Object.keys(serviceEnquiries).flatMap((category) => [
    `services/${category}`,
    ...serviceEnquiries[category].map((item) => `services/${category}/enquire/${item}`),
  ]),
]

for (const route of routes) {
  const target = join(distDir, route, 'index.html')
  mkdirSync(dirname(target), { recursive: true })
  copyFileSync(indexHtml, target)
}

console.log(`Wrote SPA fallbacks for ${routes.length} routes.`)
