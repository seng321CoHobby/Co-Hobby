/** Stage order from api/openapi.yaml: PLANNING → WEEK_1 → WEEK_2 → COMPLETED. */
export const STAGES = ['PLANNING', 'WEEK_1', 'WEEK_2', 'COMPLETED'] as const

export type ProgressStage = (typeof STAGES)[number]

/** The NewProject schema in api/openapi.yaml. */
export interface NewProject {
  groupId: string
  title: string
  description?: string
}

/** The ProjectResponse schema in api/openapi.yaml. */
export interface ProjectResponse extends NewProject {
  id: string
  progressStage: ProgressStage
  isShared: boolean
}

const storageKey = (groupId: string) => `cohobby.project.${groupId}`

/**
 * The API has no "get project" operation, so the Milestones screen remembers the project it
 * created or last advanced for each group in this browser. Storage can be unavailable (private
 * mode, blocked site data): then the screen simply starts from the empty state.
 */
export function loadProject(groupId: string): ProjectResponse | null {
  try {
    const stored = localStorage.getItem(storageKey(groupId))
    if (!stored) return null
    const project = JSON.parse(stored) as ProjectResponse
    return project.groupId === groupId && STAGES.includes(project.progressStage) ? project : null
  } catch {
    return null
  }
}

export function forgetProject(groupId: string) {
  try {
    localStorage.removeItem(storageKey(groupId))
  } catch {
    // Nothing was remembered.
  }
}

export function saveProject(project: ProjectResponse) {
  try {
    localStorage.setItem(storageKey(project.groupId), JSON.stringify(project))
  } catch {
    // Not remembered; the screen still shows the project until it is left.
  }
}
