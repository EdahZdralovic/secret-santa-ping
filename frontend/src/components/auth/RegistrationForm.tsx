import EmailInput from '../ui/EmailInput'
import { isValidEmail, normalizeEmail, isValidPassword } from '../../helpers/ValidationHelpers'
import { INVALID_EMAIL, INVALID_PASSWORD } from '../../assets/constants/StringConstants'
import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getErrorMessage } from '../../helpers/ErrorHelpers'

import { register } from '../../services/AuthServices'
import { useAuth } from '../../context/AuthContext'
import PasswordInput from '../ui/PasswordInput.tsx'
import Input from '../ui/Input.tsx'
import ReusableButton from '../button/ReusableButton.tsx'

export default function RegisterForm() {
  const navigate = useNavigate()
  const { signIn } = useAuth()

  const [firstName, setFirstName] = useState('')
  const [lastName, setLastName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [passwordTouched, setPasswordTouched] = useState(false)
  const [confirmPassword, setConfirmPassword] = useState('')

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    if (loading) return
    setError('')
    if (!isValidEmail(email)) {
      setError(INVALID_EMAIL)
      return
    }
    if (!isValidPassword(password)) {
      setError(INVALID_PASSWORD)
      return
    }

    if (password !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    setLoading(true)

    try {
      await register({
        firstName,
        lastName,
        email: normalizeEmail(email),
        password,
      })

      try {
        await signIn({ email: normalizeEmail(email), password })
      } catch {
        // Registration succeeded; allow login recovery without submitting it again.
        navigate('/login', {
          replace: true,
          state: { verifyEmail: true, registrationComplete: true },
        })
        return
      }

      navigate('/verify-email', { replace: true })
    } catch (error) {
      setError(getErrorMessage(error, 'Registration failed. Please try again.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="mt-8 space-y-5">
      <div className="grid grid-cols-2 gap-4">
        <Input label="First name" placeholder="John" value={firstName} onChange={setFirstName} />
        <Input label="Last name" placeholder="Smith" value={lastName} onChange={setLastName} />
      </div>

      <EmailInput value={email} onChange={setEmail} />

      <PasswordInput
        label="Password"
        placeholder="Create a password"
        value={password}
        onChange={setPassword}
        onBlur={() => setPasswordTouched(true)}
        error={passwordTouched && !isValidPassword(password) ? INVALID_PASSWORD : undefined}
      />

      <PasswordInput
        label="Confirm password"
        placeholder="Repeat your password"
        value={confirmPassword}
        onChange={setConfirmPassword}
      />

      {error && (
        <p role="alert" className="text-sm text-red-600">
          {error}
        </p>
      )}

      <ReusableButton type="submit" fullWidth isLoading={loading}>
        Create account →
      </ReusableButton>

      <p className="text-center text-sm text-[var(--color-text-secondary)]">
        Already have an account?{' '}
        <Link to="/login" className="font-semibold text-[var(--color-action)] hover:underline">
          Log in
        </Link>
      </p>
    </form>
  )
}
