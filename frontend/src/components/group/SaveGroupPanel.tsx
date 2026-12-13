import { Bookmark } from 'lucide-react'
import ReusableButton from '../button/ReusableButton'
import { GROUP_FORM_PANEL_CLASSES } from '../../assets/constants/TailwindConstants'

export default function SaveGroupPanel({
  onContinue,
}: {
  onContinue: (path: '/login' | '/register') => void
}) {
  return (
    <section className={GROUP_FORM_PANEL_CLASSES}>
      <div className="flex items-center gap-3 text-[var(--color-forest)]">
        <Bookmark size={22} aria-hidden="true" />
        <h2 className="font-display text-2xl">Keep your group</h2>
      </div>
      <p className="mt-3 text-sm leading-relaxed text-[var(--color-sage)]">
        Sign in or create an account to save your group, manage participants and return to it later.
      </p>
      <div className="mt-5 grid grid-cols-2 gap-3">
        <ReusableButton variant="secondary" fullWidth onClick={() => onContinue('/login')}>
          Log in
        </ReusableButton>
        <ReusableButton variant="outline" fullWidth onClick={() => onContinue('/register')}>
          Sign up
        </ReusableButton>
      </div>
    </section>
  )
}
