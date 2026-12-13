import EmailInput from '../ui/EmailInput'
import { Plus, Trash2 } from 'lucide-react'

import ReusableButton from '../button/ReusableButton'
import type { ParticipantFormRow } from '../../types/DrawTypes'

import {
  GROUP_BADGE_BASE_CLASSES,
  GROUP_BADGE_MEMBER_CLASSES,
  GROUP_FORM_INPUT_CLASSES,
  GROUP_FORM_LABEL_CLASSES,
  GROUP_FORM_PANEL_CLASSES,
  GROUP_FORM_STEP_CLASSES,
  GROUP_FORM_TITLE_CLASSES,
} from '../../assets/constants/TailwindConstants'

interface ParticipantsFormProps {
  participants: ParticipantFormRow[]
  currentUserEmail: string
  onAdd: () => void
  onRemove: (id: number) => void
  onChange: (id: number, field: 'name' | 'email', value: string) => void
  disabled: boolean
}

export default function ParticipantsForm({
  participants,
  currentUserEmail,
  onAdd,
  onRemove,
  onChange,
  disabled,
}: ParticipantsFormProps) {
  return (
    <section className={GROUP_FORM_PANEL_CLASSES}>
      <p className={GROUP_FORM_STEP_CLASSES}>02 / People</p>
      <div className="flex items-center justify-between gap-3">
        <h2 className={GROUP_FORM_TITLE_CLASSES}>Participants</h2>
        <span className={`${GROUP_BADGE_BASE_CLASSES} ${GROUP_BADGE_MEMBER_CLASSES}`}>
          {participants.length} participants
        </span>
      </div>
      <fieldset disabled={disabled} className="mt-5 space-y-2">
        <div className="hidden grid-cols-[1fr_2fr_32px] gap-3 sm:grid">
          <span className={GROUP_FORM_LABEL_CLASSES}>Full name</span>
          <span className={GROUP_FORM_LABEL_CLASSES}>Email address</span>
        </div>

        {participants.map((participant) => (
          <div
            key={participant.id}
            className="grid grid-cols-[1fr_32px] items-center gap-3 sm:grid-cols-[1fr_2fr_32px]"
          >
            <div className="relative col-start-1">
              <input
                className={`${GROUP_FORM_INPUT_CLASSES} ${currentUserEmail !== '' && participant.email.trim().toLowerCase() === currentUserEmail.toLowerCase() ? 'pr-14' : ''}`}
                type="text"
                aria-label="Participant name"
                placeholder="Full name"
                value={participant.name}
                onChange={(e) => onChange(participant.id, 'name', e.target.value)}
                required={participant.email.trim() !== ''}
                maxLength={201}
              />
              {currentUserEmail !== '' &&
                participant.email.trim().toLowerCase() === currentUserEmail.toLowerCase() && (
                  <span className="absolute right-3 top-1/2 -translate-y-1/2 rounded-full bg-[var(--color-soft-green)] px-2 py-0.5 text-xs font-semibold">
                    You
                  </span>
                )}
            </div>
            <div className="col-start-1 sm:col-start-auto">
              <EmailInput
                compact
                required={participant.name.trim() !== ''}
                label="Participant email"
                placeholder="name@example.com"
                value={participant.email}
                onChange={(value) => onChange(participant.id, 'email', value)}
              />
            </div>
            <button
              type="button"
              aria-label={`Remove ${participant.name || 'participant'}`}
              onClick={() => onRemove(participant.id)}
              className="col-start-2 row-start-1 flex h-8 w-8 items-center justify-center rounded-md text-[var(--color-sage)] hover:text-[var(--color-action)] disabled:opacity-30 sm:col-start-auto sm:row-start-auto"
            >
              <Trash2 size={16} />
            </button>
          </div>
        ))}
        <ReusableButton type="button" variant="outline" onClick={onAdd}>
          <Plus size={16} />
          Add member
        </ReusableButton>
      </fieldset>
    </section>
  )
}
