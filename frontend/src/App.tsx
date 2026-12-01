import { useAuthStore } from './store/authStore'
import { AuthPage } from './pages/AuthPage'
import { ProfilesPage } from './pages/ProfilesPage'
import { BrowsePage } from './pages/BrowsePage'

export default function App() {
  const token = useAuthStore((s) => s.token)
  const activeProfile = useAuthStore((s) => s.activeProfile)

  if (!token) {
    return <AuthPage />
  }
  if (!activeProfile) {
    return <ProfilesPage />
  }
  return <BrowsePage />
}
