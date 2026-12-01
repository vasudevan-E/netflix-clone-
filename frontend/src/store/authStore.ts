import { create } from 'zustand'
import type { Profile, UserInfo } from '../types'

type AuthState = {
  token: string | null
  user: UserInfo | null
  activeProfile: Profile | null
  setAuth: (token: string, user: UserInfo) => void
  setActiveProfile: (profile: Profile | null) => void
  logout: () => void
}

const TOKEN_KEY = 'nf_token'
const USER_KEY = 'nf_user'
const PROFILE_KEY = 'nf_profile'

function loadJson<T>(key: string): T | null {
  try {
    const raw = localStorage.getItem(key)
    return raw ? (JSON.parse(raw) as T) : null
  } catch {
    return null
  }
}

export const useAuthStore = create<AuthState>((set) => ({
  token: localStorage.getItem(TOKEN_KEY),
  user: loadJson<UserInfo>(USER_KEY),
  activeProfile: loadJson<Profile>(PROFILE_KEY),

  setAuth: (token, user) => {
    localStorage.setItem(TOKEN_KEY, token)
    localStorage.setItem(USER_KEY, JSON.stringify(user))
    set({ token, user })
  },

  setActiveProfile: (profile) => {
    if (profile) {
      localStorage.setItem(PROFILE_KEY, JSON.stringify(profile))
    } else {
      localStorage.removeItem(PROFILE_KEY)
    }
    set({ activeProfile: profile })
  },

  logout: () => {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
    localStorage.removeItem(PROFILE_KEY)
    set({ token: null, user: null, activeProfile: null })
  },
}))
