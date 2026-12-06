/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Base URL of the REST API. Defaults to /api/v1 (proxied to localhost:8080 by `npm run dev`). */
  readonly VITE_API_BASE_URL?: string
  /** "true" shows the dev sign-in in a production build too, e.g. for the course demo (#72). */
  readonly VITE_DEV_SIGN_IN?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
