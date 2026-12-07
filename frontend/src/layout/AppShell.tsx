import { Link, Outlet, useLocation } from 'react-router'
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

/** Page frame shared by every screen: logo, main tabs, and the user area (docs/figma). */
export default function AppShell() {
  const { pathname } = useLocation()
  const current = activeTab(pathname)

  return (
    <>
      <header className="topbar">
        <Link to="/" className="logo">
          <span className="mark" aria-hidden="true">Co</span>
          Co-Hobby
        </Link>
        <nav className="tabs" aria-label="Main">
          {tabs.map((tab) => {
            const isCurrent = tab.id === current
            return tab.to ? (
              <Link
                key={tab.id}
                to={tab.to}
                className={isCurrent ? 'on' : undefined}
                aria-current={isCurrent ? 'page' : undefined}
              >
                {tab.label}
              </Link>
            ) : (
              <span key={tab.id} className={isCurrent ? 'on' : undefined} aria-current={isCurrent ? 'page' : undefined}>
                {tab.label}
              </span>
            )
          })}
        </nav>
        <UserMenu />
      </header>
      <Outlet />
    </>
  )
}
