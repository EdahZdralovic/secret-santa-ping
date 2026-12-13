import { useEffect, useRef, useState } from 'react'
import { resendVerificationEmail, verifyEmail } from '../services/AuthServices'
import { getErrorMessage } from '../helpers/ErrorHelpers'
import { getLoginDestination, isVerificationCode } from '../helpers/EmailVerificationHelpers'

export default function useEmailVerification() {
  const pending = useRef(false)
  const [code, setCode] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [resendAvailableAt, setResendAvailableAt] = useState(0)
  const [now, setNow] = useState(0)
  const resendSeconds = Math.max(0, Math.ceil((resendAvailableAt - now) / 1000))

  useEffect(() => {
    if (!resendAvailableAt) return
    const timer = window.setInterval(() => {
      const current = Date.now()
      setNow(current)
      if (current >= resendAvailableAt) window.clearInterval(timer)
    }, 1000)
    return () => window.clearInterval(timer)
  }, [resendAvailableAt])

  const runRequest = async (request: () => Promise<void>, fallback: string) => {
    if (pending.current) return
    pending.current = true
    setLoading(true)
    setError('')
    setSuccess('')
    try {
      await request()
    } catch (error) {
      setError(getErrorMessage(error, fallback))
    } finally {
      pending.current = false
      setLoading(false)
    }
  }

  const handleVerify = () => {
    if (!isVerificationCode(code)) {
      setError('Enter the six-digit code from your email.')
      return
    }
    return runRequest(async () => {
      await verifyEmail(code)
      window.location.replace(getLoginDestination(false))
    }, 'Email verification failed. Please try again.')
  }

  const handleResend = () => {
    if (Date.now() < resendAvailableAt) return
    return runRequest(async () => {
      await resendVerificationEmail()
      setCode('')
      setNow(Date.now())
      setResendAvailableAt(Date.now() + 60_000)
      setSuccess(
        'A new code was requested. Check your inbox and spam folder. Only the latest code works.',
      )
    }, 'Failed to request a verification code.')
  }

  return { code, setCode, loading, error, success, resendSeconds, handleVerify, handleResend }
}
