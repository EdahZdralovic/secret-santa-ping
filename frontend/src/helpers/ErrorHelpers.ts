import axios from 'axios'

export function getErrorMessage(error: unknown, fallback: string): string {
  if (!axios.isAxiosError(error)) return fallback

  const data = error.response?.data
  for (const message of [data?.detail, data?.message]) {
    if (typeof message === 'string' && message.trim()) return message
  }
  return fallback
}
