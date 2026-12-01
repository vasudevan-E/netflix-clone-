import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { api } from '../api/client'
import { useAuthStore } from '../store/authStore'
import { Navbar } from '../components/Navbar'
import { TitleDetailModal } from '../components/TitleDetailModal'
import { VideoPlayerModal } from '../components/VideoPlayerModal'
import type { PlaybackInfo, TitleSummary } from '../types'

export function BrowsePage() {
  const activeProfile = useAuthStore((s) => s.activeProfile)!
  const [searchQuery, setSearchQuery] = useState('')
  const [activeTab, setActiveTab] = useState<'home' | 'mylist'>('home')
  const [selectedTitleId, setSelectedTitleId] = useState<number | null>(null)
  const [activePlayback, setActivePlayback] = useState<PlaybackInfo | null>(null)
  const [playbackError, setPlaybackError] = useState<string | null>(null)

  const homeFeed = useQuery({
    queryKey: ['homeFeed'],
    queryFn: api.getHomeFeed,
  })

  const continueWatching = useQuery({
    queryKey: ['continueWatching', activeProfile.id],
    queryFn: () => api.getContinueWatching(activeProfile.id),
  })

  const watchlist = useQuery({
    queryKey: ['watchlist', activeProfile.id],
    queryFn: () => api.getWatchlist(activeProfile.id),
  })

  const searchResults = useQuery({
    queryKey: ['search', searchQuery],
    queryFn: () => api.searchTitles(searchQuery),
    enabled: searchQuery.trim().length > 0,
  })

  const watchlistIds = new Set((watchlist.data ?? []).map((t) => t.id))

  const handlePlayEpisode = async (episodeId: number) => {
    setPlaybackError(null)
    try {
      const info = await api.getPlaybackInfo(episodeId, activeProfile.id)
      setSelectedTitleId(null)
      setActivePlayback(info)
    } catch (err) {
      setPlaybackError(err instanceof Error ? err.message : 'Unable to start playback')
    }
  }

  const handlePlayTitle = async (titleId: number) => {
    try {
      const detail = await api.getTitleDetail(titleId)
      if (detail.episodes[0]) {
        await handlePlayEpisode(detail.episodes[0].id)
      } else {
        setSelectedTitleId(titleId)
      }
    } catch {
      setSelectedTitleId(titleId)
    }
  }

  const featured: TitleSummary | undefined = homeFeed.data?.featured[0]

  return (
    <div className="nf-browse-page">
      <Navbar
        searchQuery={searchQuery}
        onSearchChange={setSearchQuery}
        activeTab={activeTab}
        onTabChange={setActiveTab}
      />

      {playbackError && <div className="nf-toast-error">{playbackError}</div>}

      {searchQuery.trim() ? (
        <main className="nf-grid-section">
          <h2>Search results for &ldquo;{searchQuery}&rdquo;</h2>
          <div className="nf-card-grid">
            {searchResults.data?.map((item) => (
              <button
                key={item.id}
                className="nf-card"
                onClick={() => setSelectedTitleId(item.id)}
              >
                <img src={item.posterUrl} alt={item.title} />
                <div className="nf-card-caption">{item.title}</div>
              </button>
            ))}
          </div>
        </main>
      ) : activeTab === 'mylist' ? (
        <main className="nf-grid-section">
          <h2>My List</h2>
          {watchlist.data?.length === 0 ? (
            <p className="nf-muted">Your list is empty. Add titles to watch them later.</p>
          ) : (
            <div className="nf-card-grid">
              {watchlist.data?.map((item) => (
                <button
                  key={item.id}
                  className="nf-card"
                  onClick={() => setSelectedTitleId(item.id)}
                >
                  <img src={item.posterUrl} alt={item.title} />
                  <div className="nf-card-caption">{item.title}</div>
                </button>
              ))}
            </div>
          )}
        </main>
      ) : (
        <>
          {featured && (
            <section
              className="nf-hero"
              style={{ backgroundImage: `url(${featured.backdropUrl})` }}
            >
              <div className="nf-hero-vignette" />
              <div className="nf-hero-content">
                <span className="nf-hero-tag">FEATURED {featured.type}</span>
                <h1>{featured.title}</h1>
                <p>{featured.synopsis}</p>
                <div className="nf-hero-actions">
                  <button
                    className="nf-btn-play"
                    onClick={() => handlePlayTitle(featured.id)}
                  >
                    ▶ Play
                  </button>
                  <button
                    className="nf-btn-secondary"
                    onClick={() => setSelectedTitleId(featured.id)}
                  >
                    ⓘ More Info
                  </button>
                </div>
              </div>
            </section>
          )}

          <main className="nf-rows">
            {continueWatching.data && continueWatching.data.length > 0 && (
              <section className="nf-row">
                <h2>Continue Watching for {activeProfile.name}</h2>
                <div className="nf-row-scroller">
                  {continueWatching.data.map((cw) => {
                    const pct = Math.min(
                      100,
                      Math.round((cw.progressSeconds / Math.max(1, cw.durationSeconds)) * 100)
                    )
                    return (
                      <button
                        key={cw.episodeId}
                        className="nf-card"
                        onClick={() => handlePlayEpisode(cw.episodeId)}
                      >
                        <img src={cw.backdropUrl} alt={cw.title} />
                        <div className="nf-progress-track">
                          <div className="nf-progress-fill" style={{ width: `${pct}%` }} />
                        </div>
                        <div className="nf-card-caption">{cw.title}</div>
                      </button>
                    )
                  })}
                </div>
              </section>
            )}

            {homeFeed.data?.rows.map((row) => (
              <section key={row.slug} className="nf-row">
                <h2>{row.genre}</h2>
                <div className="nf-row-scroller">
                  {row.titles.map((t) => (
                    <button
                      key={t.id}
                      className="nf-card"
                      onClick={() => setSelectedTitleId(t.id)}
                    >
                      <img src={t.posterUrl} alt={t.title} />
                      <div className="nf-card-caption">{t.title}</div>
                    </button>
                  ))}
                </div>
              </section>
            ))}
          </main>
        </>
      )}

      {selectedTitleId !== null && (
        <TitleDetailModal
          titleId={selectedTitleId}
          profileId={activeProfile.id}
          watchlistIds={watchlistIds}
          onClose={() => setSelectedTitleId(null)}
          onPlayEpisode={handlePlayEpisode}
        />
      )}

      {activePlayback && (
        <VideoPlayerModal
          playback={activePlayback}
          profileId={activeProfile.id}
          onClose={() => setActivePlayback(null)}
        />
      )}
    </div>
  )
}
