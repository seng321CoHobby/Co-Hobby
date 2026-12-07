import { screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { screens } from './screens.ts'
import { GROUP_ID, PROJECT_ID, renderApp } from './test/renderApp.tsx'

describe('routes', () => {
  it.each([
    ['/', 'Find a group for your hobby'],
    ['/profile/new', 'Create your hobbyist profile'],
    ['/groups', 'Find a group'],
    [`/groups/${GROUP_ID}`, 'Group detail'],
    [`/groups/${GROUP_ID}/members/new`, 'Assign a member to an open role'],
    [`/groups/${GROUP_ID}/project`, 'Project milestones'],
    [`/projects/${PROJECT_ID}/share`, 'Share project'],
    ['/groups/new', 'Create a group'],
  ])('%s shows "%s"', (path, heading) => {
    renderApp(path)
    expect(screen.getByRole('heading', { level: 1, name: heading })).toBeInTheDocument()
  })

  it('has one route for each of the eight prototype frames', () => {
    expect(screens.map((s) => s.frame)).toEqual([
      '01 Feed',
      '02 Profile Creation',
      '03 Group Search',
      '04 Group Detail',
      '05 Member Assignment',
      '06 Milestones',
      '07 Share Project',
      '08 Create Group',
    ])
  })

  it('passes route parameters to the page', () => {
    renderApp(`/groups/${GROUP_ID}`)
    expect(screen.getByText(GROUP_ID)).toBeInTheDocument()
  })

  it('shows the not-found page for an unknown path', () => {
    renderApp('/nowhere')
    expect(screen.getByRole('heading', { level: 1, name: 'Page not found' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Go to the feed' })).toHaveAttribute('href', '/')
  })
})
