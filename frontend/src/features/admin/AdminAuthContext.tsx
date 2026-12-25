import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import { useNavigate } from 'react-router-dom'
import {
  loginAdmin,
  logoutAdmin,
  refreshAccessToken,
  restoreAdminSession,
  type AdminProfile,
} from './adminAuth.ts'
import {
  getCurrentAdminProfile,
  setSessionExpiredHandler,
  subscribeAdminSession,
} from './adminSession.ts'
import { setAdminRefreshHandler } from '../../shared/api/client.ts'

type AuthStatus = 'loading' | 'authenticated' | 'anonymous'

type AdminAuthContextValue = {
  status: AuthStatus
  admin: AdminProfile | null
  login: (email: string, password: string) => Promise<AdminProfile>
  logout: () => Promise<void>
}

const AdminAuthContext = createContext<AdminAuthContextValue | null>(null)

export function AdminAuthProvider({ children }: { children: ReactNode }) {
  const navigate = useNavigate()
  const [status, setStatus] = useState<AuthStatus>('loading')
  const [admin, setAdmin] = useState<AdminProfile | null>(getCurrentAdminProfile())

  useEffect(() => {
    setAdminRefreshHandler(refreshAccessToken)
    setSessionExpiredHandler(() => {
      setAdmin(null)
      setStatus('anonymous')
      navigate('/admin/login', { replace: true, state: { sessionExpired: true } })
    })

    const unsubscribe = subscribeAdminSession(() => {
      const nextAdmin = getCurrentAdminProfile()
      setAdmin(nextAdmin)
      if (nextAdmin) {
        setStatus('authenticated')
      }
    })

    let cancelled = false
    void restoreAdminSession().then((profile) => {
      if (cancelled) {
        return
      }
      setAdmin(profile)
      setStatus(profile ? 'authenticated' : 'anonymous')
    })

    return () => {
      cancelled = true
      unsubscribe()
      setAdminRefreshHandler(null)
      setSessionExpiredHandler(null)
    }
  }, [navigate])

  const login = useCallback(async (email: string, password: string) => {
    const session = await loginAdmin(email, password)
    setAdmin(session.admin)
    setStatus('authenticated')
    return session.admin
  }, [])

  const logout = useCallback(async () => {
    await logoutAdmin()
    setAdmin(null)
    setStatus('anonymous')
  }, [])

  const value = useMemo(
    () => ({
      status,
      admin,
      login,
      logout,
    }),
    [status, admin, login, logout],
  )

  return <AdminAuthContext.Provider value={value}>{children}</AdminAuthContext.Provider>
}

export function useAdminAuth(): AdminAuthContextValue {
  const context = useContext(AdminAuthContext)
  if (!context) {
    throw new Error('useAdminAuth must be used within AdminAuthProvider')
  }
  return context
}
