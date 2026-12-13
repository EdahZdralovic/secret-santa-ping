import { Navigate, useParams } from 'react-router-dom'
import useGroupDetails from '../../hooks/useGroupDetails'
import { useAuth } from '../../context/AuthContext'
import GroupEditor from '../../components/group/GroupEditor'
import MainLayout from '../../components/layout/MainLayout'
import BackToGroups from '../../components/group/BackToGroups'

function SavedGroup({ id }: { id: string }) {
  const { data, isLoading, error } = useGroupDetails(id)
  if (isLoading) return <p role="status">Loading group…</p>
  if (error || !data) return <p role="alert">{error || 'Group not found.'}</p>
  if (!data.draw.isOrganizer || data.draw.status === 'FINISHED') {
    return <Navigate to={`/groups/${data.draw.id}`} replace />
  }
  return <GroupEditor initialData={data} />
}

export default function EditGroupPage() {
  const { groupId } = useParams()
  const { user } = useAuth()
  if (!user) return null
  return (
    <MainLayout fullName={`${user.firstName} ${user.lastName}`}>
      <BackToGroups />
      <SavedGroup key={`${user.id}-${groupId}`} id={groupId ?? ''} />
    </MainLayout>
  )
}
