import type { LoginResult } from '../types'
import { request } from './http'

export async function login(username: string, password: string): Promise<LoginResult> {
  const response = await request<LoginResult>('/api/auth/login', {
    method: 'POST',
    body: { username, password },
    authenticated: false,
  })
  return response.data
}
