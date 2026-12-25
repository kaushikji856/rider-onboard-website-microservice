import { useTranslation } from 'react-i18next'
import { contactDetails } from '../../content/siteContent.ts'
import { ApplyLink } from '../ui/ApplyLink.tsx'
import { SectionHeading } from '../ui/SectionHeading.tsx'

export function ContactSection() {
  const { t } = useTranslation()

  return (
    <section className="section section-contact" id="contact" aria-labelledby="contact-title">
      <div className="container contact-grid">
        <div>
          <SectionHeading
            id="contact-title"
            eyebrow={t('contact.eyebrow')}
            title={t('contact.title')}
            text={t('contact.text')}
          />
          <ApplyLink />
        </div>
        <dl className="contact-card">
          <div>
            <dt>{t('contact.email')}</dt>
            <dd>
              <a href={`mailto:${contactDetails.email}`}>{contactDetails.email}</a>
            </dd>
          </div>
          <div>
            <dt>{t('contact.phone')}</dt>
            <dd>{contactDetails.phone}</dd>
          </div>
          <div>
            <dt>{t('contact.hours')}</dt>
            <dd>{t('contact.hoursValue')}</dd>
          </div>
          <div>
            <dt>{t('contact.office')}</dt>
            <dd>{t('contact.officeValue')}</dd>
          </div>
        </dl>
      </div>
    </section>
  )
}
