export const roles = ['Customer', 'Counter Staff', 'Production Manager', 'Operator/Designer', 'Accountant'] as const;
export type Role = typeof roles[number];

export const products = {
  'Document A4 B&W': [10, 'Photostat'],
  'Document A4 colour': [50, 'Photostat'],
  'Thesis binding hardbound': [2500, 'Thesis'],
  Banner: [800, 'Large format'],
  Bunting: [6000, 'Large format'],
  'Label/packaging set': [4000, 'Label'],
  'Offset bulk order': [35, 'Photostat'],
} as const;
export type Product = keyof typeof products;
export type Status = 'Awaiting approval' | 'Duplicate hold' | 'Manager review' | 'Released' | 'In production' | 'Rework' | 'Completed' | 'Handed over' | 'Cancelled';
export type Payment = 'Unpaid' | 'Deposit' | 'Paid in full' | 'Institutional LO/PO';
export type Input = {
  customer: string; phone: string; product: Product; quantity: number; size: string;
  artwork: string; urgent: boolean; channel: 'Online' | 'Walk-in';
};
export type Job = Input & {
  id: string; submittedArtwork: string; created: number; due: number; price: number; version: number;
  approvedVersion: number | null; clearedVersion: number | null; status: Status;
  duplicateOf?: string; payment: Payment; paymentReference?: string; overrideReason?: string;
  history: { at: number; role: Role; note: string }[];
};

const day = 86_400_000;
const phoneDigits = (text: string) => text.replace(/\D/g, '');
const artworkKey = (text: string) => text.trim().toLowerCase();
export const money = (cents: number) => `RM ${(cents / 100).toFixed(2)}`;
export const requiresManager = (job: Input) => job.urgent || job.quantity >= 500 || job.product === 'Offset bulk order';
export const isApproved = (job: Job) => job.approvedVersion === job.version;
export const isCleared = (job: Job) => !requiresManager(job) || job.clearedVersion === job.version;
export const eligible = (job: Job) => isApproved(job) && isCleared(job) && ['Released', 'In production', 'Rework'].includes(job.status);
export const canHandover = (job: Job) => job.status === 'Completed' && ['Paid in full', 'Institutional LO/PO'].includes(job.payment);
export const isClosed = (job: Job) => ['Cancelled', 'Handed over'].includes(job.status);

export function quote(input: Pick<Input, 'product' | 'quantity' | 'size' | 'urgent'>) {
  const dimensions = input.size.trim().match(/^(\d+(?:\.\d+)?)\s*(?:ft)?\s*[x×]\s*(\d+(?:\.\d+)?)\s*(?:ft)?$/i);
  const area = dimensions ? Number(dimensions[1]) * Number(dimensions[2]) : 0;
  const unit = products[input.product][0] * (input.product === 'Banner' ? area || 40 : 1);
  return Math.round(unit * input.quantity * (input.urgent ? 1.3 : 1));
}

function log(job: Job, role: Role, note: string, now: number): Job {
  return { ...job, history: [...job.history, { at: now, role, note }] };
}

export function intake(jobs: Job[], input: Input, role: Role, now = Date.now()): Job {
  if (role !== 'Customer' && role !== 'Counter Staff') throw new Error('Intake is available to Customer and Counter Staff.');
  const phone = phoneDigits(input.phone);
  if (!input.customer.trim() || phone.length < 4 || !input.artwork.trim() || !input.size.trim() ||
      !Number.isSafeInteger(input.quantity) || input.quantity < 1 || input.quantity > 100_000 ||
      !Number.isSafeInteger(quote(input)) || quote(input) <= 0) {
    throw new Error('Enter a customer, phone, artwork name, size and a valid quantity.');
  }
  const match = jobs.find(job => job.created <= now && now - job.created <= day &&
    job.status !== 'Cancelled' && job.phone === phone && job.product === input.product &&
    job.quantity === input.quantity && artworkKey(job.submittedArtwork) === artworkKey(input.artwork));
  const date = new Intl.DateTimeFormat('en-GB', {
    timeZone: 'Asia/Kuala_Lumpur', year: '2-digit', month: '2-digit', day: '2-digit',
  }).formatToParts(now);
  const prefix = 'MP-' + ['year', 'month', 'day'].map(part => date.find(value => value.type === part)?.value).join('') + '-';
  const sequence = Math.max(0, ...jobs.filter(job => job.id.startsWith(prefix)).map(job => Number(job.id.slice(prefix.length)))) + 1;
  const job: Job = {
    ...input, customer: input.customer.trim(), phone, artwork: input.artwork.trim(),
    id: prefix + String(sequence).padStart(3, '0'), submittedArtwork: input.artwork.trim(), created: now, due: now + (input.urgent ? day : 2 * day),
    price: quote(input), version: 1, approvedVersion: null, clearedVersion: null,
    status: match ? 'Duplicate hold' : 'Awaiting approval', duplicateOf: match?.id, payment: 'Unpaid', history: [],
  };
  return log(job, role, match ? `Intake held · matching order ${match.id} within 24 hours` :
    `${input.channel} intake · quoted ${money(job.price)} · artwork v1`, now);
}

