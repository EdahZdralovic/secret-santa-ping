import MainLayout from '../../components/layout/MainLayout'
import WelcomeBanner from '../../components/home/WelcomeBanner'
import GuestGroups from '../../components/home/GuestGroups'
import HowItWorks from '../../components/home/HowItWorks'
import MyGroups from '../../components/home/MyGroups'
import EmailVerificationBanner from '../../components/auth/EmailVerificationBanner'
import { useAuth } from '../../context/AuthContext'

export default function HomePage() {
  const { user, isLoading, error, signOut } = useAuth()

  if (isLoading) {
    return (
      <p role="status" className="grid min-h-screen place-items-center">
        Loading…
      </p>
    )
  }

  return (
    <MainLayout fullName={user ? `${user.firstName} ${user.lastName}` : undefined}>
      {error ? (
        <div className="space-y-3">
          <p role="alert">{error}</p>
          <button onClick={() => window.location.reload()} className="mr-4 underline">
            Try again
          </button>
          <button onClick={signOut} className="underline">
            Log out
          </button>
        </div>
      ) : (
        <>
          <WelcomeBanner firstName={user?.firstName} />
          {user ? (
            <>
              {!user.emailVerified && <EmailVerificationBanner />}
              <MyGroups key={user.id} />
            </>
          ) : (
            <>
              <GuestGroups />
              <HowItWorks />
            </>
          )}
        </>
      )}
    </MainLayout>
  )
}
