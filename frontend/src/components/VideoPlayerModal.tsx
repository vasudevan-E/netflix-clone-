import { useEffect, useRef, useState } from 'react'
import Hls from 'hls.js'
import { api } from '../api/client'
import type { PlaybackInfo } from '../types'

type VideoPlayerModalProps = {
  playback: PlaybackInfo
  profileId: number
  onClose: () => void
}

type QualityLevel = { index: number; label: string }

export function VideoPlayerModal({ playback, profileId, onClose }: VideoPlayerModalProps) {
  const videoRef = useRef<HTMLVideoElement | null>(null)
  const hlsRef = useRef<Hls | null>(null)
  const [levels, setLevels] = useState<QualityLevel[]>([])
  const [currentLevel, setCurrentLevel] = useState<number>(-1)
  const [error, setError] = useState<string | null>(null)

  const sendProgress = (completed = false) => {
    const video = videoRef.current
    if (!video) return
    const sec = Math.floor(video.currentTime)
    api.updateProgress(profileId, playback.episodeId, sec, completed).catch(() => {})
  }

  useEffect(() => {
    const video = videoRef.current
    if (!video) return

    let hls: Hls | null = null

    const startPlayback = () => {
      if (playback.resumeAtSeconds > 5 && playback.resumeAtSeconds < playback.durationSeconds - 10) {
        video.currentTime = playback.resumeAtSeconds
      }
      video.play().catch(() => {})
    }

    if (Hls.isSupported()) {
      hls = new Hls({ enableWorker: true })
      hlsRef.current = hls
      hls.loadSource(playback.manifestUrl)
      hls.attachMedia(video)

      hls.on(Hls.Events.MANIFEST_PARSED, (_event, data) => {
        const parsed = data.levels.map((lvl, idx) => ({
          index: idx,
          label: lvl.height ? `${lvl.height}p` : `Level ${idx + 1}`,
        }))
        setLevels(parsed)
        startPlayback()
      })

      hls.on(Hls.Events.ERROR, (_event, data) => {
        if (data.fatal) {
          setError('Playback error: unable to load stream.')
        }
      })
    } else if (video.canPlayType('application/vnd.apple.mpegurl')) {
      video.src = playback.manifestUrl
      video.addEventListener('loadedmetadata', startPlayback, { once: true })
    } else {
      setError('HLS playback is not supported in this browser.')
    }

    const interval = window.setInterval(() => {
      if (video && !video.paused) {
        sendProgress(false)
      }
    }, 10000)

    return () => {
      window.clearInterval(interval)
      sendProgress(false)
      hls?.destroy()
      hlsRef.current = null
    }
  }, [playback.episodeId, playback.manifestUrl])

  const handleQualityChange = (levelIndex: number) => {
    setCurrentLevel(levelIndex)
    if (hlsRef.current) {
      hlsRef.current.currentLevel = levelIndex
    }
  }

  const handleClose = () => {
    sendProgress(false)
    onClose()
  }

  return (
    <div className="nf-player-overlay">
      <div className="nf-player-header">
        <button className="nf-back-btn" onClick={handleClose}>
          ← Back to Browse
        </button>
        <div className="nf-player-title">
          <strong>{playback.titleName}</strong>
          {playback.episodeName !== playback.titleName && (
            <span> — {playback.episodeName}</span>
          )}
        </div>
        {levels.length > 0 && (
          <select
            className="nf-quality-select"
            value={currentLevel}
            onChange={(e) => handleQualityChange(Number(e.target.value))}
          >
            <option value={-1}>Auto Quality</option>
            {levels.map((lvl) => (
              <option key={lvl.index} value={lvl.index}>
                {lvl.label}
              </option>
            ))}
          </select>
        )}
      </div>

      {error ? (
        <div className="nf-player-error">{error}</div>
      ) : (
        <video
          ref={videoRef}
          className="nf-video"
          controls
          playsInline
          onPause={() => sendProgress(false)}
          onEnded={() => sendProgress(true)}
        />
      )}
    </div>
  )
}
