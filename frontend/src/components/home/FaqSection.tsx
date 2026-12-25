import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { SectionHeading } from '../ui/SectionHeading.tsx'

type FaqItem = {
  question: string
  answer: string
}

export function FaqSection() {
  const { t } = useTranslation()
  const items = t('faq.items', { returnObjects: true }) as FaqItem[]
  const [openIndex, setOpenIndex] = useState(0)

  return (
    <section className="section" id="faq" aria-labelledby="faq-title">
      <div className="container faq-layout">
        <SectionHeading
          id="faq-title"
          eyebrow={t('faq.eyebrow')}
          title={t('faq.title')}
          text={t('faq.text')}
        />
        <div className="faq-list">
          {items.map((faq, index) => {
            const panelId = `faq-panel-${index}`
            const buttonId = `faq-button-${index}`
            const isOpen = openIndex === index

            return (
              <article className="faq-item" key={faq.question}>
                <h3>
                  <button
                    id={buttonId}
                    type="button"
                    aria-expanded={isOpen}
                    aria-controls={panelId}
                    onClick={() => setOpenIndex(isOpen ? -1 : index)}
                  >
                    {faq.question}
                  </button>
                </h3>
                <div id={panelId} role="region" aria-labelledby={buttonId} hidden={!isOpen}>
                  <p>{faq.answer}</p>
                </div>
              </article>
            )
          })}
        </div>
      </div>
    </section>
  )
}
