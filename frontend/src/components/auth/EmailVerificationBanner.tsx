import { Mail } from 'lucide-react'
import { Link } from 'react-router-dom'
import useEmailVerification from '../../hooks/useEmailVerification'
import ReusableButton from '../button/ReusableButton'

export default function EmailVerificationBanner() {
  const { loading, error, success, resendSeconds, handleResend } = useEmailVerification()

  return (
    <section className="mt-5 flex flex-wrap items-center justify-between gap-4 rounded-xl border border-[var(--color-muted-gold)] bg-[var(--color-soft-gold)] p-5">
      <div className="flex items-start gap-3">
        <Mail size={22} className="shrink-0 text-[var(--color-action)]" aria-hidden="true" />
        <div>
          <h3 className="font-semibold text-[var(--color-forest)]">Verify your email address</h3>
          <p className="mt-1 text-sm text-[var(--color-sage)]">
            Verify your email to access the groups you've been invited to.
          </p>
          {error && (
            <p role="alert" className="mt-2 text-sm text-red-600">
              {error}
            </p>
          )}
          {success && (
            <p role="status" className="mt-2 text-sm text-[var(--color-forest)]">
              {success}
            </p>
          )}
        </div>
      </div>
      <div className="flex flex-wrap items-center gap-4">
        <Link
          to="/verify-email"
          className="font-semibold text-[var(--color-action)] hover:underline"
        >
          Enter verification code →
        </Link>
        <ReusableButton
          variant="outline"
          isLoading={loading}
          disabled={resendSeconds > 0}
          onClick={handleResend}
        >
          {resendSeconds > 0 ? `Resend in ${resendSeconds}s` : 'Resend code'}
        </ReusableButton>
      </div>
    </section>
  )
}
