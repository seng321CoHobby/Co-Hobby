/** The NewProfile schema in api/openapi.yaml. */
export interface NewProfile {
  displayName: string
  primaryCategory: string
  skillRole: string
  bio?: string
  mediaUrls?: string[]
}

/** The ProfileResponse schema in api/openapi.yaml. */
export interface ProfileResponse extends NewProfile {
  id: string
  userId: string
}
