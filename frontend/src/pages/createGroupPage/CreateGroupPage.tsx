import { useAuth } from '../../context/AuthContext'
import MainLayout from '../../components/layout/MainLayout'
import BackToGroups from '../../components/group/BackToGroups'
import GroupEditor from '../../components/group/GroupEditor'

export default function CreateGroupPage() {
  const { user, isLoading, error } = useAuth()
  if (isLoading) return <p role="status">Loading…</p>
  return (
    <MainLayout fullName={user ? `${user.firstName} ${user.lastName}` : undefined}>
      <BackToGroups />
      {error ? <p role="alert">{error}</p> : <GroupEditor key={user?.id ?? 'guest'} />}
    </MainLayout>
  )
}
