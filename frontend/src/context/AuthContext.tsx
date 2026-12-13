import type { ReactNode } from 'react'
import { createContext, useContext, useEffect, useState } from 'react'
import axios from 'axios'

import { getCurrentUser, login, logout } from '../services/AuthServices'
import { getAccessToken } from '../services/TokenStore'
import type { LoginRequest, UserResponse } from '../types/AuthTypes'

interface AuthContextType {
  user: UserResponse | null
  isAuthenticated: boolean
  isLoading: boolean
  error: string | null
  signIn: (credentials: LoginRequest) => Promise<void>
  signOut: () => void
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let cancelled = false

    const initializeAuth = async () => {
      try {
        if (getAccessToken()) {
          const currentUser = await getCurrentUser()

          if (!cancelled) {
            setUser(currentUser)
          }
        }
      } catch (error) {
        if (cancelled) return

        if (axios.isAxiosError(error) && error.response?.status === 401) {
          logout()
          setUser(null)
        } else {
          setError('Unable to restore your session.')
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false)
        }
      }
    }
    void initializeAuth()
    return () => {
      cancelled = true
    }
  }, [])

  const signIn = async (credentials: LoginRequest) => {
    const response = await login(credentials)
    setUser(response.user)
    setError(null)
  }
  const signOut = () => {
    logout()
    setUser(null)
    setError(null)
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: user !== null,
        isLoading,
        error,
        signIn,
        signOut,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider')
  }
  return context
}
