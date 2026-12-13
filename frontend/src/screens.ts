import type { ComponentType } from 'react'
import CreateGroupPage from './pages/CreateGroupPage.tsx'
import FeedPage from './pages/FeedPage.tsx'
import GroupDetailPage from './pages/GroupDetailPage.tsx'
import GroupSearchPage from './pages/GroupSearchPage.tsx'
import MemberAssignmentPage from './pages/MemberAssignmentPage.tsx'
import MilestonesPage from './pages/MilestonesPage.tsx'
import ProfileCreationPage from './pages/ProfileCreationPage.tsx'
import ShareProjectPage from './pages/ShareProjectPage.tsx'

export interface Screen {
  path: string
  /** Frame name in the Figma file and in docs/09-ui-ux.md. */
  frame: string
  Page: ComponentType
}

/** The eight first-release screens (docs/09-ui-ux.md §2), one route each. */
export const screens: Screen[] = [
  { path: '/', frame: '01 Feed', Page: FeedPage },
  { path: '/profile/new', frame: '02 Profile Creation', Page: ProfileCreationPage },
  { path: '/groups', frame: '03 Group Search', Page: GroupSearchPage },
  { path: '/groups/:groupId', frame: '04 Group Detail', Page: GroupDetailPage },
  { path: '/groups/:groupId/members/new', frame: '05 Member Assignment', Page: MemberAssignmentPage },
  { path: '/groups/:groupId/project', frame: '06 Milestones', Page: MilestonesPage },
  { path: '/projects/:projectId/share', frame: '07 Share Project', Page: ShareProjectPage },
  { path: '/groups/new', frame: '08 Create Group', Page: CreateGroupPage },
]
