import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { GROUP_ID, PROJECT_ID, renderApp } from '../test/renderApp.tsx'
import { activeTab } from './activeTab.ts'

describe('AppShell', () => {
  it.each([
    ['/', 'Feed'],
    ['/groups', 'Find groups'],
    [`/groups/${GROUP_ID}`, 'Find groups'],
    [`/groups/${GROUP_ID}/members/new`, 'Find groups'],
    ['/groups/new', 'Create group'],
    [`/groups/${GROUP_ID}/project`, 'My project'],
    [`/projects/${PROJECT_ID}/share`, 'My project'],
  ])('marks the current tab on %s', (path, label) => {
    renderApp(path)
    const nav = screen.getByRole('navigation', { name: 'Main' })
    expect(within(nav).getByText(label)).toHaveAttribute('aria-current', 'page')
    expect(nav.querySelectorAll('[aria-current="page"]')).toHaveLength(1)
  })

  it('marks no tab on profile creation', () => {
    renderApp('/profile/new')
    const nav = screen.getByRole('navigation', { name: 'Main' })
    expect(nav.querySelectorAll('[aria-current="page"]')).toHaveLength(0)
  })

  it('links the logo and tabs to their screens', () => {
    renderApp('/groups')
    expect(screen.getByRole('link', { name: 'Co-Hobby' })).toHaveAttribute('href', '/')
    expect(screen.getByRole('link', { name: 'Find groups' })).toHaveAttribute('href', '/groups')
    expect(screen.getByRole('link', { name: 'Create group' })).toHaveAttribute('href', '/groups/new')
  })
})

describe('AppShell accessibility (UX-03)', () => {
  it.each([
    ['/', 'Feed · Co-Hobby'],
    ['/groups', 'Find a group · Co-Hobby'],
    ['/groups/new', 'Create a group · Co-Hobby'],
    [`/groups/${GROUP_ID}`, 'Group detail · Co-Hobby'],
    [`/groups/${GROUP_ID}/project`, 'Project milestones · Co-Hobby'],
    ['/nowhere', 'Page not found · Co-Hobby'],
  ])('gives %s its own tab title', async (path, title) => {
    renderApp(path)
    await waitFor(() => expect(document.title).toBe(title))
  })

  it('moves keyboard focus past the top bar with "Skip to content"', async () => {
    const user = userEvent.setup()
    renderApp('/groups')

    await user.tab()
    expect(screen.getByRole('link', { name: 'Skip to content' })).toHaveFocus()
    await user.keyboard('{Enter}')
    expect(document.getElementById('content')).toHaveFocus()
  })
})

describe('activeTab', () => {
  it('ignores a trailing slash', () => {
    expect(activeTab('/groups/')).toBe('groups')
    expect(activeTab(`/groups/${GROUP_ID}/project/`)).toBe('project')
  })

  it('returns null for paths outside the tabs', () => {
    expect(activeTab('/profile/new')).toBeNull()
    expect(activeTab('/nowhere')).toBeNull()
  })
})
