import { apiClient } from '../../shared/api/client.ts'
import {
  clearAdminSession,
  getAdminAccessToken,
  getCurrentAdminProfile,
  notifySessionExpired,
  setAdminSession,
} from './adminSession.ts'

export type AdminProfile = {
  id: string
  fullName: string
  email: string
  role: string
}

export type AdminLoginResponse = {
  accessToken: string
  tokenType: string
  expiresIn: number
  admin: AdminProfile
}

let refreshPromise: Promise<AdminLoginResponse | null> | null = null
let restorePromise: Promise<AdminProfile | null> | null = null

async function csrfHeaders(): Promise<Record<string, string>> {
  const response = await apiClient.get<{ token: string; headerName: string }>(
    '/api/v1/admin/auth/csrf',
    { skipAuthRefresh: true },
  )
  return {
    [response.data.headerName]: response.data.token,
  }
}

export async function loginAdmin(email: string, password: string): Promise<AdminLoginResponse> {
  const headers = await csrfHeaders()
  const response = await apiClient.post<AdminLoginResponse>(
    '/api/v1/admin/auth/login',
    { email, password },
    { headers, skipAuthRefresh: true },
  )
  setAdminSession(response.data.accessToken, response.data.admin)
  return response.data
}

export async function fetchCurrentAdmin(): Promise<AdminProfile> {
  const response = await apiClient.get<AdminProfile>('/api/v1/admin/auth/me')
  const token = getAdminAccessToken()
  if (token) {
    setAdminSession(token, response.data)
  }
  return response.data
}

export async function refreshAdminSession(): Promise<AdminLoginResponse | null> {
  if (!refreshPromise) {
    refreshPromise = performRefresh().finally(() => {
      refreshPromise = null
    })
  }
  return refreshPromise
}

export async function restoreAdminSession(): Promise<AdminProfile | null> {
  if (!restorePromise) {
    restorePromise = performRestore().finally(() => {
      restorePromise = null
    })
  }
  return restorePromise
}

export async function logoutAdmin(): Promise<void> {
  try {
    const headers = await csrfHeaders()
    await apiClient.post('/api/v1/admin/auth/logout', undefined, {
      headers,
      skipAuthRefresh: true,
    })
  } finally {
    clearAdminSession()
  }
}

export async function refreshAccessToken(): Promise<string | null> {
  const session = await refreshAdminSession()
  if (!session) {
    notifySessionExpired()
    return null
  }
  return session.accessToken
}

async function performRefresh(): Promise<AdminLoginResponse | null> {
  try {
    const headers = await csrfHeaders()
    const response = await apiClient.post<AdminLoginResponse>(
      '/api/v1/admin/auth/refresh',
      undefined,
      { headers, skipAuthRefresh: true },
    )
    setAdminSession(response.data.accessToken, response.data.admin)
    return response.data
  } catch {
    if (!getAdminAccessToken()) {
      clearAdminSession()
    }
    return null
  }
}

async function performRestore(): Promise<AdminProfile | null> {
  const existingAdmin = getCurrentAdminProfile()
  const existingToken = getAdminAccessToken()
  if (existingAdmin && existingToken) {
    try {
      return await fetchCurrentAdmin()
    } catch {
      // Access token may have expired while the refresh cookie is still valid.
    }
  }

  const refreshed = await refreshAdminSession()
  if (refreshed?.admin) {
    return refreshed.admin
  }
  return getCurrentAdminProfile()
}

export { getAdminAccessToken, clearAdminSession }
