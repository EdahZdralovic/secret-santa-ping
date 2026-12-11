import { Navigate, Route, Routes } from 'react-router-dom'

import LoginPage from './pages/loginPage/LoginPage'
import RegisterPage from './pages/registerPage/RegisterPage.tsx'
import HomePage from './pages/homePage/HomePage.tsx'
import ProtectedRoute from './routes/ProtectedRoute.tsx'
import CreateGroupPage from './pages/createGroupPage/CreateGroupPage.tsx'

import GroupDetailsPage from './pages/groupDetailsPage/GroupDetailsPage.tsx'
import VerifyEmailPage from './pages/verifyEmailPage/VerifyEmailPage.tsx'

function App() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/login" replace />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/verify-email" element={<VerifyEmailPage />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/home" element={<HomePage />} />
        <Route path="/groups/:groupId" element={<GroupDetailsPage />} />
        <Route path="/groups/new" element={<CreateGroupPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}

export default App
