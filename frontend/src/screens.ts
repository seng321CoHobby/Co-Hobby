import type { ComponentType } from 'react'
import CreateGroupPage from './pages/CreateGroupPage.tsx'
import FeedPage from './pages/FeedPage.tsx'
import GroupDetailPage from './pages/GroupDetailPage.tsx'
import GroupSearchPage from './pages/GroupSearchPage.tsx'
import LoginPage from './pages/LoginPage.tsx'
import MemberAssignmentPage from './pages/MemberAssignmentPage.tsx'
import MilestonesPage from './pages/MilestonesPage.tsx'
import ProfileCreationPage from './pages/ProfileCreationPage.tsx'
import RegisterPage from './pages/RegisterPage.tsx'
import RequestsPage from './pages/RequestsPage.tsx'
import ShareProjectPage from './pages/ShareProjectPage.tsx'

/** What every route needs: a path, a tab title and the page. */
export interface PageRoute {
  path: string
  /** Browser tab title, before " · Collabio". */
  title: string
  Page: ComponentType
  /** The page needs a signed-in user; anybody else is sent to Login and brought back afterwards. */
  requiresAuth?: boolean
}

export interface Screen extends PageRoute {
  /** Frame name in the Figma file and in docs/09-ui-ux.md. */
  frame: string
}

/**
 * The eight first-release screens (docs/09-ui-ux.md §2), one route each. Reading is public; the
 * screens that write something need a signed-in user.
 */
export const screens: Screen[] = [
  { path: '/', frame: '01 Feed', title: 'Feed', Page: FeedPage },
  { path: '/profile/new', frame: '02 Profile Creation', title: 'Create your profile', Page: ProfileCreationPage, requiresAuth: true },
  { path: '/groups', frame: '03 Group Search', title: 'Find a group', Page: GroupSearchPage },
  { path: '/groups/:groupId', frame: '04 Group Detail', title: 'Group detail', Page: GroupDetailPage },
  { path: '/groups/:groupId/members/new', frame: '05 Member Assignment', title: 'Assign a member', Page: MemberAssignmentPage, requiresAuth: true },
  { path: '/groups/:groupId/project', frame: '06 Milestones', title: 'Project milestones', Page: MilestonesPage },
  { path: '/projects/:projectId/share', frame: '07 Share Project', title: 'Share project', Page: ShareProjectPage, requiresAuth: true },
  { path: '/groups/new', frame: '08 Create Group', title: 'Create a group', Page: CreateGroupPage, requiresAuth: true },
]

/** Login and Register (US-09). They are not Figma frames: the prototypes have no account screens. */
export const authScreens: PageRoute[] = [
  { path: '/login', title: 'Log in', Page: LoginPage },
  { path: '/register', title: 'Create an account', Page: RegisterPage },
]

/** Join requests (US-10, US-11). Not a Figma frame either: it came after the prototypes. */
export const requestScreens: PageRoute[] = [
  { path: '/requests', title: 'Requests', Page: RequestsPage, requiresAuth: true },
]

/** Every page of the app, in the order the router gets them. */
export const pageRoutes: PageRoute[] = [...screens, ...requestScreens, ...authScreens]
