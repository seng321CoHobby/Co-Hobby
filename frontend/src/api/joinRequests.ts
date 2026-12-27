import type { ProfileResponse } from './profiles.ts'

export type JoinRequestStatus = 'PENDING' | 'APPROVED' | 'DENIED' | 'CLOSED'

/** The NewJoinRequest schema in api/openapi.yaml. */
export interface NewJoinRequest {
  skillRole: string
  message?: string
}

/** The JoinRequest schema in api/openapi.yaml. */
export interface JoinRequest extends NewJoinRequest {
  id: string
  groupId: string
  groupName: string
  category: string
  status: JoinRequestStatus
  createdAt: string
  answeredAt?: string
  unread: boolean
  requester: ProfileResponse
}

/** The JoinRequestSummary schema in api/openapi.yaml. */
export interface JoinRequestSummary {
  pendingReceived: number
  unreadAnswers: number
}

/** The longest message that requestToJoin accepts. */
export const MAX_MESSAGE_LENGTH = 500
