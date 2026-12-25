import type { AdminProfile } from './adminAuth.ts'

type SessionListener = () => void

let accessToken: string | null = null
let currentAdmin: AdminProfile | null = null
let sessionExpiredHandler: (() => void) | null = null
let loggedOutNotice = false
let sessionExpiredNotice = false
const listeners = new Set<SessionListener>()

export function getAdminAccessToken(): string | null {
  return accessToken
}

export function getCurrentAdminProfile(): AdminProfile | null {
  return currentAdmin
}

export function setAdminSession(token: string, admin: AdminProfile) {
  accessToken = token
  currentAdmin = admin
  notifySessionListeners()
}

export function setAdminAccessToken(token: string | null) {
  accessToken = token
  notifySessionListeners()
}

export function clearAdminSession() {
  accessToken = null
  currentAdmin = null
  notifySessionListeners()
}

export function subscribeAdminSession(listener: SessionListener): () => void {
  listeners.add(listener)
  return () => {
    listeners.delete(listener)
  }
}

export function setSessionExpiredHandler(handler: (() => void) | null) {
  sessionExpiredHandler = handler
}

export function notifySessionExpired() {
  sessionExpiredNotice = true
  clearAdminSession()
  sessionExpiredHandler?.()
}

export function markLoggedOutNotice() {
  loggedOutNotice = true
}

export function consumeAuthNotices(): { loggedOut: boolean; sessionExpired: boolean } {
  const notices = {
    loggedOut: loggedOutNotice,
    sessionExpired: sessionExpiredNotice,
  }
  loggedOutNotice = false
  sessionExpiredNotice = false
  return notices
}

function notifySessionListeners() {
  for (const listener of listeners) {
    listener()
  }
}
