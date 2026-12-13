import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { ApiError } from '../api/client.ts'
import ProblemAlert from './ProblemAlert.tsx'

describe('ProblemAlert', () => {
  it('shows title, detail, status and code', () => {
    render(<ProblemAlert error={new ApiError({
      title: 'Role Vacancy Full',
      status: 409,
      code: 'ROLE_SLOT_FULL',
      detail: 'The Drummer vacancy has already been filled.',
    })} />)

    const alert = screen.getByRole('alert')
    expect(alert).toHaveClass('alert', 'err')
    expect(alert).toHaveTextContent('Role Vacancy Full')
    expect(alert).toHaveTextContent('The Drummer vacancy has already been filled.')
    expect(alert).toHaveTextContent('409 · ROLE_SLOT_FULL')
  })

  it.each([
    [401, 'info'],
    [403, 'warn'],
    [404, 'err'],
  ])('uses the prototype style for %i', (status, tone) => {
    render(<ProblemAlert error={new ApiError({ title: 'x', status, code: 'X' })} />)
    expect(screen.getByRole('alert')).toHaveClass(tone)
  })

  it('shows only the code when there is no HTTP status', () => {
    render(<ProblemAlert error={new ApiError({ title: 'Cannot reach the server', status: 0, code: 'NETWORK_ERROR' })} />)
    expect(screen.getByRole('alert')).toHaveTextContent(/NETWORK_ERROR$/)
  })
})
