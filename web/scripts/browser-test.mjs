import assert from 'node:assert/strict';
import { chromium } from 'playwright';

const url = process.argv[2];
if (!url) throw new Error('Provide the built site URL or an absolute file:// URL.');
const browser = await chromium.launch({
  executablePath: process.env.JOBFLOW_CHROMIUM || undefined,
  args: ['--no-sandbox'],
});
const offline = url.startsWith('file:');
const role = (page, value) => page.getByLabel('View as').selectOption(value);
const button = (page, name) => page.getByRole('button', { name, exact: true });
const expectVisible = async locator => locator.waitFor({ state: 'visible' });
const expectStatus = async (page, value) => expectVisible(page.locator('.status').getByText(value, { exact: true }));
async function open(page, width, height) {
  const context = await browser.newContext({ viewport: { width, height } });
  const pageErrors = [];
  const remoteRequests = [];
  await context.route('**/*', route => {
    if (offline && /^https?:/.test(route.request().url())) {
      remoteRequests.push(route.request().url());
      return route.abort();
    }
    return route.continue();
  });
  if (offline) await context.setOffline(true);
  const tab = await context.newPage();
  tab.on('pageerror', error => pageErrors.push(error.message));
  await tab.goto(page, { waitUntil: 'load' });
  await expectVisible(tab.getByRole('heading', { name: 'From order to handover.' }));
  assert.equal(await tab.evaluate(() => document.documentElement.scrollWidth <= innerWidth), true);
  return { tab, context, pageErrors, remoteRequests };
}

