import { Check, Lock, Shuffle } from 'lucide-react'

import ReusableButton from '../button/ReusableButton'
import type { PairResponse, ParticipantFormRow } from '../../types/DrawTypes'

import PairingTable from './PairingTable'
import { toPairingRows } from '../../helpers/DrawHelpers.ts'

interface PairingPreviewProps {
  participants: ParticipantFormRow[]
  pairs: PairResponse[]
  isDrawing: boolean
  isSaving: boolean
  canSave: boolean
  onSave: () => void
  isFinishing: boolean
  onFinish: () => void
}

export default function PairingPreview({
  participants,
  pairs,
  isDrawing,
  isFinishing,
  isSaving,
  canSave,
  onSave,
  onFinish,
}: PairingPreviewProps) {
  const busy = isSaving || isFinishing || isDrawing
  const hasPairs = pairs.length > 0

  const rows = hasPairs
    ? toPairingRows(pairs)
    : participants.map((participant) => ({
        id: participant.id,
        giver: participant.name || 'Unnamed participant',
        recipient: '—',
      }))

  return (
    <section className="self-start overflow-hidden rounded-2xl border border-[var(--color-border)] bg-[var(--color-surface)]">
      <div className="bg-[var(--color-forest)] p-6">
        <div className="flex items-center justify-between gap-2">
          <p className="text-xs font-semibold uppercase tracking-widest text-[var(--color-gold)]">
            03 / Draw names
          </p>
          <span className="flex items-center gap-1 rounded-full bg-white/10 px-3 py-1 text-xs font-semibold text-[var(--color-cream)]">
            <Lock size={12} />
            Creator only
          </span>
        </div>
        <h2 className="mt-4 font-display text-4xl text-[var(--color-cream)]">Pairing preview</h2>
        <p className="mt-2 text-sm text-[var(--color-sand)]">
          Only the group creator can see the full list.
        </p>
      </div>
      <PairingTable rows={rows} />
      <div className="space-y-4 p-6">
        <p className="flex items-center gap-2 text-sm text-[var(--color-sage)]">
          <Lock size={15} className="shrink-0" />

          {hasPairs
            ? 'Select Finish to email everyone their assignment.'
            : participants.length < 2
              ? 'Add at least two participants to draw names.'
              : canSave
                ? 'Save your progress or select Draw to preview the pairings.'
                : 'Select Draw to preview who buys for whom.'}
        </p>

        <div className={`grid grid-cols-2 gap-3 ${canSave ? 'sm:grid-cols-3' : ''}`}>
          <ReusableButton
            type="submit"
            variant="outline"
            fullWidth
            isLoading={isDrawing}
            disabled={busy || participants.length < 2}
          >
            <Shuffle size={16} />
            {'Draw'}
          </ReusableButton>

          {canSave && (
            <ReusableButton
              type="button"
              variant="secondary"
              isLoading={isSaving}
              disabled={busy}
              onClick={onSave}
            >
              Save
            </ReusableButton>
          )}
          <ReusableButton
            className={canSave ? 'col-span-2 sm:col-span-1' : ''}
            type="button"
            fullWidth
            disabled={!hasPairs || busy}
            isLoading={isFinishing}
            onClick={onFinish}
          >
            {hasPairs ? <Check size={16} /> : <Lock size={16} />}
            Finish
          </ReusableButton>
        </div>
      </div>
    </section>
  )
}
