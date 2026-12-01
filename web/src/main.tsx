import { StrictMode, useState, type FormEvent, type ReactNode } from 'react';
import { createRoot } from 'react-dom/client';
import { ArrowDownRight, ArrowRight, BookOpen, CalendarDays, ChevronRight, CircleHelp, ClipboardList, Layers3, PackageCheck, Plus, RotateCcw, Search, Workflow } from 'lucide-react';
import { demo, sample, scenarios } from './demo.ts';
import { canHandover, eligible, intake, isApproved, isCleared, isClosed, money, products, quote, requiresManager, roles, track, update, type Input, type Job, type Payment, type Product, type Role } from './workflow.ts';
import './style.css';

type Page = 'Jobs' | 'New order' | 'Tracking' | 'Schedule' | 'Demo Guide';
const storageKey = 'most-jobflow-v1';
const dateFormat = new Intl.DateTimeFormat('en-MY', { timeZone: 'Asia/Kuala_Lumpur', dateStyle: 'medium', timeStyle: 'short' });
const stamp = (date: number) => dateFormat.format(date);
const historyFormat = new Intl.DateTimeFormat('en-MY', { timeZone: 'Asia/Kuala_Lumpur', dateStyle: 'medium', timeStyle: 'medium' });
const localInputDate = (date: number) => new Date(date + 8 * 3_600_000).toISOString().slice(0, 16);
const load = (): ReturnType<typeof demo> => {
  try {
    const saved = localStorage.getItem(storageKey);
    if (saved) return JSON.parse(saved);
  } catch { /* The demo can run with memory-only state. */ }
  return demo();
};

function Status({ job }: { job: Job }) {
  const tone = ['Released', 'In production', 'Completed', 'Handed over'].includes(job.status) ? 'green' :
    ['Duplicate hold', 'Rework', 'Manager review'].includes(job.status) ? 'orange' : 'neutral';
  return <span className={`status ${tone}`}><i />{job.status}</span>;
}

