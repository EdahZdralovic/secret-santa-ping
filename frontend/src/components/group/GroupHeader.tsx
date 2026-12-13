import type { DrawResponse } from '../../types/DrawTypes'

import { GROUP_ROLE_BADGE_CLASSES } from '../../assets/constants/TailwindConstants'

interface GroupHeaderProps {
  group: DrawResponse
  isOwner: boolean
}

export default function GroupHeader({ group, isOwner }: GroupHeaderProps) {
  const badgeStyle = isOwner ? 'bg-[var(--color-soft-gold)]' : 'bg-[var(--color-soft-green)]'

  return (
    <div className="mb-6 mt-5">
      <div className="flex flex-wrap items-center gap-3">
        <h1 className="font-display text-4xl text-[var(--color-forest)] md:text-5xl">
          {group.title}
        </h1>
        <span className={`${GROUP_ROLE_BADGE_CLASSES} ${badgeStyle}`}>
          {isOwner ? 'Group creator' : 'Invited member'}
        </span>
      </div>
      {group.description && (
        <p className="mt-2 text-sm text-[var(--color-sage)]">{group.description}</p>
      )}
    </div>
  )
}
