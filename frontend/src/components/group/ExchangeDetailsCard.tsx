import { Check, Clock } from 'lucide-react'

import type { DrawResponse } from '../../types/DrawTypes'

import { formatBudget, formatExchangeDate } from '../../helpers/DrawHelpers'

import {
  GROUP_DETAILS_PANEL_CLASSES,
  GROUP_DETAILS_ROW_CLASSES,
  GROUP_DETAILS_TITLE_CLASSES,
} from '../../assets/constants/TailwindConstants'

interface ExchangeDetailsCardProps {
  group: DrawResponse
  isOwner: boolean
}

export default function ExchangeDetailsCard({ group, isOwner }: ExchangeDetailsCardProps) {
  const isFinished = group.status === 'FINISHED'

  const statusLabel = isFinished
    ? 'Names drawn'
    : isOwner && group.status === 'GENERATED'
      ? 'Ready to finish'
      : 'Awaiting draw'

  const statusStyle = isFinished ? 'bg-[var(--color-soft-green)]' : 'bg-[var(--color-soft-gold)]'

  const details = [
    {
      label: 'Exchange date',
      value: formatExchangeDate(group.exchangeDate),
    },
    {
      label: 'Gift budget',
      value: group.budget === null ? 'Not specified' : `${formatBudget(group.budget)} per person`,
    },
    {
      label: 'Location',
      value: group.placeOfExchange || 'Not specified',
    },
    {
      label: 'Participants',
      value: `${group.participantCount} people`,
    },
    {
      label: 'Hosted by',
      value: isOwner ? `You (${group.organizerName})` : group.organizerName,
    },
  ]

  const StatusIcon = isFinished ? Check : Clock

  return (
    <aside className={`${GROUP_DETAILS_PANEL_CLASSES} p-5`}>
      <h2 className={GROUP_DETAILS_TITLE_CLASSES}>Exchange details</h2>
      <div className="my-4 border-t border-[var(--color-border)]" />
      <dl className="space-y-4">
        {details.map((detail) => (
          <div key={detail.label} className={GROUP_DETAILS_ROW_CLASSES}>
            <dt className="text-[var(--color-sage)]">{detail.label}</dt>

            <dd className="min-w-0 break-words text-right font-semibold text-[var(--color-forest)]">
              {detail.value}
            </dd>
          </div>
        ))}
      </dl>
      <div className="my-4 border-t border-[var(--color-border)]" />
      <div className={`${GROUP_DETAILS_ROW_CLASSES} items-center`}>
        <span className="text-[var(--color-sage)]">Draw status</span>
        <span
          className={`inline-flex items-center gap-1 rounded-full px-3 py-1.5 text-xs font-semibold text-[var(--color-forest)] ${statusStyle}`}
        >
          <StatusIcon size={13} />
          {statusLabel}
        </span>
      </div>
    </aside>
  )
}
