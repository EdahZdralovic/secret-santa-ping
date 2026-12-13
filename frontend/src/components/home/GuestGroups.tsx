import { Link } from 'react-router-dom'

export default function GuestGroups() {
  return (
    <section className="mt-7">
      <h2 className="font-display text-4xl text-[var(--color-forest)]">My groups</h2>
      <p className="mt-2 text-[var(--color-sage)]">
        Sign in to save and manage your Secret Santa groups.
      </p>
      <div className="mt-5 flex min-h-40 flex-col items-center justify-center rounded-2xl border border-[var(--color-border)] bg-[var(--color-surface)] p-8 text-center">
        <h3 className="font-display text-2xl text-[var(--color-forest)]">
          Your groups will appear here
        </h3>
        <p className="mt-2 text-sm text-[var(--color-sage)]">
          <Link to="/login" className="underline">
            Log in
          </Link>{' '}
          or{' '}
          <Link to="/register" className="underline">
            create an account
          </Link>{' '}
          to save and manage your Secret Santa groups.
        </p>
      </div>
    </section>
  )
}
