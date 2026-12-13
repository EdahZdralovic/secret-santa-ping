import { loadGuestDraft } from './GuestDraw'

export function isVerificationCode(code: string): boolean {
  return code.length === 6 && /^[0-9]{6}$/.test(code)
}

export function getLoginDestination(verifyEmail: unknown): string {
  if (verifyEmail === true) return '/verify-email'
  return loadGuestDraft() ? '/groups/new' : '/home'
}
