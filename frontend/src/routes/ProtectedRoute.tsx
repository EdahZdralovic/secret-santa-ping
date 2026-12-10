import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute() {
  const { isAuthenticated, isLoading, error, signOut } = useAuth()
  if (isLoading) {
    return <div className="flex min-h-screen items-center justify-center">Loading...</div>
  }
  if (error) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center gap-4">
        <p>{error}</p>
        <button onClick={() => window.location.reload()}>Try again</button>
        <button onClick={signOut}>Log out</button>
      </div>
    )
  }
  
  return isAuthenticated ? <Outlet /> : <Navigate to="/login" replace />
}
