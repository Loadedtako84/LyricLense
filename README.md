# LyricLense

A privacy-first prototype for identifying ambient music and showing synchronized lyrics.

## Current status

- The browser preview requests microphone access only after the user taps **Listen**.
- Capture is limited to 8 seconds; the browser stream is stopped after capture.
- No audio is written to disk or intentionally retained by this app.
- The frontend can call a separate Cloudflare Worker for ACRCloud recognition.
- Timed lyrics are **not connected**. A licensed lyrics provider and display rights are still required.
- A normal web shortcut on glasses must not be assumed to have microphone access. Validate the supported Meta glasses runtime/API separately.

## Song recognition backend (ACRCloud)

The Worker in `worker/src/index.js` signs ACRCloud Identify API requests on the server. Provider secrets are never placed in the website code.

1. Create an ACRCloud project for music recognition and note its host, access key, and access secret.
2. Install Wrangler and authenticate with Cloudflare.
3. From the `worker` directory, create these Worker secrets:
   - `npx wrangler secret put ACR_HOST` (host only, e.g. `identify-eu-west-1.acrcloud.com`)
   - `npx wrangler secret put ACR_ACCESS_KEY`
   - `npx wrangler secret put ACR_ACCESS_SECRET`
   - `npx wrangler secret put ALLOWED_ORIGIN` (exact published site origin, e.g. `https://loadedtako84.github.io`)
4. Deploy with `npx wrangler deploy`.
5. Set the deployed Worker URL in `index.html` as `API_URL` (the URL should end in `/identify`), then commit and push.

The endpoint accepts one multipart field named `audio`, enforces a 5 MB limit, signs the ACRCloud request server-side, and returns only basic track metadata. It does not store the sample. Keep provider credentials in Worker secrets only.

## Local development

From `worker`: `npx wrangler dev`. Configure the four secrets/vars for a local test environment before use.

## Timed lyrics

Do not scrape lyrics or assume a music subscription grants display rights. Choose a lyrics provider, confirm that its contract/API plan permits the intended display and timed-synced use, then implement a separate server-side endpoint. The UI should display only lyrics returned under that authorization.

## Publish

GitHub Actions publishes the static frontend to GitHub Pages on pushes to `main`.
