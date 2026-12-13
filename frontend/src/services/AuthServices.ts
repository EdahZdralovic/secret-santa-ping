import axiosInstance from './AxiosIntances.ts'
import { API_ROUTES } from '../assets/constants/ApiConstants.ts'
import type {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  UserResponse,
} from '../types/AuthTypes.ts'
import { clearAccessToken, setAccessToken } from './TokenStore.ts'

export async function login(credentials: LoginRequest) {
  const response = await axiosInstance.post<AuthResponse>(API_ROUTES.AUTH.LOGIN, credentials)
  setAccessToken(response.data.accessToken)
  return response.data
}

export async function register(data: RegisterRequest) {
  const response = await axiosInstance.post<UserResponse>(API_ROUTES.AUTH.REGISTER, data)
  return response.data
}

export function logout() {
  clearAccessToken()
}

export async function getCurrentUser(): Promise<UserResponse> {
  const response = await axiosInstance.get<UserResponse>(API_ROUTES.AUTH.ME)
  return response.data
}

export async function verifyEmail(code: string): Promise<void> {
  await axiosInstance.post(API_ROUTES.AUTH.VERIFY_EMAIL, { code })
}

export async function resendVerificationEmail(): Promise<void> {
  await axiosInstance.post(API_ROUTES.AUTH.RESEND_VERIFICATION)
}
