import type { DrawStatus } from '../../types/DrawTypes.ts'

export const OWNER_STATUS_LABELS: Record<DrawStatus, string> = {
  DRAFT: "Not drawn yet",
  GENERATED: "Ready to finish",
  FINISHED: "Names drawn"
};

export const MEMBER_STATUS_LABELS: Record<DrawStatus, string> = {
  DRAFT: "Awaiting draw",
  GENERATED: "Awaiting draw",
  FINISHED: "Names drawn"
};

export const INVALID_EMAIL = 'Please enter a valid email address (up to 150 characters).'
export const INVALID_PASSWORD =
  'Use 8–64 characters including uppercase, lowercase, a number and a special character (maximum 72 UTF-8 bytes).'
