import { ArrowLeft, MailCheck, ShieldCheck } from 'lucide-react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.tsx'
import useEmailVerification from '../../hooks/useEmailVerification.ts'
import { isVerificationCode } from '../../helpers/EmailVerificationHelpers.ts'
import ReusableButton from '../../components/button/ReusableButton.tsx'

export default function VerifyEmailPage() {
  const navigate = useNavigate()
  const { user, isLoading, error: sessionError, signOut } = useAuth()
  const { code, setCode, loading, error, success, resendSeconds, handleVerify, handleResend } =
    useEmailVerification()

  const switchAccount = () => {
    signOut()
    navigate('/login', { replace: true, state: { verifyEmail: true } })
  }

  return (
    <main className="flex min-h-screen items-center justify-center bg-[var(--color-page)] px-5 py-12">
      <div className="w-full max-w-lg">
        <p className="mb-7 text-center font-display text-2xl text-[var(--color-forest)]">
          Secret Santa
        </p>
        <section
          aria-labelledby="verification-title"
          className="rounded-3xl border border-[var(--color-border)] bg-[var(--color-surface)] p-7 text-center shadow-sm sm:p-10"
        >
          <div className="mx-auto mb-6 flex h-20 w-20 items-center justify-center rounded-full bg-[var(--color-soft-green)]">
            <MailCheck size={34} className="text-[var(--color-forest)]" aria-hidden="true" />
          </div>
          <p className="text-xs font-semibold uppercase tracking-[0.2em] text-[var(--color-action)]">
            One last step
          </p>
          <h1
            id="verification-title"
            className="mt-3 font-display text-4xl text-[var(--color-forest)]"
          >
            Check your inbox
          </h1>
          <p className="mt-4 text-sm leading-6 text-[var(--color-text-secondary)]">
            Enter your six-digit code to verify your email and unlock your Secret Santa invitations.
          </p>
          {isLoading && (
            <p role="status" className="mt-6">
              Loading your account...
            </p>
          )}
          {sessionError && (
            <div className="mt-6 space-y-3">
              <p role="alert" className="text-sm text-red-600">
                {sessionError}
              </p>
              <ReusableButton variant="outline" onClick={() => window.location.reload()}>
                Try again
              </ReusableButton>
            </div>
          )}
          {!isLoading && !sessionError && user?.emailVerified && (
            <p
              role="status"
              className="mt-6 rounded-xl bg-[var(--color-soft-green)] p-4 text-sm text-[var(--color-forest)]"
            >
              Your email is already verified. You can return to your groups.
            </p>
          )}
          {!isLoading && !sessionError && user && !user.emailVerified && (
            <>
              <p className="mt-4 break-words text-sm font-semibold text-[var(--color-forest)]">
                {user.email}
              </p>
              <form
                className="mt-7 space-y-5"
                onSubmit={(event) => {
                  event.preventDefault()
                  void handleVerify()
                }}
              >
                <div className="text-left">
                  <label
                    htmlFor="verification-code"
                    className="mb-2 block text-sm font-semibold text-[var(--color-forest)]"
                  >
                    Verification code
                  </label>
                  <input
                    id="verification-code"
                    name="code"
                    type="text"
                    inputMode="numeric"
                    autoComplete="one-time-code"
                    pattern="[0-9]{6}"
                    maxLength={6}
                    required
                    value={code}
                    disabled={loading}
                    onChange={(event) =>
                      setCode(event.target.value.replace(/[^0-9]/g, '').slice(0, 6))
                    }
                    aria-describedby={error ? 'code-help verification-error' : 'code-help'}
                    aria-invalid={Boolean(error)}
                    placeholder="000000"
                    className="w-full rounded-xl border border-[var(--color-border)] bg-[var(--color-page)] px-3 py-5 text-center
                     font-mono text-3xl tracking-[0.35em] text-[var(--color-forest)] outline-none placeholder:text-[var(--color-sand)] focus:border-[var(--color-sage)] focus:ring-2 focus:ring-[var(--color-sage)]/20"
                  />
                  <p id="code-help" className="mt-2 text-xs leading-5 text-[var(--color-sage)]">
                    Use the latest code from your email before it expires.
                  </p>
                </div>
                {error && (
                  <p id="verification-error" role="alert" className="text-sm text-red-600">
                    {error}
                  </p>
                )}
                {success && (
                  <p role="status" className="text-sm text-[var(--color-forest)]">
                    {success}
                  </p>
                )}
                <ReusableButton
                  type="submit"
                  fullWidth
                  isLoading={loading}
                  disabled={!isVerificationCode(code)}
                >
                  Verify email →
                </ReusableButton>
              </form>
              <div className="mt-6 border-t border-[var(--color-border)] pt-5">
                <p className="mb-3 text-sm text-[var(--color-sage)]">
                  No code yet? Check your spam folder or request another.
                </p>
                <ReusableButton
                  variant="outline"
                  disabled={loading || resendSeconds > 0}
                  onClick={handleResend}
                >
                  {resendSeconds > 0 ? `Resend in ${resendSeconds}s` : 'Resend code'}
                </ReusableButton>
                <button
                  type="button"
                  disabled={loading}
                  onClick={switchAccount}
                  className="mt-4 block w-full text-xs text-[var(--color-sage)] underline"
                >
                  Use a different account
                </button>
              </div>
            </>
          )}
          {!isLoading && !sessionError && !user && (
            <Link
              to="/login"
              state={{ verifyEmail: true }}
              className="mt-7 inline-block font-semibold text-[var(--color-action)]"
            >
              Log in to enter your code →
            </Link>
          )}
          <p className="mt-6 flex items-center justify-center gap-2 text-xs text-[var(--color-sage)]">
            <ShieldCheck size={15} aria-hidden="true" />
            Your code is private. Never share it.
          </p>
        </section>
        <Link
          to="/home"
          className="mt-6 flex items-center justify-center gap-2 text-sm text-[var(--color-sage)] hover:underline"
        >
          <ArrowLeft size={15} aria-hidden="true" />
          Back to my groups
        </Link>
      </div>
    </main>
  )
}