function App() {
  const [data, setData] = useState(load);
  const [role, setRole] = useState<Role>('Customer');
  const [page, setPage] = useState<Page>('Jobs');
  const [selected, setSelected] = useState<string | null>(null);
  const [query, setQuery] = useState('');
  const [feedback, setFeedback] = useState('');
  const [storageWarning, setStorageWarning] = useState(false);
  const { jobs, targets } = data;
  const save = (next: typeof data) => {
    setData(next);
    try { localStorage.setItem(storageKey, JSON.stringify(next)); }
    catch { setStorageWarning(true); }
  };
  const navigate = (next: Page) => {
    setPage(next);
    setSelected(null);
    setQuery('');
    setFeedback('');
  };
  const open = (id: string, nextRole?: Role) => {
    if (nextRole) setRole(nextRole);
    setSelected(id);
    setPage('Jobs');
    setFeedback('');
    window.scrollTo(0, 0);
  };
  const reset = () => {
    if (!window.confirm('Reset all orders and changes to the original demo data?')) return;
    save(demo());
    setRole('Customer');
    navigate('Jobs');
    setFeedback('Demo data reset.');
  };
  const job = jobs.find(item => item.id === selected);
  const visible = role === 'Operator/Designer' ? jobs.filter(eligible) : jobs;
  const filtered = visible.filter(item => [item.id, item.customer, item.product, item.status].join(' ').toLowerCase().includes(query.trim().toLowerCase()));
  const nav = [
    { label: 'Jobs', icon: ClipboardList },
    { label: 'New order', icon: Plus },
    { label: 'Tracking', icon: Search },
    { label: 'Schedule', icon: CalendarDays },
    { label: 'Demo Guide', icon: BookOpen },
  ] as const;
  const intakeAllowed = role === 'Customer' || role === 'Counter Staff';
  const startWalkthrough = () => open(targets.banner, 'Customer');

  return <div className="shell">
    <a className="skip" href="#main">Skip to content</a>
    <aside className="sidebar">
      <button className="brand" onClick={() => navigate('Jobs')}>
        <span className="brand-icon"><Layers3 size={23} /></span>
        <span>MOST JobFlow<small>PRINT OPERATIONS</small></span>
      </button>
      <nav aria-label="Main navigation">
        {nav.filter(item => item.label !== 'New order' || intakeAllowed).map(({ label, icon: Icon }) =>
          <button key={label} className={page === label ? 'nav active' : 'nav'} aria-current={page === label ? 'page' : undefined} onClick={() => navigate(label)}>
            <Icon size={17} /><span>{label === 'Jobs' && role === 'Operator/Designer' ? 'Operator queue' : label}</span>
          </button>)}
      </nav>
      <div className="sidebar-footer"><span className="demo-dot" /> Assignment 2 prototype<button onClick={reset}><RotateCcw size={15} />Reset Demo Data</button></div>
    </aside>
    <div className="workspace">
      <header className="topbar">
        <span className="breadcrumb">Workspace <ChevronRight size={14} /> <strong>{page}</strong></span>
        <label className="role-switch"><span>View as</span><select aria-label="View as" value={role} onChange={event => {
          const next = event.target.value as Role;
          setRole(next);
          setQuery('');
          setFeedback('');
          if (page === 'New order' && next !== 'Customer' && next !== 'Counter Staff') navigate('Jobs');
        }}>{roles.map(value => <option key={value}>{value}</option>)}</select></label>
      </header>
      <main id="main" className="content">
        {storageWarning && <p role="status" className="notice">Browser storage is unavailable. Changes last until this page closes.</p>}
        {feedback && <p role="status" className="notice">{feedback}</p>}
        {page === 'Jobs' && (job ? <JobDetail key={job.id + role} job={job} role={role} goBack={() => navigate('Jobs')} apply={action => {
          const next = update(job, role, action);
          save({ ...data, jobs: jobs.map(item => item.id === job.id ? next : item) });
        }} /> : <>
          <section className="hero">
            <div className="hero-copy"><span className="hero-tag"><Workflow size={15} /> PRINT SHOP WORKFLOW</span>
              <h1>From order to<br />handover.</h1>
              <p>Follow one print job from its first quote to pickup, with every approval, production update and payment on the same record.</p>
              <button className="hero-button" onClick={startWalkthrough}>Start banner walkthrough <ArrowRight size={17} /></button>
            </div>
            <div className="hero-art" aria-hidden="true"><span className="orbit orbit-one"/><span className="orbit orbit-two"/><span className="print print-back"/><span className="print print-front"><span className="print-mark"><ArrowDownRight size={50} /></span><span className="print-line"/><span className="print-line short"/></span></div>
          </section>
          <div className="metrics">
            <Metric label="Open jobs" value={jobs.filter(item => !isClosed(item)).length} icon={<ClipboardList size={19} />} />
            <Metric label="In operator queue" value={jobs.filter(eligible).length} icon={<Layers3 size={19} />} />
            <Metric label="Ready for pickup" value={jobs.filter(item => item.status === 'Completed').length} icon={<PackageCheck size={19} />} />
          </div>
          {role === 'Production Manager' && <section className="panel capacity">
            <h2>Production workload</h2><p>Actionable jobs per production group. Physical capacity is simulated.</p>
            <ul>{[...new Set(Object.values(products).map(([, group]) => group))].map(group =>
              <li key={group}><span>{group}</span><strong>{jobs.filter(item => eligible(item) && products[item.product][1] === group).length}</strong></li>)}</ul>
          </section>}
          <section className="panel queue">
            <div className="section-head"><div><h2>{role === 'Operator/Designer' ? 'Operator queue' : 'Job register'}</h2><p>{role === 'Operator/Designer' ? 'Released jobs with current approvals and clearance.' : 'Fictitious orders shared across demo roles.'}</p></div>
            {intakeAllowed && <button className="primary" onClick={() => navigate('New order')}><Plus size={17} />New order</button>}</div>
            <label className="search"><Search size={17} /><input aria-label="Search jobs" placeholder="Search jobs, customers or status" value={query} onChange={event => setQuery(event.target.value)} /></label>
            <div className="job-list">
              {filtered.length ? filtered.map(item => <button key={item.id} className="job-row" onClick={() => open(item.id)}>
                <span className="job-icon"><Layers3 size={18} /></span><span className="job-title"><strong>{item.product}</strong><small>{item.id} · {item.customer}</small></span>
                <span className="job-quote">{money(item.price)}</span><Status job={item} /><ChevronRight className="row-chevron" size={17} />
              </button>) : <p className="empty">No jobs match this view.</p>}
            </div>
          </section>
        </>)}
        {page === 'New order' && intakeAllowed && <OrderForm key={role} role={role} submit={input => {
          const created = intake(jobs, input, role);
          save({ ...data, jobs: [created, ...jobs] });
          open(created.id);
        }} />}
        {page === 'Tracking' && <Tracking jobs={jobs} />}
        {page === 'Schedule' && <section className="panel"><h1>Schedule</h1><p>In-app due dates in Malaysia time. Calendar integration is simulated.</p>
          <div className="job-list">{jobs.filter(item => !isClosed(item)).sort((a, b) => a.due - b.due).map(item => <button className="job-row" key={item.id} onClick={() => open(item.id)}>
            <span className="job-icon"><CalendarDays size={18} /></span><span className="job-title"><strong>{item.product}</strong><small>{item.id} · {stamp(item.due)}</small></span><Status job={item} /><ChevronRight className="row-chevron" size={17} />
          </button>)}</div>
        </section>}
        {page === 'Demo Guide' && <><section className="panel guide-intro"><h1>Demo Guide</h1><p>Use the role switcher to follow the same order reference through each stage. Reset Demo Data restores the starting scenarios.</p>
          <h2>Professor walkthrough · Banner order</h2><ol>
            <li>Open the banner record as Customer. Review the RM 320.00 quote and approve artwork v1. The standard job releases automatically.</li>
            <li>Switch to Operator/Designer. Start production and mark it completed.</li>
            <li>Switch to Counter Staff. Verify the same reference shows Completed and payment blocks handover.</li>
            <li>Switch to Accountant. Record Paid in full, then switch back to Counter Staff and complete handover.</li>
            <li>Open Tracking and use the same reference and suffix 4821 to verify Handed over.</li>
          </ol><button className="primary" onClick={startWalkthrough}>Open banner order <ArrowRight size={16} /></button>
          </section><div className="scenario-grid">{scenarios.map((scenario, index) => <section className="panel scenario" key={scenario.key}>
            <span className="eyebrow">S{index + 1} · {scenario.role}</span><h2>{scenario.title}</h2><p>{scenario.steps}</p><button className="secondary" onClick={() => {
              if (scenario.key === 'intake') { setRole('Customer'); navigate('New order'); }
              else open(targets[scenario.key], scenario.role);
            }}>Open scenario <ArrowRight size={16} /></button>
          </section>)}</div></>}
        <footer className="page-footer"><CircleHelp size={15} /> Demo only. Orders and simulated records stay in this browser.</footer>
      </main>
    </div>
  </div>;
}

