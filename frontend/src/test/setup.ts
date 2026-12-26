import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach, vi } from 'vitest'
import { takeTestSession } from './session.ts'

afterEach(() => {
  cleanup()
  sessionStorage.clear()
  localStorage.clear()
  takeTestSession()
  vi.unstubAllGlobals()
  vi.unstubAllEnvs()
})
