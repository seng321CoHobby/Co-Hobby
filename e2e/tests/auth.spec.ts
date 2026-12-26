import { expect, test } from '@playwright/test'
import {
  createMusicProfile, logOutButton, newAccount, refreshCookie, register, submitLogin, submitRegistration, unique,
} from './helpers.ts'

// US-08 and US-09: accounts, the session and its refresh token.

test('registers a new account and keeps no token where a script can read it', async ({ page, context }) => {
  const account = await register(page)
  await expect(logOutButton(page)).toBeVisible()

  const cookie = await refreshCookie(context)
  expect(cookie).toMatchObject({ httpOnly: true, sameSite: 'Strict', path: '/api/v1/auth' })
  const readable = await page.evaluate(() =>
    JSON.stringify([{ ...localStorage }, { ...sessionStorage }, document.cookie]))
  expect(readable).not.toContain('eyJ') // the start of every JWT
  expect(readable).not.toContain(cookie!.value)

  await test.step('the same email cannot register twice', async () => {
    await logOutButton(page).click()
    await page.getByRole('link', { name: 'Register' }).click()
    await submitRegistration(page, account)
    await expect(page.getByRole('link', { name: 'Log in instead' })).toBeVisible()
    await expect(logOutButton(page)).toBeHidden()
  })
})

test('logs out and logs in again, but not with a wrong password', async ({ page }) => {
  const account = await register(page)
  await logOutButton(page).click()
  await expect(page.getByRole('link', { name: 'Register' })).toBeVisible()

  await page.getByRole('banner').getByRole('link', { name: 'Log in' }).click()
  const rejected = page.waitForResponse('**/api/v1/auth/login')
  await submitLogin(page, { ...account, password: 'not-the-password' })
  expect((await rejected).status()).toBe(401)
  await expect(page.getByRole('heading', { name: 'Log in' })).toBeVisible()
  await expect(logOutButton(page)).toBeHidden()

  await submitLogin(page, account)
  await expect(logOutButton(page)).toBeVisible()
})

test('sends a signed-out visitor to Login and back to the page they wanted', async ({ page }) => {
  const account = await register(page)
  await logOutButton(page).click()
  await expect(logOutButton(page)).toBeHidden()

  await page.goto('/groups/new')
  await expect(page).toHaveURL(/\/login$/)
  await submitLogin(page, account)
  await expect(page).toHaveURL(/\/groups\/new$/)
  await expect(page.getByRole('heading', { name: 'Create a group' })).toBeVisible()
})

test('restores the session after a reload and rotates the refresh token', async ({ page, context }) => {
  await register(page)
  const before = await refreshCookie(context)

  const refreshed = page.waitForResponse('**/api/v1/auth/refresh')
  await page.reload()
  expect((await refreshed).status()).toBe(200)
  await expect(logOutButton(page)).toBeVisible()
  expect((await refreshCookie(context))!.value).not.toBe(before!.value)
})

test('renews a rejected access token once and repeats the request', async ({ page }) => {
  await register(page)

  // The first write goes out with a broken token, as if it had expired. The API itself answers
  // 401, and the refresh and the repeated request are not touched.
  const statuses: number[] = []
  let broken = false
  await page.route('**/api/v1/profiles', async (route) => {
    const headers = { ...route.request().headers() }
    if (!broken) {
      broken = true
      headers.authorization = 'Bearer expired'
    }
    await route.continue({ headers })
  })
  page.on('response', (response) => {
    if (/\/(profiles|auth\/refresh)$/.test(response.url())) {
      statuses.push(response.status())
    }
  })

  await createMusicProfile(page, unique('Refresh'), 'Vocalist')
  expect(statuses).toEqual([401, 200, 201])
  await expect(logOutButton(page)).toBeVisible()
})

test('keeps the session when a reload loses the answer of a refresh', async ({ page, context }) => {
  await register(page)
  const before = (await refreshCookie(context))!
  await page.reload()
  await expect(logOutButton(page)).toBeVisible()

  // The server has replaced the token, but the browser still has the old one.
  await context.addCookies([before])
  const refreshed = page.waitForResponse('**/api/v1/auth/refresh')
  await page.reload()
  expect((await refreshed).status()).toBe(200)
  await expect(logOutButton(page)).toBeVisible()
})

test('keeps the form and the session when the server fails during a refresh', async ({ page }) => {
  await register(page)
  const profiles = '**/api/v1/profiles'
  const refresh = '**/api/v1/auth/refresh'
  await page.route(profiles, (route) =>
    route.continue({ headers: { ...route.request().headers(), authorization: 'Bearer expired' } }))
  await page.route(refresh, (route) => route.fulfill({ status: 503 }))

  const name = unique('Outage')
  await page.getByLabel('Display name').fill(name)
  await page.getByLabel('Primary category').selectOption('Music')
  await page.getByLabel('Skill role').selectOption('Vocalist')
  await page.getByRole('button', { name: 'Create profile' }).click()
  await expect(page.getByRole('alert')).toBeVisible()
  await expect(page.getByLabel('Display name')).toHaveValue(name)
  await expect(logOutButton(page)).toBeVisible()

  await page.unroute(profiles)
  await page.unroute(refresh)
  await page.getByRole('button', { name: 'Create profile' }).click()
  await expect(page.getByRole('status').filter({ hasText: 'Profile created' })).toBeVisible()
})

test('ends the session on the server when the user logs out', async ({ page, context }) => {
  await register(page, newAccount())
  const cookie = (await refreshCookie(context))!

  const loggedOut = page.waitForResponse('**/api/v1/auth/logout')
  await logOutButton(page).click()
  expect((await loggedOut).status()).toBe(204)
  await expect.poll(() => refreshCookie(context)).toBeUndefined()

  // A copy of the old cookie must not open the session again.
  await context.addCookies([cookie])
  const response = await context.request.post('/api/v1/auth/refresh')
  expect(response.status()).toBe(401)
})
