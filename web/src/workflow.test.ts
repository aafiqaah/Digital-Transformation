import assert from 'node:assert/strict';
import test from 'node:test';
import { demo, sample } from './demo.ts';
import { canHandover, eligible, intake, quote, track, update } from './workflow.ts';

const now = Date.parse('2026-10-22T08:00:00Z');
const day = 86_400_000;
const approve = (job: ReturnType<typeof intake>) => update(job, 'Customer', { type: 'approve' }, now);
const start = (job: ReturnType<typeof intake>) => update(job, 'Operator/Designer', { type: 'start' }, now);
const complete = (job: ReturnType<typeof intake>) => update(start(job), 'Operator/Designer', { type: 'complete' }, now);
const banner = { ...sample, product: 'Banner' as const, size: '10ft x 4ft', quantity: 1 };

test('standard and urgent prices and unique references', () => {
  assert.equal(quote(sample), 1000);
  assert.equal(quote({ ...sample, urgent: true }), 1300);
  assert.equal(quote(banner), 32000);
  const first = intake([], sample, 'Customer', now);
  const second = intake([first], banner, 'Customer', now);
  assert.equal(first.id, 'MP-261022-001');
  assert.equal(second.id, 'MP-261022-002');
  assert.throws(() => intake([], { ...sample, quantity: 0 }, 'Customer', now), /valid quantity/);
  assert.throws(() => intake([], sample, 'Accountant', now), /Intake is available/);
});

test('duplicate screening uses original intake identity and a bounded 24-hour window', () => {
  const existing = intake([], sample, 'Customer', now - day);
  const corrected = update(existing, 'Counter Staff', { type: 'replace', artwork: 'revision.pdf' }, now - 50);
  const held = intake([corrected], { ...sample, artwork: 'DEMO-DOCUMENT.PDF ', phone: '000-000 1234' }, 'Counter Staff', now);
  assert.equal(held.status, 'Duplicate hold');
  assert.equal(held.duplicateOf, existing.id);
  assert.equal(intake([existing], sample, 'Customer', now + 1).status, 'Awaiting approval');
  assert.equal(intake([existing], sample, 'Customer', now - day - 1).status, 'Awaiting approval');
  assert.equal(intake([existing], { ...sample, quantity: 99 }, 'Customer', now).status, 'Awaiting approval');
  assert.throws(() => approve(held), /duplicate hold/);
  assert.throws(() => update(held, 'Customer', { type: 'confirm' }, now), /unavailable/);
  const confirmed = update(held, 'Counter Staff', { type: 'confirm' }, now);
  const cancelled = update(held, 'Counter Staff', { type: 'cancel' }, now);
  assert.match(confirmed.history.at(-1)!.note, /Legitimate repeat/);
  assert.match(cancelled.history.at(-1)!.note, /Duplicate cancelled/);
  assert.equal(approve(confirmed).status, 'Released');
  assert.equal(intake([cancelled], sample, 'Customer', now).status, 'Awaiting approval');
});

test('a corrected artwork version stops production until re-approved', () => {
  const job = start(approve(intake([], banner, 'Customer', now)));
  const revised = update(job, 'Counter Staff', { type: 'replace', artwork: 'corrected-banner.pdf' }, now + 1000);
  assert.equal(revised.version, 2);
  assert.equal(revised.approvedVersion, null);
  assert.equal(eligible(revised), false);
  assert.throws(() => start(revised), /unavailable/);
  assert.throws(() => update(revised, 'Operator/Designer', { type: 'complete' }, now), /unavailable/);
  assert.equal(start(approve(revised)).approvedVersion, 2);
});

test('urgent and bulk require both gates in either order', () => {
  for (const input of [{ ...sample, quantity: 500 }, { ...sample, urgent: true }, { ...sample, product: 'Offset bulk order' as const }]) {
    const job = intake([], input, 'Customer', now);
    const clear = (target: typeof job) => update(target, 'Production Manager', { type: 'clear', reason: '' }, now);
    assert.equal(approve(job).status, 'Manager review');
    assert.equal(clear(job).status, 'Awaiting approval');
    assert.throws(() => start(approve(job)), /unavailable/);
    assert.throws(() => start(clear(job)), /unavailable/);
    assert.equal(clear(approve(job)).status, 'Released');
    assert.equal(approve(clear(job)).status, 'Released');
  }
});

