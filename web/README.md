# MOST JobFlow · Assignment 2

A static React, TypeScript and Vite prototype of a Malaysian print shop's shared job register. Switch among Customer, Counter Staff, Production Manager, Operator/Designer and Accountant without an account. The same record carries intake, quote, artwork, release, progress, payment and handover.

## Run and verify

Use Node.js 22.18+ or Node.js 24 and npm.

```sh
cd web
npm ci
npm test
npm run dev
```

Run the production build and the offline export with `npm run build:offline`. The static site goes to `dist/`. The standalone file is `artifacts/MOST_JobFlow_Offline.html`. Copy `submission/START_HERE.html` beside the standalone file when packing a submission.

To exercise the production build in a fresh Chromium context, serve `dist/` with `npm exec vite preview` or another static HTTP server. Supply the URL where it is served.

```sh
npx playwright install chromium
npm run test:browser -- http://localhost:4173/
npm run test:browser -- file:///absolute/path/to/extracted/MOST_JobFlow_Offline.html
```

Set `JOBFLOW_CHROMIUM` to a local Chromium executable to use it instead of Playwright's installed browser. The file-mode test enables browser offline mode and rejects any outbound HTTP request.

## Professor walkthrough

Select **Start banner walkthrough**, note the order reference and approve artwork v1 as Customer. Switch to Operator/Designer, start production and mark completed. Switch to Counter Staff and verify the completed record and disabled handover. As Accountant, record Paid in full. Switch back to Counter Staff and complete handover. In Tracking, enter the same reference and demo phone suffix `4821`. The Demo Guide links to the six adapted evaluation scenarios, and **Reset Demo Data** restores the seed data.

## GitHub Pages

The intended site is [MOST JobFlow](https://aafiqaah.github.io/Digital-Transformation/). The dedicated `gh-pages` branch contains the contents of `web/dist/` and a `.nojekyll` file. In repository **Settings → Pages → Build and deployment**, select **Deploy from a branch**, then `gh-pages` and `/ (root)`. After GitHub reports a completed deployment, verify the site with the browser suite in a signed-out context. Vite uses relative asset paths for project-site hosting.

## Android reference and web revision

The native Android reference is `main` at `758466005c06585fc1300f521e3141d61b5534d9`. The web source lives entirely in `web/`. The submission ZIP records the exact web source and Pages artifact commit IDs in `REVISIONS.txt`. See [features and tests](FEATURES_AND_TESTS.md) for noteworthy differences from the Android prototype.
