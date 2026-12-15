import type { ApiResponse, FieldError } from '../types'

const BASE_URL: string = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? 'http://localhost:8080'

const TOKEN_KEY = 'aias.token'
const EXPIRES_KEY = 'aias.token.expiresAt'
const USER_KEY = 'aias.username'

export class ApiError extends Error {
  readonly status: number
  readonly code: string | null
  readonly fieldErrors: FieldError[]

  constructor(status: number, message: string, code: string | null = null, fieldErrors: FieldError[] = []) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
    this.fieldErrors = fieldErrors
  }
}

export interface Session {
  token: string
  username: string
  expiresAt: number
}

export const sessionStore = {
  save(token: string, username: string, expiresInSeconds: number): Session {
    const expiresAt = Date.now() + expiresInSeconds * 1000
    try {
      localStorage.setItem(TOKEN_KEY, token)
      localStorage.setItem(EXPIRES_KEY, String(expiresAt))
      localStorage.setItem(USER_KEY, username)
    } catch {
      /* storage unavailable: the session lives only in memory */
    }
    return { token, username, expiresAt }
  },
  load(): Session | null {
    try {
      const token = localStorage.getItem(TOKEN_KEY)
      const username = localStorage.getItem(USER_KEY)
      const expiresAt = Number(localStorage.getItem(EXPIRES_KEY))
      if (!token || !username || !Number.isFinite(expiresAt) || expiresAt <= Date.now()) {
        sessionStore.clear()
        return null
      }
      return { token, username, expiresAt }
    } catch {
      return null
    }
  },
  clear(): void {
    try {
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(EXPIRES_KEY)
      localStorage.removeItem(USER_KEY)
    } catch {
      /* ignore */
    }
  },
}

let unauthorizedHandler: (() => void) | null = null

export function setUnauthorizedHandler(handler: (() => void) | null): void {
  unauthorizedHandler = handler
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  body?: unknown
  query?: Record<string, string | number | undefined>
  /** When false the Authorization header is not sent and 401 does not trigger a session reset (login). */
  authenticated?: boolean
}

export async function request<T>(path: string, options: RequestOptions = {}): Promise<ApiResponse<T>> {
  const { method = 'GET', body, query, authenticated = true } = options

  const url = new URL(path, BASE_URL)
  if (query) {
    for (const [key, value] of Object.entries(query)) {
      if (value !== undefined && value !== '') {
        url.searchParams.set(key, String(value))
      }
    }
  }

  const headers: Record<string, string> = { Accept: 'application/json' }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }
  if (authenticated) {
    const session = sessionStore.load()
    if (session) {
      headers['Authorization'] = `Bearer ${session.token}`
    }
  }

  let response: Response
  try {
    response = await fetch(url, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Check that the API gateway is running on ' + BASE_URL + '.')
  }

  let payload: Partial<ApiResponse<T>> | null = null
  const text = await response.text()
  if (text) {
    try {
      payload = JSON.parse(text) as Partial<ApiResponse<T>>
    } catch {
      payload = null
    }
  }

  if (response.status === 401 && authenticated) {
    sessionStore.clear()
    unauthorizedHandler?.()
    throw new ApiError(401, 'Your session has expired. Please sign in again.', 'UNAUTHORIZED')
  }

  if (!response.ok) {
    const message = payload?.message ?? `Request failed with status ${response.status}`
    throw new ApiError(response.status, message, payload?.errorCode ?? null, payload?.errors ?? [])
  }

  return (payload ?? { success: true, message: 'Success', data: undefined, errorCode: null, errors: [], timestamp: '' }) as ApiResponse<T>
}
