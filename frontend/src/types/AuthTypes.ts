export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  firstName: string
  lastName: string
  email: string
  password: string
}

export interface AuthResponse {
  accessToken: string
  user: UserResponse
}

export interface UserResponse {
  id: number
  firstName: string
  lastName: string
  email: string
  role: 'ADMIN' | 'EMPLOYEE'
  emailVerified: boolean
}
