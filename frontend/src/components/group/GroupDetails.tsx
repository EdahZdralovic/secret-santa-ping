import { useEffect, useState } from 'react'
import type { DrawDetailsResponse } from '../../types/DrawTypes.ts'
import { getDrawDetails } from '../../services/DrawServices.ts'
import { getErrorMessage } from '../../helpers/ErrorHelpers.ts'
import {
  GROUP_BADGE_BASE_CLASSES,
  GROUP_BADGE_MEMBER_CLASSES,
  GROUP_BADGE_OWNER_CLASSES,
} from '../../assets/constants/TailwindConstants.ts'
import { Gift, Lock } from 'lucide-react'
import PairingTable from './PairingTable.tsx'
import ExchangeSummary from './ExchangeSummary.tsx'
import GroupPanel from './GroupPanel.tsx'
import GroupMembers from './GroupMembers.tsx'

export function GroupDetails({ id }: { id: number }) {
  const [details, setDetails] = useState<DrawDetailsResponse | null>(null)
  const [error, setError] = useState('')
  useEffect(() => {
    let active = true
    getDrawDetails(id).then(
      (data) => {
        if (active) setDetails(data)
      },
      (cause) => {
        if (active) setError(getErrorMessage(cause, 'Could not load this group.'))
      },
    )
    return () => {
      active = false
    }
  }, [id])

  if (error)
    return (
      <p role="alert" className="mt-6">
        {error}
      </p>
    )
  if (!details)
    return (
      <p role="status" className="mt-6">
        Loading group…
      </p>
    )

  const { draw, myRecipient, participants, pairs } = details
  const owner = draw.isOrganizer
  const receivers = new Map(pairs.map((pair) => [pair.giverId, pair.receiverName]))
  const myId = details.currentParticipantId

  return (
    <div className="mt-4 text-[var(--color-forest)]">
      <header className="flex flex-wrap items-center gap-4">
        <h1 className="min-w-0 break-words font-display text-4xl md:text-5xl">{draw.title}</h1>
        <span
          className={`${GROUP_BADGE_BASE_CLASSES} ${owner ? GROUP_BADGE_OWNER_CLASSES : GROUP_BADGE_MEMBER_CLASSES}`}
        >
          {owner ? 'Group creator' : 'Invited member'}
        </span>
      </header>
      {draw.description && (
        <p className="mt-2 break-words text-[var(--color-text-secondary)]">{draw.description}</p>
      )}
      <div className="mt-6 grid items-start gap-5 lg:grid-cols-[minmax(0,2.6fr)_minmax(17rem,1fr)]">
        <div className="min-w-0 space-y-4">
          {(myRecipient || !owner) && (
            <section
              className={`flex items-center gap-4 rounded-2xl bg-[var(--color-forest)] text-[var(--color-cream)] ${owner ? 'p-5' : 'px-7 py-10'}`}
            >
              <Gift className="shrink-0 text-[var(--color-gold)]" aria-hidden="true" />
              <div className="min-w-0">
                <h2 className="text-xs font-semibold uppercase tracking-widest text-[var(--color-gold)]">
                  Your Secret Santa recipient
                </h2>
                <p
                  className={`mt-1 break-words font-display ${owner ? 'text-3xl' : 'text-4xl md:text-5xl'}`}
                >
                  {myRecipient?.name ??
                    (draw.status === 'FINISHED' ? 'Assignment unavailable' : 'Awaiting the draw')}
                </p>
                {!myRecipient && draw.status !== 'FINISHED' && (
                  <p className="mt-2">
                    Your recipient will appear when the organizer finishes the draw.
                  </p>
                )}
              </div>
            </section>
          )}
          {owner ? (
            <GroupPanel
              title={pairs.length ? 'All pairings' : 'Group members'}
              description="Only you can see the full list of assignments."
              badge={
                <span className={`${GROUP_BADGE_BASE_CLASSES} ${GROUP_BADGE_OWNER_CLASSES}`}>
                  Creator only
                </span>
              }
              contentClassName=""
            >
              {participants.length ? (
                <PairingTable
                  myId={myId}
                  rows={participants.map((person) => ({
                    id: person.id,
                    giver: person.name,
                    recipient: receivers.get(person.id) ?? 'Awaiting draw',
                  }))}
                />
              ) : (
                <p className="px-5 pb-5">No members yet.</p>
              )}
            </GroupPanel>
          ) : (
            <>
              <p className="flex items-center gap-3 rounded-xl bg-[var(--color-soft-gold)] p-5 text-sm">
                <Lock size={16} aria-hidden="true" />
                Your assignment is private. Only the creator can see all pairings.
              </p>
              <GroupMembers
                participants={participants}
                currentParticipantId={myId ?? null}
                organizerParticipantId={details.organizerParticipantId}
              />
            </>
          )}
        </div>
        <ExchangeSummary draw={draw} />
      </div>
    </div>
  )
}
