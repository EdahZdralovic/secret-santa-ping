import type { DrawDetailsResponse } from '../../types/DrawTypes'
import SaveGroupPanel from './SaveGroupPanel'
import useCreateGroup from '../../hooks/useCreateGroup'
import ExchangeDetails from './ExchangeDetails'
import ParticipantsForm from './ParticipantsForm'
import PairingPreview from './PairingPreview'

export default function GroupEditor({ initialData }: { initialData?: DrawDetailsResponse }) {
  const {
    user,
    guestFinished,
    continueWithAccount,
    details,
    setDetails,
    participants,
    pairs,
    error,
    isDrawing,
    isFinishing,
    isSaving,
    handleSave,
    hasPairs,
    isDisabled,
    handleAddParticipant,
    handleRemoveParticipant,
    handleParticipantChange,
    handleDraw,
    handleFinish,
  } = useCreateGroup(initialData)

  if (guestFinished)
    return (
      <>
        <h1 className="mt-4 font-display text-4xl">Draw finished</h1>
        <p role="status" className="mt-3">
          Assignment emails are on their way to your participants.
        </p>
      </>
    )

  return (
    <>
      <div className="mt-4 flex items-center gap-4">
        <h1 className="font-display text-4xl text-[var(--color-forest)] md:text-5xl">
          {initialData ? 'Edit group' : 'Create a group'}
        </h1>
        <span
          className={`rounded-full px-3 py-1.5 text-xs font-semibold text-[var(--color-forest)] ${hasPairs ? 'bg-[var(--color-soft-green)]' : 'bg-[var(--color-soft-gold)]'}`}
        >
          {hasPairs ? 'Names drawn' : 'Draft'}
        </span>
      </div>

      <p className="mt-3 text-[var(--color-text-secondary)]">
        Name your group, add members by name and email, then draw names.
      </p>
      <form
        onSubmit={handleDraw}
        className="mt-7 grid grid-cols-1 items-start gap-6 lg:grid-cols-[1.45fr_1fr]"
      >
        <div className="min-w-0 space-y-5">
          <ExchangeDetails values={details} onChange={setDetails} disabled={isDisabled} />
          <ParticipantsForm
            participants={participants}
            currentUserEmail={user?.email ?? ''}
            onAdd={handleAddParticipant}
            onRemove={handleRemoveParticipant}
            onChange={handleParticipantChange}
            disabled={isDisabled}
          />
        </div>
        <div className="min-w-0 space-y-5">
          {error && (
            <p
              role="alert"
              className="mt-5 rounded-lg bg-[var(--color-soft-red)] p-4 text-sm text-[var(--color-action)]"
            >
              {error}
            </p>
          )}
          <PairingPreview
            participants={participants}
            pairs={pairs}
            isDrawing={isDrawing}
            isFinishing={isFinishing}
            isSaving={isSaving}
            onSave={handleSave}
            canSave={Boolean(user)}
            onFinish={handleFinish}
          />
          {!user && !isFinishing && <SaveGroupPanel onContinue={continueWithAccount} />}
        </div>
      </form>
    </>
  )
}
