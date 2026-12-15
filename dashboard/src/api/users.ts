import type { ApiResponse, CreateUserInput, PageResponse, UpdateUserInput, User } from '../types'
import { request } from './http'

export function listUsers(search: string, page: number, size: number): Promise<ApiResponse<PageResponse<User>>> {
  return request<PageResponse<User>>('/api/users', { query: { search: search.trim(), page, size } })
}

export function createUser(input: CreateUserInput): Promise<ApiResponse<User>> {
  return request<User>('/api/users', { method: 'POST', body: input })
}

export function updateUser(id: number, input: UpdateUserInput): Promise<ApiResponse<User>> {
  return request<User>(`/api/users/${id}`, { method: 'PUT', body: input })
}

export function deleteUser(id: number): Promise<ApiResponse<void>> {
  return request<void>(`/api/users/${id}`, { method: 'DELETE' })
}
