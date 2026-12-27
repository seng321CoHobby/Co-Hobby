import { withoutTrailingSlashes } from '../trailingSlashes.ts'

export type TabId = 'feed' | 'groups' | 'create' | 'project' | 'requests'

/**
 * The top-bar tab that is highlighted for a path, as in the prototypes (docs/figma):
 * group search, detail and member assignment sit under "Find groups"; the milestone board and
 * the share dialog under "My project". Profile creation highlights no tab.
 */
export function activeTab(pathname: string): TabId | null {
  const path = pathname.length > 1 ? withoutTrailingSlashes(pathname) : pathname
  if (path === '/') return 'feed'
  if (path === '/groups/new') return 'create'
  if (path === '/requests') return 'requests'
  if (path.startsWith('/projects/') || /^\/groups\/[^/]+\/project$/.test(path)) return 'project'
  if (path === '/groups' || path.startsWith('/groups/')) return 'groups'
  return null
}
