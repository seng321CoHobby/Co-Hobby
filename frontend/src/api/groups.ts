/** The NewGroupListing schema in api/openapi.yaml. */
export interface NewGroupListing {
  groupName: string
  category: string
  creatorSkillRole: string
  neededRoles: string[]
  description?: string
}

/** The GroupMember schema in api/openapi.yaml. */
export interface GroupMember {
  userId: string
  memberRole: 'OWNER' | 'MEMBER'
  skillRole: string
}

/** The GroupListingResponse schema in api/openapi.yaml. `neededRoles` are the roles still open. */
export interface GroupListingResponse extends NewGroupListing {
  id: string
  members: GroupMember[]
}

/** The AddMemberRequest schema in api/openapi.yaml. */
export interface AddMemberRequest {
  userId: string
  skillRole: string
}

/** Router state that carries a group to Screen 05, since the API has no GET for one group. */
export interface GroupState {
  group?: GroupListingResponse
}