test('an override needs a reason and a changed price needs customer acceptance', () => {
  const job = approve(intake([], { ...sample, quantity: 500 }, 'Customer', now));
  assert.throws(() => update(job, 'Production Manager', { type: 'clear', price: 40000, reason: ' ' }, now), /reason/);
  const prepaid = update(job, 'Accountant', { type: 'pay', payment: 'Paid in full', reference: 'DEMO-001' }, now);
  const override = update(prepaid, 'Production Manager', { type: 'clear', price: 40000, reason: 'Fictitious contract rate' }, now);
  assert.equal(override.price, 40000);
  assert.equal(override.payment, 'Unpaid');
  assert.equal(override.status, 'Awaiting approval');
  assert.match(override.history.at(-1)!.note, /Fictitious contract rate/);
  const released = approve(override);
  assert.equal(eligible(released), true);
  const revised = update(released, 'Counter Staff', { type: 'replace', artwork: 'new.pdf' }, now);
  assert.equal(eligible(approve(revised)), false);
});

test('production and rework follow allowed stages and retain timestamped reasons', () => {
  const job = approve(intake([], banner, 'Customer', now));
  assert.throws(() => update(job, 'Operator/Designer', { type: 'complete' }, now), /unavailable/);
  const started = start(job);
  assert.throws(() => update(started, 'Operator/Designer', { type: 'rework', reason: ' ' }, now), /reason/);
  const rework = update(started, 'Operator/Designer', { type: 'rework', reason: 'Alignment' }, now + 200);
  assert.deepEqual(rework.history.at(-1), { at: now + 200, role: 'Operator/Designer', note: 'Rework requested · Alignment' });
  assert.equal(complete(rework).status, 'Completed');
  assert.equal(eligible(complete(rework)), false);
});

test('handover needs completion and either full payment or a referenced institutional LO/PO', () => {
  const released = approve(intake([], banner, 'Customer', now));
  const completed = complete(released);
  const pay = (job: typeof released, payment: 'Paid in full' | 'Deposit' | 'Institutional LO/PO', reference = '') =>
    update(job, 'Accountant', { type: 'pay', payment, reference }, now);
  const handover = (job: typeof released) => update(job, 'Counter Staff', { type: 'handover' }, now);
  assert.throws(() => handover(pay(released, 'Paid in full')), /completion/);
  assert.throws(() => handover(completed), /full payment/);
  assert.throws(() => handover(pay(completed, 'Deposit')), /full payment/);
  assert.throws(() => pay(completed, 'Institutional LO/PO'), /reference/);
  assert.throws(() => update(completed, 'Counter Staff', { type: 'pay', payment: 'Paid in full', reference: '' }, now), /unavailable/);
  assert.equal(canHandover(pay(completed, 'Paid in full')), true);
  assert.equal(handover(pay(completed, 'Paid in full')).status, 'Handed over');
  assert.equal(handover(pay(completed, 'Institutional LO/PO', 'DEMO-PO-001')).id, released.id);
});

test('tracking and schedule use the same reference and reject invalid inputs', () => {
  const job = intake([], sample, 'Customer', now);
  assert.equal(track([job], job.id.toLowerCase(), '1234'), job);
  assert.equal(track([job], job.id, '1235'), undefined);
  assert.throws(() => update(job, 'Counter Staff', { type: 'schedule', due: now - 1, reason: 'Delay' }, now), /future/);
  const scheduled = update(job, 'Counter Staff', { type: 'schedule', due: now + day, reason: 'Demo delay' }, now);
  assert.equal(track([scheduled], job.id, '1234')?.due, now + day);
});

test('demo reset builds all target records and an actionable queue', () => {
  const { jobs, targets } = demo(now);
  assert.equal(jobs.length, 8);
  assert.equal(jobs.find(job => job.id === targets.duplicate)?.status, 'Duplicate hold');
  assert.equal(jobs.find(job => job.id === targets.banner)?.status, 'Awaiting approval');
  assert.equal(jobs.filter(eligible).length, 2);
});
