import type { ExchangeFormValues, ParticipantFormRow } from '../types/DrawTypes'

const DRAFT_KEY = 'santa.guestDraft.v1'
export const GUEST_LIMIT = 20

interface GuestDraft {
  details: ExchangeFormValues
  participants: ParticipantFormRow[]
}

export function storeGuestDraft(draft: GuestDraft) {
  sessionStorage.setItem(DRAFT_KEY, JSON.stringify(draft))
}

export function clearGuestDraft() {
  try {
    sessionStorage.removeItem(DRAFT_KEY)
  } catch {}
}

export function loadGuestDraft(): GuestDraft | null {
  try {
    const draft = JSON.parse(sessionStorage.getItem(DRAFT_KEY) ?? 'null')
    if (
      !draft ||
      !['title', 'exchangeDate', 'budget', 'placeOfExchange'].every(
        (key) => typeof draft.details?.[key] === 'string',
      ) ||
      !Array.isArray(draft.participants) ||
      draft.participants.length > GUEST_LIMIT
    )
      return null
    if (
      !draft.participants.every(
        (p: ParticipantFormRow) =>
          p &&
          Number.isSafeInteger(p.id) &&
          typeof p.name === 'string' &&
          typeof p.email === 'string',
      )
    )
      return null
    return draft
  } catch {
    return null
  }
}

function createPreviewId(): string {
  if (typeof crypto.randomUUID === 'function') return crypto.randomUUID()
  const bytes = crypto.getRandomValues(new Uint8Array(16))
  bytes[6] = (bytes[6] & 0x0f) | 0x40
  bytes[8] = (bytes[8] & 0x3f) | 0x80
  const hex = Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('')
  return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`
}

export function previewGuestDraw(participants: ParticipantFormRow[]) {
  const circle = [...participants]
  for (let i = circle.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    const participant = circle[i]
    circle[i] = circle[j]
    circle[j] = participant
  }
  return {
    id: createPreviewId(),
    circle,
    pairs: circle.map((giver, index) => {
      const receiver = circle[(index + 1) % circle.length]
      return {
        giverId: giver.id,
        giverName: giver.name,
        receiverId: receiver.id,
        receiverName: receiver.name,
      }
    }),
  }
}
