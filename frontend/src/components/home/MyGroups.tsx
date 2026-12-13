import { Plus } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import useMyGroups from '../../hooks/useMyGroups'
import ReusableButton from '../button/ReusableButton'
import GroupSection from './GroupSection'

export default function MyGroups() {
  const navigate = useNavigate()
  const { groups, isLoading, error } = useMyGroups()
  const totalGroups = groups ? groups.createdGroups.length + groups.invitedGroups.length : 0

  return (
    <section className="mt-8">
      <div className="mb-5 flex flex-col justify-between gap-4 md:flex-row md:items-center">
        <div>
          <h2 className="font-display text-4xl text-[var(--color-forest)]">My groups</h2>

          <p className="mt-2 text-sm text-[var(--color-text-secondary)]">
            Manage the groups you created or find your recipient in groups you joined.
          </p>
        </div>
        <div className="flex items-center gap-3">
          {groups && (
            <span className="rounded-full bg-[var(--color-soft-gold)] px-3 py-1.5 text-xs font-semibold text-[var(--color-forest)]">
              {totalGroups} {totalGroups === 1 ? 'exchange' : 'exchanges'}
            </span>
          )}

          <ReusableButton onClick={() => navigate('/groups/new')}>
            <Plus size={18} />
            Create group
          </ReusableButton>
        </div>
      </div>
      {isLoading && (
        <p role="status" className="py-10 text-center text-[var(--color-text-secondary)]">
          Loading your groups...
        </p>
      )}
      {error && (
        <p role="alert" className="py-6 text-center text-[var(--color-action)]">
          {error}
        </p>
      )}
      {groups && (
        <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
          <GroupSection groups={groups.createdGroups} isOwner />

          <GroupSection groups={groups.invitedGroups} isOwner={false} />
        </div>
      )}
    </section>
  )
}
