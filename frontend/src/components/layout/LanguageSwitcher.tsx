import { useTranslation } from 'react-i18next'
import { persistLanguage, type AppLanguage } from '../../i18n/language.ts'

export function LanguageSwitcher() {
  const { t, i18n } = useTranslation()
  const currentLanguage: AppLanguage = i18n.language === 'ar' ? 'ar' : 'en'

  function changeLanguage(language: AppLanguage) {
    if (language === currentLanguage) {
      return
    }
    persistLanguage(language)
    void i18n.changeLanguage(language)
  }

  return (
    <div className="language-switcher" role="group" aria-label={t('language.selector')}>
      <button
        type="button"
        className={currentLanguage === 'en' ? 'is-active' : undefined}
        aria-pressed={currentLanguage === 'en'}
        onClick={() => changeLanguage('en')}
      >
        {t('language.english')}
      </button>
      <span aria-hidden="true">|</span>
      <button
        type="button"
        className={currentLanguage === 'ar' ? 'is-active' : undefined}
        aria-pressed={currentLanguage === 'ar'}
        onClick={() => changeLanguage('ar')}
      >
        {t('language.arabic')}
      </button>
    </div>
  )
}
