import { Link } from 'react-router-dom'
import { ArrowLeft } from 'lucide-react'

export default function BackToGroups() {
  return (
      <Link
        to="/home"
        className="inline-flex items-center gap-2 text-sm font-semibold text-[var(--color-action)] hover:underline"
      >
        <ArrowLeft size={16} />
        Back to my groups
      </Link>
  )
}
