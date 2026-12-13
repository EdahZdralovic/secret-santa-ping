import { Lock } from 'lucide-react'

export default function AssignmentPrivacy() {
  return (
    <div className="flex items-center gap-4 rounded-xl bg-[var(--color-soft-gold)] p-5">
      <Lock size={19} className="shrink-0 text-[var(--color-forest)]" />
      <div>
        <h3 className="text-sm font-semibold text-[var(--color-forest)]">
          Your assignment is private
        </h3>

        <p className="mt-1 text-sm text-[var(--color-sage)]">
          You can see only your own recipient. The group creator can see all assignments.
        </p>
      </div>
    </div>
  )
}
