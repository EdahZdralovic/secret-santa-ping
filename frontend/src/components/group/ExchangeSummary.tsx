import { GROUP_FORM_PANEL_CLASSES } from '../../assets/constants/TailwindConstants'
import { MEMBER_STATUS_LABELS, OWNER_STATUS_LABELS } from '../../assets/constants/StringConstants'
import type { DrawResponse } from '../../types/DrawTypes'

export default function ExchangeSummary({ draw }: { draw: DrawResponse }) {
  const date = draw.exchangeDate ? new Date(draw.exchangeDate + 'T00:00:00') : null
  const rows = [
    ['Exchange date', date?.toLocaleString('en-US', { dateStyle: 'long' }) || 'Date not set'],
    ['Gift budget', draw.budget === null ? 'No budget set' : `€${draw.budget} per person`],
    ['Participants', String(draw.participantCount)],
    ['Hosted by', draw.isOrganizer ? `You (${draw.organizerName})` : draw.organizerName],
  ]
  if (draw.placeOfExchange) rows.push(['Location', draw.placeOfExchange])
  const labels = draw.isOrganizer ? OWNER_STATUS_LABELS : MEMBER_STATUS_LABELS
  return (
    <aside className={GROUP_FORM_PANEL_CLASSES}>
      <h2 className="font-display text-3xl">Exchange details</h2>
      <dl className="mt-4 border-t border-[var(--color-border)] pt-2 text-sm">
        {rows.map(([label, value]) => (
          <div key={label} className="flex justify-between gap-4 py-2.5">
            <dt className="shrink-0 text-[var(--color-text-secondary)]">{label}</dt>
            <dd className="min-w-0 break-words text-right font-semibold">{value}</dd>
          </div>
        ))}
        <div className="mt-2 flex items-center justify-between gap-2 border-t border-[var(--color-border)] pt-4">
          <dt>Draw status</dt>
          <dd className="rounded-full bg-[var(--color-soft-green)] px-3 py-1 font-semibold">
            {labels[draw.status]}
          </dd>
        </div>
      </dl>
    </aside>
  )
}
