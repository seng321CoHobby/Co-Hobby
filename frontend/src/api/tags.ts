import { useEffect, useState } from 'react'
import { apiRequest, toApiError, type ApiError } from './client.ts'

/** The TagCategory schema in api/openapi.yaml. */
export interface TagCategory {
  category: string
  roles: string[]
}

/** Loads the hobby categories and skill roles (getTags, public). `tags` is null until they arrive. */
export function useTags() {
  const [tags, setTags] = useState<TagCategory[] | null>(null)
  const [error, setError] = useState<ApiError | null>(null)

  useEffect(() => {
    const controller = new AbortController()
    apiRequest<TagCategory[]>('/tags', { signal: controller.signal })
      .then(setTags)
      .catch((caught: unknown) => {
        if (!controller.signal.aborted) {
          setError(toApiError(caught))
        }
      })
    return () => controller.abort()
  }, [])

  return { tags, error }
}
