import { useEffect, useState } from 'react'
import { getMyGroups } from '../services/DrawServices'
import { getErrorMessage } from '../helpers/ErrorHelpers'
import type { MyGroupsResponse } from '../types/DrawTypes'

export default function useMyGroups() {
  const [groups, setGroups] = useState<MyGroupsResponse | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    getMyGroups().then(
      (data) => {
        if (active) setGroups(data)
      },
      (cause) => {
        if (active) setError(getErrorMessage(cause, 'Could not load your groups.'))
      },
    )
    return () => {
      active = false
    }
  }, [])

  return { groups, error, isLoading: groups === null && !error }
}
