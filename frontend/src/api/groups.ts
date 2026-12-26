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

/** The query of listAvailableGroups: `category` is required, `seekingRole` optional. */
export interface GroupSearch {
  category: string
  seekingRole?: string
}

/** The query string for a search, e.g. `category=Music&seekingRole=Drummer`. */
export function groupSearchQuery({ category, seekingRole }: GroupSearch): string {
  const params = new URLSearchParams({ category })
  if (seekingRole) params.set('seekingRole', seekingRole)
  return params.toString()
}

/**
 * What the detail screen needs from the search screen: the API has no single-group endpoint,
 * so Screen 04 shows the listing item the user picked (passed as router state).
 */
export interface GroupDetailState {
  group: GroupListingResponse
  search: GroupSearch
}

/** The AddMemberRequest schema in api/openapi.yaml. */
export interface AddMemberRequest {
  userId: string
  skillRole: string
}

/**
 * Router state that carries a group to Screens 05 and 06, since the API has no GET for one group.
 * With the search it came from, those screens can link back to Screen 04.
 */
export interface GroupState {
  group?: GroupListingResponse
  search?: GroupSearch
}

/** Router state for a link back to Screen 04; the category stands in when the search is unknown. */
export function groupDetailState(group: GroupListingResponse, search?: GroupSearch): GroupDetailState {
  return { group, search: search ?? { category: group.category } }
}
