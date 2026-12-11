import { Link } from 'react-router-dom'
import { ArrowLeft } from 'lucide-react'
import useCreateGroup from '../../hooks/useCreateGroup.ts'
import MainLayout from '../../components/layout/MainLayout.tsx'
import ExchangeDetails from '../../components/group/ExchangeDetails.tsx'
import ParticipantsForm from '../../components/group/ParticipantsForm.tsx'
import PairingPreview from '../../components/group/PairingPreview.tsx'

export default function CreateGroupPage() {
  const {
    user,
    details,
    setDetails,
    participants,
    pairs,
    error,
    isDrawing,
    isFinishing,
    hasPairs,
    isDisabled,
    handleAddParticipant,
    handleRemoveParticipant,
    handleParticipantChange,
    handleDraw,
    handleFinish,
  } = useCreateGroup()

  if (!user) return null

  return (
    <MainLayout fullName={`${user.firstName} ${user.lastName}`}>
      <Link
        to="/home"
        className="inline-flex items-center gap-2 text-sm font-semibold text-[var(--color-action)] hover:underline"
      >
        <ArrowLeft size={16} />
        Back to my groups
      </Link>

      <div className="mt-4 flex items-center gap-4">
        <h1 className="font-display text-4xl text-[var(--color-forest)] md:text-5xl">
          Create a group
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
      {error && (
        <p
          role="alert"
          className="mt-5 rounded-lg bg-[var(--color-soft-red)] p-4 text-sm text-[var(--color-action)]"
        >
          {error}
        </p>
      )}
      <form
        onSubmit={handleDraw}
        className="mt-7 grid grid-cols-1 items-start gap-6 lg:grid-cols-[1.45fr_1fr]"
      >
        <div className="min-w-0 space-y-5">
          <ExchangeDetails values={details} onChange={setDetails} disabled={isDisabled} />
          <ParticipantsForm
            participants={participants}
            currentUserEmail={user.email}
            onAdd={handleAddParticipant}
            onRemove={handleRemoveParticipant}
            onChange={handleParticipantChange}
            disabled={isDisabled}
          />
        </div>
        <PairingPreview
          participants={participants}
          pairs={pairs}
          isDrawing={isDrawing}
          isFinishing={isFinishing}
          onFinish={handleFinish}
        />
      </form>
    </MainLayout>
  )
}
