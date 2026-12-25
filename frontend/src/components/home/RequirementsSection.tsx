import { useTranslation } from 'react-i18next'
import { ApplyLink } from '../ui/ApplyLink.tsx'
import { SectionHeading } from '../ui/SectionHeading.tsx'

export function RequirementsSection() {
  const { t } = useTranslation()
  const items = t('requirements.items', { returnObjects: true }) as string[]

  return (
    <section className="section" id="requirements" aria-labelledby="requirements-title">
      <div className="container requirements-grid">
        <SectionHeading
          id="requirements-title"
          eyebrow={t('requirements.eyebrow')}
          title={t('requirements.title')}
          text={t('requirements.text')}
        />
        <div>
          <ul className="requirement-list">
            {items.map((requirement) => (
              <li key={requirement}>{requirement}</li>
            ))}
          </ul>
          <ApplyLink className="mt-4" />
        </div>
      </div>
    </section>
  )
}
