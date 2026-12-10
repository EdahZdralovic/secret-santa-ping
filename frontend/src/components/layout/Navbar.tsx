import { Gift, UserRound, Users } from 'lucide-react'
import { Link } from 'react-router-dom'
import LogoutButton from '../button/LogoutButton'
import { DASHBOARD_CONTAINER_CLASSES } from '../../assets/constants/TailwindConstants'

interface NavbarProps {
  fullName: string
}

export default function Navbar({ fullName }: NavbarProps) {
  return (
    <header className="border-b border-[var(--color-border)] bg-[var(--color-surface)]">
      <nav
        className={`${DASHBOARD_CONTAINER_CLASSES} flex min-h-20 items-center justify-between gap-4`}
      >
        <div className="flex items-center gap-8">
          <Link to="/dashboard" className="flex items-center gap-3">
            <Gift size={24} className="text-[var(--color-action)]" />
            <span className="font-display text-2xl text-[var(--color-forest)]">Ping's Elf</span>
          </Link>
          <Link
            to="/dashboard"
            className="hidden items-center gap-2 rounded-lg bg-[var(--color-soft-green)] px-4 py-2 text-sm font-semibold text-[var(--color-forest)] sm:flex"
          >
            <Users size={17} />
            My groups
          </Link>
        </div>
        <div className="flex items-center gap-6">
          <div className="hidden items-center gap-2 text-sm text-[var(--color-forest)] md:flex">
            <UserRound size={17} />
            <span className="font-semibold">{fullName}</span>
          </div>
          <LogoutButton />
        </div>
      </nav>
    </header>
  )
}
