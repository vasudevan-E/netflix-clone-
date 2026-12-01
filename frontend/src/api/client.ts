import { useAuthStore } from '../store/authStore'
import type {
  AuthResponse,
  ContinueWatchingItem,
  HomeFeed,
  PlaybackInfo,
  Profile,
  TitleDetail,
  TitleSummary,
} from '../types'

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = useAuthStore.getState().token
  const headers = new Headers(options.headers)
  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json')
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  const res = await fetch(path, { ...options, headers })
  if (res.status === 401) {
    useAuthStore.getState().logout()
  }
  if (!res.ok) {
    const body = await res.json().catch(() => ({}))
    throw new Error((body as { error?: string }).error ?? `Request failed (${res.status})`)
  }
  if (res.status === 204) {
    return undefined as T
  }
  return res.json() as Promise<T>
}

export const api = {
  register: (email: string, password: string, profileName: string) =>
    request<AuthResponse>('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ email, password, profileName }),
    }),

  login: (email: string, password: string) =>
    request<AuthResponse>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),

  getProfiles: () => request<Profile[]>('/api/profiles'),

  createProfile: (name: string, kids: boolean) =>
    request<Profile>('/api/profiles', {
      method: 'POST',
      body: JSON.stringify({ name, kids }),
    }),

  deleteProfile: (id: number) =>
    request<void>(`/api/profiles/${id}`, { method: 'DELETE' }),

  getHomeFeed: () => request<HomeFeed>('/api/catalog/home'),

  getTitleDetail: (id: number) => request<TitleDetail>(`/api/catalog/titles/${id}`),

  searchTitles: (q: string) =>
    request<TitleSummary[]>(`/api/catalog/search?q=${encodeURIComponent(q)}`),

  getPlaybackInfo: (episodeId: number, profileId: number) =>
    request<PlaybackInfo>(`/api/playback/episodes/${episodeId}?profileId=${profileId}`),

  updateProgress: (profileId: number, episodeId: number, progressSeconds: number, completed: boolean) =>
    request<void>('/api/playback/progress', {
      method: 'POST',
      body: JSON.stringify({ profileId, episodeId, progressSeconds, completed }),
    }),

  getContinueWatching: (profileId: number) =>
    request<ContinueWatchingItem[]>(`/api/playback/continue-watching?profileId=${profileId}`),

  getWatchlist: (profileId: number) =>
    request<TitleSummary[]>(`/api/watchlist?profileId=${profileId}`),

  addToWatchlist: (titleId: number, profileId: number) =>
    request<void>(`/api/watchlist/${titleId}?profileId=${profileId}`, { method: 'POST' }),

  removeFromWatchlist: (titleId: number, profileId: number) =>
    request<void>(`/api/watchlist/${titleId}?profileId=${profileId}`, { method: 'DELETE' }),
}
