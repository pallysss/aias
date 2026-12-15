export interface FieldError {
  field: string
  message: string
}

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  errorCode: string | null
  errors: FieldError[]
  timestamp: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export const ROLES = ['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_USER'] as const
export const STATUSES = ['ACTIVE', 'INACTIVE', 'SUSPENDED'] as const

export type Role = (typeof ROLES)[number]
export type Status = (typeof STATUSES)[number]

export interface User {
  id: number
  username: string
  email: string
  fullName: string
  role: Role
  status: Status
  createdAt: string
  updatedAt: string
}

export interface CreateUserInput {
  username: string
  email: string
  fullName: string
  role: Role
  status: Status
}

export interface UpdateUserInput {
  email: string
  fullName: string
  role: Role
  status: Status
}

export interface LoginResult {
  accessToken: string
  tokenType: string
  expiresIn: number
  username: string
  roles: string[]
}
