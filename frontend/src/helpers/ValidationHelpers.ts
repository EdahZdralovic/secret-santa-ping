import { EMAIL_REGEX, PASSWORD_REGEX } from '../assets/constants/RegexConstants.ts'

export function normalizeEmail(email: string): string {
  return email.trim().toLowerCase()
}

export function isValidEmail(email: string): boolean {
  const normalized = normalizeEmail(email)
  return normalized.length <= 150 && EMAIL_REGEX.test(normalized)
}

export function isValidPassword(password: string): boolean {
  return (
    password.length <= 72 &&
    new TextEncoder().encode(password).length <= 72 &&
    PASSWORD_REGEX.test(password)
  )
}