try {
  for (const [width, height] of [[1440, 950], [768, 1024], [390, 844]]) {
    const { tab, context, pageErrors, remoteRequests } = await open(url, width, height);
    await button(tab, 'Start banner walkthrough').click();
    const reference = await tab.locator('.reference').innerText();
    await expectVisible(tab.getByText('RM 320.00', { exact: true }));
    await button(tab, 'Approve artwork v1').click();
    await expectStatus(tab, 'Released');
    await role(tab, 'Operator/Designer');
    await button(tab, 'Start production').click();
    await expectStatus(tab, 'In production');
    await tab.getByLabel('Rework reason').fill('Demo alignment adjustment');
    await button(tab, 'Record rework').click();
    await expectStatus(tab, 'Rework');
    await expectVisible(tab.getByText(/Rework requested · Demo alignment adjustment/));
    await button(tab, 'Resume production').click();
    await button(tab, 'Mark completed').click();
    await expectStatus(tab, 'Completed');
    await role(tab, 'Counter Staff');
    assert.equal(await tab.locator('.reference').innerText(), reference);
    assert.equal(await button(tab, 'Complete handover').isDisabled(), true);
    await button(tab, 'Preview ready message').click();
    await expectVisible(tab.getByText('Simulated message preview'));
    await expectVisible(tab.getByText(new RegExp(reference + ' is ready for pickup')));
    await role(tab, 'Accountant');
    await tab.getByLabel('Payment status').selectOption('Deposit');
    await button(tab, 'Record payment').click();
    await role(tab, 'Counter Staff');
    assert.equal(await button(tab, 'Complete handover').isDisabled(), true);
    await role(tab, 'Accountant');
    await tab.getByLabel('Payment status').selectOption('Paid in full');
    await button(tab, 'Record payment').click();
    await role(tab, 'Counter Staff');
    await button(tab, 'Complete handover').click();
    await expectStatus(tab, 'Handed over');
    await role(tab, 'Customer');
    await button(tab, 'Tracking').click();
    await tab.getByLabel('Order reference').fill(reference);
    await tab.getByLabel('Last four phone digits').fill('9999');
    await button(tab, 'Find order').click();
    await expectVisible(tab.getByText('No order matches those details.'));
    await tab.getByLabel('Last four phone digits').fill('4821');
    await button(tab, 'Find order').click();
    await expectStatus(tab, 'Handed over');
    await tab.reload();
    await button(tab, 'Start banner walkthrough').click();
    await expectStatus(tab, 'Handed over');
    tab.once('dialog', dialog => dialog.accept());
    await button(tab, 'Reset Demo Data').click();
    await button(tab, 'Start banner walkthrough').click();
    await expectStatus(tab, 'Awaiting approval');
    assert.equal(await tab.evaluate(() => document.documentElement.scrollWidth <= innerWidth), true);
    assert.deepEqual(pageErrors, []);
    assert.deepEqual(remoteRequests, []);
    await context.close();
    console.log(`PASS ${width}×${height} · banner walkthrough, rework, handover gate, tracking, persistence and reset`);
  }

  const { tab, context, pageErrors, remoteRequests } = await open(url, 1100, 850);
  const scenario = async title => {
    await button(tab, 'Demo Guide').click();
    await tab.locator('.scenario').filter({ has: tab.getByRole('heading', { name: title }) }).getByRole('button', { name: 'Open scenario' }).click();
  };
  await scenario('Standard online order & auto-quote');
  await expectVisible(tab.getByText('RM 10.00'));
  await tab.getByLabel('Urgent (+30%)').check();
  await expectVisible(tab.getByText('RM 13.00'));
  await button(tab, 'Submit order').click();
  await expectVisible(tab.locator('.reference'));
  await scenario('Duplicate screening at intake');
  await expectStatus(tab, 'Duplicate hold');
  await button(tab, 'Confirm legitimate repeat').click();
  await expectVisible(tab.getByText(/Legitimate repeat confirmed/));
  await scenario('Artwork correction & approval lock');
  await role(tab, 'Customer');
  await button(tab, 'Approve artwork v1').click();
  await role(tab, 'Operator/Designer');
  await button(tab, 'Start production').click();
  const artworkReference = await tab.locator('.reference').innerText();
  await role(tab, 'Counter Staff');
  await tab.getByLabel('Corrected artwork filename').fill('gallery-bunting-v2.pdf');
  await button(tab, 'Record artwork revision').click();
  await role(tab, 'Operator/Designer');
  await expectVisible(tab.getByText('This job has no actionable production step.'));
  await tab.getByRole('button', { name: /Back to jobs/ }).click();
  assert.equal(await tab.locator('.job-row').filter({ hasText: artworkReference }).count(), 0);
  await scenario('Artwork correction & approval lock');
  await role(tab, 'Customer');
  await button(tab, 'Approve artwork v2').click();
  await expectStatus(tab, 'Released');
  await scenario('Urgent bulk order & price override');
  await tab.getByLabel('Override amount (RM, optional)').fill('400');
  await button(tab, 'Clear for production').click();
  await expectVisible(tab.getByRole('alert').getByText(/reason/));
  await tab.getByLabel('Override reason').fill('Demo contract rate');
  await button(tab, 'Clear for production').click();
  await expectStatus(tab, 'Awaiting approval');
  await role(tab, 'Customer');
  await button(tab, 'Approve artwork v1').click();
  await expectStatus(tab, 'Released');
  await scenario('Customer tracking, delay & notice');
  await tab.getByLabel('Revised due date (MYT)').fill('2099-01-01T10:00');
  await tab.getByLabel('Rescheduling reason').fill('Demo material delay');
  await button(tab, 'Update schedule').click();
  await button(tab, 'Preview delay message').click();
  await expectVisible(tab.getByText(/is delayed.*2099/));
  await button(tab, 'Schedule').click();
  await expectVisible(tab.getByRole('button', { name: /Document A4 colour.*2099/ }));
  assert.deepEqual(pageErrors, []);
  assert.deepEqual(remoteRequests, []);
  await context.close();
  console.log('PASS scenario flows · intake, duplicate review, artwork invalidation, bulk override and schedule');
} finally {
  await browser.close();
}
