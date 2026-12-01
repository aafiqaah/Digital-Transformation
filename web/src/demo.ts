import { intake, update, type Input, type Job, type Role } from './workflow.ts';

export const sample: Input = {
  customer: 'Demo Customer', phone: '0000001234', product: 'Document A4 B&W',
  quantity: 100, size: 'A4', artwork: 'demo-document.pdf', urgent: false, channel: 'Online',
};

export const scenarios: { title: string; role: Role; key: string; steps: string }[] = [
  { title: 'Standard online order & auto-quote', role: 'Customer', key: 'intake', steps: 'Open New order. Leave the A4 black-and-white quantity at 100 for RM 10.00. Toggle Urgent to see RM 13.00, then submit to generate a reference.' },
  { title: 'Duplicate screening at intake', role: 'Counter Staff', key: 'duplicate', steps: 'Open the held order and compare its matching reference. Confirm it as a legitimate repeat or cancel it. Check the decision in Job history.' },
  { title: 'Artwork correction & approval lock', role: 'Counter Staff', key: 'correction', steps: 'Record a corrected artwork filename on the bunting order. Switch to Customer and approve the new version. Check the approval and release entries.' },
  { title: 'Urgent bulk order & price override', role: 'Production Manager', key: 'bulk', steps: 'Review the urgent 1,000-unit order. Enter RM 400.00 with a reason and clear production. Switch to Customer and approve the revised quote. Both checks must pass.' },
  { title: 'Operator progress & audit trail', role: 'Operator/Designer', key: 'operator', steps: 'Start production on the released thesis job. Record a rework reason, resume and mark completed. Check the timestamped entries in Job history.' },
  { title: 'Customer tracking, delay & notice', role: 'Counter Staff', key: 'delay', steps: 'Revise the delayed job’s due date and preview a delay message. Switch to Customer and use the same order reference with phone suffix 4561 in Tracking. The completed label job also has a ready message preview.' },
];

export function demo(now = Date.now()) {
  const jobs: Job[] = [];
  const targets: Record<string, string> = {};
  const hour = 3_600_000;
  const add = (key: string, age: number, input: Partial<Input>, steps: Parameters<typeof update>[2][] = []) => {
    const created = now - age * hour;
    let job = intake(jobs, { ...sample, ...input }, 'Customer', created);
    for (const [index, step] of steps.entries()) {
      const role = step.type === 'approve' ? 'Customer' : 'Operator/Designer';
      job = update(job, role, step, created + (index + 1) * 60_000);
    }
    jobs.push(job);
    targets[key] = job.id;
    return job;
  };
  add('banner', 2, { customer: 'Demo Studio', phone: '0000004821', product: 'Banner', quantity: 1, size: '10ft x 4ft', artwork: 'studio-banner.pdf' });
  const repeat = { customer: 'Demo Office', phone: '0000007214', artwork: 'office-brief.pdf' };
  add('original', 9, repeat);
  add('duplicate', 3, repeat);
  add('correction', 5, { customer: 'Demo Gallery', phone: '0000008312', product: 'Bunting', quantity: 2, size: '2ft x 6ft', artwork: 'gallery-bunting.pdf' });
  add('bulk', 4, { customer: 'Demo Bookshop', phone: '0000007621', product: 'Offset bulk order', quantity: 1000, urgent: true, artwork: 'bookshop-flyers.pdf' });
  add('operator', 6, { customer: 'Demo University', phone: '0000002085', product: 'Thesis binding hardbound', quantity: 3, artwork: 'thesis.pdf' }, [{ type: 'approve' }]);
  add('delay', 60, { customer: 'Demo Workshop', phone: '0000004561', product: 'Document A4 colour', quantity: 80, artwork: 'workshop-programme.pdf' }, [{ type: 'approve' }, { type: 'start' }]);
  add('ready', 10, { customer: 'Demo Press', phone: '0000003067', product: 'Label/packaging set', quantity: 2, artwork: 'business-card-labels.pdf' }, [{ type: 'approve' }, { type: 'start' }, { type: 'complete' }]);
  return { jobs, targets };
}
