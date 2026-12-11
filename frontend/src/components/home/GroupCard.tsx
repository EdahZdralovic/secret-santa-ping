import { CalendarDays, Check, Gift, Users } from 'lucide-react'
import { Link } from 'react-router-dom'

import type { DrawResponse } from '../../types/DrawTypes'
import {
  GROUP_BADGE_BASE_CLASSES,
  GROUP_BADGE_MEMBER_CLASSES,
  GROUP_BADGE_OWNER_CLASSES,
  GROUP_CARD_BASE_CLASSES,
  GROUP_CARD_MEMBER_CLASSES,
  GROUP_CARD_OWNER_CLASSES,
  GROUP_ICON_BASE_CLASSES,
  GROUP_ICON_MEMBER_CLASSES,
  GROUP_ICON_OWNER_CLASSES,
  GROUP_METADATA_CLASSES,
} from '../../assets/constants/TailwindConstants'

import { MEMBER_STATUS_LABELS, OWNER_STATUS_LABELS } from '../../assets/constants/StringConstants'

interface GroupCardProps {
  group: DrawResponse
  isOwner: boolean
}

export default function GroupCard({ group, isOwner }: GroupCardProps) {
  const isFinished = group.status === 'FINISHED'
  const cardClasses = isOwner ? GROUP_CARD_OWNER_CLASSES : GROUP_CARD_MEMBER_CLASSES
  const iconClasses = isOwner ? GROUP_ICON_OWNER_CLASSES : GROUP_ICON_MEMBER_CLASSES
  const badgeClasses = isOwner ? GROUP_BADGE_OWNER_CLASSES : GROUP_BADGE_MEMBER_CLASSES
  const statusLabels = isOwner ? OWNER_STATUS_LABELS : MEMBER_STATUS_LABELS
  const statusText = statusLabels[group.status]

  const GroupIcon = isOwner ? Users : Gift

  const formattedDate = group.exchangeDate
    ? new Date(`${group.exchangeDate}T00:00:00`).toLocaleDateString('en-US', {
        month: 'short',
        day: 'numeric',
        year: 'numeric',
      })
    : 'Date not set'

  return (
    <article className={`relative ${GROUP_CARD_BASE_CLASSES} ${cardClasses} focus-within:ring-2`}>
      <div className="mb-4 flex items-center justify-between">
        <div className={`${GROUP_ICON_BASE_CLASSES} ${iconClasses}`}>
          <GroupIcon size={22} />
        </div>
        <span className={`${GROUP_BADGE_BASE_CLASSES} ${badgeClasses}`}>
          {isOwner ? 'Creator' : 'Member'}
        </span>
      </div>
      <h3 className="break-words font-display text-2xl text-[var(--color-forest)] md:text-3xl">
        {group.title}
      </h3>
      <p className="mt-1 text-sm text-[var(--color-text-secondary)]">
        Hosted by {isOwner ? 'you' : group.organizerName}
      </p>
      <div className={`${GROUP_METADATA_CLASSES} mt-4`}>
        <span className="flex items-center gap-2">
          <CalendarDays size={16} />
          {formattedDate}
        </span>
        <span className="flex items-center gap-2">
          <Users size={16} />
          {group.participantCount} people
        </span>
        <span>{group.budget !== null ? `$${group.budget} budget` : 'No budget set'}</span>
      </div>
      <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-[var(--color-border)] pt-4">
        <span
          className={`${GROUP_BADGE_BASE_CLASSES} ${isFinished ? GROUP_BADGE_MEMBER_CLASSES : GROUP_BADGE_OWNER_CLASSES} flex items-center gap-1`}
        >
          {isFinished && <Check size={14} />}
          {statusText}
        </span>
        <Link
          to={`/groups/${group.id}`}
          aria-label={`Open ${group.title}`}
          className="text-sm font-semibold text-[var(--color-action)] after:absolute after:inset-0 after:rounded-2xl hover:underline"
        >
          {isOwner ? 'Manage group' : isFinished ? 'View my recipient' : 'View group'}
        </Link>
      </div>
    </article>
  )
}
