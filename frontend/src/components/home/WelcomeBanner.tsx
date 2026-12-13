import { Gift, Plus, Sparkles } from 'lucide-react'

import { useNavigate } from 'react-router-dom'
import ReusableButton from '../button/ReusableButton'

const holidayYear = new Date().getFullYear()

interface WelcomeBannerProps {
  firstName?: string
}

export default function WelcomeBanner({ firstName }: WelcomeBannerProps) {
  const navigate = useNavigate()
  return (
    <section className="relative flex min-h-56 items-center justify-between overflow-hidden rounded-2xl bg-[var(--color-forest)] px-8 py-10 md:px-10">
      <div className="relative z-10">
        <p className="mb-4 text-xs font-semibold uppercase tracking-[0.2em] text-[var(--color-gold)]">
          Holiday edition / {holidayYear}
        </p>
        <h1 className="font-display text-4xl text-[var(--color-cream)] md:text-6xl">
          {firstName ? `Hello, ${firstName}!` : 'A little holiday magic, shared.'}
        </h1>
        <p className="mt-3 text-base text-[var(--color-sand)]">
          {firstName
            ? "See your exchanges and find out who you're shopping for."
            : 'Bring your people together for a thoughtful, easy gift exchange.'}
        </p>
        {!firstName && (
          <div className="mt-5">
            <ReusableButton onClick={() => navigate('/groups/new')}>
              <Plus size={18} /> Create group
            </ReusableButton>
          </div>
        )}
      </div>
      <div
        aria-hidden="true"
        className="relative mr-8 hidden h-40 w-40 shrink-0 items-center justify-center md:flex"
      >
        <div className="absolute inset-0 rotate-12 rounded-2xl border border-dashed border-white/25 bg-white/5" />
        <div className="flex h-28 w-28 items-center justify-center rounded-full border border-white/25">
          <div className="flex h-24 w-24 items-center justify-center rounded-full border border-white/20">
            <Gift size={48} strokeWidth={1.4} className="text-[var(--color-gold)]" />
          </div>
        </div>
        <Sparkles size={24} className="absolute -left-6 top-6 text-[var(--color-gold)]" />
        <Sparkles size={30} className="absolute -right-7 bottom-5 text-[var(--color-gold)]" />
      </div>
    </section>
  )
}