type Action =
  | { type: 'confirm' | 'cancel' | 'approve' | 'start' | 'complete' | 'handover' }
  | { type: 'replace'; artwork: string }
  | { type: 'clear'; price?: number; reason: string }
  | { type: 'rework'; reason: string }
  | { type: 'pay'; payment: Payment; reference: string }
  | { type: 'schedule'; due: number; reason: string };

function release(job: Job, role: Role, now: number): Job {
  if (!isApproved(job)) return { ...job, status: 'Awaiting approval' };
  if (!isCleared(job)) return { ...job, status: 'Manager review' };
  return log({ ...job, status: 'Released' }, role, `Production released to ${products[job.product][1]}`, now);
}

export function update(job: Job, role: Role, action: Action, now = Date.now()): Job {
  const change = (patch: Partial<Job>, note: string) => log({ ...job, ...patch }, role, note, now);
  const waiting = job.status === 'Awaiting approval' || job.status === 'Manager review';
  if (isClosed(job)) throw new Error('This job is closed.');
  if (job.status === 'Duplicate hold' && !['confirm', 'cancel'].includes(action.type)) {
    throw new Error('Counter Staff must resolve the duplicate hold first.');
  }
  switch (action.type) {
    case 'confirm':
    case 'cancel':
      if (role === 'Counter Staff' && job.status === 'Duplicate hold') {
        return action.type === 'confirm'
          ? change({ status: 'Awaiting approval' }, `Legitimate repeat confirmed after review of ${job.duplicateOf}`)
          : change({ status: 'Cancelled' }, `Duplicate cancelled after review of ${job.duplicateOf}`);
      }
      break;
    case 'replace':
      if (role === 'Counter Staff' && job.status !== 'Completed') {
        if (!action.artwork.trim()) throw new Error('Enter a corrected artwork filename.');
        const version = job.version + 1;
        return change({ artwork: action.artwork.trim(), version, approvedVersion: null, clearedVersion: null, status: 'Awaiting approval' },
          `Artwork v${version} recorded · earlier approval and release withdrawn`);
      }
      break;
    case 'approve':
      if (role === 'Customer' && waiting && !isApproved(job)) {
        return release(change({ approvedVersion: job.version }, `Customer approved artwork v${job.version} and ${money(job.price)} quote`), role, now);
      }
      break;
    case 'clear':
      if (role === 'Production Manager' && waiting && requiresManager(job) && !isCleared(job)) {
        const reason = action.reason.trim();
        const price = action.price;
        if (price !== undefined && (!Number.isSafeInteger(price) || price <= 0 || !reason)) {
          throw new Error('A price override requires a positive amount and a reason.');
        }
        return release(change({
          clearedVersion: job.version,
          ...(price === undefined ? {} : {
            price, overrideReason: reason,
            ...(price === job.price ? {} : {
              approvedVersion: null,
              ...(job.payment === 'Paid in full' ? { payment: 'Unpaid', paymentReference: undefined } : {}),
            }),
          }),
        }, price === undefined ? `Manager cleared artwork v${job.version} for production` :
          `Manager cleared artwork v${job.version} · quote override ${money(price)} · ${reason}${price !== job.price && job.payment === 'Paid in full' ? ' · prior full-payment clearance withdrawn' : ''}`), role, now);
      }
      break;
    case 'start':
      if (role === 'Operator/Designer' && eligible(job) && ['Released', 'Rework'].includes(job.status)) {
        return change({ status: 'In production' }, job.status === 'Rework' ? 'Production resumed after rework' : 'Production started');
      }
      break;
    case 'complete':
      if (role === 'Operator/Designer' && eligible(job) && job.status === 'In production') {
        return change({ status: 'Completed' }, 'Production completed · ready for pickup');
      }
      break;
    case 'rework':
      if (role === 'Operator/Designer' && eligible(job) && job.status === 'In production') {
        if (!action.reason.trim()) throw new Error('Enter a rework reason.');
        return change({ status: 'Rework' }, `Rework requested · ${action.reason.trim()}`);
      }
      break;
    case 'pay':
      if (role === 'Accountant') {
        if (action.payment === 'Institutional LO/PO' && !action.reference.trim()) {
          throw new Error('Enter the institutional Local Order or Purchase Order reference.');
        }
        return change({ payment: action.payment, paymentReference: action.reference.trim() },
          `Simulated payment recorded · ${action.payment}${action.reference.trim() ? ' · ' + action.reference.trim() : ''}`);
      }
      break;
    case 'handover':
      if (role === 'Counter Staff') {
        if (!canHandover(job)) throw new Error('Handover requires completion plus full payment or a recorded institutional LO/PO.');
        return change({ status: 'Handed over' }, 'Order handed over to customer');
      }
      break;
    case 'schedule':
      if ((role === 'Counter Staff' || role === 'Production Manager') && job.status !== 'Completed') {
        if (!Number.isFinite(action.due) || action.due <= now || !action.reason.trim()) {
          throw new Error('Enter a future due date and a rescheduling reason.');
        }
        return change({ due: action.due }, `Due date revised · ${action.reason.trim()}`);
      }
      break;
  }
  throw new Error('This action is unavailable for the current role or job state.');
}

export function track(jobs: Job[], reference: string, lastFour: string) {
  if (!/^\d{4}$/.test(lastFour.trim())) return undefined;
  return jobs.find(job => job.id === reference.trim().toUpperCase() && job.phone.endsWith(lastFour.trim()));
}
