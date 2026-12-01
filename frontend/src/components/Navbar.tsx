import { useState } from 'react'
import { useAuthStore } from '../store/authStore'

type NavbarProps = {
  searchQuery: string
  onSearchChange: (q: string) => void
  activeTab: 'home' | 'mylist'
  onTabChange: (tab: 'home' | 'mylist') => void
}

export function Navbar({ searchQuery, onSearchChange, activeTab, onTabChange }: NavbarProps) {
  const { activeProfile, setActiveProfile, logout } = useAuthStore()
  const [showSearch, setShowSearch] = useState(false)

  return (
    <header className="nf-navbar">
      <div className="nf-navbar-left">
        <button className="nf-brand-btn" onClick={() => onTabChange('home')}>
          NETFLIX
        </button>
        <nav className="nf-nav-links">
          <button
            className={`nf-nav-link ${activeTab === 'home' ? 'active' : ''}`}
            onClick={() => onTabChange('home')}
          >
            Home
          </button>
          <button
            className={`nf-nav-link ${activeTab === 'mylist' ? 'active' : ''}`}
            onClick={() => onTabChange('mylist')}
          >
            My List
          </button>
        </nav>
      </div>

      <div className="nf-navbar-right">
        <div className={`nf-search-box ${showSearch || searchQuery ? 'open' : ''}`}>
          <button
            className="nf-icon-btn"
            onClick={() => setShowSearch((s) => !s)}
            aria-label="Search"
          >
            🔍
          </button>
          {(showSearch || searchQuery) && (
            <input
              type="search"
              placeholder="Titles..."
              value={searchQuery}
              onChange={(e) => onSearchChange(e.target.value)}
              autoFocus
            />
          )}
        </div>

        <button
          className="nf-profile-pill"
          onClick={() => setActiveProfile(null)}
          title="Switch Profile"
        >
          <span className="nf-avatar-mini">{activeProfile?.name.charAt(0).toUpperCase() ?? 'U'}</span>
          <span>{activeProfile?.name}</span>
        </button>

        <button className="nf-signout-btn" onClick={logout}>
          Sign out
        </button>
      </div>
    </header>
  )
}
