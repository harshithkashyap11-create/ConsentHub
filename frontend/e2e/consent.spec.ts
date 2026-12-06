import { expect, test, type Page } from '@playwright/test'

async function signIn(page: Page, path: string, user: string, password: string | undefined) {
  if (!password) throw new Error('Run the tests with credentials from the project .env file')
  await page.goto(path)
  await page.getByRole('button', { name: 'Sign in', exact: true }).click()
  await page.locator('#username').fill(user)
  await page.locator('#password').fill(password)
  await page.locator('#kc-login').click()
}

test('a student shares eligibility, rejects exact CGPA and revokes access', async ({ browser }) => {
  const recruiter = await browser.newContext({ baseURL: 'http://localhost:5173' })
  const student = await browser.newContext({ baseURL: 'http://localhost:5173' })
  try {
    const recruiterPage = await recruiter.newPage()
    const studentPage = await student.newPage()
    await signIn(recruiterPage, '/talentportal', 'recruiter', process.env.DEMO_RECRUITER_PASSWORD)
    await recruiterPage.getByLabel('Exact CGPA').check()
    const sent = recruiterPage.waitForResponse(response => response.url().endsWith('/talentportal/requests') && response.ok())
    await recruiterPage.getByRole('button', { name: 'Send consent request' }).click()
    const { _id: grantId } = await (await sent).json() as { _id: string }
    await expect(recruiterPage.getByText('Request sent to Mira Rao.')).toBeVisible()

    await signIn(studentPage, '/', 'student', process.env.DEMO_STUDENT_PASSWORD)
    const request = studentPage.getByTestId('request-' + grantId)
    await request.getByLabel('Access limit').selectOption('5')
    await request.getByRole('button', { name: 'Approve selected' }).click()
    await expect(studentPage.getByText('Permission approved.')).toBeVisible()

    const submitted = recruiterPage.getByTestId('application-' + grantId)
    await submitted.getByRole('button', { name: 'Check eligibility' }).click()
    await expect(submitted.getByRole('status')).toHaveText('Eligibility result: Eligible')
    await submitted.getByRole('button', { name: 'Request exact CGPA' }).click()
    await expect(submitted.getByRole('status')).toHaveText('Access denied.')

    await studentPage.getByRole('button', { name: 'Refresh' }).click()
    await expect(studentPage.getByRole('row').filter({ hasText: 'Allowed' }).first()).toBeVisible()
    await expect(studentPage.getByRole('row').filter({ hasText: 'Denied' }).first()).toBeVisible()
    await studentPage.getByTestId('grant-' + grantId).getByRole('button', { name: 'Revoke permission' }).click()
    await expect(studentPage.getByText('Permission revoked.')).toBeVisible()
    const denied = recruiterPage.waitForResponse(response => response.url().endsWith('/talentportal/verify'))
    await submitted.getByRole('button', { name: 'Check eligibility' }).click()
    expect((await denied).status()).toBe(403)
    await expect(submitted.getByRole('status')).toHaveText('Access denied.')
  } finally {
    await recruiter.close().catch(() => undefined)
    await student.close().catch(() => undefined)
  }
})

test('one of 100 simultaneous provider requests consumes a single-use grant', async ({ browser, request }) => {
  const recruiter = await browser.newContext({ baseURL: 'http://localhost:5173' })
  const student = await browser.newContext({ baseURL: 'http://localhost:5173' })
  try {
    const recruiterPage = await recruiter.newPage()
    const studentPage = await student.newPage()
    await signIn(recruiterPage, '/talentportal', 'recruiter', process.env.DEMO_RECRUITER_PASSWORD)
    await recruiterPage.getByLabel('Requested access limit').selectOption('1')
    const submitted = recruiterPage.waitForResponse(response => response.url().endsWith('/talentportal/requests') && response.ok())
    await recruiterPage.getByRole('button', { name: 'Send consent request' }).click()
    const { _id: grantId } = await (await submitted).json() as { _id: string }
    await signIn(studentPage, '/', 'student', process.env.DEMO_STUDENT_PASSWORD)
    await studentPage.getByTestId('request-' + grantId).getByRole('button', { name: 'Approve selected' }).click()
    await expect(studentPage.getByText('Permission approved.')).toBeVisible()

    const clientSecret = process.env.TALENTPORTAL_SECRET
    if (!clientSecret) throw new Error('Run with TALENTPORTAL_SECRET from the project .env file')
    const tokenResponse = await request.post('http://localhost:8081/realms/consenthub/protocol/openid-connect/token', {
      headers: { Authorization: 'Basic ' + Buffer.from('talentportal:' + clientSecret).toString('base64') },
      form: { grant_type: 'client_credentials' },
    })
    expect(tokenResponse.ok()).toBeTruthy()
    const { access_token: token } = await tokenResponse.json() as { access_token: string }
    const endpoint = 'http://localhost:8082/api/v1/univault/disclosures'
    const headers = { Authorization: 'Bearer ' + token }
    const disclosure = {
      grantId, subjectId: '6cbf4890-dc0d-44de-a95c-753fd64f52a1',
      purpose: 'INTERNSHIP_ELIGIBILITY', fields: ['cgpa_at_least_8'],
    }
    const started = performance.now()
    const outcomes = await Promise.all(Array.from({ length: 100 }, async () => {
      const accessId = crypto.randomUUID()
      const start = performance.now()
      const response = await request.post(endpoint, { headers, data: { ...disclosure, accessId } })
      return { response, accessId, elapsed: performance.now() - start }
    }))
    const wall = performance.now() - started
    const allowed = outcomes.filter(item => item.response.status() === 200)
    expect(allowed).toHaveLength(1)
    expect(outcomes.filter(item => item.response.status() === 403)).toHaveLength(99)
    expect(await allowed[0].response.json()).toEqual({ eligible: true, verification: 'cgpa_at_least_8' })
    const replay = await request.post(endpoint, { headers, data: { ...disclosure, accessId: allowed[0].accessId } })
    expect(replay.status()).toBe(403)
    const times = outcomes.map(result => result.elapsed).sort((left, right) => left - right)
    console.log(JSON.stringify({
      requests: 100, allowed: 1, denied: 99, elapsedMs: Math.round(wall),
      medianMs: Math.round(times[49]), p95Ms: Math.round(times[94]),
      throughputPerSecond: Math.round(100000 / wall),
    }))
  } finally {
    await recruiter.close().catch(() => undefined)
    await student.close().catch(() => undefined)
  }
})
