import type { JoinRequest } from '../api/joinRequests.ts'
import { GROUP_ID, USER_ID } from './renderApp.tsx'

/** A pending request of Bora for the Drummer role, with the given changes. */
export function joinRequest(changes: Partial<JoinRequest> = {}): JoinRequest {
  return {
    id: 'a1b2c3d4-0000-4000-8000-000000000001',
    groupId: GROUP_ID,
    groupName: 'Garage Riffs',
    category: 'Music',
    skillRole: 'Drummer',
    status: 'PENDING',
    createdAt: '2026-12-27T13:00:00Z',
    unread: false,
    requester: {
      id: 'a1b2c3d4-0000-4000-8000-0000000000aa',
      userId: USER_ID,
      displayName: 'Bora',
      primaryCategory: 'Music',
      skillRole: 'Drummer',
    },
    ...changes,
  }
}
