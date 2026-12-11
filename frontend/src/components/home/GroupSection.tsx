import GroupCard from './GroupCard'
import type { DrawResponse } from '../../types/DrawTypes'

interface GroupSectionProps {
  groups: DrawResponse[]
  isOwner: boolean
}

export default function GroupSection({ groups, isOwner }: GroupSectionProps) {
  const title = isOwner ? 'Created by you' : 'Invited groups'
  const description = isOwner
    ? 'View members and see every pairing.'
    : 'See your private assignment and exchange details.'
  const headerClasses = isOwner ? 'bg-[var(--color-soft-gold)]' : 'bg-[var(--color-soft-green)]'
  const emptyMessage = isOwner
    ? "You haven't created any groups yet."
    : "You haven't been invited to any groups yet."

  return (
    <section className="min-w-0 space-y-3">
      <div className={`${headerClasses} rounded-xl px-4 py-3`}>
        <h2 className="text-xs font-semibold uppercase tracking-widest text-[var(--color-forest)]">
          {title}
        </h2>

        <p className="mt-1 text-sm text-[var(--color-text-secondary)]">{description}</p>
      </div>
      {groups.length === 0 && (
        <div className="rounded-2xl border border-dashed border-[var(--color-border)] px-6 py-12 text-center text-sm text-[var(--color-text-secondary)]">
          {emptyMessage}
        </div>
      )}
      {groups.map((group) => (
        <GroupCard key={group.id} group={group} isOwner={group.isOrganizer} />
      ))}
    </section>
  )
}
