import { Gift, UserRound, Users } from 'lucide-react'
import { Link } from 'react-router-dom'
import LogoutButton from '../button/LogoutButton'
import { DASHBOARD_CONTAINER_CLASSES } from '../../assets/constants/TailwindConstants'

interface NavbarProps {
  fullName?: string
}

export default function Navbar({ fullName }: NavbarProps) {
  return (
    <header className="border-b border-[var(--color-border)] bg-[var(--color-surface)]">
      <nav
        className={`${DASHBOARD_CONTAINER_CLASSES} flex min-h-20 items-center justify-between gap-4`}
      >
        <div className="flex items-center gap-8">
          <Link to="/" className="flex items-center gap-3">
            <Gift size={24} className="text-[var(--color-action)]" />
            <span className="font-display text-2xl text-[var(--color-forest)]">Ping's Elf</span>
          </Link>
          <Link
            to="/"
            className="hidden items-center gap-2 rounded-lg bg-[var(--color-soft-green)] px-4 py-2 text-sm font-semibold text-[var(--color-forest)] sm:flex"
          >
            <Users size={17} />
            My groups
          </Link>
        </div>
        <div className="flex shrink-0 items-center gap-3 sm:gap-6">
          {fullName ? (
            <>
              <span className="hidden items-center gap-2 text-sm font-semibold text-[var(--color-forest)] md:flex">
                <UserRound size={17} /> {fullName}
              </span>
              <LogoutButton />
            </>
          ) : (
            <>
              <Link
                to="/login"
                className="flex items-center gap-2 text-sm font-semibold hover:underline"
              >
                <UserRound size={17} /> Log in
              </Link>
              <Link to="/register" className="text-sm text-[var(--color-sage)] hover:underline">
                Sign up
              </Link>
            </>
          )}
        </div>
      </nav>
    </header>
  )
}
