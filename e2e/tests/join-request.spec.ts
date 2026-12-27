import { expect, test, type Page } from '@playwright/test'
import { createMusicProfile, register, unique } from './helpers.ts'

// US-10 and US-11: two hobbyists ask for the same role and the owner answers inside the web app.
// Nobody needs a user ID. Each person has their own browser context.

const requestsTab = (page: Page) =>
  page.getByRole('navigation', { name: 'Main' }).getByRole('link', { name: /^Requests/ })

async function askForDrummer(page: Page, groupName: string, message: string): Promise<void> {
  await page.goto('/groups?category=Music&seekingRole=Drummer')
  await page.getByRole('link', { name: `View group ${groupName}` }).click()
  await page.getByRole('radio', { name: 'Drummer' }).check()
  await page.getByLabel('Message to the owner').fill(message)
  await page.getByRole('button', { name: 'Ask to join' }).click()
  await expect(page.getByRole('status').filter({ hasText: 'Request sent' })).toBeVisible()
}

test('hobbyists ask to join a group and the owner answers', async ({ browser }) => {
  test.slow() // one flow with three users
  const owner = await (await browser.newContext()).newPage()
  const first = await (await browser.newContext()).newPage()
  const second = await (await browser.newContext()).newPage()
  const groupName = unique('E2E Requests')
  const firstName = unique('First')
  const secondName = unique('Second')

  await test.step('the owner has a group that needs a drummer and a vocalist', async () => {
    await register(owner)
    await createMusicProfile(owner, unique('Owner'), 'Guitarist')
    await owner.getByRole('navigation', { name: 'Main' }).getByRole('link', { name: 'Create group' }).click()
    await owner.getByLabel('Group name').fill(groupName)
    await owner.getByLabel('Category').selectOption('Music')
    await owner.getByLabel('Your skill role').selectOption('Guitarist')
    await owner.getByRole('button', { name: 'Add Drummer' }).click()
    await owner.getByRole('button', { name: 'Add Vocalist' }).click()
    await owner.getByRole('button', { name: 'Create group' }).click()
    await expect(owner.getByRole('link', { name: 'Assign members' })).toBeVisible()
  })

  await test.step('US-10: both hobbyists ask for the drummer role', async () => {
    await register(first)
    await createMusicProfile(first, firstName, 'Drummer')
    await askForDrummer(first, groupName, 'I have my own kit.')
    await register(second)
    await createMusicProfile(second, secondName, 'Drummer')
    await askForDrummer(second, groupName, 'I can rehearse on Saturdays.')
  })

  await test.step('US-11: the owner sees both with their profiles and approves one', async () => {
    await owner.reload()
    await expect(requestsTab(owner)).toHaveAccessibleName('Requests 2 new')
    await requestsTab(owner).click()
    await expect(owner.getByRole('article', { name: secondName })).toBeVisible()
    const request = owner.getByRole('article', { name: firstName })
    await expect(request).toContainText('I have my own kit.')
    await request.getByRole('button', { name: /^Approve/ }).click()

    await expect(owner.getByRole('status').filter({ hasText: `${firstName} is now the Drummer` })).toBeVisible()
    // The role is filled, so the other request is closed too.
    await expect(owner.getByText('Nobody is waiting for your answer.')).toBeVisible()
    await expect(requestsTab(owner)).toHaveAccessibleName('Requests')
  })

  await test.step('US-10: both hobbyists see their answer', async () => {
    for (const [page, answer] of [[first, 'Approved'], [second, 'Closed']] as const) {
      await page.reload()
      await expect(requestsTab(page)).toHaveAccessibleName('Requests 1 new')
      await requestsTab(page).click()
      await expect(page.getByRole('listitem').filter({ hasText: groupName })).toContainText(answer)
      await expect(requestsTab(page)).toHaveAccessibleName('Requests')
    }
  })

  await test.step('US-11: the owner can deny a request', async () => {
    await second.goto('/groups?category=Music&seekingRole=Vocalist')
    await second.getByRole('link', { name: `View group ${groupName}` }).click()
    await second.getByRole('button', { name: 'Ask to join' }).click()
    await expect(second.getByRole('status').filter({ hasText: 'Request sent' })).toBeVisible()

    await owner.reload()
    await owner.getByRole('button', { name: `Deny ${secondName} as Vocalist` }).click()
    await expect(owner.getByRole('status').filter({ hasText: 'You denied' })).toBeVisible()

    await requestsTab(second).click()
    await expect(second.getByRole('listitem').filter({ hasText: 'Vocalist' })).toContainText('Denied')
  })
})
