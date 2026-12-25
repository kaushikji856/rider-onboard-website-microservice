import { useTranslation } from 'react-i18next'
import { SectionHeading } from '../ui/SectionHeading.tsx'

type ProcessItem = {
  step: string
  title: string
  text: string
}

export function ProcessSection() {
  const { t } = useTranslation()
  const items = t('process.items', { returnObjects: true }) as ProcessItem[]

  return (
    <section className="section section-mist" id="process" aria-labelledby="process-title">
      <div className="container">
        <SectionHeading
          id="process-title"
          eyebrow={t('process.eyebrow')}
          title={t('process.title')}
          text={t('process.text')}
          align="center"
        />
        <ol className="process-list">
          {items.map((item) => (
            <li key={item.step}>
              <span>{item.step}</span>
              <h3>{item.title}</h3>
              <p>{item.text}</p>
            </li>
          ))}
        </ol>
      </div>
    </section>
  )
}
