import type {
  AddParticipantRequest,
  CreateDrawRequest,
  ExchangeFormValues,
  ParticipantFormRow,
} from '../types/DrawTypes'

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
    placeOfExchange: null,
  }
}
