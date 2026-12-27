import { createContext, useContext } from 'react'

export interface NewRequests {
  /** Pending requests for the user's groups plus unread answers to their own; 0 when signed out. */
  count: number
  /** Asks the server again, after the user answered a request or read the answers. */
  refresh: () => void
}

/** Without a provider, as in most tests, there is nothing new and no request is sent. */
export const NewRequestsContext = createContext<NewRequests>({ count: 0, refresh: () => {} })

export function useNewRequests(): NewRequests {
  return useContext(NewRequestsContext)
}
