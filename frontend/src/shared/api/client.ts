import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios'
import { getAdminAccessToken } from '../../features/admin/adminSession.ts'

const configuredBaseUrl = import.meta.env.VITE_API_BASE_URL

export const apiBaseUrl =
  configuredBaseUrl && configuredBaseUrl.length > 0
    ? configuredBaseUrl
    : 'http://localhost:8080'

export const apiClient = axios.create({
  baseURL: apiBaseUrl,
  withCredentials: true,
  headers: {
    Accept: 'application/json',
  },
})

type RetriableRequest = InternalAxiosRequestConfig & {
  _retry?: boolean
  skipAuthRefresh?: boolean
}

let refreshAccessToken: (() => Promise<string | null>) | null = null

export function setAdminRefreshHandler(handler: (() => Promise<string | null>) | null) {
  refreshAccessToken = handler
}

apiClient.interceptors.request.use(async (config) => {
  if (!config.skipAuthRefresh) {
    const token = getAdminAccessToken()
    if (token && isAdminApiRequest(config.url)) {
      config.headers.Authorization = `Bearer ${token}`
    }
  }
  if (needsCsrf(config.method, config.url) && !config.headers['X-XSRF-TOKEN']) {
    const csrf = await apiClient.get<{ token: string; headerName: string }>(
      '/api/v1/admin/auth/csrf',
      { skipAuthRefresh: true },
    )
    config.headers[csrf.data.headerName] = csrf.data.token
  }
  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const original = error.config as RetriableRequest | undefined
    if (!original || original.skipAuthRefresh || original._retry) {
      return Promise.reject(error)
    }
    if (error.response?.status !== 401 || !isAdminApiRequest(original.url)) {
      return Promise.reject(error)
    }
    if (!refreshAccessToken) {
      return Promise.reject(error)
    }

    original._retry = true
    const nextToken = await refreshAccessToken()
    if (!nextToken) {
      return Promise.reject(error)
    }

    return apiClient(original)
  },
)

function isAdminApiRequest(url: string | undefined): boolean {
  if (!url || !url.includes('/api/v1/admin/')) {
    return false
  }
  return !['/api/v1/admin/auth/login', '/api/v1/admin/auth/refresh', '/api/v1/admin/auth/logout', '/api/v1/admin/auth/csrf']
    .some((path) => url.includes(path))
}

function needsCsrf(method: string | undefined, url: string | undefined): boolean {
  const verb = (method ?? 'get').toLowerCase()
  if (!['post', 'put', 'patch', 'delete'].includes(verb)) {
    return false
  }
  return Boolean(url && url.includes('/api/v1/admin/') && !url.includes('/api/v1/admin/auth/csrf'))
}

declare module 'axios' {
  interface AxiosRequestConfig {
    skipAuthRefresh?: boolean
  }
}
