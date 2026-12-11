import { useEffect, useState } from 'react'

import { getDrawDetails } from '../services/DrawServices'
import { getErrorMessage } from '../helpers/ErrorHelpers'

import type { DrawDetailsResponse } from '../types/DrawTypes'

export default function useGroupDetails(id: string | undefined) {
  const [data, setData] = useState<DrawDetailsResponse | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false
    const loadGroup = async () => {
      setIsLoading(true)
      setError('')
      setData(null)

      const drawId = Number(id)

      if (!Number.isSafeInteger(drawId) || drawId <= 0) {
        setError('Invalid group ID.')
        setIsLoading(false)
        return
      }

      try {
        const response = await getDrawDetails(drawId)

        if (!cancelled) {
          setData(response)
        }
      } catch (error) {
        if (!cancelled) {
          setError(getErrorMessage(error, 'Failed to load group details.'))
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false)
        }
      }
    }
    loadGroup()
    return () => {
      cancelled = true
    }
  }, [id])

  return {
    data,
    isLoading,
    error,
  }
}
