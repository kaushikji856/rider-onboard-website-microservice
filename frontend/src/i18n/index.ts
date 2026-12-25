import i18n from 'i18next'
import { initReactI18next } from 'react-i18next'
import ar from './locales/ar.json'
import en from './locales/en.json'
import {
  applyDocumentLanguage,
  persistLanguage,
  readStoredLanguage,
  type AppLanguage,
} from './language.ts'

const initialLanguage = readStoredLanguage()

void i18n.use(initReactI18next).init({
  resources: {
    en: { translation: en },
    ar: { translation: ar },
  },
  lng: initialLanguage,
  fallbackLng: 'en',
  supportedLngs: ['en', 'ar'],
  interpolation: {
    escapeValue: false,
  },
  returnNull: false,
})

function syncDocument(language: string) {
  const nextLanguage: AppLanguage = language === 'ar' ? 'ar' : 'en'
  persistLanguage(nextLanguage)
  applyDocumentLanguage(nextLanguage)
  document.title = i18n.t('meta.title')
  const description = document.querySelector('meta[name="description"]')
  if (description) {
    description.setAttribute('content', i18n.t('meta.description'))
  }
}

syncDocument(initialLanguage)
i18n.on('languageChanged', syncDocument)

export default i18n
