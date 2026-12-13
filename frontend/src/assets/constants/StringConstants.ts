import type { DrawStatus } from '../../types/DrawTypes.ts'

export const OWNER_STATUS_LABELS: Record<DrawStatus, string> = {
  DRAFT: 'Not drawn yet',
  GENERATED: 'Ready to finish',
  FINISHED: 'Names drawn',
}

export const MEMBER_STATUS_LABELS: Record<DrawStatus, string> = {
  DRAFT: 'Awaiting draw',
  GENERATED: 'Awaiting draw',
  FINISHED: 'Names drawn',
}

export const INVALID_EMAIL = 'Please enter a valid email address (up to 150 characters).'
export const INVALID_PASSWORD =
  'Use at least 8 characters, including at least one letter and one digit (maximum 72 UTF-8 bytes).'

export const HOW_IT_WORKS_STEPS = [
  { id: '01', title: 'Make a group', description: 'Choose the date, location, and gift budget.' },
  { id: '02', title: 'Invite your people', description: 'Add each person by name and email.' },
  {
    id: '03',
    title: 'Draw & exchange',
    description: 'Preview the pairings, then finish the draw to email everyone their assignment.',
  },
]
