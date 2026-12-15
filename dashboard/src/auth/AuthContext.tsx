import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { login as loginRequest } from '../api/auth'
import { sessionStore, setUnauthorizedHandler, type Session } from '../api/http'
import { useToast } from '../components/Toast'

interface AuthApi {
  session: Session | null
  login: (username: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthApi | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const toast = useToast()
  const [session, setSession] = useState<Session | null>(() => sessionStore.load())

  const logout = useCallback(() => {
    sessionStore.clear()
    setSession(null)
  }, [])

  const login = useCallback(async (username: string, password: string) => {
    const result = await loginRequest(username, password)
    setSession(sessionStore.save(result.accessToken, result.username, result.expiresIn))
  }, [])

  // Any 401 from the API clears the session; the router then redirects to /login.
  useEffect(() => {
    setUnauthorizedHandler(() => {
      setSession(null)
      toast.error('Your session has expired. Please sign in again.')
    })
    return () => setUnauthorizedHandler(null)
  }, [toast])

  // Sign out automatically when the token expires.
  useEffect(() => {
    if (!session) return
    const remaining = session.expiresAt - Date.now()
    const timer = window.setTimeout(() => {
      sessionStore.clear()
      setSession(null)
      toast.error('Your session has expired. Please sign in again.')
    }, Math.max(remaining, 0))
    return () => window.clearTimeout(timer)
  }, [session, toast])

  const value = useMemo<AuthApi>(() => ({ session, login, logout }), [session, login, logout])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthApi {
  const ctx = useContext(AuthContext)
  if (!ctx) {
    throw new Error('useAuth must be used inside <AuthProvider>')
  }
  return ctx
}
