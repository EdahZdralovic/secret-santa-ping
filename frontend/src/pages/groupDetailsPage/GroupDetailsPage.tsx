import { GroupDetails } from '../../components/group/GroupDetails.tsx'
import MainLayout from '../../components/layout/MainLayout.tsx'
import BackToGroups from '../../components/group/BackToGroups.tsx'
import { useAuth } from '../../context/AuthContext.tsx'
import { useParams } from 'react-router-dom'

export default function GroupDetailsPage() {
  const { user } = useAuth()
  const { groupId } = useParams()
  const id = Number(groupId)
  if (!user) return null
  return (
    <MainLayout fullName={`${user.firstName} ${user.lastName}`}>
      <BackToGroups />
      {groupId && /^\d+$/.test(groupId) && Number.isSafeInteger(id) && id > 0 ? (
        <GroupDetails key={`${user.id}-${id}`} id={id} />
      ) : (
        <p role="alert" className="mt-6">
          Group not found.
        </p>
      )}
    </MainLayout>
  )
}