function Metric({ label, value, icon }: { label: string; value: number; icon: ReactNode }) {
  return <div className="metric"><span>{label}</span><span className="metric-icon">{icon}</span><strong>{value}</strong></div>;
}

function OrderForm({ role, submit }: { role: Role; submit: (input: Input) => void }) {
  const [input, setInput] = useState<Input>({ ...sample, channel: role === 'Counter Staff' ? 'Walk-in' : 'Online' });
  const [error, setError] = useState('');
  const field = <K extends keyof Input>(key: K, value: Input[K]) => setInput(previous => ({ ...previous, [key]: value }));
  return <section className="panel form-panel"><h1>New order</h1><p>Use fictitious details. Artwork is recorded as a filename for the demo.</p>
    <form onSubmit={event => { event.preventDefault(); try { submit(input); } catch (problem) { setError((problem as Error).message); } }}>
      <div className="fields">
        <label>Customer name<input required value={input.customer} onChange={event => field('customer', event.target.value)} /></label>
        <label>Demo phone<input required type="tel" value={input.phone} onChange={event => field('phone', event.target.value)} /></label>
        <label>Product<select value={input.product} onChange={event => {
          const product = event.target.value as Product;
          setInput(previous => ({ ...previous, product, size: product === 'Banner' ? '10ft x 4ft' : 'A4' }));
        }}>{Object.keys(products).map(product => <option key={product}>{product}</option>)}</select></label>
        <label>Quantity<input required type="number" min="1" max="100000" value={input.quantity || ''} onChange={event => field('quantity', Number(event.target.value))} /></label>
        <label>Size<input required value={input.size} onChange={event => field('size', event.target.value)} /></label>
        <label>Artwork filename<input required value={input.artwork} onChange={event => field('artwork', event.target.value)} /></label>
        <label>Intake channel<select value={input.channel} onChange={event => field('channel', event.target.value as Input['channel'])}><option>Online</option><option>Walk-in</option></select></label>
        <label className="checkbox"><input type="checkbox" checked={input.urgent} onChange={event => field('urgent', event.target.checked)} />Urgent (+30%)</label>
      </div>
      <div className="quote"><span>Calculated quote</span><strong>{money(quote(input))}</strong></div>
      {error && <p role="alert">{error}</p>}<button className="primary">Submit order <ArrowRight size={16} /></button>
    </form>
  </section>;
}

