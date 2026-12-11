import type {
  AddParticipantRequest,
  CreateDrawRequest,
  ExchangeFormValues,
  PairingRow,
  PairResponse,
  ParticipantFormRow,
} from '../types/DrawTypes'

export function todayDate(): string {
  const today = new Date()
  return `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
}

export function normalizeParticipants(participants: ParticipantFormRow[]): AddParticipantRequest[] {
  return participants.map((participant) => ({
    name: participant.name.trim(),
    email: participant.email.trim().toLowerCase(),
  }))
}

export function validateGroup(
  details: ExchangeFormValues,
  participants: AddParticipantRequest[],
): string | null {
  const uniqueEmails = new Set(participants.map((p) => p.email))
  
  if (!details.title.trim()) {
    return 'Group name is required.'
  }
  if (details.exchangeDate && details.exchangeDate < todayDate()) {
    return 'Exchange date cannot be in the past.'
  }
  if (details.placeOfExchange.trim().length > 255) {
    return 'Exchange location must not exceed 255 characters.'
  }
  if (participants.length < 2) {
    return 'At least two participants are required.'
  }
  if (participants.some((p) => !p.name || !p.email)) {
    return 'All participant fields must be completed.'
  }
  if (uniqueEmails.size !== participants.length) {
    return 'Participants must have unique email addresses.'
  }
  if (details.budget !== '') {
    const budget = Number(details.budget)
    if (!Number.isFinite(budget) || budget < 0) {
      return 'Invalid budget amount.'
    }
  }
  return null
}

export function toCreateDrawRequest(details: ExchangeFormValues): CreateDrawRequest {
  return {
    title: details.title.trim(),
    description: null,
    exchangeDate: details.exchangeDate || null,
    budget: details.budget === '' ? null : Number(details.budget),
    placeOfExchange: details.placeOfExchange.trim() || null,
  }
}

export function formatExchangeDate(date: string | null): string {
  if (!date) return "Not specified";
  
  return new Date(`${date}T00:00:00`).toLocaleDateString("en-US", {
    year: "numeric",
    month: "long",
    day: "numeric"
  });
}

export function formatBudget(budget: number | null): string {
  if (budget === null) return "Not specified";
  
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "EUR",
    maximumFractionDigits: 2,
    minimumFractionDigits: 0
  }).format(budget);
}

export function toPairingRows(pairs: PairResponse[]): PairingRow[] {
  return pairs.map((pair) => ({
    id: pair.giverId,
    giver: pair.giverName,
    recipient: pair.receiverName,
  }))
}
