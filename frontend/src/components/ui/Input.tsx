import { useId } from 'react'
import { GROUP_FORM_INPUT_CLASSES } from '../../assets/constants/TailwindConstants'

interface InputProps {
  label: string
  type?: string
  placeholder?: string
  value: string
  onChange: (value: string) => void
  error?: string
  onBlur?: () => void
  compact?: boolean
  required?: boolean
}

export default function Input({
  label,
  type = 'text',
  placeholder,
  value,
  onChange,
  error,
  onBlur,
  compact,
  required = false,
}: InputProps) {
  const id = useId()
  return (
    <div className="w-full space-y-2">
      <label
        htmlFor={id}
        className={
          compact ? 'sr-only' : 'block text-sm font-semibold text-[var(--color-text-primary)]'
        }
      >
        {label}
      </label>

      <input
        id={id}
        onBlur={onBlur}
        required={required}
        aria-invalid={!!error}
        aria-describedby={error ? id + '-error' : undefined}
        type={type}
        placeholder={placeholder}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className={
          compact
            ? GROUP_FORM_INPUT_CLASSES
            : `w-full rounded-xl border bg-[var(--color-cream)] px-4 py-4 text-sm text-[var(--color-text-primary)] outline-none placeholder:text-[var(--color-text-secondary)] focus:ring-2 ${error ? 'border-red-500 focus:ring-red-500/15' : 'border-[var(--color-border)] focus:border-[var(--color-sage)] focus:ring-[var(--color-sage)]/15'}`
        }
      />

      {error && (
        <p id={id + '-error'} role="status" className="text-xs text-red-600">
          {error}
        </p>
      )}
    </div>
  )
}
