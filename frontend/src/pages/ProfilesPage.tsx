import { useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '../api/client'
import { useAuthStore } from '../store/authStore'

const AVATAR_COLORS = ['#e50914', '#2b6cb0', '#2f855a', '#b7791f', '#805ad5']

export function ProfilesPage() {
  const { setActiveProfile, logout } = useAuthStore()
  const queryClient = useQueryClient()
  const [adding, setAdding] = useState(false)
  const [newName, setNewName] = useState('')
  const [isKids, setIsKids] = useState(false)

  const profiles = useQuery({
    queryKey: ['profiles'],
    queryFn: api.getProfiles,
  })

  const createProfile = useMutation({
    mutationFn: () => api.createProfile(newName.trim(), isKids),
    onSuccess: () => {
      setNewName('')
      setIsKids(false)
      setAdding(false)
      queryClient.invalidateQueries({ queryKey: ['profiles'] })
    },
  })

  const handleCreate = (e: FormEvent) => {
    e.preventDefault()
    if (!newName.trim()) return
    createProfile.mutate()
  }

  return (
    <div className="nf-profiles-page">
      <header className="nf-auth-header">
        <span className="brand">NETFLIX</span>
        <button className="nf-signout-btn" onClick={logout}>
          Sign out
        </button>
      </header>

      <main className="nf-profiles-container">
        <h1>Who&apos;s watching?</h1>

        {profiles.isPending && <p>Loading profiles...</p>}

        <div className="nf-profiles-grid">
          {profiles.data?.map((profile, idx) => (
            <button
              key={profile.id}
              className="nf-profile-tile"
              onClick={() => setActiveProfile(profile)}
            >
              <div
                className="nf-profile-avatar"
                style={{ backgroundColor: AVATAR_COLORS[idx % AVATAR_COLORS.length] }}
              >
                {profile.name.charAt(0).toUpperCase()}
              </div>
              <span className="nf-profile-name">
                {profile.name}
                {profile.kids && ' (Kids)'}
              </span>
            </button>
          ))}

          {(profiles.data?.length ?? 0) < 5 && !adding && (
            <button className="nf-profile-tile" onClick={() => setAdding(true)}>
              <div className="nf-profile-avatar nf-profile-add">+</div>
              <span className="nf-profile-name">Add Profile</span>
            </button>
          )}
        </div>

        {adding && (
          <form className="nf-add-profile-form" onSubmit={handleCreate}>
            <input
              type="text"
              placeholder="Profile name"
              value={newName}
              onChange={(e) => setNewName(e.target.value)}
              autoFocus
              required
            />
            <label className="nf-checkbox">
              <input
                type="checkbox"
                checked={isKids}
                onChange={(e) => setIsKids(e.target.checked)}
              />
              Kids profile
            </label>
            <div className="nf-add-profile-actions">
              <button type="submit" className="nf-btn-red" disabled={createProfile.isPending}>
                Save
              </button>
              <button type="button" className="nf-btn-secondary" onClick={() => setAdding(false)}>
                Cancel
              </button>
            </div>
          </form>
        )}
      </main>
    </div>
  )
}
