import { useId, useState } from 'react'

interface PasswordInputProps {
  label: string
  placeholder?: string
  value: string
  onChange: (value: string) => void
  error?: string
  onBlur?: () => void
}

export default function PasswordInput({
  label,
  placeholder,
  value,
  onChange,
  onBlur,
  error,
}: PasswordInputProps) {
  const id = useId()
  const [visible, setVisible] = useState(false)

  return (
    <div className="w-full space-y-2">
      <label htmlFor={id} className="block text-sm font-semibold text-[var(--color-text-primary)]">
        {label}
      </label>

      <div className="relative">
        <input
          type={visible ? 'text' : 'password'}
          id={id}
          onBlur={onBlur}
          aria-invalid={!!error}
          aria-describedby={error ? id + '-error' : undefined}
          placeholder={placeholder}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className={`w-full rounded-xl border bg-[var(--color-cream)] px-4 py-4 pr-14 text-sm text-[var(--color-text-primary)] outline-none placeholder:text-[var(--color-text-secondary)] focus:ring-2 ${error ? 'border-red-500 focus:ring-red-500/15' : 'border-[var(--color-border)] focus:border-[var(--color-sage)] focus:ring-[var(--color-sage)]/15'}`}
        />

        <button
          type="button"
          onClick={() => setVisible(!visible)}
          className="absolute right-4 top-1/2 -translate-y-1/2 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-text-primary)]"
        >
          {visible ? 'Hide' : 'Show'}
        </button>
      </div>

      {error && (
        <p id={id + '-error'} role="status" className="text-xs text-red-600">
          {error}
        </p>
      )}
    </div>
  )
}
