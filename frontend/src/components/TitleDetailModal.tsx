import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { api } from '../api/client'
import type { TitleSummary } from '../types'

type TitleDetailModalProps = {
  titleId: number
  profileId: number
  watchlistIds: Set<number>
  onClose: () => void
  onPlayEpisode: (episodeId: number) => void
}

export function TitleDetailModal({
  titleId,
  profileId,
  watchlistIds,
  onClose,
  onPlayEpisode,
}: TitleDetailModalProps) {
  const queryClient = useQueryClient()
  const detail = useQuery({
    queryKey: ['title', titleId],
    queryFn: () => api.getTitleDetail(titleId),
  })

  const inWatchlist = watchlistIds.has(titleId)

  const toggleWatchlist = useMutation({
    mutationFn: () =>
      inWatchlist
        ? api.removeFromWatchlist(titleId, profileId)
        : api.addToWatchlist(titleId, profileId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['watchlist', profileId] })
    },
  })

  const info: TitleSummary | undefined = detail.data?.title
  const firstEpisode = detail.data?.episodes[0]

  return (
    <div className="nf-modal-backdrop" onClick={onClose}>
      <div className="nf-modal" onClick={(e) => e.stopPropagation()}>
        <button className="nf-modal-close" onClick={onClose} aria-label="Close">
          ✕
        </button>

        {detail.isPending && <div className="nf-modal-loading">Loading title...</div>}

        {info && (
          <>
            <div
              className="nf-modal-hero"
              style={{ backgroundImage: `url(${info.backdropUrl})` }}
            >
              <div className="nf-modal-hero-gradient" />
              <div className="nf-modal-hero-content">
                <h2>{info.title}</h2>
                <div className="nf-modal-actions">
                  {firstEpisode && (
                    <button
                      className="nf-btn-play"
                      onClick={() => onPlayEpisode(firstEpisode.id)}
                    >
                      ▶ Play
                    </button>
                  )}
                  <button
                    className="nf-btn-secondary"
                    onClick={() => toggleWatchlist.mutate()}
                    disabled={toggleWatchlist.isPending}
                  >
                    {inWatchlist ? '✓ In My List' : '+ My List'}
                  </button>
                </div>
              </div>
            </div>

            <div className="nf-modal-body">
              <div className="nf-meta-row">
                <span className="nf-badge">{info.releaseYear}</span>
                <span className="nf-badge">{info.maturityRating}</span>
                {info.durationMinutes && <span className="nf-badge">{info.durationMinutes}m</span>}
                <span className="nf-genres">{info.genres.join(' • ')}</span>
              </div>

              <p className="nf-synopsis">{info.synopsis}</p>

              {detail.data && detail.data.episodes.length > 0 && (
                <div className="nf-episodes-section">
                  <h3>{info.type === 'SERIES' ? 'Episodes' : 'Stream'}</h3>
                  <div className="nf-episodes-list">
                    {detail.data.episodes.map((ep) => (
                      <button
                        key={ep.id}
                        className="nf-episode-row"
                        onClick={() => onPlayEpisode(ep.id)}
                      >
                        <span className="nf-ep-num">{ep.episodeNumber}</span>
                        <div className="nf-ep-info">
                          <strong>{ep.name}</strong>
                          {ep.synopsis && <p>{ep.synopsis}</p>}
                        </div>
                        <span className="nf-ep-dur">
                          {Math.max(1, Math.round(ep.durationSeconds / 60))}m
                        </span>
                      </button>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </>
        )}
      </div>
    </div>
  )
}
