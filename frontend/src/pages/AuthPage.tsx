import { useState, type FormEvent } from 'react'
import { api } from '../api/client'
import { useAuthStore } from '../store/authStore'

export function AuthPage() {
  const setAuth = useAuthStore((s) => s.setAuth)
  const [mode, setMode] = useState<'login' | 'register'>('login')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [profileName, setProfileName] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      const res =
        mode === 'login'
          ? await api.login(email, password)
          : await api.register(email, password, profileName || 'Member')
      setAuth(res.accessToken, res.user)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Authentication failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="nf-auth-page">
      <header className="nf-auth-header">
        <span className="brand">NETFLIX</span>
      </header>

      <main className="nf-auth-card">
        <h1>{mode === 'login' ? 'Sign In' : 'Create Account'}</h1>
        {error && <div className="nf-error-banner">{error}</div>}

        <form onSubmit={handleSubmit} className="nf-auth-form">
          {mode === 'register' && (
            <input
              type="text"
              placeholder="Profile name (e.g. Alex)"
              value={profileName}
              onChange={(e) => setProfileName(e.target.value)}
            />
          )}
          <input
            type="email"
            placeholder="Email address"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
          <input
            type="password"
            placeholder="Password (min 6 chars)"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            minLength={6}
          />
          <button type="submit" className="nf-btn-red" disabled={loading}>
            {loading ? 'Please wait...' : mode === 'login' ? 'Sign In' : 'Get Started'}
          </button>
        </form>

        <p className="nf-auth-switch">
          {mode === 'login' ? (
            <>
              New to Netflix?{' '}
              <button type="button" onClick={() => setMode('register')}>
                Sign up now
              </button>
            </>
          ) : (
            <>
              Already have an account?{' '}
              <button type="button" onClick={() => setMode('login')}>
                Sign in
              </button>
            </>
          )}
        </p>
      </main>
    </div>
  )
}
