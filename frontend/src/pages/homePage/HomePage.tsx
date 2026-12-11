import { useEffect, useState } from 'react'
import { Plus } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import axios from 'axios'
import type { MyGroupsResponse } from '../../types/DrawTypes.ts'
import { useAuth } from '../../context/AuthContext.tsx'
import { getMyGroups } from '../../services/DrawServices.ts'
import ReusableButton from '../../components/button/ReusableButton.tsx'
import GroupSection from '../../components/home/GroupSection.tsx'
import MainLayout from '../../components/layout/MainLayout.tsx'
import WelcomeBanner from '../../components/home/WelcomeBanner.tsx'

import EmailVerificationBanner from '../../components/auth/EmailVerificationBanner'

export default function HomePage() {
  const navigate = useNavigate()
  const { user } = useAuth()
  const [groups, setGroups] = useState<MyGroupsResponse>({
    createdGroups: [],
    invitedGroups: [],
  })
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false

    const fetchGroups = async () => {
      try {
        const response = await getMyGroups()

        if (!cancelled) {
          setGroups(response)
        }
      } catch (error) {
        if (cancelled) return

        if (axios.isAxiosError(error)) {
          setError(error.response?.data?.message || 'Failed to load groups.')
        } else {
          setError('Something went wrong.')
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false)
        }
      }
    }
    void fetchGroups()

    return () => {
      cancelled = true
    }
  }, [])

  const totalGroups = groups.createdGroups.length + groups.invitedGroups.length

  if (!user) return null

  return (
    <MainLayout fullName={`${user.firstName} ${user.lastName}`}>
      <WelcomeBanner firstName={user.firstName} />
      {!user.emailVerified && <EmailVerificationBanner />}
      <section className="mt-8">
        <div className="mb-5 flex flex-col justify-between gap-4 md:flex-row md:items-center">
          <div>
            <h2 className="font-display text-4xl text-[var(--color-forest)]">My groups</h2>

            <p className="mt-2 text-sm text-[var(--color-text-secondary)]">
              Manage the groups you created or find your recipient in groups you joined.
            </p>
          </div>
          <div className="flex items-center gap-3">
            {!isLoading && !error && (
              <span className="rounded-full bg-[var(--color-soft-gold)] px-3 py-1.5 text-xs font-semibold text-[var(--color-forest)]">
                {totalGroups} {totalGroups === 1 ? 'exchange' : 'exchanges'}
              </span>
            )}

            <ReusableButton onClick={() => navigate('/groups/new')}>
              <Plus size={18} />
              Create group
            </ReusableButton>
          </div>
        </div>
        {isLoading && (
          <p className="py-10 text-center text-[var(--color-text-secondary)]">
            Loading your groups...
          </p>
        )}
        {error && (
          <p role="alert" className="py-6 text-center text-[var(--color-action)]">
            {error}
          </p>
        )}
        {!isLoading && !error && (
          <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
            <GroupSection groups={groups.createdGroups} isOwner />

            <GroupSection groups={groups.invitedGroups} isOwner={false} />
          </div>
        )}
      </section>
    </MainLayout>
  )
}
