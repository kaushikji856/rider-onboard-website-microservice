import { useEffect, useId, useRef, useState, type FormEvent } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router-dom'
import {
  answerAssistant,
  assistantSuggestionKeys,
  type AssistantAction,
} from '../../features/assistant/assistantEngine.ts'

type ChatMessage = {
  id: string
  role: 'user' | 'agent'
  text: string
  actions?: AssistantAction[]
}

function AssistantChatIcon() {
  return (
    <svg viewBox="0 0 32 32" aria-hidden="true" focusable="false">
      <path
        fill="currentColor"
        d="M8.1 6.2h15.8c1.8 0 3.2 1.4 3.2 3.2v9.1c0 1.8-1.4 3.2-3.2 3.2h-6.8l-4.8 3.6c-.7.5-1.8 0-1.8-.9v-2.7H8.1c-1.8 0-3.2-1.4-3.2-3.2V9.4c0-1.8 1.4-3.2 3.2-3.2Z"
      />
      <circle cx="12.1" cy="13.9" r="1.2" fill="#0b1f3a" />
      <circle cx="16" cy="13.9" r="1.2" fill="#0b1f3a" />
      <circle cx="19.9" cy="13.9" r="1.2" fill="#0b1f3a" />
      <path
        fill="#f0a03a"
        d="M24.8 2.8 25.6 5l2.2.8-2.2.8-.8 2.2-.8-2.2-2.2-.8 2.2-.8.8-2.2Z"
      />
      <path
        fill="#f0a03a"
        d="M28.4 8.1 28.8 9.2l1.1.4-1.1.4-.4 1.1-.4-1.1-1.1-.4 1.1-.4.4-1.1Z"
      />
    </svg>
  )
}

function AssistantCloseIcon() {
  return (
    <svg viewBox="0 0 32 32" aria-hidden="true" focusable="false">
      <path
        d="M9 12.2 16 19.4l7-7.2"
        fill="none"
        stroke="currentColor"
        strokeWidth="2.4"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  )
}

export function SiteAssistant() {
  const { t, i18n } = useTranslation()
  const panelId = useId()
  const inputId = useId()
  const menuId = useId()
  const listRef = useRef<HTMLDivElement>(null)
  const inputRef = useRef<HTMLInputElement>(null)
  const [open, setOpen] = useState(false)
  const [menuOpen, setMenuOpen] = useState(false)
  const [draft, setDraft] = useState('')
  const [messages, setMessages] = useState<ChatMessage[]>([])

  useEffect(() => {
    setMessages([
      {
        id: 'welcome',
        role: 'agent',
        text: t('assistant.welcome'),
        actions: [
          { label: t('assistant.actions.services'), to: '/services' },
          { label: t('assistant.actions.apply'), to: '/apply' },
        ],
      },
    ])
  }, [i18n.language, t])

  useEffect(() => {
    if (!open) {
      return
    }

    inputRef.current?.focus()
  }, [open])

  useEffect(() => {
    if (!open) {
      return
    }

    function onKeyDown(event: KeyboardEvent) {
      if (event.key !== 'Escape') {
        return
      }
      if (menuOpen) {
        setMenuOpen(false)
        return
      }
      setOpen(false)
    }

    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  }, [menuOpen, open])

  useEffect(() => {
    listRef.current?.scrollTo({ top: listRef.current.scrollHeight })
  }, [messages, open])

  function sendQuestion(question: string) {
    const trimmed = question.trim()
    if (!trimmed) {
      return
    }

    const reply = answerAssistant(trimmed, t)
    setMessages((current) => [
      ...current,
      { id: `user-${current.length}`, role: 'user', text: trimmed },
      { id: `agent-${current.length}`, role: 'agent', text: reply.text, actions: reply.actions },
    ])
    setDraft('')
    setMenuOpen(false)
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    sendQuestion(draft)
  }

  return (
    <div className="site-assistant">
      {open ? (
        <section className="site-assistant-panel" id={panelId} aria-label={t('assistant.title')}>
          <header className="site-assistant-header">
            <div>
              <h2>{t('assistant.title')}</h2>
              <p>{t('assistant.subtitle')}</p>
            </div>
            <button
              className="site-assistant-close"
              type="button"
              onClick={() => {
                setOpen(false)
                setMenuOpen(false)
              }}
              aria-label={t('assistant.close')}
            >
              ×
            </button>
          </header>

          <div className="site-assistant-messages" ref={listRef} aria-live="polite">
            {messages.map((message) => (
              <article
                key={message.id}
                className={`site-assistant-message is-${message.role}`}
              >
                <p className="site-assistant-role">
                  {message.role === 'user' ? t('assistant.you') : t('assistant.agent')}
                </p>
                <p>{message.text}</p>
                {message.actions && message.actions.length > 0 ? (
                  <div className="site-assistant-actions">
                    {message.actions.map((item) => (
                      <Link key={`${item.to}-${item.label}`} to={item.to} onClick={() => setOpen(false)}>
                        {item.label}
                      </Link>
                    ))}
                  </div>
                ) : null}
              </article>
            ))}
          </div>

          <div className="site-assistant-menu">
            {menuOpen ? (
              <div className="site-assistant-menu-list" id={menuId} role="menu">
                {assistantSuggestionKeys.map((key) => (
                  <button
                    key={key}
                    type="button"
                    role="menuitem"
                    onClick={() => sendQuestion(t(key))}
                  >
                    {t(key)}
                  </button>
                ))}
              </div>
            ) : null}
            <button
              className="site-assistant-menu-bar"
              type="button"
              aria-expanded={menuOpen}
              aria-controls={menuId}
              onClick={() => setMenuOpen((current) => !current)}
            >
              <span>{t('assistant.menu')}</span>
              <span aria-hidden="true">{menuOpen ? '▾' : '▴'}</span>
            </button>
          </div>

          <form className="site-assistant-form" onSubmit={handleSubmit}>
            <label className="visually-hidden" htmlFor={inputId}>
              {t('assistant.placeholder')}
            </label>
            <input
              id={inputId}
              ref={inputRef}
              value={draft}
              onChange={(event) => setDraft(event.target.value)}
              placeholder={t('assistant.placeholder')}
              autoComplete="off"
            />
            <button className="btn btn-apply" type="submit">
              {t('assistant.send')}
            </button>
          </form>
        </section>
      ) : null}

      <button
        className="site-assistant-launcher"
        type="button"
        aria-expanded={open}
        aria-controls={panelId}
        aria-label={open ? t('assistant.close') : t('assistant.open')}
        onClick={() => {
          setOpen((current) => !current)
          setMenuOpen(false)
        }}
      >
        {open ? <AssistantCloseIcon /> : <AssistantChatIcon />}
      </button>
    </div>
  )
}