function Tracking({ jobs }: { jobs: Job[] }) {
  const [reference, setReference] = useState('');
  const [suffix, setSuffix] = useState('');
  const [search, setSearch] = useState<{ reference: string; suffix: string }>();
  const match = search && track(jobs, search.reference, search.suffix);
  return <section className="panel form-panel"><h1>Customer tracking</h1><p>Simulated lookup using the order reference and last four digits of the demo phone.</p>
    <form onSubmit={event => { event.preventDefault(); setSearch({ reference, suffix }); }}>
      <div className="fields"><label>Order reference<input required placeholder="MP-YYMMDD-001" value={reference} onChange={event => setReference(event.target.value)} /></label>
      <label>Last four phone digits<input required inputMode="numeric" pattern="[0-9]{4}" maxLength={4} value={suffix} onChange={event => setSuffix(event.target.value)} /></label></div>
      <button className="primary"><Search size={17} />Find order</button>
    </form>
    {search && (match ? <div className="tracking-result" role="status"><strong>{match.id} · {match.product}</strong><Status job={match} /><p>Due {stamp(match.due)} MYT</p></div> : <p role="status" className="notice">No order matches those details.</p>)}
  </section>;
}

function JobDetail({ job, role, apply, goBack }: { job: Job; role: Role; apply: (action: Parameters<typeof update>[2]) => void; goBack: () => void }) {
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [message, setMessage] = useState<'ready' | 'delay'>();
  const act = (action: Parameters<typeof update>[2]) => {
    setError(''); setNotice('');
    try { apply(action); setNotice('Job record updated.'); } catch (problem) { setError((problem as Error).message); }
  };
  const form = (event: FormEvent<HTMLFormElement>, action: (data: FormData) => Parameters<typeof update>[2]) => {
    event.preventDefault();
    act(action(new FormData(event.currentTarget)));
  };
  const waiting = ['Awaiting approval', 'Manager review'].includes(job.status);
  const active = !isClosed(job) && job.status !== 'Duplicate hold';
  const paymentOptions: Payment[] = ['Unpaid', 'Deposit', 'Paid in full', 'Institutional LO/PO'];
  return <>
    <button className="back" onClick={goBack}>← Back to jobs</button>
    <section className="panel detail-top">
      <div className="section-head"><div><span className="reference">{job.id}</span><h1>{job.product}</h1><p>{job.customer} · {job.channel} intake</p></div><Status job={job} /></div>
      <dl className="details">
        <div><dt>Quote</dt><dd>{money(job.price)}</dd>{job.overrideReason && <small>{job.overrideReason}</small>}</div>
        <div><dt>Quantity / size</dt><dd>{job.quantity} · {job.size}</dd></div>
        <div><dt>Artwork v{job.version}</dt><dd>{job.artwork}</dd><small>{isApproved(job) ? 'Customer approved · specifications locked' : 'Customer approval pending'}</small></div>
        <div><dt>Production group</dt><dd>{products[job.product][1]}</dd><small>{requiresManager(job) ? isCleared(job) ? 'Manager cleared' : 'Manager clearance required' : 'Standard release'}{job.urgent && ' · Urgent'}</small></div>
        <div><dt>Due (MYT)</dt><dd>{stamp(job.due)}</dd></div>
        <div><dt>Payment</dt><dd>{job.payment}</dd>{job.paymentReference && <small>{job.paymentReference}</small>}</div>
      </dl>
    </section>
    <div className="detail-grid">
      <section className="panel actions"><h2>{role} actions</h2>
        {job.status === 'Duplicate hold' && <p className="notice">Suspected duplicate of {job.duplicateOf}. Counter Staff must review the match.</p>}
        {role === 'Counter Staff' && job.status === 'Duplicate hold' && <div className="action-row"><button className="primary" onClick={() => act({ type: 'confirm' })}>Confirm legitimate repeat</button><button className="danger" onClick={() => act({ type: 'cancel' })}>Cancel duplicate</button></div>}
        {role === 'Customer' && <><p>Demo tracking phone suffix <strong>{job.phone.slice(-4)}</strong></p>{waiting && !isApproved(job) && <button className="primary" onClick={() => act({ type: 'approve' })}>Approve artwork v{job.version}</button>}</>}
        {role === 'Production Manager' && active && <><p>{requiresManager(job) ? 'Review the quote and clear this job for the assigned production group. Changing the quote requires fresh customer acceptance.' : 'This standard job releases after customer approval.'}</p>
          {waiting && requiresManager(job) && !isCleared(job) && <form className="action-form" onSubmit={event => form(event, values => {
            const price = String(values.get('price')).trim();
            return { type: 'clear', price: price ? Math.round(Number(price) * 100) : undefined, reason: String(values.get('reason')) };
          })}><label>Override amount (RM, optional)<input name="price" type="number" min="0.01" step="0.01" /></label><label>Override reason<input name="reason" /></label><button className="primary">Clear for production</button></form>}</>}
        {role === 'Counter Staff' && active && job.status !== 'Completed' && <form className="action-form" onSubmit={event => form(event, values => ({ type: 'replace', artwork: String(values.get('artwork')) }))}>
          <label>Corrected artwork filename<input required name="artwork" placeholder="corrected-artwork.pdf" /></label><button className="secondary">Record artwork revision</button>
        </form>}
        {(role === 'Counter Staff' || role === 'Production Manager') && active && job.status !== 'Completed' && <form className="action-form" onSubmit={event => form(event, values => ({
          type: 'schedule', due: Date.parse(String(values.get('due')) + '+08:00'), reason: String(values.get('scheduleReason')),
        }))}>
          <label>Revised due date (MYT)<input required type="datetime-local" name="due" key={job.due} defaultValue={localInputDate(job.due)} /></label>
          <label>Rescheduling reason<input required name="scheduleReason" /></label><button className="secondary">Update schedule</button>
        </form>}
        {role === 'Operator/Designer' && (eligible(job) ? <>{job.status === 'In production' ? <>
          <button className="primary" onClick={() => act({ type: 'complete' })}>Mark completed</button>
          <form className="action-form" onSubmit={event => form(event, values => ({ type: 'rework', reason: String(values.get('reason')) }))}><label>Rework reason<input required name="reason" /></label><button className="secondary">Record rework</button></form>
        </> : <button className="primary" onClick={() => act({ type: 'start' })}>{job.status === 'Rework' ? 'Resume production' : 'Start production'}</button>}</> : <p>This job has no actionable production step.</p>)}
        {role === 'Accountant' && active && <><p>Simulated recording only. Use a fictitious reference.</p><form className="action-form" onSubmit={event => form(event, values => ({
          type: 'pay', payment: values.get('payment') as Payment, reference: String(values.get('paymentReference')),
        }))}><label>Payment status<select name="payment" defaultValue={job.payment}>{paymentOptions.map(payment => <option key={payment}>{payment}</option>)}</select></label>
          <label>Payment or institutional LO/PO reference<input name="paymentReference" defaultValue={job.paymentReference} /></label><button className="primary">Record payment</button></form></>}
        {role === 'Counter Staff' && job.status === 'Completed' && <><p>{canHandover(job) ? 'Payment clearance recorded.' : 'Handover blocked. Full payment or an institutional LO/PO is required.'}</p>
          <button className="primary" disabled={!canHandover(job)} onClick={() => act({ type: 'handover' })}>Complete handover</button></>}
        {role === 'Counter Staff' && active && <div className="action-row">{job.status === 'Completed' ? <button className="secondary" onClick={() => setMessage('ready')}>Preview ready message</button> :
          <button className="secondary" onClick={() => setMessage('delay')}>Preview delay message</button>}</div>}
        {message && <div className="notice"><strong>Simulated message preview</strong><p>Hi {job.customer}, order {job.id} {message === 'ready' ? 'is ready for pickup.' : `is delayed. The revised due date is ${stamp(job.due)} MYT.`}</p><button className="secondary" onClick={() => setMessage(undefined)}>Close preview</button></div>}
        {isClosed(job) && <p>This job is closed.</p>}
        {error && <p role="alert" className="error">{error}</p>}{notice && <p role="status" className="success">{notice}</p>}
      </section>
      <section className="panel"><h2>Job history</h2><ol className="timeline">{[...job.history].reverse().map((event, index) => <li key={index}><strong>{event.note}</strong><small>{event.role} · {historyFormat.format(event.at)} MYT</small></li>)}</ol></section>
    </div>
  </>;
}

createRoot(document.getElementById('root')!).render(<StrictMode><App /></StrictMode>);
