# SciSprint Online AI Backend Proxy

This lightweight **Cloudflare Worker** keeps your AI provider API key (`GEMINI_API_KEY` or `OPENAI_API_KEY`) strictly on the server — **never** inside the Android APK or public repo.

## Deploy in 2 minutes

1. Install Wrangler and sign in:
   ```bash
   npx wrangler login
   ```
2. Deploy `worker.js`:
   ```bash
   npx wrangler deploy backend/worker.js --name biosprint-ai
   ```
3. Store your secret key safely on Cloudflare:
   ```bash
   npx wrangler secret put AI_API_KEY
   ```
4. (Optional) Choose provider/model in Cloudflare Dashboard → Workers → `biosprint-ai` → Variables:
   - `AI_PROVIDER`: `gemini` (default) or `openai`
   - `AI_MODEL`: `gemini-2.0-flash` (default) or `gpt-4o-mini`
5. In your GitHub repository → **Settings → Secrets and variables → Actions → Variables**, add:
   - `AI_BACKEND_URL` = `https://biosprint-ai.<your-subdomain>.workers.dev`
6. Pass `-PaiBackendUrl=${{ vars.AI_BACKEND_URL }}` in `.github/workflows/android-build.yml`.

## Behaviour
- When `AI_BACKEND_URL` is **configured & reachable**: SciSprint displays **`ONLINE AI`** and grounds responses in retrieved local NCERT notes.
- When **offline or unconfigured**: SciSprint automatically and honestly falls back to **`OFFLINE VERIFIED NOTES`** without faking live AI output.
