import { useEffect, useState, type MouseEvent } from 'react'
import { Link, matchRoutes, Outlet, useLocation } from 'react-router'
import { useAuth } from '../auth/useAuth.ts'
import { useNewRequests } from '../joinRequests/newRequestsContext.ts'
import { pageRoutes } from '../screens.ts'
import logo from '../assets/logo-on-dark.svg'
import { activeTab, type TabId } from './activeTab.ts'
import UserMenu from './UserMenu.tsx'

interface Tab {
  id: TabId
  label: string
  /** "My project" has no route of its own: a project is opened from its group page. */
  to?: string
}

const tabs: Tab[] = [
  { id: 'feed', label: 'Feed', to: '/' },
  { id: 'groups', label: 'Find groups', to: '/groups' },
  { id: 'create', label: 'Create group', to: '/groups/new' },
  { id: 'project', label: 'My project' },
]

const requestsTab: Tab = { id: 'requests', label: 'Requests', to: '/requests' }

/** Moves keyboard focus to the page without changing the URL, which would drop the router state. */
function skipToContent(event: MouseEvent<HTMLAnchorElement>) {
  event.preventDefault()
  document.getElementById('content')?.focus()
}

/** Page frame shared by every screen: logo, main tabs, and the user area (docs/figma). */
export default function AppShell() {
  const { pathname } = useLocation()
  const current = activeTab(pathname)
  const { userId } = useAuth()
  const { count } = useNewRequests()
  const visibleTabs = userId ? [...tabs, requestsTab] : tabs
  const [logoutFailed, setLogoutFailed] = useState(false)
  const title = matchRoutes(pageRoutes, pathname)?.[0]?.route.title ?? 'Page not found'

  // Each screen has its own tab title, so screen reader users hear where they are (WCAG 2.4.2).
  useEffect(() => {
    document.title = `${title} · Collabio`
  }, [title])

  return (
    <>
      <a className="skip-link" href="#content" onClick={skipToContent}>Skip to content</a>
      <header className="topbar">
        <Link to="/" className="logo">
          <img src={logo} alt="Collabio" width="133" height="32" />
        </Link>
        <nav className="tabs" aria-label="Main">
          {visibleTabs.map((tab) => {
            const isCurrent = tab.id === current
            return tab.to ? (
              <Link
                key={tab.id}
                to={tab.to}
                className={isCurrent ? 'on' : undefined}
                aria-current={isCurrent ? 'page' : undefined}
              >
                {tab.label}
                {tab.id === 'requests' && count > 0 && (
                  <>{' '}<span className="count">{count}{' '}<span className="sr-only">new</span></span></>
                )}
              </Link>
            ) : (
              <span key={tab.id} className={isCurrent ? 'on' : undefined} aria-current={isCurrent ? 'page' : undefined}>
                {tab.label}
              </span>
            )
          })}
        </nav>
        <UserMenu onLogout={setLogoutFailed} />
      </header>
      {logoutFailed && (
        <div className="alert warn shell-notice" role="alert">
          <b>Log out did not reach the server</b>
          You are still signed in, and your login stays valid for up to 7 days on this browser. Check
          your connection and choose Log out again.
          <button type="button" className="btn sm" onClick={() => setLogoutFailed(false)}>Dismiss</button>
        </div>
      )}
      <div id="content" tabIndex={-1}>
        <Outlet />
      </div>
    </>
  )
}
