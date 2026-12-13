import { useState } from 'react'
import Input from './Input'
import { isValidEmail } from '../../helpers/ValidationHelpers'
import { INVALID_EMAIL } from '../../assets/constants/StringConstants'

interface EmailInputProps {
  value: string
  onChange: (value: string) => void
  label?: string
  placeholder?: string
  required?: boolean
  compact?: boolean
}

export default function EmailInput({
  value,
  onChange,
  label = 'Email address',
  placeholder = 'you@example.com',
  compact,
  required = true,
}: EmailInputProps) {
  const [touched, setTouched] = useState(false)
  return (
    <Input
      label={label}
      type="email"
      placeholder={placeholder}
      value={value}
      onChange={onChange}
      onBlur={() => setTouched(true)}
      compact={compact}
      required={required}
      error={
        touched && (required || value.trim() !== '') && !isValidEmail(value)
          ? INVALID_EMAIL
          : undefined
      }
    />
  )
}
