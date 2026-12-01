# MOST JobFlow · Features and tests

## Android source review

Reference `758466005c06585fc1300f521e3141d61b5534d9` on `main`.

| Android source | Behavior and browser adaptation |
| --- | --- |
| Customer screens | Home, new order with quote, approval and tracking map to the job register, intake form, job actions and Tracking. |
| Counter screens and shared order detail | Order detail, duplicates, file checks, payment gate and message preparation map to one shared record with role-specific actions. |
| Manager screens | Capacity view and urgent/bulk queue inspired the workload counts and manager clearance. Jobs route to the same product-based production groups. |
| Operator and accountant screens | Production queue, status, schedule and payments map to role views backed by the same record and history. |
| PriceTable and SeedData | Product rate rules in MYR, banner square footage and 30% urgent surcharge are preserved. The eight web seed records support the six original scenarios plus the banner walkthrough. Seed dates are relative to reset. |
| JobFlowRepository and Models | Android's duplicate search lacks an elapsed-time predicate, and its approval and manager actions can release independently. The web model checks the 24-hour window against original intake and requires both gates for urgent or bulk jobs. |

## Implemented rules

- Intake generates Malaysia-time order references and quotes. A potential duplicate is the same normalized phone, product, quantity and original artwork identifier within the preceding 24 hours, including the boundary. Cancelled records are excluded. Counter Staff logs the hold decision.
- Approval locks the quote and current artwork version. A new artwork identifier creates a new version and withdraws approval and clearance. A changed override quote requires renewed customer acceptance and withdraws any previous full-payment clearance. Every override requires an amount and a reason.
- Urgent orders, quantities of 500 or more and the bulk product require manager clearance. Standard approved jobs release automatically. Released, in-production and rework records appear in the operator queue only while their gates hold.
- Operators start, complete and resume jobs. Rework requires a reason. History records the event, role and timestamp in Malaysia time.
- Counter Staff can hand over completed work only after full payment or Accountant's institutional LO/PO with a reference. Deposits leave the gate closed.
- Customer tracking uses the same reference and last four phone digits. The in-app schedule shows due dates and revisions. Ready and delay message previews include the same reference.

## Simulated functions and limitations

All customer details, artwork identifiers and transaction references are fictitious. Role switching is for evaluation and supplies no authentication. Local storage keeps state in one browser and origin. Clearing site data, using another browser, or opening the offline file creates a separate session. Storage restrictions can make a session memory-only. There is no network API, file upload, real payment, message delivery or Google Calendar integration. Workload counts reflect demo data. Artwork identifiers are filenames or labels in this prototype.

## Verification

- `npm test` runs nine workflow tests. Assertions cover quote and reference generation, the 24-hour boundary and future matches, cancelled records, both duplicate decisions, version invalidation, approval and manager clearance in either order, override validation, rework and progress rules, payment gates and institutional references, tracking, and schedule validation.
- `npm run build:offline` type-checks and bundles the site and exports the self-contained HTML.
- The Chromium suite exercises the banner walkthrough at desktop, tablet and mobile dimensions. It also checks deposit blocking, rework and resume, tracking success and rejection, persistence and reset, plus live intake, duplicate confirmation, artwork invalidation, bulk override and schedule controls. The local production build is tested under the GitHub Pages project path.
- See the submission's `REVISIONS.txt` for the final archive and publication verification status.
