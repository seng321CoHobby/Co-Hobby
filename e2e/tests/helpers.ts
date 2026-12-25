import { randomUUID } from 'node:crypto'
import { expect, type BrowserContext, type Locator, type Page } from '@playwright/test'

export interface Account {
  email: string
  password: string
}

/** A name that no other test or earlier run uses. */
export function unique(name: string): string {
  return `${name} ${randomUUID().slice(0, 8)}`
}

export function newAccount(): Account {
  return { email: `e2e-${randomUUID()}@example.com`, password: 'e2e-password-1' }
}

/** Fills in and submits the Register page, which must be open. */
export async function submitRegistration(page: Page, account: Account): Promise<void> {
  await page.getByLabel('Email').fill(account.email)
  await page.getByLabel('Password', { exact: true }).fill(account.password)
  await page.getByLabel('Confirm password').fill(account.password)
  await page.getByRole('button', { name: 'Create account' }).click()
}

/** Creates a new account through the UI. It ends signed in, on Create profile. */
export async function register(page: Page, account: Account = newAccount()): Promise<Account> {
  await page.goto('/register')
  await submitRegistration(page, account)
  await expect(page.getByRole('heading', { name: 'Create your hobbyist profile' })).toBeVisible()
  return account
}

/** Fills in and submits the Login page, which must be open. */
export async function submitLogin(page: Page, account: Account): Promise<void> {
  await page.getByLabel('Email').fill(account.email)
  await page.getByLabel('Password', { exact: true }).fill(account.password)
  await page.getByRole('main').getByRole('button', { name: 'Log in' }).click()
}

export function logOutButton(page: Page): Locator {
  return page.getByRole('button', { name: 'Log out' })
}

/** Creates a Music profile on the Create profile page and returns the user ID it shows. */
export async function createMusicProfile(page: Page, displayName: string, role: string): Promise<string> {
  await page.getByLabel('Display name').fill(displayName)
  await page.getByLabel('Primary category').selectOption('Music')
  await page.getByLabel('Skill role').selectOption(role)
  await page.getByRole('button', { name: 'Create profile' }).click()
  await expect(page.getByRole('status').filter({ hasText: 'Profile created' })).toBeVisible()
  return (await page.locator('.idbox .mono').innerText()).trim()
}

export async function refreshCookie(context: BrowserContext) {
  return (await context.cookies()).find((cookie) => cookie.name === 'cohobby_refresh')
}
