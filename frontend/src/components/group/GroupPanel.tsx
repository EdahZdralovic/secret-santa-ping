import type { ReactNode } from 'react'

import {
  GROUP_DETAILS_PANEL_CLASSES,
  GROUP_DETAILS_TITLE_CLASSES,
} from '../../assets/constants/TailwindConstants'

interface GroupPanelProps {
  title: string
  description?: string
  badge?: ReactNode
  children: ReactNode
  className?: string
  contentClassName?: string
}

export default function GroupPanel({
  title,
  description,
  badge,
  children,
  className = '',
  contentClassName = 'p-5 pt-0',
}: GroupPanelProps) {
  return (
    <section className={`${GROUP_DETAILS_PANEL_CLASSES} overflow-hidden ${className}`}>
      <div className="flex items-center justify-between gap-4 p-5">
        <div>
          <h2 className={GROUP_DETAILS_TITLE_CLASSES}>{title}</h2>

          {description && <p className="mt-1 text-sm text-[var(--color-sage)]">{description}</p>}
        </div>

        {badge}
      </div>
      <div className={contentClassName}>{children}</div>
    </section>
  )
}
