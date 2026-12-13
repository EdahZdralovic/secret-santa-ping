import { Clock, Gift, Lock, Sparkles } from 'lucide-react'

import type { ParticipantResponse } from '../../types/DrawTypes'

interface RecipientBannerProps {
  recipient: ParticipantResponse | null
  isOwner: boolean
  isFinished: boolean
}

export default function RecipientBanner({ recipient, isOwner, isFinished }: RecipientBannerProps) {
  if (!recipient) {
    return (
      <div className="rounded-2xl bg-[var(--color-forest)] p-7 text-[var(--color-cream)]">
        <Clock size={24} className="mb-3 text-[var(--color-gold)]" />

        <h2 className="font-display text-3xl">
          {isFinished ? 'Recipient unavailable' : 'Waiting for the draw'}
        </h2>

        <p className="mt-2 text-sm text-[var(--color-sand)]">
          {isFinished
            ? 'Your assignment is currently unavailable.'
            : 'Your recipient will be revealed once the organizer finishes the draw.'}
        </p>
      </div>
    )
  }

  const containerStyle = isOwner
    ? 'flex items-center gap-4 p-4'
    : 'flex items-center justify-between gap-6 p-8 md:p-10'

  const nameStyle = isOwner ? 'text-3xl' : 'text-4xl md:text-6xl'

  return (
    <section
      className={`rounded-2xl bg-[var(--color-forest)] text-[var(--color-cream)] ${containerStyle}`}
    >
      {isOwner && (
        <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-white/10">
          <Gift size={24} className="text-[var(--color-gold)]" />
        </div>
      )}

      <div className="min-w-0">
        <p className="flex items-center gap-2 text-xs font-semibold uppercase tracking-widest text-[var(--color-gold)]">
          {!isOwner && <Lock size={14} />}

          {isOwner ? 'Your recipient' : 'Your Secret Santa recipient'}
        </p>

        <h2 className={`mt-2 break-words font-display ${nameStyle}`}>{recipient.name}</h2>

        {!isOwner && (
          <p className="mt-3 text-sm text-[var(--color-sand)]">
            You're buying a gift for {recipient.name}. Keep it a surprise until the exchange!
          </p>
        )}
      </div>

      {!isOwner && (
        <Sparkles
          size={90}
          strokeWidth={1}
          className="hidden shrink-0 text-[var(--color-gold)] sm:block"
        />
      )}
    </section>
  )
}
