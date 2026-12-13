import EmailInput from '../ui/EmailInput'
import { isValidEmail, normalizeEmail } from '../../helpers/ValidationHelpers'
import { INVALID_EMAIL } from '../../assets/constants/StringConstants'
import { useState, type FormEvent } from 'react'
import { useNavigate, useLocation, Link } from 'react-router-dom'
import { getErrorMessage } from '../../helpers/ErrorHelpers'
import { getLoginDestination } from '../../helpers/EmailVerificationHelpers'

import PasswordInput from '../ui/PasswordInput'
import Button from '../button/ReusableButton.tsx'
import { useAuth } from '../../context/AuthContext.tsx'

export default function LoginForm() {
  const navigate = useNavigate()
  const location = useLocation()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const { signIn } = useAuth()

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')
    if (!isValidEmail(email)) {
      setError(INVALID_EMAIL)
      return
    }
    setLoading(true)

    try {
      await signIn({ email: normalizeEmail(email), password })
      navigate(getLoginDestination(location.state?.verifyEmail), { replace: true })
    } catch (error) {
      setError(getErrorMessage(error, 'Invalid email or password.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="mt-8 space-y-5">
      {location.state?.registrationComplete === true && (
        <p
          role="status"
          className="rounded-xl bg-[var(--color-soft-green)] p-4 text-sm text-[var(--color-forest)]"
        >
          Account created. Check your email for a verification code, then log in to enter it.
        </p>
      )}
      <EmailInput value={email} onChange={setEmail} />

      <PasswordInput
        label="Password"
        placeholder="Enter your password"
        value={password}
        onChange={setPassword}
      />

      <div className="flex justify-end">
        <Link
          to="/forgot-password"
          className="text-sm font-semibold text-[var(--color-action)] hover:underline"
        >
          Forgot password?
        </Link>
      </div>

      {error && (
        <p role="alert" className="text-sm text-red-600">
          {error}
        </p>
      )}

      <Button type="submit" fullWidth isLoading={loading}>
        Log in →
      </Button>

      <p className="text-center text-sm text-[var(--color-text-secondary)]">
        Don't have an account?{' '}
        <Link to="/register" className="font-semibold text-[var(--color-action)] hover:underline">
          Create an account
        </Link>
      </p>
    </form>
  )
}
