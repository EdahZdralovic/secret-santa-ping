import { useNavigate } from 'react-router-dom'
import ReusableButton from './ReusableButton.tsx'
import { useAuth } from '../../context/AuthContext.tsx'

export default function LogoutButton() {
  const navigate = useNavigate()
  const { signOut } = useAuth()
  const handleLogout = () => {
    signOut()
    navigate('/login', { replace: true })
  }

  return (
    <ReusableButton variant="outline" onClick={handleLogout}>
      Logout
    </ReusableButton>
  )
}
