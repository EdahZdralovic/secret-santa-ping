import { type FormEvent, useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'

import { useAuth } from '../context/AuthContext'

import {
  saveDraft,
  updateDraft,
  finishDraw,
  finishGuestDraw,
  generatePairs,
} from '../services/DrawServices'

import {
  normalizeParticipants,
  toCreateDrawRequest,
  toSaveDraftRequest,
  validateGroup,
} from '../helpers/DrawHelpers'
import {
  clearGuestDraft,
  loadGuestDraft,
  storeGuestDraft,
  previewGuestDraw,
  GUEST_LIMIT,
} from '../helpers/GuestDraw'
import { getErrorMessage } from '../helpers/ErrorHelpers'
import type {
  AddParticipantRequest,
  DrawDetailsResponse,
  ExchangeFormValues,
  PairResponse,
  ParticipantFormRow,
} from '../types/DrawTypes'

export default function useCreateGroup(initialData?: DrawDetailsResponse) {
  const navigate = useNavigate()
  const { user } = useAuth()
  const [draft] = useState(() => (initialData ? null : loadGuestDraft()))
  const [details, updateDetails] = useState<ExchangeFormValues>(
    draft?.details ?? {
      title: initialData?.draw.title ?? '',
      description: initialData?.draw.description ?? '',
      exchangeDate: initialData?.draw.exchangeDate ?? '',
      budget: initialData?.draw.budget?.toString() ?? '',
      placeOfExchange: initialData?.draw.placeOfExchange ?? '',
    },
  )
  const [participants, setParticipants] = useState<ParticipantFormRow[]>(
    initialData?.participants.map((p) => ({ id: p.id, name: p.name, email: p.email ?? '' })) ??
      draft?.participants ?? [
        { id: 1, name: user ? `${user.firstName} ${user.lastName}` : '', email: user?.email ?? '' },
      ],
  )
  const nextParticipantId = useRef(Math.max(0, ...participants.map((p) => p.id)) + 1)
  const [preview, setPreview] = useState<ReturnType<typeof previewGuestDraw> | null>(null)
  const [guestFinished, setGuestFinished] = useState(false)
  const pending = useRef(false)

  const [drawId, setDrawId] = useState<number | null>(initialData?.draw.id ?? null)
  const [pairs, setPairs] = useState<PairResponse[]>(initialData?.pairs ?? [])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState<'save' | 'draw' | 'finish' | null>(null)

  const isDrawing = loading === 'draw'
  const isFinishing = loading === 'finish'
  const isSaving = loading === 'save'
  const hasPairs = pairs.length > 0
  const isDisabled = loading !== null

  useEffect(() => {
    if (user) {
      if (draft) clearGuestDraft()
      return
    }
    if (guestFinished) return
    const hasInput =
      Object.values(details).some(Boolean) || participants.some((p) => p.name || p.email)
    try {
      if (hasInput) storeGuestDraft({ details, participants })
      else clearGuestDraft()
    } catch {
      // Private browsing may disable storage. Drawing and emailing still work.
    }
  }, [user, draft, details, participants, guestFinished])

  const invalidatePreview = () => {
    setPreview(null)
    setPairs([])
  }

  const setDetails = (values: ExchangeFormValues) => {
    if (!user) invalidatePreview()
    updateDetails(values)
  }

  const continueWithAccount = (path: '/login' | '/register') => {
    try {
      storeGuestDraft({ details, participants })
      navigate(path)
    } catch {
      setError('Could not keep this draft in your browser. Enable session storage and try again.')
    }
  }

  const handleAddParticipant = () => {
    if (!user && participants.length >= GUEST_LIMIT) {
      setError(`Guest groups can include up to ${GUEST_LIMIT} people.`)
      return
    }
    invalidatePreview()
    const id = nextParticipantId.current++

    setParticipants((previous) => [...previous, { id, name: '', email: '' }])
  }

  const handleRemoveParticipant = (id: number) => {
    invalidatePreview()
    setParticipants((previous) => previous.filter((participant) => participant.id !== id))
  }

  const handleParticipantChange = (id: number, field: 'name' | 'email', value: string) => {
    invalidatePreview()
    setParticipants((previous) =>
      previous.map((participant) =>
        participant.id === id ? { ...participant, [field]: value } : participant,
      ),
    )
  }

  const persistDraft = async (people: AddParticipantRequest[]) => {
    const request = toSaveDraftRequest(details, people)
    const saved = drawId === null ? await saveDraft(request) : await updateDraft(drawId, request)
    setDrawId(saved.draw.id)
    setPairs(saved.pairs)
    return saved
  }

  const runAction = async (action: 'save' | 'draw' | 'finish') => {
    if (loading || pending.current || guestFinished || (action === 'finish' && !hasPairs)) return
    if (!user && action === 'save') return
    const people = normalizeParticipants(participants)
    const validationError = validateGroup(details, people, action !== 'save')
    setError(validationError ?? '')
    if (validationError) return

    pending.current = true
    setLoading(action)
    try {
      if (!user) {
        if (action === 'draw') {
          const next = previewGuestDraw(participants.filter((p) => p.name.trim() || p.email.trim()))
          setPreview(next)
          setPairs(next.pairs)
        } else if (preview) {
          await finishGuestDraw(
            preview.id,
            toCreateDrawRequest(details),
            normalizeParticipants(preview.circle),
          )
          setGuestFinished(true)
          clearGuestDraft()
        }
        return
      }

      const saved = await persistDraft(people)
      if (action === 'draw') {
        setPairs(await generatePairs(saved.draw.id))
        return
      }
      if (action === 'finish') {
        if (saved.draw.status !== 'GENERATED') {
          setError('Participants have changed. Draw names again before finishing.')
          return
        }
        await finishDraw(saved.draw.id)
      }
      navigate('/', { replace: true })
    } catch (cause) {
      setError(getErrorMessage(cause, `Could not ${action} this group. Please try again.`))
    } finally {
      pending.current = false
      setLoading(null)
    }
  }

  const handleDraw = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    return runAction('draw')
  }

  return {
    user,
    guestFinished,
    continueWithAccount,
    details,
    setDetails,
    participants,
    pairs,
    error,
    isDrawing,
    isFinishing,
    isSaving,
    hasPairs,
    isDisabled,
    handleAddParticipant,
    handleRemoveParticipant,
    handleParticipantChange,
    handleDraw,
    handleFinish: () => runAction('finish'),
    handleSave: () => runAction('save'),
  }
}
