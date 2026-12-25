import type { TFunction } from 'i18next'
import { BACKEND_MESSAGE_KEYS } from './backendMessages.ts'

export function translateMessage(t: TFunction, message: string): string {
  if (!message) {
    return message
  }
  if (message.includes('.') && !message.includes(' ')) {
    return t(message)
  }
  const key = BACKEND_MESSAGE_KEYS[message]
  return key ? t(key) : message
}

export function translateErrors<T extends Record<string, string | undefined>>(
  t: TFunction,
  errors: T,
): T {
  const translated = { ...errors }
  for (const [field, message] of Object.entries(errors)) {
    if (message) {
      translated[field as keyof T] = translateMessage(t, message) as T[keyof T]
    }
  }
  return translated
}
