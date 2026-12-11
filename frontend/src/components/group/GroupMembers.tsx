import type { ParticipantResponse } from '../../types/DrawTypes.ts'
import GroupPanel from './GroupPanel.tsx'

import {
  GROUP_BADGE_BASE_CLASSES,
  GROUP_BADGE_MEMBER_CLASSES,
  GROUP_BADGE_OWNER_CLASSES,
} from '../../assets/constants/TailwindConstants.ts'

interface GroupMembersProps {
  participants: ParticipantResponse[]
  currentParticipantId: number | null
  organizerParticipantId: number | null
}

export default function GroupMembers({
  participants,
  currentParticipantId,
  organizerParticipantId,
}: GroupMembersProps) {
  return (
    <GroupPanel
      title="Group members"
      badge={
        <span className={`${GROUP_BADGE_BASE_CLASSES} ${GROUP_BADGE_MEMBER_CLASSES}`}>
          {participants.length} people
        </span>
      }
    >
      <div className="grid grid-cols-1 gap-x-8 gap-y-3 sm:grid-cols-2">
        {participants.map((person) => (
          <div key={person.id} className="flex items-center justify-between gap-3">
            <span className="min-w-0 break-words text-sm font-semibold">{person.name}</span>

            <div className="flex shrink-0 items-center gap-1">
              {person.id === organizerParticipantId && (
                <span className={`${GROUP_BADGE_BASE_CLASSES} ${GROUP_BADGE_OWNER_CLASSES}`}>
                  Host
                </span>
              )}
              {person.id === currentParticipantId && (
                <span className={`${GROUP_BADGE_BASE_CLASSES} ${GROUP_BADGE_MEMBER_CLASSES}`}>
                  You
                </span>
              )}
            </div>
          </div>
        ))}
      </div>
      {!participants.length && <p className="text-sm text-[var(--color-sage)]">No members yet.</p>}
    </GroupPanel>
  )
}
