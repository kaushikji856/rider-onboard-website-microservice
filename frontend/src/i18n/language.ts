import bootstrapLtrUrl from 'bootstrap/dist/css/bootstrap.min.css?url'
import bootstrapRtlUrl from 'bootstrap/dist/css/bootstrap.rtl.min.css?url'

export const SUPPORTED_LANGUAGES = ['en', 'ar'] as const
export type AppLanguage = (typeof SUPPORTED_LANGUAGES)[number]

export const LANGUAGE_STORAGE_KEY = 'rider-recruitment-language'
const BOOTSTRAP_LINK_ID = 'bootstrap-direction-css'

export function isAppLanguage(value: string | null): value is AppLanguage {
  return value === 'en' || value === 'ar'
}

export function readStoredLanguage(): AppLanguage {
  try {
    const stored = window.localStorage.getItem(LANGUAGE_STORAGE_KEY)
    return isAppLanguage(stored) ? stored : 'en'
  } catch {
    return 'en'
  }
}

export function persistLanguage(language: AppLanguage) {
  try {
    window.localStorage.setItem(LANGUAGE_STORAGE_KEY, language)
  } catch {
    // Language still applies for the current session if storage is unavailable.
  }
}

export function directionFor(language: AppLanguage): 'ltr' | 'rtl' {
  return language === 'ar' ? 'rtl' : 'ltr'
}

export function applyDocumentLanguage(language: AppLanguage) {
  const direction = directionFor(language)
  document.documentElement.lang = language
  document.documentElement.dir = direction
  applyBootstrapStylesheet(direction)
}

function applyBootstrapStylesheet(direction: 'ltr' | 'rtl') {
  const href = direction === 'rtl' ? bootstrapRtlUrl : bootstrapLtrUrl
  let link = document.getElementById(BOOTSTRAP_LINK_ID) as HTMLLinkElement | null
  if (!link) {
    link = document.createElement('link')
    link.id = BOOTSTRAP_LINK_ID
    link.rel = 'stylesheet'
    const firstStylesheet = document.head.querySelector('link[rel="stylesheet"], style')
    if (firstStylesheet) {
      document.head.insertBefore(link, firstStylesheet)
    } else {
      document.head.appendChild(link)
    }
  }
  if (link.getAttribute('href') !== href) {
    link.setAttribute('href', href)
  }
}
