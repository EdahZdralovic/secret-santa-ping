import { ArrowRight, Check, Lock, Shuffle } from 'lucide-react'

import ReusableButton from '../button/ReusableButton'
import type { PairResponse, ParticipantFormRow } from '../../types/DrawTypes'

interface PairingPreviewProps {
  participants: ParticipantFormRow[]
  pairs: PairResponse[]
  isDrawing: boolean
  isFinishing: boolean
  onFinish: () => void
}

export default function PairingPreview({
  participants,
  pairs,
  isDrawing,
  isFinishing,
  onFinish,
}: PairingPreviewProps) {
  const hasPairs = pairs.length > 0

  const rows = hasPairs
    ? pairs.map((pair) => ({
        id: pair.giverId,
        giver: pair.giverName,
        recipient: pair.receiverName,
      }))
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

      <table className="w-full table-fixed text-left text-sm">
        <thead className="bg-[var(--color-input)] text-xs uppercase tracking-widest text-[var(--color-sage)]">
          <tr>
            <th scope="col" className="px-6 py-3">
              Gift giver
            </th>
            <th scope="col" className="px-6 py-3">
              Recipient
            </th>
          </tr>
        </thead>

        <tbody className="text-[var(--color-forest)]">
          {rows.map((row) => (
            <tr
              key={row.id}
              className="border-b border-[var(--color-border)] odd:bg-[var(--color-soft-green)]/30"
            >
              <td className="break-words px-6 py-3 font-semibold">
                <div className="flex items-center gap-2">
                  <span>{row.giver}</span>
                  <ArrowRight size={15} className="shrink-0 text-[var(--color-sage)]" />
                </div>
              </td>

              <td className="break-words px-6 py-3">{row.recipient}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <div className="space-y-4 p-6">
        <p className="flex items-center gap-2 text-sm text-[var(--color-sage)]">
          <Lock size={15} className="shrink-0" />

          {hasPairs
            ? 'Select Finish to publish the assignments.'
            : 'Select Draw to preview who buys for whom.'}
        </p>

        <div className="grid grid-cols-2 gap-3">
          <ReusableButton
            type="submit"
            variant="outline"
            fullWidth
            isLoading={isDrawing}
            disabled={isFinishing || participants.length < 2}
          >
            <Shuffle size={16} />
            {hasPairs ? 'Draw again' : 'Draw'}
          </ReusableButton>

          <ReusableButton
            type="button"
            fullWidth
            disabled={!hasPairs || isDrawing}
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
