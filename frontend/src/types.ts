export type UserInfo = {
  id: number
  email: string
  role: string
}

export type AuthResponse = {
  accessToken: string
  user: UserInfo
}

export type Profile = {
  id: number
  name: string
  avatarUrl: string | null
  maturityRating: string
  kids: boolean
}

export type TitleSummary = {
  id: number
  type: 'MOVIE' | 'SERIES'
  title: string
  synopsis: string
  releaseYear: number
  maturityRating: string
  durationMinutes: number | null
  posterUrl: string
  backdropUrl: string
  featured: boolean
  genres: string[]
}

export type Season = {
  id: number
  seasonNumber: number
  name: string
}

export type Episode = {
  id: number
  titleId: number
  seasonId: number | null
  episodeNumber: number
  name: string
  synopsis: string | null
  durationSeconds: number
  thumbnailUrl: string | null
  status: string
}

export type TitleDetail = {
  title: TitleSummary
  seasons: Season[]
  episodes: Episode[]
}

export type GenreRow = {
  genre: string
  slug: string
  titles: TitleSummary[]
}

export type HomeFeed = {
  featured: TitleSummary[]
  rows: GenreRow[]
}

export type PlaybackInfo = {
  episodeId: number
  titleId: number
  titleName: string
  episodeName: string
  manifestUrl: string
  durationSeconds: number
  resumeAtSeconds: number
}

export type ContinueWatchingItem = {
  episodeId: number
  titleId: number
  title: string
  episodeName: string
  posterUrl: string
  backdropUrl: string
  progressSeconds: number
  durationSeconds: number
}
