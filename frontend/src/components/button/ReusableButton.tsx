import type { ButtonHTMLAttributes } from 'react'
import {
  BUTTON_BASE_CLASSES,
  BUTTON_OUTLINE_CLASSES,
  BUTTON_PRIMARY_CLASSES,
  BUTTON_SECONDARY_CLASSES,
} from '../../assets/constants/TailwindConstants.ts'

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'outline'
  fullWidth?: boolean
  isLoading?: boolean
}

export default function ReusableButton({
  children,
  variant = 'primary',
  fullWidth = false,
  isLoading = false,
  disabled,
  className = '',
  type = 'button',
  onClick,
}: ButtonProps) {
  let variantClasses = ''

  const baseClasses = BUTTON_BASE_CLASSES

  if (variant === 'primary') {
    variantClasses = BUTTON_PRIMARY_CLASSES
  } else if (variant === 'secondary') {
    variantClasses = BUTTON_SECONDARY_CLASSES
  } else if (variant === 'outline') {
    variantClasses = BUTTON_OUTLINE_CLASSES
  }

  return (
    <button
      type={type}
      disabled={disabled || isLoading}
      aria-busy={isLoading}
      onClick={onClick}
      className={`${baseClasses} ${variantClasses} ${fullWidth ? 'w-full' : ''} ${className}`}
    >
      {isLoading && (
        <span className="h-4 w-4 animate-spin rounded-full border-2 border-current border-r-transparent" />
      )}
      {children}
    </button>
  )
}
