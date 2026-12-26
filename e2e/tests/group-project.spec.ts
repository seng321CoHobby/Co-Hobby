import { expect, test, type Page } from '@playwright/test'
import { createMusicProfile, register, unique } from './helpers.ts'

// The main flow of the product, US-01 to US-07, with an owner, a member and a signed-out visitor,
// each in their own browser context.

async function searchDrummerGroups(page: Page): Promise<void> {
  await page.goto('/groups')
  const search = page.getByRole('search', { name: 'Group search' })
  await search.getByLabel('Category').selectOption('Music')
  await search.getByLabel('Role you play').selectOption('Drummer')
  await search.getByRole('button', { name: 'Search groups' }).click()
  await expect(page.getByRole('heading', { name: /open groups? needs? a Drummer/ })).toBeVisible()
}

test('a group finds its member, finishes a project and shares it', async ({ browser }) => {
  test.slow() // one long flow with three users
  const owner = await (await browser.newContext()).newPage()
  const member = await (await browser.newContext()).newPage()
  const visitor = await (await browser.newContext()).newPage()
  const groupName = unique('E2E Band')
  const projectTitle = unique('E2E First EP')
  let memberId = ''

  await test.step('US-01: both hobbyists register and create a profile', async () => {
    await register(owner)
    await createMusicProfile(owner, unique('Owner'), 'Guitarist')
    await register(member)
    memberId = await createMusicProfile(member, unique('Member'), 'Drummer')
    expect(memberId).toMatch(/^[0-9a-f-]{36}$/)
  })

  await test.step('US-02: the owner creates a group with open roles', async () => {
    await owner.getByRole('navigation', { name: 'Main' }).getByRole('link', { name: 'Create group' }).click()
    await owner.getByLabel('Group name').fill(groupName)
    await owner.getByLabel('Category').selectOption('Music')
    await owner.getByLabel('Your skill role').selectOption('Guitarist')
    await owner.getByRole('button', { name: 'Add Drummer' }).click()
    await owner.getByRole('button', { name: 'Add Vocalist' }).click()
    await owner.getByRole('button', { name: 'Create group' }).click()
    await expect(owner.getByRole('link', { name: 'Assign members' })).toBeVisible()
  })

  await test.step('US-03: a visitor finds the group by category and role', async () => {
    await searchDrummerGroups(visitor)
    const result = visitor.getByRole('article', { name: groupName })
    await expect(result).toContainText('Guitarist (owner)')
    await result.getByRole('link', { name: `View group ${groupName}` }).click()
    await expect(visitor.getByRole('heading', { level: 1, name: groupName })).toBeVisible()
  })

  await test.step('US-04: the owner assigns the member to the Drummer role', async () => {
    await owner.getByRole('link', { name: 'Assign members' }).click()
    await owner.getByLabel('Hobbyist user ID').fill(memberId)
    await owner.getByRole('radio', { name: /Drummer/ }).check()
    await owner.getByRole('button', { name: 'Assign member' }).click()
    await expect(owner.getByRole('status').filter({ hasText: 'Drummer is now filled' })).toBeVisible()
    await expect(owner.getByRole('radio', { name: /Drummer/ })).toBeDisabled()

    // No Drummer is needed any more, so the group leaves the search for that role.
    await searchDrummerGroups(visitor)
    await expect(visitor.getByRole('article', { name: groupName })).toHaveCount(0)
  })

  await test.step('US-05: the owner starts the project in PLANNING', async () => {
    await owner.getByRole('link', { name: 'Back to the group' }).click()
    await owner.getByRole('link', { name: 'Start the group project' }).click()
    await owner.getByLabel('Title').fill(projectTitle)
    await owner.getByRole('button', { name: 'Create project in PLANNING' }).click()
    await expect(owner.getByRole('heading', { level: 1 })).toContainText(projectTitle)
  })

  const currentStage = owner.getByRole('list', { name: 'Milestone stages' }).locator('[aria-current="step"]')

  await test.step('US-07: an unfinished project cannot be shared', async () => {
    await expect(currentStage).toContainText('PLANNING')
    const url = owner.url()
    await owner.getByRole('link', { name: 'Share project' }).click()
    const refused = owner.waitForResponse('**/share')
    await owner.getByRole('button', { name: 'Share project' }).click()
    expect((await refused).status()).toBe(409)
    await owner.goto(url)
  })

  await test.step('US-06: the stages advance one at a time', async () => {
    for (const stage of ['WEEK_1', 'WEEK_2', 'COMPLETED']) {
      // Only the next stage is offered.
      await expect(owner.getByRole('button', { name: /^Advance to/ })).toHaveText(`Advance to ${stage}`)
      await owner.getByRole('button', { name: `Advance to ${stage}` }).click()
      await expect(currentStage).toContainText(stage)
    }
    await expect(owner.getByRole('button', { name: /^Advance to/ })).toHaveCount(0)
  })

  await test.step('US-07: only the owner can share the completed project', async () => {
    await owner.getByRole('link', { name: 'Share project' }).click()
    await expect(owner).toHaveURL(/\/projects\/[0-9a-f-]+\/share$/)

    await member.goto(owner.url())
    const refused = member.waitForResponse('**/share')
    await member.getByRole('button', { name: 'Share project' }).click()
    expect((await refused).status()).toBe(403)

    await owner.getByRole('button', { name: 'Share project' }).click()
    await expect(owner.getByRole('status').filter({ hasText: 'Project shared' })).toBeVisible()
  })

  await test.step('US-07: the project is on the public feed', async () => {
    await visitor.goto('/')
    const row = visitor.getByRole('row').filter({ hasText: projectTitle })
    await expect(row).toContainText('COMPLETED')
  })
})
