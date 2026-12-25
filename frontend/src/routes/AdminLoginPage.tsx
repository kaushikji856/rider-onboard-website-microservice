import { useState, type FormEvent } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import axios from 'axios'
import { useAdminAuth } from '../features/admin/AdminAuthContext.tsx'
import { consumeAuthNotices } from '../features/admin/adminSession.ts'

type LoginLocationState = {
  from?: string
  loggedOut?: boolean
  sessionExpired?: boolean
}

export function AdminLoginPage() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const location = useLocation()
  const { status, login } = useAdminAuth()
  const locationState = (location.state ?? {}) as LoginLocationState
  const [notices] = useState(() => consumeAuthNotices())
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [errorKey, setErrorKey] = useState('')
  const [submitting, setSubmitting] = useState(false)

  if (status === 'authenticated') {
    return <Navigate to={locationState.from && locationState.from.startsWith('/admin') ? locationState.from : '/admin'} replace />
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const trimmedEmail = email.trim()
    if (!trimmedEmail) {
      setErrorKey('admin.emailRequired')
      return
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmedEmail)) {
      setErrorKey('admin.emailInvalid')
      return
    }
    if (!password) {
      setErrorKey('admin.passwordRequired')
      return
    }

    setSubmitting(true)
    setErrorKey('')
    try {
      await login(trimmedEmail, password)
      setPassword('')
      const nextPath =
        locationState.from && locationState.from.startsWith('/admin') && locationState.from !== '/admin/login'
          ? locationState.from
          : '/admin'
      navigate(nextPath, { replace: true })
    } catch (error) {
      setPassword('')
      if (axios.isAxiosError(error) && error.response?.status === 429) {
        setErrorKey('admin.locked')
      } else {
        setErrorKey('admin.invalidCredentials')
      }
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="placeholder-page admin-page">
      <div className="container">
        <form className="admin-card" onSubmit={handleSubmit} noValidate>
          <p className="section-eyebrow">{t('admin.eyebrow')}</p>
          <h1>{t('admin.title')}</h1>
          <p>{t('admin.intro')}</p>
          {status === 'loading' ? (
            <p className="form-notice" role="status">
              {t('admin.restoring')}
            </p>
          ) : null}
          {notices.loggedOut || locationState.loggedOut ? (
            <p className="form-notice" role="status">
              {t('admin.loggedOut')}
            </p>
          ) : null}
          {notices.sessionExpired || locationState.sessionExpired ? (
            <p className="form-notice" role="alert">
              {t('admin.sessionExpired')}
            </p>
          ) : null}
          <label htmlFor="admin-email">{t('admin.email')}</label>
          <input
            id="admin-email"
            name="email"
            type="email"
            autoComplete="username"
            placeholder={t('admin.emailPlaceholder')}
            value={email}
            onChange={(event) => setEmail(event.target.value)}
          />
          <label htmlFor="admin-password">{t('admin.password')}</label>
          <input
            id="admin-password"
            name="password"
            type="password"
            autoComplete="current-password"
            placeholder={t('admin.passwordPlaceholder')}
            value={password}
            onChange={(event) => setPassword(event.target.value)}
          />
          <button className="btn btn-apply" type="submit" disabled={submitting || status === 'loading'}>
            {submitting ? t('admin.signingIn') : t('admin.signIn')}
          </button>
          {errorKey ? (
            <p className="form-notice" role="alert">
              {t(errorKey)}
            </p>
          ) : null}
          <Link to="/">{t('admin.returnToSite')}</Link>
        </form>
      </div>
    </section>
  )
}
