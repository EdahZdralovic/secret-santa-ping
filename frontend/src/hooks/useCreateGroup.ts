import { type FormEvent, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'

import { useAuth } from '../context/AuthContext'

import {
  addParticipant,
  createDraw,
  finishDraw,
  generatePairs,
  getDrawDetails,
} from '../services/DrawServices'

import { normalizeParticipants, toCreateDrawRequest, validateGroup } from '../helpers/DrawHelpers'
import { getErrorMessage } from '../helpers/ErrorHelpers'
import type { ExchangeFormValues, PairResponse, ParticipantFormRow } from '../types/DrawTypes'

export default function useCreateGroup() {
  const navigate = useNavigate()
  const { user } = useAuth()
  const [details, setDetails] = useState<ExchangeFormValues>({
    title: '',
    exchangeDate: '',
    budget: '',
    placeOfExchange: '',
  })
  const [participants, setParticipants] = useState<ParticipantFormRow[]>(() =>
    user
      ? [
          {
            id: 1,
            name: `${user.firstName} ${user.lastName}`,
            email: user.email,
          },
        ]
      : [],
  )

  const nextParticipantId = useRef(2)

  const [drawId, setDrawId] = useState<number | null>(null)
  const [pairs, setPairs] = useState<PairResponse[]>([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState<'draw' | 'finish' | null>(null)

  const isDrawing = loading === 'draw'
  const isFinishing = loading === 'finish'
  const isSaved = drawId !== null
  const hasPairs = pairs.length > 0
  const isDisabled = isSaved || loading !== null

  const handleAddParticipant = () => {
    const id = nextParticipantId.current++

    setParticipants((previous) => [...previous, { id, name: '', email: '' }])
  }

  const handleRemoveParticipant = (id: number) => {
    setParticipants((previous) => previous.filter((participant) => participant.id !== id))
  }

  const handleParticipantChange = (id: number, field: 'name' | 'email', value: string) => {
    setParticipants((previous) =>
      previous.map((participant) =>
        participant.id === id ? { ...participant, [field]: value } : participant,
      ),
    )
  }

  const handleDraw = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()

    if (loading) return

    setError('')

    const normalizedParticipants = normalizeParticipants(participants)
    const validationError = validateGroup(details, normalizedParticipants)

    if (validationError) {
      setError(validationError)
      return
    }

    setLoading('draw')
    setPairs([])

    try {
      const currentDrawId = drawId ?? (await createDraw(toCreateDrawRequest(details))).id

      setDrawId(currentDrawId)

      const savedDraw = await getDrawDetails(currentDrawId)

      const existingEmails = new Set(
        savedDraw.participants.map((participant) => participant.email?.trim().toLowerCase()),
      )

      for (const participant of normalizedParticipants) {
        if (!existingEmails.has(participant.email)) {
          await addParticipant(currentDrawId, participant)
        }
      }

      const generatedPairs = await generatePairs(currentDrawId)

      setPairs(generatedPairs)
    } catch (error) {
      setError(getErrorMessage(error, 'Failed to generate the draw.'))
    } finally {
      setLoading(null)
    }
  }

  const handleFinish = async () => {
    if (drawId === null || !hasPairs || loading) return

    setError('')
    setLoading('finish')

    try {
      await finishDraw(drawId)

      navigate('/home', { replace: true })
    } catch (error) {
      setError(getErrorMessage(error, 'Failed to finish the group.'))
    } finally {
      setLoading(null)
    }
  }

  return {
    user,
    details,
    setDetails,
    participants,
    pairs,
    error,
    isDrawing,
    isFinishing,
    isSaved,
    hasPairs,
    isDisabled,
    handleAddParticipant,
    handleRemoveParticipant,
    handleParticipantChange,
    handleDraw,
    handleFinish,
  }
}
